package com.senzhi.module.idt.mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.vo.IdentifyTaskVO;

/**
 * 识别任务 Mapper，对应 idt_task。状态流转一律用带状态条件的更新，影响行数为 0 表示状态已变。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Mapper // 由 MyBatis 创建该接口的代理，执行 XML 中的同名 SQL
public interface IdentifyTaskMapper { // 声明接口 IdentifyTaskMapper，规定调用方可使用的操作

    int insertTask(IdtTask task); // 写入新识图任务并回填主键

    IdtTask selectTaskById(@Param("id") Long id); // 按主键读取未删除的任务

    /** 任务及其全部候选结果（一对多）。 */
    IdentifyTaskVO selectDetailById(@Param("id") Long id); // 按主键查询任务及全部候选

    List<IdentifyTaskVO> pageTask(@Param("q") IdentifyTaskQuery query, @Param("offset") int offset, // 按条件和分页范围查询任务及首选候选
                                  @Param("pageSize") int pageSize); // 为 Mapper 参数命名，供 SQL 中的预编译参数或动态条件引用，名称为 pageSize

    int countTask(@Param("q") IdentifyTaskQuery query); // 统计符合列表筛选条件的任务数

    List<Map<String, Object>> groupTasks(@Param("q") IdentifyTaskQuery query); // 按状态和错误码聚合任务数量及耗时

    List<IdentifyTaskVO> listSubmitters(); // 查询提交过识图任务的用户

    /** 同一文件的其他任务，按时间倒序，最多 20 条；submitterId 为空表示不限提交人。 */
    List<IdentifyTaskVO> listByFile(@Param("fileId") Long fileId, @Param("submitterId") Long submitterId, // 查询同一文件的近期历史任务
                                    @Param("excludeId") Long excludeId); // 为 Mapper 参数命名，供 SQL 中的预编译参数或动态条件引用，名称为 excludeId

    /** 指定前缀下已用的最大流水号；seqStart 为流水号在 task_no 中的起始位置（从 1 计）。 */
    Integer selectMaxSeq(@Param("prefix") String prefix, @Param("seqStart") int seqStart); // 查找指定编号前缀下的最大序号

    int countBySubmitter(@Param("submitterId") Long submitterId); // 统计指定提交人的未删除任务数量

    /** 仍处于 PENDING 或 PROCESSING 的任务主键，供启动时收尾。 */
    List<Long> listUnfinishedIds(); // 读取待处理和处理中的任务主键

    int updateToProcessing(@Param("id") Long id, @Param("startTime") Date startTime); // 条件更新任务状态为处理中

    int updateToSuccess(@Param("id") Long id, @Param("modelName") String modelName, // 把处理中的任务更新为成功
                        @Param("endTime") Date endTime, @Param("costMs") int costMs); // 为 Mapper 参数命名，供 SQL 中的预编译参数或动态条件引用，名称为 endTime、costMs

    int updateToFailed(@Param("id") Long id, @Param("errorCode") String errorCode, // 把未结束任务更新为失败
                       @Param("errorMsg") String errorMsg, @Param("endTime") Date endTime, // 为 Mapper 参数命名，供 SQL 中的预编译参数或动态条件引用，名称为 errorMsg、endTime
                       @Param("costMs") int costMs); // 为 Mapper 参数命名，供 SQL 中的预编译参数或动态条件引用，名称为 costMs

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy); // 把符合状态要求的单条任务标记为删除

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy); // 一次标记多条已结束任务为删除
} // 结束当前代码块
