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
import com.senzhi.module.sys.service.FileService;

/**
 * 识别任务后台执行器：任务提交事务结束后，在独立线程里完成
 * PENDING → PROCESSING →（校验文件、调用模型，超时与重试）→ SUCCESS / FAILED。
 * 放在 manager 包而不是 service.impl，是为了让模型调用处在事务之外；
 * 每次状态变更都通过 IdentifyTaskService 的短事务方法落库。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component // 将此类注册为 Spring 组件
public class IdentifyTaskExecutor { // 后台领取任务，控制模型调用的超时和重试并记录结果

    private static final Logger LOG = Logger.getLogger(IdentifyTaskExecutor.class); // 将「Logger.getLogger(IdentifyTaskExecutor.class)」保存到当前类的日志记录器（LOG）
    private static final int WORKERS = 2; // 将2保存到WORKERS
    private static final int QUEUE_SIZE = 100; // 将100保存到QUEUE_SIZE
    private static final int MIN_TIMEOUT_MS = 100; // 将100保存到MIN_TIMEOUT_MS

    @Value("${model.timeoutMs:45000}") // 从配置注入下方字段或参数的值 ("${model.timeoutMs:45000}")
    private int timeoutMs; // 声明用于保存超时上限（毫秒）的字段或局部变量 timeoutMs

    @Value("${model.maxRetry:0}") // 从配置注入下方字段或参数的值 ("${model.maxRetry:0}")
    private int maxRetry; // 声明用于保存maxRetry的字段或局部变量 maxRetry

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyTaskService identifyTaskService; // 声明用于保存identifyTaskService的字段或局部变量 identifyTaskService

    @Autowired // 由 Spring 注入匹配的依赖
    private FileService fileService; // 声明用于保存共享文件服务的字段或局部变量 fileService

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyClient identifyClient; // 声明用于保存远程识图调用接口的字段或局部变量 identifyClient

    private ThreadPoolExecutor taskPool; // 声明用于保存taskPool的字段或局部变量 taskPool
    private ExecutorService callPool; // 声明用于保存callPool的字段或局部变量 callPool

    /** 建线程池：任务池限流排队，调用池承载可被超时打断的模型调用。 */
    @PostConstruct // 依赖注入完成后运行初始化方法
    public void init() { // 初始化异步识图所需的线程池
        taskPool = new ThreadPoolExecutor(WORKERS, WORKERS, 0L, TimeUnit.MILLISECONDS, // 将「new ThreadPoolExecutor(WORKERS, WORKERS, 0L, TimeUnit.MILLISECONDS,」保存到taskPool
                new ArrayBlockingQueue<Runnable>(QUEUE_SIZE), new NamedFactory("idt-exec-")); // 为任务池使用定长队列，并给工作线程统一加上 idt-exec- 前缀
        callPool = Executors.newCachedThreadPool(new NamedFactory("idt-call-")); // 将「Executors.newCachedThreadPool(new NamedFactory("idt-call-"))」保存到callPool
    } // 结束当前代码块

    /** 应用停止时中断全部后台线程。 */
    @PreDestroy // 容器销毁组件前调用该清理方法
    public void destroy() { // 关闭线程池并释放执行资源
        if (taskPool != null) { // 检查 「taskPool != null」，条件成立时进入分支
            taskPool.shutdownNow(); // 关闭执行器并尝试中断运行中的任务
        } // 结束当前代码块
        if (callPool != null) { // 检查 「callPool != null」，条件成立时进入分支
            callPool.shutdownNow(); // 关闭执行器并尝试中断运行中的任务
        } // 结束当前代码块
    } // 结束当前代码块

    /** 任务提交事务已提交：排入后台执行。 */
    @EventListener // 让 Spring 在对应事件发布时调用该方法
    public void onSubmitted(IdentifyTaskSubmittedEvent event) { // 收到识图任务提交事件后安排异步处理
        dispatch(event.getTaskId()); // 把任务提交给后台执行线程
    } // 结束当前代码块

    /** 根容器启动完成：把上次停机时没跑完的任务置为失败，避免永远停在处理中。 */
    @EventListener // 让 Spring 在对应事件发布时调用该方法
    public void onContextRefreshed(ContextRefreshedEvent event) { // 在应用启动后处理未完成的任务
        if (event.getApplicationContext().getParent() != null) { // 检查 「event.getApplicationContext().getParent() != null」，条件成立时进入分支
            return; // 提前结束本方法
        } // 结束当前代码块
        try { // 执行可能抛出异常的操作，交由后续分支处理
            int count = identifyTaskService.recordInterrupted(); // 将「identifyTaskService.recordInterrupted()」保存到count
            if (count > 0) { // 检查 「count > 0」，条件成立时进入分支
                LOG.warn("启动时发现 " + count + " 个未结束的识别任务，已置为失败"); // 以 warn 级别记录当前识图处理情况，供排查使用
            } // 结束当前代码块
        } catch (RuntimeException e) { // 捕获 RuntimeException 并按下方逻辑处理
            LOG.error("启动时清理未结束的识别任务失败", e); // 以 error 级别记录当前识图处理情况，供排查使用
        } // 结束当前代码块
    } // 结束当前代码块

    /**
     * 把任务排入后台执行，本方法不抛异常。队列已满时任务直接记为失败，用户可重新识别。
     *
     * @param taskId 任务主键
     */
    public void dispatch(final Long taskId) { // 把任务提交给后台执行线程
        try { // 执行可能抛出异常的操作，交由后续分支处理
            taskPool.execute(new Runnable() { // 将任务投递到识图任务线程池，让提交请求无需等待模型完成
                @Override // 标明该方法重写父类方法或实现接口方法
                public void run() { // 调用 run 获取或更新当前处理所需的数据
                    execute(taskId); // 尝试领取任务，再识别并保存处理结果
                } // 结束当前代码块
            }); // 关闭回调体并结束外层方法调用
        } catch (RejectedExecutionException e) { // 捕获 RejectedExecutionException 并按下方逻辑处理
            LOG.warn("识别队列已满，任务直接失败 taskId=" + taskId); // 以 warn 级别记录当前识图处理情况，供排查使用
            failLater(taskId, IdtErrorCode.EXECUTOR_BUSY, "当前识别任务较多，请稍后重新识别"); // 异步记录任务失败结果
        } // 结束当前代码块
    } // 结束当前代码块

    /**
     * 同步执行一个任务的完整流程，供后台线程和单元测试调用，不抛异常。
     *
     * @param taskId 任务主键
     */
    public void execute(Long taskId) { // 尝试领取任务，再识别并保存处理结果
        long begin = System.currentTimeMillis(); // 将「System.currentTimeMillis()」保存到本次处理计时起点（begin）
        try { // 执行可能抛出异常的操作，交由后续分支处理
            IdtTask task = identifyTaskService.getTask(taskId); // 将「identifyTaskService.getTask(taskId)」保存到当前识别任务（task）
            if (task == null || !identifyTaskService.changeToProcessing(taskId)) { // 检查 「task == null || !identifyTaskService.changeToProcessing(taskId)」，条件成立时进入分支
                LOG.warn("任务不存在或已被处理，跳过 taskId=" + taskId); // 以 warn 级别记录当前识图处理情况，供排查使用
                return; // 提前结束本方法
            } // 结束当前代码块
            IdentifyResponse response = callWithRetry(buildRequest(task)); // 将「callWithRetry(buildRequest(task))」保存到识别或 HTTP 响应（response）
            int costMs = (int) (System.currentTimeMillis() - begin); // 将「(int) (System.currentTimeMillis() - begin)」保存到耗时（毫秒）（costMs）
            if (response.isSuccess()) { // 检查 「response.isSuccess()」，条件成立时进入分支
                identifyTaskService.recordSuccess(taskId, response, costMs); // 调用 recordSuccess，保存任务成功状态及识别候选
            } else { // 前面条件均未满足时走此分支
                identifyTaskService.recordFailure(taskId, response.getErrorCode(), response.getErrorMsg(), costMs); // 调用 recordFailure，把识别错误和处理时间保存到任务记录
            } // 结束当前代码块
        } catch (BusinessException e) { // 捕获 BusinessException 并按下方逻辑处理
            LOG.warn("识别任务失败 taskId=" + taskId + " code=" + e.getCode() + " msg=" + e.getMessage()); // 以 warn 级别记录当前识图处理情况，供排查使用
            fail(taskId, e.getCode(), e.getMessage(), begin); // 记录任务失败原因与耗时
        } catch (RuntimeException e) { // 捕获 RuntimeException 并按下方逻辑处理
            LOG.error("识别任务执行异常 taskId=" + taskId, e); // 以 error 级别记录当前识图处理情况，供排查使用
            fail(taskId, ErrorCode.SYSTEM_ERROR, "识别服务内部错误，请稍后重新识别", begin); // 记录任务失败原因与耗时
        } // 结束当前代码块
    } // 结束当前代码块

    /** 组装识别请求：取文件信息与物理文件，图像任务顺带校验内容与尺寸。 */
    private IdentifyRequest buildRequest(IdtTask task) { // 组装这次识图所需的请求数据
        IdentifyTaskType type = IdentifyTaskType.of(task.getMediaType(), task.getSubType()); // 将「IdentifyTaskType.of(task.getMediaType(), task.getSubType())」保存到type
        if (type == null) { // 检查 「type == null」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "任务类型无法识别"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        File file = fileService.loadPhysicalFile(task.getFileId()); // 将「fileService.loadPhysicalFile(task.getFileId())」保存到待处理文件（file）
        IdentifyRequest request = new IdentifyRequest(); // 将「new IdentifyRequest()」保存到当前请求（request）
        request.setTaskId(task.getId()); // 把记录主键写入 request 的识别任务主键
        request.setTaskType(type.name()); // 把「type.name()」写入 request 的识别任务类型编码
        request.setFile(file); // 把待处理文件写入 request 的待处理文件
        request.setTimeoutMs(Math.max(timeoutMs, MIN_TIMEOUT_MS)); // 把「Math.max(timeoutMs, MIN_TIMEOUT_MS)」写入 request 的超时上限（毫秒）
        if (type.isImage()) { // 检查 「type.isImage()」，条件成立时进入分支
            readImageInfo(file, request); // 从文件识别格式并读取原图尺寸
        } // 结束当前代码块
        return request; // 把当前请求作为当前方法的结果返回
    } // 结束当前代码块

    /** 只读图片头部取宽高，不整图解码；读不出来说明内容不是图片。 */
    private void readImageInfo(File file, IdentifyRequest request) { // 从文件识别格式并读取原图尺寸
        ImageInputStream input = null; // 将空值保存到input
        ImageReader reader = null; // 将空值保存到reader
        try { // 执行可能抛出异常的操作，交由后续分支处理
            input = ImageIO.createImageInputStream(file); // 将「ImageIO.createImageInputStream(file)」保存到input
            Iterator<ImageReader> readers = input == null ? null : ImageIO.getImageReaders(input); // 将「input == null ? null : ImageIO.getImageReaders(input)」保存到readers
            if (readers == null || !readers.hasNext()) { // 检查 「readers == null || !readers.hasNext()」，条件成立时进入分支
                throw new BusinessException(IdtErrorCode.IMAGE_UNREADABLE, "文件内容不是可识别的图片，请更换 JPG 或 PNG 图片后重试"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
            } // 结束当前代码块
            reader = readers.next(); // 将「readers.next()」保存到reader
            reader.setInput(input, true, true); // 给解码器绑定图片输入流，参数为 input, true, true
            int width = reader.getWidth(0); // 将「reader.getWidth(0)」保存到图像宽度（width）
            int height = reader.getHeight(0); // 将「reader.getHeight(0)」保存到图像高度（height）
            if (width <= 0 || height <= 0 || width > IdtConst.IMAGE_MAX_SIDE || height > IdtConst.IMAGE_MAX_SIDE) { // 检查 「width <= 0 || height <= 0 || width > IdtConst.IMAGE_MAX_SIDE || height > IdtConst.IMAGE_MAX_SIDE」，条件成立时进入分支
                throw new BusinessException(IdtErrorCode.IMAGE_DIMENSION, // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
                        "图片尺寸 " + width + "×" + height + " 超出范围，单边不得超过 " + IdtConst.IMAGE_MAX_SIDE + " 像素"); // 补充提示词或字符串的这一行内容
            } // 结束当前代码块
            String format = reader.getFormatName(); // 将formatName保存到format
            if (!"PNG".equalsIgnoreCase(format) && !"JPEG".equalsIgnoreCase(format)) { // 检查 「!"PNG".equalsIgnoreCase(format) && !"JPEG".equalsIgnoreCase(format)」，条件成立时进入分支
                throw new BusinessException(IdtErrorCode.FILE_TYPE_MISMATCH, "只支持 JPG 和 PNG 图片"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
            } // 结束当前代码块
            request.setMimeType("PNG".equalsIgnoreCase(format) ? "image/png" : "image/jpeg"); // 把「"PNG".equalsIgnoreCase(format) ? "image/png" : "image/jpeg"」写入 request 的文件的 MIME 类型
            request.setImageWidth(width); // 把图像宽度写入 request 的输入图宽度
            request.setImageHeight(height); // 把图像高度写入 request 的输入图高度
        } catch (IOException e) { // 捕获 IOException 并按下方逻辑处理
            LOG.warn("读取图片失败 file=" + file.getName() + " msg=" + e.getMessage()); // 以 warn 级别记录当前识图处理情况，供排查使用
            throw new BusinessException(IdtErrorCode.IMAGE_UNREADABLE, "图片已损坏或无法读取，请更换图片后重试"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } finally { // 无论是否发生异常都执行此处的清理
            if (reader != null) { // 检查 「reader != null」，条件成立时进入分支
                reader.dispose(); // 释放图片解码器资源
            } // 结束当前代码块
            closeQuietly(input); // 尝试关闭图片流并处理关闭异常
        } // 结束当前代码块
    } // 结束当前代码块

    private void closeQuietly(ImageInputStream input) { // 尝试关闭图片流并处理关闭异常
        if (input == null) { // 检查 「input == null」，条件成立时进入分支
            return; // 提前结束本方法
        } // 结束当前代码块
        try { // 执行可能抛出异常的操作，交由后续分支处理
            input.close(); // 关闭读图输入流，释放文件占用
        } catch (IOException e) { // 捕获 IOException 并按下方逻辑处理
            LOG.debug("关闭图片流失败：" + e.getMessage()); // 以 debug 级别记录当前识图处理情况，供排查使用
        } // 结束当前代码块
    } // 结束当前代码块

    /** 超时或调用失败时按 model.maxRetry 重试；其他失败（如响应非法）重试无意义，直接返回。 */
    private IdentifyResponse callWithRetry(IdentifyRequest request) { // 按错误类型和次数上限调用模型并重试
        int retry = Math.max(maxRetry, 0); // 将「Math.max(maxRetry, 0)」保存到retry
        IdentifyResponse response = callOnce(request); // 将「callOnce(request)」保存到识别或 HTTP 响应（response）
        int used = 0; // 将0保存到used
        while (!response.isSuccess() && used < retry && isRetryable(response.getErrorCode())) { // 在 「!response.isSuccess() && used < retry && isRetryable(response.getErrorCode())」 成立期间重复执行
            used++; // 把 used 更新一个单位，供下一次迭代使用
            LOG.warn("识别调用失败，第 " + used + " 次重试 taskId=" + request.getTaskId() // 以 warn 级别记录当前识图处理情况，供排查使用
                    + " code=" + response.getErrorCode()); // 补充提示词或字符串的这一行内容
            response = callOnce(request); // 将「callOnce(request)」保存到识别或 HTTP 响应（response）
        } // 结束当前代码块
        if (!response.isSuccess() && used > 0) { // 检查 「!response.isSuccess() && used > 0」，条件成立时进入分支
            response.setErrorMsg(response.getErrorMsg() + "（已重试 " + used + " 次）"); // 把「response.getErrorMsg() + "（已重试 " + used + " 次）"」写入 response 的失败原因
        } // 结束当前代码块
        return response; // 把识别或 HTTP 响应作为当前方法的结果返回
    } // 结束当前代码块

    /** 在调用池里执行一次模型调用，由本线程计时；超时就中断调用线程并返回超时失败。 */
    private IdentifyResponse callOnce(final IdentifyRequest request) { // 执行一次有超时上限的模型调用
        Future<IdentifyResponse> future; // 声明用于保存future的字段或局部变量 future
        try { // 执行可能抛出异常的操作，交由后续分支处理
            future = callPool.submit(new Callable<IdentifyResponse>() { // 将「callPool.submit(new Callable<IdentifyResponse>() {」保存到future
                @Override // 标明该方法重写父类方法或实现接口方法
                public IdentifyResponse call() { // 在调用线程中返回一次远程识别的结果，供 Future 获取
                    return identifyClient.recognize(request); // 把「identifyClient.recognize(request)」作为当前方法的结果返回
                } // 结束当前代码块
            }); // 关闭回调体并结束外层方法调用
        } catch (RejectedExecutionException e) { // 捕获 RejectedExecutionException 并按下方逻辑处理
            LOG.warn("调用池已关闭，任务失败 taskId=" + request.getTaskId()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return IdentifyResponse.fail(IdtErrorCode.TASK_INTERRUPTED, "服务正在停止，识别已中断，请重新识别"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        try { // 执行可能抛出异常的操作，交由后续分支处理
            IdentifyResponse response = future.get(request.getTimeoutMs(), TimeUnit.MILLISECONDS); // 将「future.get(request.getTimeoutMs(), TimeUnit.MILLISECONDS)」保存到识别或 HTTP 响应（response）
            return response == null // 把「response == null」作为当前方法的结果返回
                    ? IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "识别接口没有返回结果") : response; // 条件成立时选用 「IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "识别接口没有返回结果") : response」
        } catch (TimeoutException e) { // 捕获 TimeoutException 并按下方逻辑处理
            future.cancel(true); // 取消当前异步任务，参数为 true
            LOG.warn("识别调用超时 taskId=" + request.getTaskId() + " timeoutMs=" + request.getTimeoutMs()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return IdentifyResponse.fail(IdtErrorCode.MODEL_TIMEOUT, // 按指定错误码和提示生成失败响应并提前返回
                    "识别超时（超过 " + (request.getTimeoutMs() / 1000) + " 秒未返回），请稍后重新识别"); // 补充提示词或字符串的这一行内容
        } catch (InterruptedException e) { // 捕获 InterruptedException 并按下方逻辑处理
            future.cancel(true); // 取消当前异步任务，参数为 true
            Thread.currentThread().interrupt(); // 恢复当前线程的中断标记，让上层仍能感知此次中断
            LOG.warn("识别线程被中断 taskId=" + request.getTaskId()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return IdentifyResponse.fail(IdtErrorCode.TASK_INTERRUPTED, "服务正在停止，识别已中断，请重新识别"); // 按指定错误码和提示生成失败响应并提前返回
        } catch (ExecutionException e) { // 捕获 ExecutionException 并按下方逻辑处理
            LOG.error("识别调用抛出异常 taskId=" + request.getTaskId(), e.getCause()); // 以 error 级别记录当前识图处理情况，供排查使用
            return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "识别接口调用异常，请稍后重新识别"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
    } // 结束当前代码块

    private boolean isRetryable(String errorCode) { // 判断该识图失败是否允许重试
        return String.valueOf(IdtErrorCode.MODEL_TIMEOUT).equals(errorCode) // 把「String.valueOf(IdtErrorCode.MODEL_TIMEOUT).equals(errorCode)」作为当前方法的结果返回
                || String.valueOf(IdtErrorCode.MODEL_CALL_FAILED).equals(errorCode); // 追加一个满足即可的备选条件 「String.valueOf(IdtErrorCode.MODEL_CALL_FAILED).equals(errorCode)」
    } // 结束当前代码块

    private void fail(Long taskId, int code, String msg, long begin) { // 记录任务失败原因与耗时
        try { // 执行可能抛出异常的操作，交由后续分支处理
            identifyTaskService.recordFailure(taskId, String.valueOf(code), msg, // 调用 recordFailure，把识别错误和处理时间保存到任务记录
                    (int) (System.currentTimeMillis() - begin)); // 获取毫秒时间戳以计算耗时，参数为 int) (System.currentTimeMillis() - begin)
        } catch (RuntimeException e) { // 捕获 RuntimeException 并按下方逻辑处理
            LOG.error("记录识别失败状态时出错 taskId=" + taskId, e); // 以 error 级别记录当前识图处理情况，供排查使用
        } // 结束当前代码块
    } // 结束当前代码块

    /**
     * 换一个线程记失败。dispatch 可能在提交事务的 afterCommit 回调里被调用，
     * 那时当前线程还绑着刚提交的连接，直接写库不会再被提交。
     */
    private void failLater(final Long taskId, final int code, final String msg) { // 异步记录任务失败结果
        try { // 执行可能抛出异常的操作，交由后续分支处理
            callPool.execute(new Runnable() { // 把失败记录的写入放到执行器处理线程，避免当前投递线程被阻塞
                @Override // 标明该方法重写父类方法或实现接口方法
                public void run() { // 调用 run 获取或更新当前处理所需的数据
                    fail(taskId, code, msg, System.currentTimeMillis()); // 记录任务失败原因与耗时
                } // 结束当前代码块
            }); // 关闭回调体并结束外层方法调用
        } catch (RejectedExecutionException e) { // 捕获 RejectedExecutionException 并按下方逻辑处理
            LOG.error("无法记录识别失败状态，任务将在下次启动时被置为失败 taskId=" + taskId, e); // 以 error 级别记录当前识图处理情况，供排查使用
        } // 结束当前代码块
    } // 结束当前代码块

    void setTimeoutMs(int timeoutMs) { // 提供写入超时上限（毫秒）的方法
        this.timeoutMs = timeoutMs; // 将超时上限（毫秒）保存到超时上限（毫秒）（timeoutMs）
    } // 结束当前代码块

    void setMaxRetry(int maxRetry) { // 提供写入maxRetry的方法
        this.maxRetry = maxRetry; // 将maxRetry保存到maxRetry
    } // 结束当前代码块

    void setIdentifyTaskService(IdentifyTaskService identifyTaskService) { // 提供写入identifyTaskService的方法
        this.identifyTaskService = identifyTaskService; // 将identifyTaskService保存到identifyTaskService
    } // 结束当前代码块

    void setFileService(FileService fileService) { // 提供写入共享文件服务的方法
        this.fileService = fileService; // 将共享文件服务保存到共享文件服务（fileService）
    } // 结束当前代码块

    void setIdentifyClient(IdentifyClient identifyClient) { // 提供写入远程识图调用接口的方法
        this.identifyClient = identifyClient; // 将远程识图调用接口保存到远程识图调用接口（identifyClient）
    } // 结束当前代码块

    /** 给后台线程起可辨认的名字，并设为守护线程，不阻塞容器停止。 */
    private static final class NamedFactory implements ThreadFactory { // 给后台工作线程分配可辨认的名称

        private final String prefix; // 声明用于保存任务编号前缀的字段或局部变量 prefix
        private final AtomicInteger seq = new AtomicInteger(0); // 将「new AtomicInteger(0)」保存到任务编号序号（seq）

        private NamedFactory(String prefix) { // 声明 NamedFactory 的构造方法，建立新实例的初始状态
            this.prefix = prefix; // 将任务编号前缀保存到任务编号前缀（prefix）
        } // 结束当前代码块

        @Override // 标明该方法重写父类方法或实现接口方法
        public Thread newThread(Runnable runnable) { // 为执行器创建带有指定名称的工作线程
            Thread thread = new Thread(runnable, prefix + seq.incrementAndGet()); // 将「new Thread(runnable, prefix + seq.incrementAndGet())」保存到thread
            thread.setDaemon(true); // 把真写入 thread 的daemon
            return thread; // 把thread作为当前方法的结果返回
        } // 结束当前代码块
    } // 结束当前代码块
} // 结束当前代码块
