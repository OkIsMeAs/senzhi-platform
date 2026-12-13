package com.senzhi.module.sm.mapper;

import com.senzhi.module.sm.pojo.Sample;
import com.senzhi.module.sm.query.SampleQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/** 样本表的 SQL 入口。模块：sm，作者：M4，日期：2026-12-08。 */
@Mapper
public interface SampleMapper {
    /** 按相同筛选条件读总数和当页记录。 */
    long count(SampleQuery query);
    List<Sample> page(SampleQuery query);

    /** 按 ID 或附件定位样本。 */
    Sample find(Long id);
    Sample findByFile(Long fileId);
    Long findByFileIds(@Param("fileIds") List<Long> fileIds);

    /** 登记并取回编号；同一附件依靠唯一索引去重。 */
    void insert(Sample sample);
    void attachCollection(@Param("id") Long id, @Param("input") Sample sample);
    int restore(@Param("id") Long id, @Param("operator") Long operator);
    int remove(@Param("id") Long id, @Param("operator") Long operator);
    int relate(@Param("id") Long id, @Param("speciesId") Long speciesId, @Param("operator") Long operator);
    int audit(@Param("id") Long id, @Param("status") String status, @Param("operator") Long operator);

    /** 统计已通过审核且未删除的样本。 */
    long countBySpecies(@Param("speciesId") Long speciesId, @Param("mediaType") String mediaType);

    /** 按物种及介质分组，单位和日期沿用页面筛选。 */
    List<Map<String, Object>> statistics(@Param("query") SampleQuery query,
            @Param("start") Date start, @Param("end") Date end);

    /** 由任务所属模块提供观察编号后，再读取样本。 */
    List<Sample> byObservation(@Param("ids") List<Long> ids, @Param("fileIds") List<Long> fileIds,
                               @Param("query") SampleQuery query);
}
