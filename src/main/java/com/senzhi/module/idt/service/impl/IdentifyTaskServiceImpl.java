package com.senzhi.module.idt.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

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
@Service("identifyTaskService") // 将此业务服务注册到 Spring 容器 ("identifyTaskService")
public class IdentifyTaskServiceImpl implements IdentifyTaskService { // 处理任务的创建、权限校验、筛选和状态更新

    private static final Logger LOG = Logger.getLogger(IdentifyTaskServiceImpl.class); // 将「Logger.getLogger(IdentifyTaskServiceImpl.class)」保存到当前类的日志记录器（LOG）
    private static final List<String> IMAGE_EXTS = Arrays.asList("jpg", "jpeg", "png"); // 将「Arrays.asList("jpg", "jpeg", "png")」保存到允许的识图文件扩展名（IMAGE_EXTS）
    private static final List<String> AUDIO_EXTS = Arrays.asList("mp3", "wav"); // 将「Arrays.asList("mp3", "wav")」保存到可识别为音频的文件扩展名（AUDIO_EXTS）
    private static final List<String> STATUSES = Arrays.asList(IdtConst.STATUS_PENDING, // 将「Arrays.asList(IdtConst.STATUS_PENDING,」保存到受支持的任务处理状态集合（STATUSES）
            IdtConst.STATUS_PROCESSING, IdtConst.STATUS_SUCCESS, IdtConst.STATUS_FAILED); // 补入处理中、成功和失败三种状态，供校验筛选条件
    private static final int ERROR_MSG_MAX = 500; // 将500保存到ERROR_MSG_MAX

    @Value("${upload.imageMaxMb:5}") // 从配置注入下方字段或参数的值 ("${upload.imageMaxMb:5}")
    private long imageMaxMb; // 声明用于保存imageMaxMb的字段或局部变量 imageMaxMb

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyTaskMapper identifyTaskMapper; // 声明用于保存identifyTaskMapper的字段或局部变量 identifyTaskMapper

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyResultMapper identifyResultMapper; // 声明用于保存identifyResultMapper的字段或局部变量 identifyResultMapper

    @Autowired // 由 Spring 注入匹配的依赖
    private FileService fileService; // 声明用于保存共享文件服务的字段或局部变量 fileService

    @Autowired // 由 Spring 注入匹配的依赖
    private ApplicationEventPublisher eventPublisher; // 声明用于保存eventPublisher的字段或局部变量 eventPublisher

