package com.senzhi.module.wk.port;

import java.util.List;
import java.util.Map;

/**
 * 物种只读端口，契约来自标准文档表3：M2 SpeciesService.getById、listByIds。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface SpeciesPort {

    /**
     * 读取物种中文名。
     *
     * @param speciesId 物种主键
     * @return 中文名，取不到时返回 null
     */
    String speciesName(Long speciesId);

    /**
     * 批量读取物种中文名。
     *
     * @param speciesIds 物种主键集合
     * @return 主键到中文名的映射，取不到时返回空 Map
     */
    Map<Long, String> speciesNames(List<Long> speciesIds);
}
