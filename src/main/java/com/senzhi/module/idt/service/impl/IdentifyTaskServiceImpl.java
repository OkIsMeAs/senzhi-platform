package com.senzhi.module.idt.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.idt.client.IdentifyResponse;
import com.senzhi.module.idt.client.RoutingIdentifyClient;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;
import com.senzhi.module.idt.manager.IdentifyTaskConverter;
import com.senzhi.module.idt.manager.IdentifyTaskSubmittedEvent;
import com.senzhi.module.idt.mapper.IdentifyResultMapper;
import com.senzhi.module.idt.mapper.IdentifyTaskMapper;
import com.senzhi.module.idt.pojo.IdtResult;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.service.IdentifyTaskService;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.idt.vo.IdtBatchFailItem;
import com.senzhi.module.idt.vo.IdtBatchResult;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;

/**
 * 识别任务服务实现：建任务、状态机、结果落库、列表与删除。
 * 模型调用不在这里发生：建任务只落一条 PENDING 记录，事务提交后由 IdentifyTaskExecutor 在后台执行，
 * 每次状态变更各是一个短事务，从而满足“模型调用不得放在事务内”（5.2、5.4 节）。
 * 本类不捕获其他模块 Service 抛出的异常：共用事务里吞掉异常会让事务被标记回滚，提交时整体失败。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Service("identifyTaskService")
public class IdentifyTaskServiceImpl implements IdentifyTaskService {

    private static final Logger LOG = Logger.getLogger(IdentifyTaskServiceImpl.class);
    private static final List<String> IMAGE_EXTS = Arrays.asList("jpg", "jpeg", "png");
    private static final List<String> AUDIO_EXTS = Arrays.asList("mp3", "wav");
    private static final List<String> STATUSES = Arrays.asList(IdtConst.STATUS_PENDING,
            IdtConst.STATUS_PROCESSING, IdtConst.STATUS_SUCCESS, IdtConst.STATUS_FAILED);
    private static final int ERROR_MSG_MAX = 500;

    @Value("${upload.imageMaxMb:5}")
    private long imageMaxMb;

    @Autowired
    private IdentifyTaskMapper identifyTaskMapper;

    @Autowired
    private IdentifyResultMapper identifyResultMapper;

    @Autowired
    private FileService fileService;

    @Autowired
    private RoutingIdentifyClient routingIdentifyClient;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private final Object seqLock = new Object();
    private String seqDay;
    private int seqValue;

    @Override
    public IdtTask create(String taskType, Long fileId) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        LoginUser loginUser = null;
        if (attributes instanceof ServletRequestAttributes) {
            HttpSession session = ((ServletRequestAttributes) attributes).getRequest().getSession(false);
            loginUser = session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        }
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "当前没有登录会话，无法确定识别任务的提交人");
        }
        return submitTask(taskType, fileId, loginUser.getId(), IdtConst.CLIENT_WEB);
    }

    @Override
    public IdtTask submitTask(String taskType, Long fileId, Long submitterId, String clientType) {
        if (submitterId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少提交人");
        }
        return createTask(requireType(taskType), fileId, submitterId, submitterId, clientType);
    }

    @Override
    public Long uploadInput(MultipartFile file, String taskType, Long uploaderId) {
        IdentifyTaskType type = requireType(taskType);
        if (!type.isImage()) {
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "识图入口只接受图像任务，声音识别请从知音模块提交");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(IdtErrorCode.FILE_REQUIRED, "请先选择要识别的图片");
        }
        String ext = extOf(file.getOriginalFilename());
        if (!IMAGE_EXTS.contains(ext)) {
            throw new BusinessException(IdtErrorCode.FILE_TYPE_MISMATCH, "仅支持 JPG、PNG 图片，请更换文件后重试");
        }
        if (file.getSize() > imageMaxMb * 1024L * 1024L) {
            throw new BusinessException(IdtErrorCode.FILE_TOO_LARGE, "图片超过 " + imageMaxMb + "MB，请压缩后重试");
        }
        return fileService.upload(file, uploaderId).getId();
    }

    @Override
    public IdtTask submitRetry(Long taskId, Long operatorId, boolean admin, String clientType) {
        IdtTask old = requireTask(taskId);
        checkOwner(old, operatorId, admin, "只能重新识别本人的任务");
        if (!isFinished(old.getStatus())) {
            throw new BusinessException(IdtErrorCode.TASK_RUNNING, "任务仍在处理中，请等待结束后再重新识别");
        }
        IdentifyTaskType type = IdentifyTaskType.of(old.getMediaType(), old.getSubType());
        if (type == null) {
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "原任务类型无法识别，不能重新识别");
        }
        return createTask(type, old.getFileId(), old.getSubmitterId(), operatorId, clientType);
    }

    @Override
    public PageResult<IdentifyTaskVO> page(IdentifyTaskQuery query, Long operatorId, boolean admin) {
        IdentifyTaskQuery q = query == null ? new IdentifyTaskQuery() : query;
        normalize(q, operatorId, admin);
        int total = identifyTaskMapper.countTask(q);
        if (total == 0) {
            return PageResult.empty(q);
        }
        List<IdentifyTaskVO> list = identifyTaskMapper.pageTask(q, q.getOffset(), q.getPageSize());
        for (IdentifyTaskVO vo : list) {
            IdentifyTaskConverter.fillType(vo);
        }
        return PageResult.of(q, total, list);
    }

    @Override
    public IdentifyTaskVO detail(Long taskId, Long operatorId, boolean admin) {
        IdentifyTaskVO vo = getDetail(taskId);
        if (!admin && !vo.getSubmitterId().equals(operatorId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能查看本人的识别任务");
        }
        List<IdentifyTaskVO> history = identifyTaskMapper.listByFile(vo.getFileId(),
                admin ? null : operatorId, taskId);
        for (IdentifyTaskVO item : history) {
            IdentifyTaskConverter.fillType(item);
        }
        vo.setHistory(history);
        return vo;
    }

    @Override
    public IdentifyTaskVO getDetail(Long taskId) {
        if (taskId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少任务编号");
        }
        IdentifyTaskVO vo = identifyTaskMapper.selectDetailById(taskId);
        if (vo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "识别任务不存在或已删除");
        }
        IdentifyTaskConverter.fillType(vo);
        IdentifyTaskConverter.summarize(vo);
        return vo;
    }

    @Override
    public String snapshotOf(Long taskId) {
        return IdentifyTaskConverter.snapshot(getDetail(taskId));
    }

    @Override
    public int countBySubmitter(Long userId) {
        return userId == null ? 0 : identifyTaskMapper.countBySubmitter(userId);
    }

    @Override
    public void remove(Long taskId, Long operatorId, boolean admin) {
        IdtTask task = requireTask(taskId);
        String reason = removeBlocker(task, operatorId, admin);
        if (reason != null) {
            throw new BusinessException(isFinished(task.getStatus())
                    ? ErrorCode.NO_PERMISSION : IdtErrorCode.TASK_RUNNING, reason);
        }
        if (identifyTaskMapper.logicDelete(taskId, operatorId) == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "任务状态已变更，请刷新后重试");
        }
    }

    @Override
    public IdtBatchResult batchRemove(List<Long> ids, Long operatorId, boolean admin) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请先选择要删除的识别任务");
        }
        if (ids.size() > IdtConst.BATCH_LIMIT) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "单次最多删除 " + IdtConst.BATCH_LIMIT + " 条");
        }
        IdtBatchResult result = new IdtBatchResult();
        List<Long> allowed = new ArrayList<Long>();
        for (Long id : ids) {
            IdtTask task = id == null ? null : identifyTaskMapper.selectTaskById(id);
            String reason = task == null ? "任务不存在或已删除" : removeBlocker(task, operatorId, admin);
            if (reason == null && !allowed.contains(id)) {
                allowed.add(id);
            } else if (reason != null) {
                result.getFailList().add(failItem(id, reason));
            }
        }
        int deleted = allowed.isEmpty() ? 0 : identifyTaskMapper.batchLogicDelete(allowed, operatorId);
        result.setSuccessCount(deleted);
        result.setFailCount(result.getFailList().size() + (allowed.size() - deleted));
        return result;
    }

    @Override
    public IdtTask getTask(Long taskId) {
        return taskId == null ? null : identifyTaskMapper.selectTaskById(taskId);
    }

    @Override
    public boolean changeToProcessing(Long taskId) {
        return identifyTaskMapper.updateToProcessing(taskId, new Date()) == 1;
    }

    @Override
    public void recordSuccess(Long taskId, IdentifyResponse response, int costMs) {
        IdtTask task = identifyTaskMapper.selectTaskById(taskId);
        if (task == null) {
            LOG.warn("识别成功但任务已不存在，丢弃结果 taskId=" + taskId);
            return;
        }
        if (identifyTaskMapper.updateToSuccess(taskId, response.getModelName(), new Date(), costMs) == 0) {
            LOG.warn("识别成功但任务状态已变，丢弃结果 taskId=" + taskId);
            return;
        }
        List<IdtResult> rows = IdentifyTaskConverter.toRows(taskId, task.getSubmitterId(), response);
        identifyResultMapper.insertBatch(rows);
    }

    @Override
    public void recordFailure(Long taskId, String errorCode, String errorMsg, int costMs) {
        String msg = errorMsg == null ? "识别失败" : errorMsg;
        if (msg.length() > ERROR_MSG_MAX) {
            msg = msg.substring(0, ERROR_MSG_MAX);
        }
        if (identifyTaskMapper.updateToFailed(taskId, errorCode, msg, new Date(), costMs) == 0) {
            LOG.warn("记录失败时任务状态已变，忽略 taskId=" + taskId);
        }
    }

    @Override
    public int recordInterrupted() {
        List<Long> ids = identifyTaskMapper.listUnfinishedIds();
        int count = 0;
        for (Long id : ids) {
            count += identifyTaskMapper.updateToFailed(id, String.valueOf(IdtErrorCode.TASK_INTERRUPTED),
                    "服务重启导致识别中断，请重新识别", new Date(), 0);
        }
        return count;
    }

    /** 校验文件、落一条 PENDING 任务，并登记“事务提交后通知执行器”。 */
    private IdtTask createTask(IdentifyTaskType type, Long fileId, Long submitterId, Long createBy,
                               String clientType) {
        if (fileId == null) {
            throw new BusinessException(IdtErrorCode.FILE_REQUIRED, "缺少待识别文件");
        }
        FileInfo file = fileService.detail(fileId);
        List<String> allowed = type.isImage() ? IMAGE_EXTS : AUDIO_EXTS;
        if (!allowed.contains(file.getExt() == null ? "" : file.getExt().toLowerCase())) {
            throw new BusinessException(IdtErrorCode.FILE_TYPE_MISMATCH,
                    type.getLabel() + "只接受 " + allowed + " 格式的文件");
        }
        String callMode = routingIdentifyClient.currentMode();
        IdtTask task = new IdtTask();
        task.setSubmitterId(submitterId);
        task.setMediaType(type.getMediaType());
        task.setSubType(type.getSubType());
        task.setFileId(fileId);
        task.setClientType(IdtConst.CLIENT_MOBILE.equals(clientType) ? IdtConst.CLIENT_MOBILE : IdtConst.CLIENT_WEB);
        task.setCallMode(callMode);
        task.setModelName(IdtConst.MODE_MOCK.equals(callMode) ? IdtConst.MODEL_NAME_MOCK : null);
        task.setStatus(IdtConst.STATUS_PENDING);
        task.setCreateBy(createBy);
        task.setTaskNo(nextTaskNo());
        try {
            identifyTaskMapper.insertTask(task);
        } catch (DuplicateKeyException e) {
            synchronized (seqLock) {
                seqDay = null;
            }
            LOG.warn("任务编号冲突 taskNo=" + task.getTaskNo(), e);
            throw new BusinessException(IdtErrorCode.TASK_NO_CONFLICT, "任务编号冲突，请重新提交");
        }
        publishAfterCommit(task.getId());
        return task;
    }

    /** 事务提交后再发布事件，避免后台线程抢在提交前读不到任务。 */
    private void publishAfterCommit(final Long taskId) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            eventPublisher.publishEvent(new IdentifyTaskSubmittedEvent(taskId));
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                eventPublisher.publishEvent(new IdentifyTaskSubmittedEvent(taskId));
            }
        });
    }

    /**
     * 生成任务编号 T-yyyyMMdd-三位流水。每天首次使用时从库里取当日最大流水，之后在内存递增；
     * 事务回滚会留下空号，不影响唯一性。
     */
    private String nextTaskNo() {
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "T-" + day + "-";
        synchronized (seqLock) {
            if (!day.equals(seqDay)) {
                Integer max = identifyTaskMapper.selectMaxSeq(prefix, prefix.length() + 1);
                seqValue = max == null ? 0 : max.intValue();
                seqDay = day;
            }
            seqValue++;
            return prefix + String.format("%03d", Integer.valueOf(seqValue));
        }
    }

    /** 校验筛选条件并换算：数据范围、任务类型、日期区间。 */
    private void normalize(IdentifyTaskQuery q, Long operatorId, boolean admin) {
        boolean all = IdtConst.SCOPE_ALL.equals(q.getScope());
        if (all && !admin) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只有管理员可以查看全部识别任务");
        }
        if (!all) {
            q.setSubmitterId(operatorId);
        }
        q.setMediaType(null);
        q.setSubType(null);
        if (!isBlank(q.getTaskType())) {
            IdentifyTaskType type = requireType(q.getTaskType());
            q.setMediaType(type.getMediaType());
            q.setSubType(type.isImage() ? type.getSubType() : null);
        }
        if (!isBlank(q.getStatus()) && !STATUSES.contains(q.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务状态取值不合法");
        }
        if (!isBlank(q.getCallMode()) && !IdtConst.MODE_MOCK.equals(q.getCallMode())
                && !IdtConst.MODE_REMOTE.equals(q.getCallMode())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "调用模式取值不合法");
        }
        q.setKeyword(isBlank(q.getKeyword()) ? null : q.getKeyword().trim());
        q.setCreateFrom(parseDay(q.getDateFrom(), 0));
        q.setCreateTo(parseDay(q.getDateTo(), 1));
    }

    private Date parseDay(String text, int plusDays) {
        if (isBlank(text)) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(format.parse(text.trim()));
            calendar.add(Calendar.DAY_OF_MONTH, plusDays);
            return calendar.getTime();
        } catch (ParseException e) {
            LOG.debug("日期筛选格式不合法：" + text);
            throw new BusinessException(ErrorCode.PARAM_ERROR, "日期格式应为 yyyy-MM-dd");
        }
    }

    /** 返回不能删除的原因；可以删除时返回 null。 */
    private String removeBlocker(IdtTask task, Long operatorId, boolean admin) {
        if (!admin && !task.getSubmitterId().equals(operatorId)) {
            return "只能删除本人的识别任务";
        }
        if (!isFinished(task.getStatus())) {
            return "任务仍在处理中，暂不能删除";
        }
        return null;
    }

    private IdtBatchFailItem failItem(Long id, String reason) {
        IdtBatchFailItem item = new IdtBatchFailItem();
        item.setId(id);
        item.setReason(reason);
        return item;
    }

    private IdtTask requireTask(Long taskId) {
        if (taskId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少任务编号");
        }
        IdtTask task = identifyTaskMapper.selectTaskById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "识别任务不存在或已删除");
        }
        return task;
    }

    private void checkOwner(IdtTask task, Long operatorId, boolean admin, String message) {
        if (!admin && !task.getSubmitterId().equals(operatorId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, message);
        }
    }

    private IdentifyTaskType requireType(String taskType) {
        IdentifyTaskType type = IdentifyTaskType.of(taskType);
        if (type == null) {
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "不支持的识别任务类型");
        }
        return type;
    }

    private boolean isFinished(String status) {
        return IdtConst.STATUS_SUCCESS.equals(status) || IdtConst.STATUS_FAILED.equals(status);
    }

    private String extOf(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