    private final Object seqLock = new Object(); // 将「new Object()」保存到seqLock
    private String seqDay; // 声明用于保存seqDay的字段或局部变量 seqDay
    private int seqValue; // 声明用于保存seqValue的字段或局部变量 seqValue

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdtTask create(String taskType, Long fileId) { // 创建识图任务
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes(); // 将requestAttributes保存到attributes
        LoginUser loginUser = null; // 将空值保存到loginUser
        if (attributes instanceof ServletRequestAttributes) { // 检查 「attributes instanceof ServletRequestAttributes」，条件成立时进入分支
            HttpSession session = ((ServletRequestAttributes) attributes).getRequest().getSession(false); // 将「((ServletRequestAttributes) attributes).getRequest().getSession(false)」保存到登录会话（session）
            loginUser = session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER); // 将「session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER)」保存到loginUser
        } // 结束当前代码块
        if (loginUser == null) { // 检查 「loginUser == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NOT_LOGIN, "当前没有登录会话，无法确定识别任务的提交人"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return submitTask(taskType, fileId, loginUser.getId(), IdtConst.CLIENT_WEB); // 把「submitTask(taskType, fileId, loginUser.getId(), IdtConst.CLIENT_WEB)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdtTask submitTask(String taskType, Long fileId, Long submitterId, String clientType) { // 为提交者新建识图任务并安排异步处理
        if (submitterId == null) { // 检查 「submitterId == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少提交人"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return createTask(requireType(taskType), fileId, submitterId, submitterId, clientType); // 把「createTask(requireType(taskType), fileId, submitterId, submitterId, clientType)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public Long uploadInput(MultipartFile file, String taskType, Long uploaderId) { // 校验并通过共享文件服务保存待识别文件
        IdentifyTaskType type = requireType(taskType); // 将「requireType(taskType)」保存到type
        if (!type.isImage()) { // 检查 「!type.isImage()」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "识图入口只接受图像任务，声音识别请从知音模块提交"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        if (file == null || file.isEmpty()) { // 检查 「file == null || file.isEmpty()」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.FILE_REQUIRED, "请先选择要识别的图片"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        String ext = extOf(file.getOriginalFilename()); // 将「extOf(file.getOriginalFilename())」保存到ext
        if (!IMAGE_EXTS.contains(ext)) { // 检查 「!IMAGE_EXTS.contains(ext)」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.FILE_TYPE_MISMATCH, "仅支持 JPG、PNG 图片，请更换文件后重试"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        if (file.getSize() > imageMaxMb * 1024L * 1024L) { // 检查 「file.getSize() > imageMaxMb * 1024L * 1024L」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.FILE_TOO_LARGE, "图片超过 " + imageMaxMb + "MB，请压缩后重试"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return fileService.upload(file, uploaderId).getId(); // 把「fileService.upload(file, uploaderId).getId()」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdtTask submitRetry(Long taskId, Long operatorId, boolean admin, String clientType) { // 校验原任务后重用原文件提交新任务
        IdtTask old = requireTask(taskId); // 将「requireTask(taskId)」保存到old
        checkOwner(old, operatorId, admin, "只能重新识别本人的任务"); // 检查当前操作人是否有权访问指定任务
        if (!isFinished(old.getStatus())) { // 检查 「!isFinished(old.getStatus())」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.TASK_RUNNING, "任务仍在处理中，请等待结束后再重新识别"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdentifyTaskType type = IdentifyTaskType.of(old.getMediaType(), old.getSubType()); // 将「IdentifyTaskType.of(old.getMediaType(), old.getSubType())」保存到type
        if (type == null) { // 检查 「type == null」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "原任务类型无法识别，不能重新识别"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return createTask(type, old.getFileId(), old.getSubmitterId(), operatorId, clientType); // 把「createTask(type, old.getFileId(), old.getSubmitterId(), operatorId, clientType)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public PageResult<IdentifyTaskVO> page(IdentifyTaskQuery query, Long operatorId, boolean admin) { // 按筛选条件分页查询识别任务
        IdentifyTaskQuery q = query == null ? new IdentifyTaskQuery() : query; // 将「query == null ? new IdentifyTaskQuery() : query」保存到任务筛选条件（q）
        normalize(q, operatorId, admin); // 整理筛选条件并限制用户能够查询的任务范围
        int total = identifyTaskMapper.countTask(q); // 将「identifyTaskMapper.countTask(q)」保存到total
        if (total == 0) { // 检查 「total == 0」，条件成立时进入分支
            return PageResult.empty(q); // 把「PageResult.empty(q)」作为当前方法的结果返回
        } // 结束当前代码块
        List<IdentifyTaskVO> list = identifyTaskMapper.pageTask(q, q.getOffset(), q.getPageSize()); // 将「identifyTaskMapper.pageTask(q, q.getOffset(), q.getPageSize())」保存到list
        for (IdentifyTaskVO vo : list) { // 遍历list，每次将当前元素交给 vo
            IdentifyTaskConverter.fillType(vo); // 调用 fillType，把存储的媒体类型和子类型转换为展示任务类型
        } // 结束当前代码块
        return PageResult.of(q, total, list); // 把「PageResult.of(q, total, list)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public List<Map<String, Object>> statistics(IdentifyTaskQuery query, Long operatorId, boolean admin) { // 按筛选条件统计任务及处理情况
        query.setScope(IdtConst.SCOPE_ALL); // 把「IdtConst.SCOPE_ALL」写入 query 的任务查询范围
        normalize(query, operatorId, admin); // 整理筛选条件并限制用户能够查询的任务范围
        return identifyTaskMapper.groupTasks(query); // 把「identifyTaskMapper.groupTasks(query)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public List<IdentifyTaskVO> listSubmitters(boolean admin) { // 查询提交过识图任务的用户
        if (!admin) { // 检查 「!admin」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只有管理员可以查看提交人列表"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return identifyTaskMapper.listSubmitters(); // 把「identifyTaskMapper.listSubmitters()」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdentifyTaskVO detail(Long taskId, Long operatorId, boolean admin) { // 读取当前用户有权查看的任务详情
        IdentifyTaskVO vo = getDetail(taskId); // 将「getDetail(taskId)」保存到供接口返回的任务或候选对象（vo）
        if (!admin && !vo.getSubmitterId().equals(operatorId)) { // 检查 「!admin && !vo.getSubmitterId().equals(operatorId)」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能查看本人的识别任务"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        List<IdentifyTaskVO> history = identifyTaskMapper.listByFile(vo.getFileId(), // 将「identifyTaskMapper.listByFile(vo.getFileId(),」保存到同一输入文件的其他识别记录（history）
                admin ? null : operatorId, taskId); // 管理员不限历史记录所属人，普通用户只看自己的记录；排除当前任务
        for (IdentifyTaskVO item : history) { // 遍历同一输入文件的其他识别记录，每次将当前元素交给 item
            IdentifyTaskConverter.fillType(item); // 调用 fillType，把存储的媒体类型和子类型转换为展示任务类型
        } // 结束当前代码块
        vo.setHistory(history); // 把同一输入文件的其他识别记录写入 vo 的同一输入文件的其他识别记录
        return vo; // 把供接口返回的任务或候选对象作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdentifyTaskVO getDetail(Long taskId) { // 提供读取detail的方法
        if (taskId == null) { // 检查 「taskId == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少任务编号"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdentifyTaskVO vo = identifyTaskMapper.selectDetailById(taskId); // 将「identifyTaskMapper.selectDetailById(taskId)」保存到供接口返回的任务或候选对象（vo）
        if (vo == null) { // 检查 「vo == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NOT_FOUND, "识别任务不存在或已删除"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdentifyTaskConverter.fillType(vo); // 调用 fillType，把存储的媒体类型和子类型转换为展示任务类型
        IdentifyTaskConverter.summarize(vo); // 调用 summarize，用首选候选填充任务摘要
        return vo; // 把供接口返回的任务或候选对象作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public String snapshotOf(Long taskId) { // 读取任务并生成供其他模块使用的任务快照
        return IdentifyTaskConverter.snapshot(getDetail(taskId)); // 把「IdentifyTaskConverter.snapshot(getDetail(taskId))」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public int countBySubmitter(Long userId) { // 统计指定提交人的未删除任务数量
        return userId == null ? 0 : identifyTaskMapper.countBySubmitter(userId); // 把「userId == null ? 0 : identifyTaskMapper.countBySubmitter(userId)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public void remove(Long taskId, Long operatorId, boolean admin) { // 校验权限及状态后标记任务为已删除
        IdtTask task = requireTask(taskId); // 将「requireTask(taskId)」保存到当前识别任务（task）
        String reason = removeBlocker(task, operatorId, admin); // 将「removeBlocker(task, operatorId, admin)」保存到失败原因（reason）
        if (reason != null) { // 检查 「reason != null」，条件成立时进入分支
            throw new BusinessException(isFinished(task.getStatus()) // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
                    ? ErrorCode.NO_PERMISSION : IdtErrorCode.TASK_RUNNING, reason); // 条件成立时选用 「ErrorCode.NO_PERMISSION : IdtErrorCode.TASK_RUNNING, reason)」
        } // 结束当前代码块
        if (identifyTaskMapper.logicDelete(taskId, operatorId) == 0) { // 检查 「identifyTaskMapper.logicDelete(taskId, operatorId) == 0」，条件成立时进入分支
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "任务状态已变更，请刷新后重试"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdtBatchResult batchRemove(List<Long> ids, Long operatorId, boolean admin) { // 对符合条件的选中任务执行批量逻辑删除
        if (ids == null || ids.isEmpty()) { // 检查 「ids == null || ids.isEmpty()」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请先选择要删除的识别任务"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        if (ids.size() > IdtConst.BATCH_LIMIT) { // 检查 「ids.size() > IdtConst.BATCH_LIMIT」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "单次最多删除 " + IdtConst.BATCH_LIMIT + " 条"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdtBatchResult result = new IdtBatchResult(); // 将「new IdtBatchResult()」保存到处理结果（result）
        List<Long> allowed = new ArrayList<Long>(); // 将「new ArrayList<Long>()」保存到allowed
        for (Long id : ids) { // 遍历批量操作的主键集合，每次将当前元素交给 id
            IdtTask task = id == null ? null : identifyTaskMapper.selectTaskById(id); // 将「id == null ? null : identifyTaskMapper.selectTaskById(id)」保存到当前识别任务（task）
            String reason = task == null ? "任务不存在或已删除" : removeBlocker(task, operatorId, admin); // 将「task == null ? "任务不存在或已删除" : removeBlocker(task, operatorId, admin)」保存到失败原因（reason）
            if (reason == null && !allowed.contains(id)) { // 检查 「reason == null && !allowed.contains(id)」，条件成立时进入分支
                allowed.add(id); // 向集合追加元素，参数为 id
            } else if (reason != null) { // 前一条件未满足时，继续判断 「reason != null」
                result.getFailList().add(failItem(id, reason)); // 记录这条任务的主键和未能删除的原因
            } // 结束当前代码块
        } // 结束当前代码块
        int deleted = allowed.isEmpty() ? 0 : identifyTaskMapper.batchLogicDelete(allowed, operatorId); // 将「allowed.isEmpty() ? 0 : identifyTaskMapper.batchLogicDelete(allowed, operatorId)」保存到deleted
        result.setSuccessCount(deleted); // 把deleted写入 result 的成功总数
        result.setFailCount(result.getFailList().size() + (allowed.size() - deleted)); // 把「result.getFailList().size() + (allowed.size() - deleted)」写入 result 的失败总数
        return result; // 把处理结果作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdtTask getTask(Long taskId) { // 提供读取当前识别任务的方法
        return taskId == null ? null : identifyTaskMapper.selectTaskById(taskId); // 把「taskId == null ? null : identifyTaskMapper.selectTaskById(taskId)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public boolean changeToProcessing(Long taskId) { // 仅在任务仍待处理时原子切换到处理中
        return identifyTaskMapper.updateToProcessing(taskId, new Date()) == 1; // 把「identifyTaskMapper.updateToProcessing(taskId, new Date()) == 1」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public void recordSuccess(Long taskId, IdentifyResponse response, int costMs) { // 保存任务成功状态及识别候选
        IdtTask task = identifyTaskMapper.selectTaskById(taskId); // 将「identifyTaskMapper.selectTaskById(taskId)」保存到当前识别任务（task）
        if (task == null) { // 检查 「task == null」，条件成立时进入分支
            LOG.warn("识别成功但任务已不存在，丢弃结果 taskId=" + taskId); // 以 warn 级别记录当前识图处理情况，供排查使用
            return; // 提前结束本方法
        } // 结束当前代码块
        if (identifyTaskMapper.updateToSuccess(taskId, response.getModelName(), new Date(), costMs) == 0) { // 检查 「identifyTaskMapper.updateToSuccess(taskId, response.getModelName(), new Date(), costMs) == 0」，条件成立时进入分支
            LOG.warn("识别成功但任务状态已变，丢弃结果 taskId=" + taskId); // 以 warn 级别记录当前识图处理情况，供排查使用
            return; // 提前结束本方法
        } // 结束当前代码块
        List<IdtResult> rows = IdentifyTaskConverter.toRows(taskId, task.getSubmitterId(), response); // 将「IdentifyTaskConverter.toRows(taskId, task.getSubmitterId(), response)」保存到待处理的记录行（rows）
        identifyResultMapper.insertBatch(rows); // 调用 insertBatch，批量写入识别结果
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public void recordFailure(Long taskId, String errorCode, String errorMsg, int costMs) { // 把识别错误和处理时间保存到任务记录
        String msg = errorMsg == null ? "识别失败" : errorMsg; // 将「errorMsg == null ? "识别失败" : errorMsg」保存到msg
        if (msg.length() > ERROR_MSG_MAX) { // 检查 「msg.length() > ERROR_MSG_MAX」，条件成立时进入分支
            msg = msg.substring(0, ERROR_MSG_MAX); // 将「msg.substring(0, ERROR_MSG_MAX)」保存到msg
        } // 结束当前代码块
        if (identifyTaskMapper.updateToFailed(taskId, errorCode, msg, new Date(), costMs) == 0) { // 检查 「identifyTaskMapper.updateToFailed(taskId, errorCode, msg, new Date(), costMs) == 0」，条件成立时进入分支
            LOG.warn("记录失败时任务状态已变，忽略 taskId=" + taskId); // 以 warn 级别记录当前识图处理情况，供排查使用
        } // 结束当前代码块
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public int recordInterrupted() { // 把应用重启前遗留的未结束任务记录为失败
        List<Long> ids = identifyTaskMapper.listUnfinishedIds(); // 将「identifyTaskMapper.listUnfinishedIds()」保存到批量操作的主键集合（ids）
        int count = 0; // 将0保存到count
        for (Long id : ids) { // 遍历批量操作的主键集合，每次将当前元素交给 id
            count += identifyTaskMapper.updateToFailed(id, String.valueOf(IdtErrorCode.TASK_INTERRUPTED), // 累加「identifyTaskMapper.updateToFailed(id, String.valueOf(IdtErrorCode.TASK_INTERRUPTED),」，更新count
                    "服务重启导致识别中断，请重新识别", new Date(), 0); // 补充提示词或字符串的这一行内容
        } // 结束当前代码块
        return count; // 把count作为当前方法的结果返回
    } // 结束当前代码块

    /** 校验文件、落一条 PENDING 任务，并登记“事务提交后通知执行器”。 */
    private IdtTask createTask(IdentifyTaskType type, Long fileId, Long submitterId, Long createBy, // 初始化任务状态、编号和关联文件并写入数据库
                               String clientType) { // 接收客户端类型，供创建任务时保存来源
        if (fileId == null) { // 检查 「fileId == null」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.FILE_REQUIRED, "缺少待识别文件"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        FileInfo file = fileService.detail(fileId); // 将「fileService.detail(fileId)」保存到待处理文件（file）
        List<String> allowed = type.isImage() ? IMAGE_EXTS : AUDIO_EXTS; // 将「type.isImage() ? IMAGE_EXTS : AUDIO_EXTS」保存到allowed
        if (!allowed.contains(file.getExt() == null ? "" : file.getExt().toLowerCase())) { // 检查 「!allowed.contains(file.getExt() == null ? "" : file.getExt().toLowerCase())」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.FILE_TYPE_MISMATCH, // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
                    type.getLabel() + "只接受 " + allowed + " 格式的文件"); // 为上传格式错误生成提示，说明当前类型允许的扩展名
        } // 结束当前代码块
        IdtTask task = new IdtTask(); // 将「new IdtTask()」保存到当前识别任务（task）
        task.setSubmitterId(submitterId); // 把提交人主键写入 task 的提交人主键
        task.setMediaType(type.getMediaType()); // 把媒体类型写入 task 的媒体类型
        task.setSubType(type.getSubType()); // 把识别子类型写入 task 的识别子类型
        task.setFileId(fileId); // 把输入文件主键写入 task 的输入文件主键
        task.setClientType(IdtConst.CLIENT_MOBILE.equals(clientType) ? IdtConst.CLIENT_MOBILE : IdtConst.CLIENT_WEB); // 把「IdtConst.CLIENT_MOBILE.equals(clientType) ? IdtConst.CLIENT_MOBILE : IdtConst.CLIENT_WEB」写入 task 的提交端类型
        task.setCallMode(IdtConst.MODE_REMOTE); // 把「IdtConst.MODE_REMOTE」写入 task 的模型调用方式
        task.setStatus(IdtConst.STATUS_PENDING); // 把「IdtConst.STATUS_PENDING」写入 task 的处理状态
        task.setCreateBy(createBy); // 把创建人主键写入 task 的创建人主键
        task.setTaskNo(nextTaskNo()); // 把「nextTaskNo()」写入 task 的业务任务编号
        try { // 执行可能抛出异常的操作，交由后续分支处理
            identifyTaskMapper.insertTask(task); // 调用 insertTask，写入新识图任务并回填主键
        } catch (DuplicateKeyException e) { // 捕获 DuplicateKeyException 并按下方逻辑处理
            synchronized (seqLock) { // 取得 seqLock 的锁，保证同一时刻只有一个线程进入
                seqDay = null; // 将空值保存到seqDay
            } // 结束当前代码块
            LOG.warn("任务编号冲突 taskNo=" + task.getTaskNo(), e); // 以 warn 级别记录当前识图处理情况，供排查使用
            throw new BusinessException(IdtErrorCode.TASK_NO_CONFLICT, "任务编号冲突，请重新提交"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        publishAfterCommit(task.getId()); // 安排事务提交后发布任务事件
        return task; // 把当前识别任务作为当前方法的结果返回
    } // 结束当前代码块

    /** 事务提交后再发布事件，避免后台线程抢在提交前读不到任务。 */
    private void publishAfterCommit(final Long taskId) { // 安排事务提交后发布任务事件
        if (!TransactionSynchronizationManager.isSynchronizationActive()) { // 检查 「!TransactionSynchronizationManager.isSynchronizationActive()」，条件成立时进入分支
            eventPublisher.publishEvent(new IdentifyTaskSubmittedEvent(taskId)); // 发布任务事件，供后台执行器监听，参数为 new IdentifyTaskSubmittedEvent(taskId)
            return; // 提前结束本方法
        } // 结束当前代码块
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() { // 向当前事务注册提交回调，参数为 new TransactionSynchronizationAdapter(
            @Override // 标明该方法重写父类方法或实现接口方法
            public void afterCommit() { // 仅在数据库事务成功提交后运行此回调，保证后台能读到刚写好的任务
                eventPublisher.publishEvent(new IdentifyTaskSubmittedEvent(taskId)); // 发布任务事件，供后台执行器监听，参数为 new IdentifyTaskSubmittedEvent(taskId)
            } // 结束当前代码块
        }); // 关闭回调体并结束外层方法调用
    } // 结束当前代码块

    /**
     * 生成任务编号 T-yyyyMMdd-三位流水。每天首次使用时从库里取当日最大流水，之后在内存递增；
     * 事务回滚会留下空号，不影响唯一性。
     */
    private String nextTaskNo() { // 生成下一个任务编号
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date()); // 将「new SimpleDateFormat("yyyyMMdd").format(new Date())」保存到day
        String prefix = "T-" + day + "-"; // 将「"T-" + day + "-"」保存到任务编号前缀（prefix）
        synchronized (seqLock) { // 取得 seqLock 的锁，保证同一时刻只有一个线程进入
            if (!day.equals(seqDay)) { // 检查 「!day.equals(seqDay)」，条件成立时进入分支
                Integer max = identifyTaskMapper.selectMaxSeq(prefix, prefix.length() + 1); // 将「identifyTaskMapper.selectMaxSeq(prefix, prefix.length() + 1)」保存到max
                seqValue = max == null ? 0 : max.intValue(); // 将「max == null ? 0 : max.intValue()」保存到seqValue
                seqDay = day; // 将day保存到seqDay
            } // 结束当前代码块
            seqValue++; // 把 seqValue 更新一个单位，供下一次迭代使用
            return prefix + String.format("%03d", Integer.valueOf(seqValue)); // 把「prefix + String.format("%03d", Integer.valueOf(seqValue))」作为当前方法的结果返回
        } // 结束当前代码块
    } // 结束当前代码块

    /** 校验筛选条件并换算：数据范围、任务类型、日期区间。 */
    private void normalize(IdentifyTaskQuery q, Long operatorId, boolean admin) { // 整理筛选条件并限制用户能够查询的任务范围
        boolean all = IdtConst.SCOPE_ALL.equals(q.getScope()); // 将「IdtConst.SCOPE_ALL.equals(q.getScope())」保存到all
        if (all && !admin) { // 检查 「all && !admin」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只有管理员可以查看全部识别任务"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        if (!all) { // 检查 「!all」，条件成立时进入分支
            q.setSubmitterId(operatorId); // 把当前操作人主键写入 q 的提交人主键
        } // 结束当前代码块
        q.setMediaType(null); // 把空值写入 q 的媒体类型
        q.setSubType(null); // 把空值写入 q 的识别子类型
        if (!isBlank(q.getTaskType())) { // 检查 「!isBlank(q.getTaskType())」，条件成立时进入分支
            IdentifyTaskType type = requireType(q.getTaskType()); // 将「requireType(q.getTaskType())」保存到type
            q.setMediaType(type.getMediaType()); // 把媒体类型写入 q 的媒体类型
            q.setSubType(type.isImage() ? type.getSubType() : null); // 把「type.isImage() ? type.getSubType() : null」写入 q 的识别子类型
        } // 结束当前代码块
        if (!isBlank(q.getStatus()) && !STATUSES.contains(q.getStatus())) { // 检查 「!isBlank(q.getStatus()) && !STATUSES.contains(q.getStatus())」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务状态取值不合法"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        if (!isBlank(q.getCallMode()) && !IdtConst.MODE_REMOTE.equals(q.getCallMode())) { // 检查 「!isBlank(q.getCallMode()) && !IdtConst.MODE_REMOTE.equals(q.getCallMode())」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "调用模式取值不合法"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        q.setKeyword(isBlank(q.getKeyword()) ? null : q.getKeyword().trim()); // 把「isBlank(q.getKeyword()) ? null : q.getKeyword().trim()」写入 q 的模糊匹配的搜索词
        q.setCreateFrom(parseDay(q.getDateFrom(), 0)); // 把「parseDay(q.getDateFrom(), 0)」写入 q 的创建时间筛选下界（含）
        q.setCreateTo(parseDay(q.getDateTo(), 1)); // 把「parseDay(q.getDateTo(), 1)」写入 q 的创建时间筛选上界（不含）
    } // 结束当前代码块

    private Date parseDay(String text, int plusDays) { // 把日期字符串转换成当天或指定偏移日的起点
        if (isBlank(text)) { // 检查 「isBlank(text)」，条件成立时进入分支
            return null; // 把空值作为当前方法的结果返回
        } // 结束当前代码块
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd"); // 将「new SimpleDateFormat("yyyy-MM-dd")」保存到format
        format.setLenient(false); // 把假写入 format 的lenient
        try { // 执行可能抛出异常的操作，交由后续分支处理
            Calendar calendar = Calendar.getInstance(); // 将instance保存到calendar
            calendar.setTime(format.parse(text.trim())); // 把「format.parse(text.trim())」写入 calendar 的time
            calendar.add(Calendar.DAY_OF_MONTH, plusDays); // 向集合追加元素，参数为 Calendar.DAY_OF_MONTH, plusDays
            return calendar.getTime(); // 把time作为当前方法的结果返回
        } catch (ParseException e) { // 捕获 ParseException 并按下方逻辑处理
            LOG.debug("日期筛选格式不合法：" + text); // 以 debug 级别记录当前识图处理情况，供排查使用
            throw new BusinessException(ErrorCode.PARAM_ERROR, "日期格式应为 yyyy-MM-dd"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
    } // 结束当前代码块

    /** 返回不能删除的原因；可以删除时返回 null。 */
    private String removeBlocker(IdtTask task, Long operatorId, boolean admin) { // 判断任务是否具备删除条件并提供失败原因
        if (!admin && !task.getSubmitterId().equals(operatorId)) { // 检查 「!admin && !task.getSubmitterId().equals(operatorId)」，条件成立时进入分支
            return "只能删除本人的识别任务"; // 返回此段文案
        } // 结束当前代码块
        if (!isFinished(task.getStatus())) { // 检查 「!isFinished(task.getStatus())」，条件成立时进入分支
            return "任务仍在处理中，暂不能删除"; // 返回此段文案
        } // 结束当前代码块
        return null; // 把空值作为当前方法的结果返回
    } // 结束当前代码块

    private IdtBatchFailItem failItem(Long id, String reason) { // 构建一条批量操作失败记录
        IdtBatchFailItem item = new IdtBatchFailItem(); // 将「new IdtBatchFailItem()」保存到item
        item.setId(id); // 把记录主键写入 item 的记录主键
        item.setReason(reason); // 把失败原因写入 item 的失败原因
        return item; // 把item作为当前方法的结果返回
    } // 结束当前代码块

    private IdtTask requireTask(Long taskId) { // 根据主键查找尚未删除的任务或报告不存在
        if (taskId == null) { // 检查 「taskId == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少任务编号"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdtTask task = identifyTaskMapper.selectTaskById(taskId); // 将「identifyTaskMapper.selectTaskById(taskId)」保存到当前识别任务（task）
        if (task == null) { // 检查 「task == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NOT_FOUND, "识别任务不存在或已删除"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return task; // 把当前识别任务作为当前方法的结果返回
    } // 结束当前代码块

    private void checkOwner(IdtTask task, Long operatorId, boolean admin, String message) { // 检查当前操作人是否有权访问指定任务
        if (!admin && !task.getSubmitterId().equals(operatorId)) { // 检查 「!admin && !task.getSubmitterId().equals(operatorId)」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NO_PERMISSION, message); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
    } // 结束当前代码块

    private IdentifyTaskType requireType(String taskType) { // 验证任务类型编码并返回对应枚举
        IdentifyTaskType type = IdentifyTaskType.of(taskType); // 将「IdentifyTaskType.of(taskType)」保存到type
        if (type == null) { // 检查 「type == null」，条件成立时进入分支
            throw new BusinessException(IdtErrorCode.TASK_TYPE_INVALID, "不支持的识别任务类型"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return type; // 把type作为当前方法的结果返回
    } // 结束当前代码块

    private boolean isFinished(String status) { // 判断任务是否成功或失败并已终结
        return IdtConst.STATUS_SUCCESS.equals(status) || IdtConst.STATUS_FAILED.equals(status); // 把「IdtConst.STATUS_SUCCESS.equals(status) || IdtConst.STATUS_FAILED.equals(status)」作为当前方法的结果返回
    } // 结束当前代码块

    private String extOf(String name) { // 取得文件名的扩展名
        if (name == null) { // 检查 「name == null」，条件成立时进入分支
            return ""; // 返回此段文案
        } // 结束当前代码块
        int dot = name.lastIndexOf('.'); // 将「name.lastIndexOf('.')」保存到dot
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(); // 把「dot < 0 ? "" : name.substring(dot + 1).toLowerCase()」作为当前方法的结果返回
    } // 结束当前代码块

    private boolean isBlank(String text) { // 判断文本是否缺失或仅含空白
        return text == null || text.trim().length() == 0; // 把「text == null || text.trim().length() == 0」作为当前方法的结果返回
    } // 结束当前代码块
} // 结束当前代码块
