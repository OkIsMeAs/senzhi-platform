package com.senzhi.module.idt.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;

public class IdentifyTaskTypeTest { // 定义 IdentifyTaskTypeTest 测试类，验证对应 M3 组件的行为

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void taskTypeMapsToTableColumnsAndBack() { // 验证任务枚举与数据库列值可以双向转换
        for (IdentifyTaskType type : IdentifyTaskType.values()) { // 遍历「IdentifyTaskType.values()」，每次将当前元素交给 type
            assertEquals(type, IdentifyTaskType.of(type.name())); // 断言 type, IdentifyTaskType.of(type.name( 符合该测试的预期
        } // 结束当前代码块
        assertEquals(IdentifyTaskType.UAV_COUNT, IdentifyTaskType.of(IdtConst.MEDIA_IMAGE, IdtConst.SUB_DRONE_COUNT)); // 断言 IdentifyTaskType.UAV_COUNT, IdentifyTaskType.of(IdtConst.MEDIA_IMAGE, IdtConst.SUB_DRONE_COUNT 符合该测试的预期
        assertEquals(IdentifyTaskType.INDIVIDUAL_MATCH, // 断言 IdentifyTaskType.INDIVIDUAL_MATCH, 符合该测试的预期
                IdentifyTaskType.of(IdtConst.MEDIA_IMAGE, IdtConst.SUB_INDIVIDUAL)); // 调用 of，按输入编码查找对应识图类型
        assertEquals(IdentifyTaskType.AUDIO, IdentifyTaskType.of(IdtConst.MEDIA_AUDIO, IdtConst.SUB_ANIMAL)); // 断言 IdentifyTaskType.AUDIO, IdentifyTaskType.of(IdtConst.MEDIA_AUDIO, IdtConst.SUB_ANIMAL 符合该测试的预期
        assertEquals(null, IdentifyTaskType.of("VIDEO")); // 断言 null, IdentifyTaskType.of("VIDEO" 符合该测试的预期
        assertEquals(null, IdentifyTaskType.of((String) null)); // 断言 null, IdentifyTaskType.of((String) null 符合该测试的预期
        assertFalse(IdentifyTaskType.AUDIO.isImage()); // 断言 IdentifyTaskType.AUDIO.isImage( 符合该测试的预期
    } // 结束当前代码块
} // 结束当前代码块
