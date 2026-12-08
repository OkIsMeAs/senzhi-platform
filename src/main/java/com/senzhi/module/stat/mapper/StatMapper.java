package com.senzhi.module.stat.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

/**
 * 概览统计 Mapper：跨表只读计数，唯一允许读取他人表的公共查询（见标准 3.x 例外条款）。
 * 模块：stat　作者：M1　日期：2026-12-08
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
}
