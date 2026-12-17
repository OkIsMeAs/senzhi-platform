package com.senzhi.module.idt.client;

import java.io.Serializable;

/**
 * 标注矩形框，像素坐标，原点为图片左上角。序列化后即 boxes_json 的元素（6.3 节）。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyBox implements Serializable { // 保存一个用于界面标注的目标框及标签

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    private int x; // 声明用于保存标注框左边界横坐标的字段或局部变量 x
    private int y; // 声明用于保存标注框上边界纵坐标的字段或局部变量 y
    private int w; // 声明用于保存标注框宽度的字段或局部变量 w
    private int h; // 声明用于保存标注框高度的字段或局部变量 h
    private String label; // 声明用于保存显示名称的字段或局部变量 label

    public IdentifyBox() { // 声明 IdentifyBox 的构造方法，建立新实例的初始状态
    } // 结束当前代码块

    public IdentifyBox(int x, int y, int w, int h, String label) { // 声明 IdentifyBox 的构造方法，建立新实例的初始状态
        this.x = x; // 将标注框左边界横坐标保存到标注框左边界横坐标（x）
        this.y = y; // 将标注框上边界纵坐标保存到标注框上边界纵坐标（y）
        this.w = w; // 将标注框宽度保存到标注框宽度（w）
        this.h = h; // 将标注框高度保存到标注框高度（h）
        this.label = label; // 将显示名称保存到显示名称（label）
    } // 结束当前代码块

    public int getX() { // 提供读取标注框左边界横坐标的方法
        return x; // 把标注框左边界横坐标作为当前方法的结果返回
    } // 结束当前代码块

    public void setX(int x) { // 提供写入标注框左边界横坐标的方法
        this.x = x; // 将标注框左边界横坐标保存到标注框左边界横坐标（x）
    } // 结束当前代码块

    public int getY() { // 提供读取标注框上边界纵坐标的方法
        return y; // 把标注框上边界纵坐标作为当前方法的结果返回
    } // 结束当前代码块

    public void setY(int y) { // 提供写入标注框上边界纵坐标的方法
        this.y = y; // 将标注框上边界纵坐标保存到标注框上边界纵坐标（y）
    } // 结束当前代码块

    public int getW() { // 提供读取标注框宽度的方法
        return w; // 把标注框宽度作为当前方法的结果返回
    } // 结束当前代码块

    public void setW(int w) { // 提供写入标注框宽度的方法
        this.w = w; // 将标注框宽度保存到标注框宽度（w）
    } // 结束当前代码块

    public int getH() { // 提供读取标注框高度的方法
        return h; // 把标注框高度作为当前方法的结果返回
    } // 结束当前代码块

    public void setH(int h) { // 提供写入标注框高度的方法
        this.h = h; // 将标注框高度保存到标注框高度（h）
    } // 结束当前代码块

    public String getLabel() { // 提供读取显示名称的方法
        return label; // 把显示名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setLabel(String label) { // 提供写入显示名称的方法
        this.label = label; // 将显示名称保存到显示名称（label）
    } // 结束当前代码块
} // 结束当前代码块
