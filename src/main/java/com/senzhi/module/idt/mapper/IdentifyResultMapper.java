package com.senzhi.module.idt.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.idt.pojo.IdtResult;

/**
 * 识别结果 Mapper，对应 idt_result。流水表只增不改：重新识别生成新任务与新结果，旧结果保留。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Mapper
public interface IdentifyResultMapper {

    int insertBatch(@Param("list") List<IdtResult> list);

    List<IdtResult> listByTask(@Param("taskId") Long taskId);
}
