package com.senzhi.module.wk.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.wk.pojo.WkPointRecord;
import com.senzhi.module.wk.query.WkRecordQuery;
import com.senzhi.module.wk.vo.WkPointRecordVO;

/**
 * 点位执行记录 Mapper，对应 wk_point_record。流水表，只增不改不删。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Mapper
public interface WkPointRecordMapper {

    List<WkPointRecordVO> pageRecord(@Param("q") WkRecordQuery query, @Param("offset") int offset,
                                     @Param("pageSize") int pageSize);

    int countRecord(@Param("q") WkRecordQuery query);

    List<WkPointRecordVO> listByTask(@Param("taskId") Long taskId, @Param("limit") int limit);

    WkPointRecord selectById(@Param("id") Long id);

    int countByPoint(@Param("pointId") Long pointId);

    /** 任务累计上传照片数，验收时写入 wk_acceptance.photo_total。 */
    int sumPhotoByTask(@Param("taskId") Long taskId);

    int insertRecord(WkPointRecord record);

    /** 人工补位审批：把补位记录标记为已批准到达。 */
    int updateArriveFlag(@Param("id") Long id, @Param("arriveFlag") Integer arriveFlag);
}
