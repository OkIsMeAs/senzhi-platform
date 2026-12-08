package com.senzhi.module.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.sys.pojo.SysInterfaceConfig;

/**
 * 接口配置 Mapper，对应 sys_interface_config。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Mapper
public interface ConfigMapper {

    List<SysInterfaceConfig> listConfig(@Param("keyword") String keyword);

    SysInterfaceConfig selectById(@Param("id") Long id);

    int insertConfig(SysInterfaceConfig config);

    int updateConfig(SysInterfaceConfig config);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);
}
