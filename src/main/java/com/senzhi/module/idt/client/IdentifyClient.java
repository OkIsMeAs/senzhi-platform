package com.senzhi.module.idt.client;

/**
 * 智能识别统一出口（5.9 节）：一个接口、两个实现（模拟、远程）。
 * 其他模块只能注入本接口调用，不得自行发起模型请求或复制解析逻辑。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public interface IdentifyClient {

    /**
     * 执行一次识别。实现不得向外抛异常，失败一律通过返回值的 errorCode、errorMsg 表达。
     *
     * @param request 识别请求，taskType 与 md5 必填
     * @return 识别响应，errorCode 为空表示成功
     */
    IdentifyResponse recognize(IdentifyRequest request);
}
