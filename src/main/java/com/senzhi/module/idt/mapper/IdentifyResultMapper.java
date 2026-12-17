package com.senzhi.module.idt.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.idt.pojo.IdtResult;

/**
 * 识别结果 Mapper，对应 idt_result。流水表只增不改：重新识别生成新任务与新结果，旧结果保留。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Mapper // 由 MyBatis 创建该接口的代理，执行 XML 中的同名 SQL
public interface IdentifyResultMapper { // 声明接口 IdentifyResultMapper，规定调用方可使用的操作

    int insertBatch(@Param("list") List<IdtResult> list); // 批量写入识别结果

    List<IdtResult> listByTask(@Param("taskId") Long taskId); // 按任务主键查询全部候选结果
} // 结束当前代码块
