package com.senzhi.module.idt.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.PageResult;
import com.senzhi.module.idt.client.IdentifyResponse;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.idt.vo.IdtBatchResult;

/**
 * 识别任务服务。idt_task、idt_result 只由本服务写入；M4、M7、M9 通过 create / submitTask 建任务，
 * 通过 getDetail / snapshotOf 只读任务与结果。
 * 写方法的命名受事务切面约束（见仓库 README“事务切面与命名”）：submit、upload、change、record、remove、batch
 * 开头的方法才有可写事务。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public interface IdentifyTaskService {

    /**
     * 跨模块契约（标准表3）：以当前登录用户为提交人创建识别任务，立即返回，识别在后台执行。
     * 注意：事务切面目前没有 create 前缀，在 M1 补上之前本方法会因只读事务而失败，请先用 submitTask。
     *
     * @param taskType ANIMAL_IMAGE、PLANT_IMAGE、INDIVIDUAL_MATCH、UAV_COUNT、AUDIO
     * @param fileId   已通过 FileService 上传的文件
     * @return 新建的任务，状态为 PENDING
     */
    IdtTask create(String taskType, Long fileId);

    /**
     * 创建识别任务并在事务提交后交给后台执行。
     *
     * @param taskType    任务类型编码
     * @param fileId      已上传的文件，扩展名须与任务类型匹配
     * @param submitterId 提交人
     * @param clientType  WEB 或 MOBILE，为空按 WEB
     * @return 新建的任务，状态为 PENDING
     */
    IdtTask submitTask(String taskType, Long fileId, Long submitterId, String clientType);

    /**
     * 校验并保存识图上传的影像（仅图像类任务）。类型、大小不合格时直接拒绝，不产生任务。
     *
     * @return 文件主键
     */
    Long uploadInput(MultipartFile file, String taskType, Long uploaderId);

    /**
     * 重新识别：用原任务的类型与文件生成新任务，原任务与原结果保留不动。
     *
     * @param admin 操作人是否管理员；非管理员只能重试本人的任务
     * @return 新任务
     */
    IdtTask submitRetry(Long taskId, Long operatorId, boolean admin, String clientType);

    /** 分页查询。非管理员只返回本人任务；scope=all 仅管理员可用。 */
    PageResult<IdentifyTaskVO> page(IdentifyTaskQuery query, Long operatorId, boolean admin);

    /** 任务详情，含候选结果与同一影像的历次识别；非管理员只能看本人任务。 */
    IdentifyTaskVO detail(Long taskId, Long operatorId, boolean admin);

    /** 跨模块只读：任务与结果，不做归属校验，调用方自行保证可见范围。 */
    IdentifyTaskVO getDetail(Long taskId);

    /** 跨模块只读：任务原始结果的 JSON 快照，供专家复核留存，复核不得改写本模块数据。 */
    String snapshotOf(Long taskId);

    /** 跨模块只读：某用户未删除的识别任务数。 */
    int countBySubmitter(Long userId);

    /** 逻辑删除一条任务；处理中的任务不可删。 */
    void remove(Long taskId, Long operatorId, boolean admin);

    /** 批量逻辑删除，逐条校验归属与状态，返回成功数与失败明细。 */
    IdtBatchResult batchRemove(List<Long> ids, Long operatorId, boolean admin);

    /** 供后台执行器读取任务；不存在时返回 null。 */
    IdtTask getTask(Long taskId);

    /** PENDING → PROCESSING。返回 false 表示任务已被处理或已不存在，执行器应放弃。 */
    boolean changeToProcessing(Long taskId);

    /** PROCESSING → SUCCESS，并在同一事务内写入候选结果。 */
    void recordSuccess(Long taskId, IdentifyResponse response, int costMs);

    /** PENDING / PROCESSING → FAILED，记录错误码与失败原因。 */
    void recordFailure(Long taskId, String errorCode, String errorMsg, int costMs);

    /** 启动时收尾：把上次运行遗留的未完成任务记为失败，返回处理条数。 */
    int recordInterrupted();
}
