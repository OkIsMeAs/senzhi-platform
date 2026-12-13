package com.senzhi.module.idt.client;

import java.io.Serializable;

/**
 * 标注矩形框，像素坐标，原点为图片左上角。序列化后即 boxes_json 的元素（6.3 节）。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyBox implements Serializable {

    private static final long serialVersionUID = 1L;

    private int x;
    private int y;
    private int w;
    private int h;
    private String label;

    public IdentifyBox() {
    }

    public IdentifyBox(int x, int y, int w, int h, String label) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.label = label;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getW() {
        return w;
    }

    public void setW(int w) {
        this.w = w;
    }

    public int getH() {
        return h;
    }

    public void setH(int h) {
        this.h = h;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
