package com.senzhi.module.idt.manager;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.idt.client.IdentifyClient;
import com.senzhi.module.idt.client.IdentifyRequest;
import com.senzhi.module.idt.client.IdentifyResponse;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.service.IdentifyTaskService;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;

/**
 * 识别任务后台执行器：任务提交事务结束后，在独立线程里完成
 * PENDING → PROCESSING →（校验文件、调用模型，超时与重试）→ SUCCESS / FAILED。
 * 放在 manager 包而不是 service.impl，是为了让模型调用处在事务之外；
 * 每次状态变更都通过 IdentifyTaskService 的短事务方法落库。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component
public class IdentifyTaskExecutor {

    private static final Logger LOG = Logger.getLogger(IdentifyTaskExecutor.class);
    private static final int WORKERS = 2;
    private static final int QUEUE_SIZE = 100;
    private static final int MIN_TIMEOUT_MS = 100;

    @Value("${model.timeoutMs:8000}")
    private int timeoutMs;

    @Value("${model.maxRetry:1}")
    private int maxRetry;

    @Autowired
    private IdentifyTaskService identifyTaskService;

    @Autowired
    private FileService fileService;

    @Autowired
    private IdentifyClient identifyClient;

    private ThreadPoolExecutor taskPool;
    private ExecutorService callPool;

    /** 建线程池：任务池限流排队，调用池承载可被超时打断的模型调用。 */
    @PostConstruct
    public void init() {
        taskPool = new ThreadPoolExecutor(WORKERS, WORKERS, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(QUEUE_SIZE), new NamedFactory("idt-exec-"));
        callPool = Executors.newCachedThreadPool(new NamedFactory("idt-call-"));
    }

    /** 应用停止时中断全部后台线程。 */
    @PreDestroy
    public void destroy() {
        if (taskPool != null) {
            taskPool.shutdownNow();
        }
        if (callPool != null) {
            callPool.shutdownNow();
        }
    }

    /** 任务提交事务已提交：排入后台执行。 */
    @EventListener
    public void onSubmitted(IdentifyTaskSubmittedEvent event) {
        dispatch(event.getTaskId());
    }

    /** 根容器启动完成：把上次停机时没跑完的任务置为失败，避免永远停在处理中。 */
    @EventListener
    public void onContextRefreshed(ContextRefreshedEvent event) {
        if (event.getApplicationContext().getParent() != null) {
            return;
        }
        try {
            int count = identifyTaskService.recordInterrupted();
            if (count > 0) {
                LOG.warn("启动时发现 " + count + " 个未结束的识别任务，已置为失败");
            }
        } catch (RuntimeException e) {
            LOG.error("启动时清理未结束的识别任务失败", e);
        }
    }

    /**
     * 把任务排入后台执行，本方法不抛异常。队列已满时任务直接记为失败，用户可重新识别。
     *
     * @param taskId 任务主键
     */
    public void dispatch(final Long taskId) {
        try {
            taskPool.execute(new Runnable() {
                @Override
                public void run() {
                    execute(taskId);
                }
            });
        } catch (RejectedExecutionException e) {
            LOG.warn("识别队列已满，任务直接失败 taskId=" + taskId);
            failLater(taskId, IdtErrorCode.EXECUTOR_BUSY, "当前识别任务较多，请稍后重新识别");
        }
    }

    /**
     * 同步执行一个任务的完整流程，供后台线程和单元测试调用，不抛异常。
     *
     * @param taskId 任务主键
     */
    public void execute(Long taskId) {
        long begin = System.currentTimeMillis();
        try {
            IdtTask task = identifyTaskService.getTask(taskId);
            if (task == null || !identifyTaskService.changeToProcessing(taskId)) {
                LOG.warn("任务不存在或已被处理，跳过 taskId=" + taskId);
                return;
            }
            IdentifyResponse response = callWithRetry(buildRequest(task));
            int costMs = (int) (System.currentTimeMillis() - begin);
            if (response.isSuccess()) {
                identifyTaskService.recordSuccess(taskId, response, costMs);
            } else {
                identifyTaskService.recordFailure(taskId, response.getErrorCode(), response.getErrorMsg(), costMs);
            }
        } catch (BusinessException e) {
            LOG.warn("识别任务失败 taskId=" + taskId + " code=" + e.getCode() + " msg=" + e.getMessage());
            fail(taskId, e.getCode(), e.getMessage(), begin);
        } catch (RuntimeException e) {
            LOG.error("识别任务执行异常 taskId=" + taskId, e);
            fail(taskId, ErrorCode.SYSTEM_ERROR, "识别服务内部错误，请稍后重新识别", begin);
        }
    }

    /** 组装识别请求：取文件信息与物理文件，图像任务顺带校验内容与尺寸。 */
    private IdentifyRequest buildRequest(IdtTask task) {
        IdentifyTaskType type = IdentifyTaskType.of(task.getMediaType(), task.getSubType());
        if (type == null) {
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "任务类型无法识别");
        }
        FileInfo info = fileService.detail(task.getFileId());
        File file = fileService.loadPhysicalFile(task.getFileId());
        IdentifyRequest request = new IdentifyRequest();
        request.setTaskId(task.getId());
        request.setTaskType(type.name());
        request.setCallMode(task.getCallMode());
        request.setFileId(task.getFileId());
        request.setFile(file);
        request.setOriginName(info.getOriginName());
        request.setMd5(info.getMd5());
        request.setTimeoutMs(Math.max(timeoutMs, MIN_TIMEOUT_MS));
        if (type.isImage()) {
            int[] size = readImageSize(file);
            request.setImageWidth(Integer.valueOf(size[0]));
            request.setImageHeight(Integer.valueOf(size[1]));
        }
        return request;
    }

    /** 只读图片头部取宽高，不整图解码；读不出来说明内容不是图片。 */
    private int[] readImageSize(File file) {
        ImageInputStream input = null;
        ImageReader reader = null;
        try {
            input = ImageIO.createImageInputStream(file);
            Iterator<ImageReader> readers = input == null ? null : ImageIO.getImageReaders(input);
            if (readers == null || !readers.hasNext()) {
                throw new BusinessException(IdtErrorCode.IMAGE_UNREADABLE, "文件内容不是可识别的图片，请更换 JPG 或 PNG 图片后重试");
            }
            reader = readers.next();
            reader.setInput(input, true, true);
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            if (width <= 0 || height <= 0 || width > IdtConst.IMAGE_MAX_SIDE || height > IdtConst.IMAGE_MAX_SIDE) {
                throw new BusinessException(IdtErrorCode.IMAGE_DIMENSION,
                        "图片尺寸 " + width + "×" + height + " 超出范围，单边不得超过 " + IdtConst.IMAGE_MAX_SIDE + " 像素");
            }
            return new int[] {width, height};
        } catch (IOException e) {
            LOG.warn("读取图片失败 file=" + file.getName() + " msg=" + e.getMessage());
            throw new BusinessException(IdtErrorCode.IMAGE_UNREADABLE, "图片已损坏或无法读取，请更换图片后重试");
        } finally {
            if (reader != null) {
                reader.dispose();
            }
            closeQuietly(input);
        }
    }

    private void closeQuietly(ImageInputStream input) {
        if (input == null) {
            return;
        }
        try {
            input.close();
        } catch (IOException e) {
            LOG.debug("关闭图片流失败：" + e.getMessage());
        }
    }

    /** 超时或调用失败时按 model.maxRetry 重试；其他失败（如响应非法）重试无意义，直接返回。 */
    private IdentifyResponse callWithRetry(IdentifyRequest request) {
        int retry = Math.max(maxRetry, 0);
        IdentifyResponse response = callOnce(request);
        int used = 0;
        while (!response.isSuccess() && used < retry && isRetryable(response.getErrorCode())) {
            used++;
            LOG.warn("识别调用失败，第 " + used + " 次重试 taskId=" + request.getTaskId()
                    + " code=" + response.getErrorCode());
            response = callOnce(request);
        }
        if (!response.isSuccess() && used > 0) {
            response.setErrorMsg(response.getErrorMsg() + "（已重试 " + used + " 次）");
        }
        return response;
    }

    /** 在调用池里执行一次模型调用，由本线程计时；超时就中断调用线程并返回超时失败。 */
    private IdentifyResponse callOnce(final IdentifyRequest request) {
        Future<IdentifyResponse> future;
        try {
            future = callPool.submit(new Callable<IdentifyResponse>() {
                @Override
                public IdentifyResponse call() {
                    return identifyClient.recognize(request);
                }
            });
        } catch (RejectedExecutionException e) {
            LOG.warn("调用池已关闭，任务失败 taskId=" + request.getTaskId());
            return IdentifyResponse.fail(IdtErrorCode.TASK_INTERRUPTED, "服务正在停止，识别已中断，请重新识别");
        }
        try {
            IdentifyResponse response = future.get(request.getTimeoutMs(), TimeUnit.MILLISECONDS);
            return response == null
                    ? IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "识别接口没有返回结果") : response;
        } catch (TimeoutException e) {
            future.cancel(true);
            LOG.warn("识别调用超时 taskId=" + request.getTaskId() + " timeoutMs=" + request.getTimeoutMs());
            return IdentifyResponse.fail(IdtErrorCode.MODEL_TIMEOUT,
                    "识别超时（超过 " + (request.getTimeoutMs() / 1000) + " 秒未返回），请稍后重新识别");
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            LOG.warn("识别线程被中断 taskId=" + request.getTaskId());
            return IdentifyResponse.fail(IdtErrorCode.TASK_INTERRUPTED, "服务正在停止，识别已中断，请重新识别");
        } catch (ExecutionException e) {
            LOG.error("识别调用抛出异常 taskId=" + request.getTaskId(), e.getCause());
            return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "识别接口调用异常，请稍后重新识别");
        }
    }

    private boolean isRetryable(String errorCode) {
        return String.valueOf(IdtErrorCode.MODEL_TIMEOUT).equals(errorCode)
                || String.valueOf(IdtErrorCode.MODEL_CALL_FAILED).equals(errorCode);
    }

    private void fail(Long taskId, int code, String msg, long begin) {
        try {
            identifyTaskService.recordFailure(taskId, String.valueOf(code), msg,
                    (int) (System.currentTimeMillis() - begin));
        } catch (RuntimeException e) {
            LOG.error("记录识别失败状态时出错 taskId=" + taskId, e);
        }
    }

    /**
     * 换一个线程记失败。dispatch 可能在提交事务的 afterCommit 回调里被调用，
     * 那时当前线程还绑着刚提交的连接，直接写库不会再被提交。
     */
    private void failLater(final Long taskId, final int code, final String msg) {
        try {
            callPool.execute(new Runnable() {
                @Override
                public void run() {
                    fail(taskId, code, msg, System.currentTimeMillis());
                }
            });
        } catch (RejectedExecutionException e) {
            LOG.error("无法记录识别失败状态，任务将在下次启动时被置为失败 taskId=" + taskId, e);
        }
    }

    void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    void setMaxRetry(int maxRetry) {
        this.maxRetry = maxRetry;
    }

    void setIdentifyTaskService(IdentifyTaskService identifyTaskService) {
        this.identifyTaskService = identifyTaskService;
    }

    void setFileService(FileService fileService) {
        this.fileService = fileService;
    }

    void setIdentifyClient(IdentifyClient identifyClient) {
        this.identifyClient = identifyClient;
    }

    /** 给后台线程起可辨认的名字，并设为守护线程，不阻塞容器停止。 */
    private static final class NamedFactory implements ThreadFactory {

        private final String prefix;
        private final AtomicInteger seq = new AtomicInteger(0);

        private NamedFactory(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, prefix + seq.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        }
    }
}
