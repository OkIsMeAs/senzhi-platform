package com.senzhi.module.stat.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 概览统计 Mapper：跨表只读计数，唯一允许读取他人表的公共查询（见标准 3.x 例外条款）。
 * 筛选参数统一打包为 map：dateFrom、dateTo、orgId、workareaId、speciesCategory。
 * 模块：stat　作者：M1　日期：2026-12-08（2026-12-13 补筛选口径）
 */
@Mapper
public interface StatMapper {

    int countUser();

    int countSpecies();

    int countIdentify();

    int countObservation();

    int countTask();

    int countPost();

    List<Map<String, Object>> listUserMonth();

    List<Map<String, Object>> listSpeciesCategory();

    List<Map<String, Object>> listRecentNotice();

    /* ---------------- 超管概览：带筛选的聚合 ---------------- */

    /** 样本总数（按单位、作业区、采集时间过滤）。 */
    int countSampleFiltered(@Param("p") Map<String, Object> params);

    /** 任务进度：wk_task.status 分组计数。 */
    List<Map<String, Object>> listTaskProgress(@Param("p") Map<String, Object> params);

    /** 样本统计：媒体类型分布。 */
    List<Map<String, Object>> listSampleMedia(@Param("p") Map<String, Object> params);

    /** 样本统计：审核状态分布。 */
    List<Map<String, Object>> listSampleAudit(@Param("p") Map<String, Object> params);

    /** 物种按类别分布（只统计已发布，支持类别筛选与入库时间筛选）。 */
    List<Map<String, Object>> listSpeciesCategoryFiltered(@Param("p") Map<String, Object> params);

    /** 观测点：经纬度打点与明细共用一份数据，上限 300 行。 */
    List<Map<String, Object>> listObservationPoints(@Param("p") Map<String, Object> params);

    /** 单位下拉选项。 */
    List<Map<String, Object>> listOrgOptions();

    /** 作业区下拉选项。 */
    List<Map<String, Object>> listWorkareaOptions();
}