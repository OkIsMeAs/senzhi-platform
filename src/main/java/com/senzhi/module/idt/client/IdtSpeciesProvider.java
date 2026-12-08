package com.senzhi.module.idt.client;

import java.util.List;

/**
 * 模拟识别的候选物种来源。物种数据归 M2，本模块不得直连 kn_species，
 * 因此用本接口隔离：M2 的 SpeciesService 就绪后只需换一个实现。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public interface IdtSpeciesProvider {

    /**
     * 按类别列出可作为候选的物种，顺序必须稳定（同样的库得到同样的顺序）。
     *
     * @param category ANIMAL 或 PLANT
     * @return 候选物种，没有时返回空集合，不返回 null
     */
    List<IdtSpeciesRef> listByCategory(String category);
}
