package com.senzhi.module.idt.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.vo.IdentifyTaskVO;

/**
 * 识别任务 Mapper，对应 idt_task。状态流转一律用带状态条件的更新，影响行数为 0 表示状态已变。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Mapper
public interface IdentifyTaskMapper {

    int insertTask(IdtTask task);

    IdtTask selectTaskById(@Param("id") Long id);

    /** 任务及其全部候选结果（一对多）。 */
    IdentifyTaskVO selectDetailById(@Param("id") Long id);

    List<IdentifyTaskVO> pageTask(@Param("q") IdentifyTaskQuery query, @Param("offset") int offset,
                                  @Param("pageSize") int pageSize);

    int countTask(@Param("q") IdentifyTaskQuery query);

    /** 同一文件的其他任务，按时间倒序，最多 20 条；submitterId 为空表示不限提交人。 */
    List<IdentifyTaskVO> listByFile(@Param("fileId") Long fileId, @Param("submitterId") Long submitterId,
                                    @Param("excludeId") Long excludeId);

    /** 指定前缀下已用的最大流水号；seqStart 为流水号在 task_no 中的起始位置（从 1 计）。 */
    Integer selectMaxSeq(@Param("prefix") String prefix, @Param("seqStart") int seqStart);

    int countBySubmitter(@Param("submitterId") Long submitterId);

    /** 仍处于 PENDING 或 PROCESSING 的任务主键，供启动时收尾。 */
    List<Long> listUnfinishedIds();

    int updateToProcessing(@Param("id") Long id, @Param("startTime") Date startTime);

    int updateToSuccess(@Param("id") Long id, @Param("modelName") String modelName,
                        @Param("endTime") Date endTime, @Param("costMs") int costMs);

    int updateToFailed(@Param("id") Long id, @Param("errorCode") String errorCode,
                       @Param("errorMsg") String errorMsg, @Param("endTime") Date endTime,
                       @Param("costMs") int costMs);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy);
}
