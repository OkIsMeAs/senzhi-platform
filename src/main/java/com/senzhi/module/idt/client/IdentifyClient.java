package com.senzhi.module.idt.client;

/**
 * 远程图像识别调用入口。
 * 其他模块只能注入本接口调用，不得自行发起模型请求或复制解析逻辑。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public interface IdentifyClient { // 声明接口 IdentifyClient，规定调用方可使用的操作

    /**
     * 执行一次识别。实现不得向外抛异常，失败一律通过返回值的 errorCode、errorMsg 表达。
     *
     * @param request 识别请求，包含任务类型与原图
     * @return 识别响应，errorCode 为空表示成功
     */
    IdentifyResponse recognize(IdentifyRequest request); // 执行模型识别并返回统一格式的识别响应
} // 结束当前代码块
