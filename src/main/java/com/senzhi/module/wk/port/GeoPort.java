package com.senzhi.module.wk.port;

/**
 * 空间校验端口，契约来自标准文档表3：M8 GeoService.checkPointInTask(taskId, lon, lat)。
 * 本模块只调用，不注入 M8 的 Mapper，也不直连 geo_* 表。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface GeoPort {

    /**
     * 判断坐标是否在任务范围内。
     *
     * @param taskId    任务主键
     * @param longitude 经度
     * @param latitude  纬度
     * @return true 在范围内、false 不在、null 表示 M8 尚未交付或调用失败
     */
    Boolean checkPointInTask(Long taskId, Double longitude, Double latitude);

    /**
     * 读取作业区名称，仅用于展示。
     *
     * @param workareaId 作业区主键
     * @return 名称，取不到时返回 null
     */
    String workareaName(Long workareaId);

    /**
     * 读取分区名称，仅用于展示。
     *
     * @param partitionId 分区主键
     * @return 名称，取不到时返回 null
     */
    String partitionName(Long partitionId);
}
