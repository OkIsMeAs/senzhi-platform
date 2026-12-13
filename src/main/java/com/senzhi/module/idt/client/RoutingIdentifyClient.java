package com.senzhi.module.idt.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.senzhi.common.BusinessException;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;

/**
 * 识别出口的路由：按 model.mode（mock 或 remote）把请求交给两个实现之一。
 * 其他模块按类型注入 IdentifyClient 时得到的就是本类，无需关心当前模式。
 * 配置缺失时默认 mock；取值非法时不猜测、不降级，直接返回“未配置”失败。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Primary
@Component("identifyClient")
public class RoutingIdentifyClient implements IdentifyClient {

    @Value("${model.mode:mock}")
    private String mode;

    @Autowired
    @Qualifier("mockIdentifyClient")
    private IdentifyClient mockClient;

    @Autowired
    @Qualifier("remoteIdentifyClient")
    private IdentifyClient remoteClient;

    @Override
    public IdentifyResponse recognize(IdentifyRequest request) {
        String callMode = request == null || isBlank(request.getCallMode())
                ? resolveMode() : request.getCallMode();
        if (IdtConst.MODE_MOCK.equals(callMode)) {
            return mockClient.recognize(request);
        }
        if (IdtConst.MODE_REMOTE.equals(callMode)) {
            return remoteClient.recognize(request);
        }
        return IdentifyResponse.fail(IdtErrorCode.MODEL_NOT_CONFIGURED,
                "识别调用模式配置非法，model.mode 只能是 mock 或 remote");
    }

    /**
     * 当前配置的调用模式，建任务时写入 idt_task.call_mode。
     *
     * @return MOCK 或 REMOTE
     * @throws BusinessException model.mode 取值非法
     */
    public String currentMode() {
        String callMode = resolveMode();
        if (callMode == null) {
            throw new BusinessException(IdtErrorCode.MODEL_NOT_CONFIGURED,
                    "识别调用模式配置非法，请联系管理员检查 model.mode");
        }
        return callMode;
    }

    private String resolveMode() {
        String value = mode == null ? "" : mode.trim();
        if ("mock".equalsIgnoreCase(value)) {
            return IdtConst.MODE_MOCK;
        }
        if ("remote".equalsIgnoreCase(value)) {
            return IdtConst.MODE_REMOTE;
        }
        return null;
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }

    void setMode(String mode) {
        this.mode = mode;
    }

    void setClients(IdentifyClient mockClient, IdentifyClient remoteClient) {
        this.mockClient = mockClient;
        this.remoteClient = remoteClient;
    }
}
