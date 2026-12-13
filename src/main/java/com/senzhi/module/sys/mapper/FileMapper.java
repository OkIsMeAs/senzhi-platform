package com.senzhi.module.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.sys.pojo.FileInfo;

/**
 * 文件 Mapper，对应 file_info、file_relation。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Mapper
public interface FileMapper {

    int insertFile(FileInfo file);

    FileInfo selectById(@Param("id") Long id);

    FileInfo selectByMd5(@Param("md5") String md5, @Param("uploaderId") Long uploaderId);

    List<Long> lockByContent(@Param("md5") String md5, @Param("sizeBytes") Long sizeBytes);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int insertRelation(@Param("fileId") Long fileId, @Param("bizType") String bizType,
                       @Param("bizId") Long bizId, @Param("sortNo") int sortNo, @Param("createBy") Long createBy);

    List<Long> selectBoundFileIds(@Param("bizType") String bizType, @Param("bizIds") List<Long> bizIds);
}
