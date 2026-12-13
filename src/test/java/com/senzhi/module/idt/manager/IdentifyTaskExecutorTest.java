package com.senzhi.module.idt.manager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.PageResult;
import com.senzhi.module.idt.client.IdentifyCandidate;
import com.senzhi.module.idt.client.IdentifyClient;
import com.senzhi.module.idt.client.IdentifyRequest;
import com.senzhi.module.idt.client.IdentifyResponse;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.service.IdentifyTaskService;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.idt.vo.IdtBatchResult;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;

/**
 * 后台执行器测试：状态流转、图片校验、超时与重试。服务与模型全部用内存替身，不连数据库。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskExecutorTest {

    private static final Long TASK_ID = Long.valueOf(7L);

    private IdentifyTaskExecutor executor;
    private StubTaskService taskService;
    private StubFileService fileService;
    private ScriptedClient client;
    private File image;
    private File fake;

    @Before
    public void setUp() throws IOException {
        image = File.createTempFile("idt-test-", ".png");
        ImageIO.write(new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB), "png", image);
        fake = File.createTempFile("idt-test-", ".jpg");
        FileOutputStream out = new FileOutputStream(fake);
        try {
            out.write("this is not an image".getBytes("UTF-8"));
        } finally {
            out.close();
        }
        taskService = new StubTaskService();
        fileService = new StubFileService(image);
        client = new ScriptedClient();
        executor = new IdentifyTaskExecutor();
        executor.setIdentifyTaskService(taskService);
        executor.setFileService(fileService);
        executor.setIdentifyClient(client);
        executor.setTimeoutMs(300);
        executor.setMaxRetry(1);
        executor.init();
    }

    @After
    public void tearDown() {
        executor.destroy();
        assertTrue(image.delete() || !image.exists());
        assertTrue(fake.delete() || !fake.exists());
    }

    private static IdentifyResponse ok() {
        IdentifyCandidate candidate = new IdentifyCandidate();
        candidate.setName("东北虎");
        candidate.setScore(0.95D);
        candidate.setRank(1);
        List<IdentifyCandidate> list = new ArrayList<IdentifyCandidate>();
        list.add(candidate);
        IdentifyResponse response = new IdentifyResponse();
        response.setCandidates(list);
        response.setSource(IdtConst.SOURCE_SIMULATED);
        return response;
    }

    @Test
    public void successGoesThroughProcessingAndCarriesImageSize() {
        client.script.add(ok());
        executor.execute(TASK_ID);
        assertEquals(IdtConst.STATUS_SUCCESS, taskService.task.getStatus());
        assertEquals("[PROCESSING, SUCCESS]", taskService.transitions.toString());
        assertEquals(1, client.calls);
        assertEquals(Integer.valueOf(640), client.last.getImageWidth());
        assertEquals(Integer.valueOf(480), client.last.getImageHeight());
        assertEquals(IdtConst.MODE_MOCK, client.last.getCallMode());
        assertEquals("ANIMAL_IMAGE", client.last.getTaskType());
        assertNotNull(taskService.success);
    }

    @Test
    public void timeoutIsRetriedOnceThenFails() {
        client.sleepMs = 3000L;
        long begin = System.currentTimeMillis();
        executor.execute(TASK_ID);
        long cost = System.currentTimeMillis() - begin;
        assertEquals(IdtConst.STATUS_FAILED, taskService.task.getStatus());
        assertEquals(String.valueOf(IdtErrorCode.MODEL_TIMEOUT), taskService.task.getErrorCode());
        assertTrue(taskService.task.getErrorMsg(), taskService.task.getErrorMsg().indexOf("已重试 1 次") >= 0);
        assertEquals(2, client.calls);
        assertTrue("两次调用各等 300 毫秒左右，实际 " + cost, cost >= 550 && cost < 2500);
    }

    @Test
    public void callFailureIsRetriedAndSecondSuccessWins() {
        client.script.add(IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "连接被拒绝"));
        client.script.add(ok());
        executor.execute(TASK_ID);
        assertEquals(IdtConst.STATUS_SUCCESS, taskService.task.getStatus());
        assertEquals(2, client.calls);
    }

    @Test
    public void invalidResponseIsNotRetried() {
        client.script.add(IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "响应缺少候选"));
        client.script.add(ok());
        executor.execute(TASK_ID);
        assertEquals(IdtConst.STATUS_FAILED, taskService.task.getStatus());
        assertEquals(String.valueOf(IdtErrorCode.MODEL_RESPONSE_INVALID), taskService.task.getErrorCode());
        assertEquals("响应缺少候选", taskService.task.getErrorMsg());
        assertEquals(1, client.calls);
    }

    @Test
    public void noRetryWhenMaxRetryIsZero() {
        executor.setMaxRetry(0);
        client.script.add(IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "连接被拒绝"));
        client.script.add(ok());
        executor.execute(TASK_ID);
        assertEquals(IdtConst.STATUS_FAILED, taskService.task.getStatus());
        assertEquals("连接被拒绝", taskService.task.getErrorMsg());
        assertEquals(1, client.calls);
    }

    @Test
    public void fakeImageFailsBeforeCallingModel() {
        fileService.physical = fake;
        client.script.add(ok());
        executor.execute(TASK_ID);
        assertEquals(IdtConst.STATUS_FAILED, taskService.task.getStatus());
        assertEquals(String.valueOf(IdtErrorCode.IMAGE_UNREADABLE), taskService.task.getErrorCode());
        assertEquals(0, client.calls);
    }

    @Test
    public void clientExceptionBecomesCallFailure() {
        client.throwing = true;
        executor.setMaxRetry(0);
        executor.execute(TASK_ID);
        assertEquals(IdtConst.STATUS_FAILED, taskService.task.getStatus());
        assertEquals(String.valueOf(IdtErrorCode.MODEL_CALL_FAILED), taskService.task.getErrorCode());
    }

    @Test
    public void taskAlreadyTakenIsSkipped() {
        taskService.task.setStatus(IdtConst.STATUS_PROCESSING);
        client.script.add(ok());
        executor.execute(TASK_ID);
        assertEquals(0, client.calls);
        assertTrue(taskService.transitions.isEmpty());
        assertNull(taskService.success);
    }

    @Test
    public void dispatchRunsInBackground() throws InterruptedException {
        client.script.add(ok());
        executor.dispatch(TASK_ID);
        long deadline = System.currentTimeMillis() + 5000L;
        while (!IdtConst.STATUS_SUCCESS.equals(taskService.task.getStatus())
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(20L);
        }
        assertEquals(IdtConst.STATUS_SUCCESS, taskService.task.getStatus());
    }

    /** 按脚本依次返回结果的假模型；可设置为睡眠（模拟超时）或抛异常。 */
    private static final class ScriptedClient implements IdentifyClient {

        private final List<IdentifyResponse> script = new ArrayList<IdentifyResponse>();
        private volatile int calls;
        private volatile IdentifyRequest last;
        private volatile long sleepMs;
        private volatile boolean throwing;

        @Override
        public synchronized IdentifyResponse recognize(IdentifyRequest request) {
            calls++;
            last = request;
            if (throwing) {
                throw new IllegalStateException("模型客户端内部错误");
            }
            if (sleepMs > 0) {
                try {
                    wait(sleepMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return IdentifyResponse.fail(IdtErrorCode.MODEL_TIMEOUT, "被中断");
            }
            return script.isEmpty() ? IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "脚本已用完")
                    : script.remove(0);
        }
    }

    /** 只保存一个任务的内存版任务服务，状态更新规则与 SQL 条件一致。 */
    private static final class StubTaskService implements IdentifyTaskService {

        private final IdtTask task = new IdtTask();
        private final List<String> transitions = new ArrayList<String>();
        private volatile IdentifyResponse success;

        private StubTaskService() {
            task.setId(TASK_ID);
            task.setFileId(Long.valueOf(3L));
            task.setMediaType(IdtConst.MEDIA_IMAGE);
            task.setSubType(IdtConst.SUB_ANIMAL);
            task.setCallMode(IdtConst.MODE_MOCK);
            task.setStatus(IdtConst.STATUS_PENDING);
        }

        @Override
        public synchronized IdtTask getTask(Long taskId) {
            return TASK_ID.equals(taskId) ? task : null;
        }

        @Override
        public synchronized boolean changeToProcessing(Long taskId) {
            if (!IdtConst.STATUS_PENDING.equals(task.getStatus())) {
                return false;
            }
            task.setStatus(IdtConst.STATUS_PROCESSING);
            transitions.add(IdtConst.STATUS_PROCESSING);
            return true;
        }

        @Override
        public synchronized void recordSuccess(Long taskId, IdentifyResponse response, int costMs) {
            task.setStatus(IdtConst.STATUS_SUCCESS);
            transitions.add(IdtConst.STATUS_SUCCESS);
            success = response;
        }

        @Override
        public synchronized void recordFailure(Long taskId, String errorCode, String errorMsg, int costMs) {
            task.setStatus(IdtConst.STATUS_FAILED);
            task.setErrorCode(errorCode);
            task.setErrorMsg(errorMsg);
            transitions.add(IdtConst.STATUS_FAILED);
        }

        @Override
        public int recordInterrupted() {
            return 0;
        }

        @Override
        public IdtTask create(String taskType, Long fileId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IdtTask submitTask(String taskType, Long fileId, Long submitterId, String clientType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Long uploadInput(MultipartFile file, String taskType, Long uploaderId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IdtTask submitRetry(Long taskId, Long operatorId, boolean admin, String clientType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public PageResult<IdentifyTaskVO> page(IdentifyTaskQuery query, Long operatorId, boolean admin) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IdentifyTaskVO detail(Long taskId, Long operatorId, boolean admin) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IdentifyTaskVO getDetail(Long taskId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String snapshotOf(Long taskId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int countBySubmitter(Long userId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void remove(Long taskId, Long operatorId, boolean admin) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IdtBatchResult batchRemove(List<Long> ids, Long operatorId, boolean admin) {
            throw new UnsupportedOperationException();
        }
    }

    /** 固定返回一个文件的假文件服务。 */
    private static final class StubFileService implements FileService {

        private volatile File physical;

        private StubFileService(File physical) {
            this.physical = physical;
        }

        @Override
        public FileInfo detail(Long id) {
            FileInfo info = new FileInfo();
            info.setId(id);
            info.setOriginName("tiger.png");
            info.setExt("png");
            info.setMd5("0123456789abcdef0123456789abcdef");
            return info;
        }

        @Override
        public File loadPhysicalFile(Long id) {
            return physical;
        }

        @Override
        public List<Long> checkAndLockContent(FileInfo file) {
            throw new UnsupportedOperationException();
        }

        @Override
        public FileInfo upload(MultipartFile file, Long uploaderId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void remove(Long id, Long operatorId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void bind(Long fileId, String bizType, Long bizId, int sortNo, Long operatorId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Long> listBoundFileIds(String bizType, List<Long> bizIds) {
            throw new UnsupportedOperationException();
        }
    }
}
