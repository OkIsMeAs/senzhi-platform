package com.senzhi.module.idt.service;

import java.util.List;
import java.util.Map;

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
public interface IdentifyTaskService { // 声明接口 IdentifyTaskService，规定调用方可使用的操作

    /**
     * 跨模块契约（标准表3）：以当前登录用户为提交人创建识别任务，立即返回，识别在后台执行。
     * 注意：事务切面目前没有 create 前缀，在 M1 补上之前本方法会因只读事务而失败，请先用 submitTask。
     *
     * @param taskType ANIMAL_IMAGE、PLANT_IMAGE、INDIVIDUAL_MATCH、UAV_COUNT、AUDIO
     * @param fileId   已通过 FileService 上传的文件
     * @return 新建的任务，状态为 PENDING
     */
    IdtTask create(String taskType, Long fileId); // 创建识图任务

    /**
     * 创建识别任务并在事务提交后交给后台执行。
     *
     * @param taskType    任务类型编码
     * @param fileId      已上传的文件，扩展名须与任务类型匹配
     * @param submitterId 提交人
     * @param clientType  WEB 或 MOBILE，为空按 WEB
     * @return 新建的任务，状态为 PENDING
     */
    IdtTask submitTask(String taskType, Long fileId, Long submitterId, String clientType); // 为提交者新建识图任务并安排异步处理

    /**
     * 校验并保存识图上传的影像（仅图像类任务）。类型、大小不合格时直接拒绝，不产生任务。
     *
     * @return 文件主键
     */
    Long uploadInput(MultipartFile file, String taskType, Long uploaderId); // 校验并通过共享文件服务保存待识别文件

    /**
     * 重新识别：用原任务的类型与文件生成新任务，原任务与原结果保留不动。
     *
     * @param admin 操作人是否管理员；非管理员只能重试本人的任务
     * @return 新任务
     */
    IdtTask submitRetry(Long taskId, Long operatorId, boolean admin, String clientType); // 校验原任务后重用原文件提交新任务

    /** 分页查询。非管理员只返回本人任务；scope=all 仅管理员可用。 */
    PageResult<IdentifyTaskVO> page(IdentifyTaskQuery query, Long operatorId, boolean admin); // 按筛选条件分页查询识别任务

    /** 按状态和失败码统计筛选范围内的全部任务。 */
    List<Map<String, Object>> statistics(IdentifyTaskQuery query, Long operatorId, boolean admin); // 按筛选条件统计任务及处理情况

    List<IdentifyTaskVO> listSubmitters(boolean admin); // 查询提交过识图任务的用户

    /** 任务详情，含候选结果与同一影像的历次识别；非管理员只能看本人任务。 */
    IdentifyTaskVO detail(Long taskId, Long operatorId, boolean admin); // 读取当前用户有权查看的任务详情

    /** 跨模块只读：任务与结果，不做归属校验，调用方自行保证可见范围。 */
    IdentifyTaskVO getDetail(Long taskId); // 提供读取detail的方法

    /** 跨模块只读：任务原始结果的 JSON 快照，供专家复核留存，复核不得改写本模块数据。 */
    String snapshotOf(Long taskId); // 读取任务并生成供其他模块使用的任务快照

    /** 跨模块只读：某用户未删除的识别任务数。 */
    int countBySubmitter(Long userId); // 统计指定提交人的未删除任务数量

    /** 逻辑删除一条任务；处理中的任务不可删。 */
    void remove(Long taskId, Long operatorId, boolean admin); // 校验权限及状态后标记任务为已删除

    /** 批量逻辑删除，逐条校验归属与状态，返回成功数与失败明细。 */
    IdtBatchResult batchRemove(List<Long> ids, Long operatorId, boolean admin); // 对符合条件的选中任务执行批量逻辑删除

    /** 供后台执行器读取任务；不存在时返回 null。 */
    IdtTask getTask(Long taskId); // 提供读取当前识别任务的方法

    /** PENDING → PROCESSING。返回 false 表示任务已被处理或已不存在，执行器应放弃。 */
    boolean changeToProcessing(Long taskId); // 仅在任务仍待处理时原子切换到处理中

    /** PROCESSING → SUCCESS，并在同一事务内写入候选结果。 */
    void recordSuccess(Long taskId, IdentifyResponse response, int costMs); // 保存任务成功状态及识别候选

    /** PENDING / PROCESSING → FAILED，记录错误码与失败原因。 */
    void recordFailure(Long taskId, String errorCode, String errorMsg, int costMs); // 把识别错误和处理时间保存到任务记录

    /** 启动时收尾：把上次运行遗留的未完成任务记为失败，返回处理条数。 */
    int recordInterrupted(); // 把应用重启前遗留的未结束任务记录为失败
} // 结束当前代码块
