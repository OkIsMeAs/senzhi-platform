package com.senzhi.module.wk.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务范围快照，落库到 wk_task.scope_json。发布时生成，之后不再改写。
 * scopeType：WORKAREA 引用作业区、PARTITION 引用分区、POLYGON 自定义多边形、CIRCLE 自定义圆。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class TaskScope implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 范围类型 */
    private String scopeType;
    /** 引用的作业区 */
    private Long workareaId;
    /** 引用的分区 */
    private Long partitionId;
    /** 多边形顶点，元素为 {longitude, latitude} */
    private List<Vertex> vertices = new ArrayList<Vertex>();
    /** 圆心经度 */
    private Double centerLongitude;
    /** 圆心纬度 */
    private Double centerLatitude;
    /** 圆半径（米） */
    private Double radiusM;
    /** 快照时的边界版本号，来自 M8 的作业区边界版本 */
    private Integer boundaryVersion;
    /** 快照说明 */
    private String remark;

    /**
     * 顶点坐标。
     */
    public static class Vertex implements Serializable {

        private static final long serialVersionUID = 1L;

        private Double longitude;
        private Double latitude;

        public Vertex() {
        }

        public Vertex(Double longitude, Double latitude) {
            this.longitude = longitude;
            this.latitude = latitude;
        }

        public Double getLongitude() {
            return longitude;
        }

        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }

        public Double getLatitude() {
            return latitude;
        }

        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }
    }

    public String getScopeType() {
        return scopeType;
    }

    public void setScopeType(String scopeType) {
        this.scopeType = scopeType;
    }

    public Long getWorkareaId() {
        return workareaId;
    }

    public void setWorkareaId(Long workareaId) {
        this.workareaId = workareaId;
    }

    public Long getPartitionId() {
        return partitionId;
    }

    public void setPartitionId(Long partitionId) {
        this.partitionId = partitionId;
    }

    public List<Vertex> getVertices() {
        return vertices;
    }

    public void setVertices(List<Vertex> vertices) {
        this.vertices = vertices == null ? new ArrayList<Vertex>() : vertices;
    }

    public Double getCenterLongitude() {
        return centerLongitude;
    }

    public void setCenterLongitude(Double centerLongitude) {
        this.centerLongitude = centerLongitude;
    }

    public Double getCenterLatitude() {
        return centerLatitude;
    }

    public void setCenterLatitude(Double centerLatitude) {
        this.centerLatitude = centerLatitude;
    }

    public Double getRadiusM() {
        return radiusM;
    }

    public void setRadiusM(Double radiusM) {
        this.radiusM = radiusM;
    }

    public Integer getBoundaryVersion() {
        return boundaryVersion;
    }

    public void setBoundaryVersion(Integer boundaryVersion) {
        this.boundaryVersion = boundaryVersion;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
