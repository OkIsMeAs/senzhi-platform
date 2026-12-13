package com.senzhi.module.idt.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

import com.senzhi.common.BusinessException;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;

/**
 * 调用模式路由与任务类型映射测试。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class RoutingIdentifyClientTest {

    private RoutingIdentifyClient routing;

    /** 只回报自己名字的假客户端，用来判断请求被路由到了哪一个。 */
    private static final class NamedClient implements IdentifyClient {

        private final String name;

        private NamedClient(String name) {
            this.name = name;
        }

        @Override
        public IdentifyResponse recognize(IdentifyRequest request) {
            IdentifyResponse response = new IdentifyResponse();
            response.setModelName(name);
            return response;
        }
    }

    @Before
    public void setUp() {
        routing = new RoutingIdentifyClient();
        routing.setClients(new NamedClient("mock"), new NamedClient("remote"));
    }

    private IdentifyRequest request(String callMode) {
        IdentifyRequest request = new IdentifyRequest();
        request.setCallMode(callMode);
        return request;
    }

    @Test
    public void configDecidesModeWhenRequestHasNone() {
        routing.setMode("mock");
        assertEquals(IdtConst.MODE_MOCK, routing.currentMode());
        assertEquals("mock", routing.recognize(request(null)).getModelName());
        routing.setMode(" Remote ");
        assertEquals(IdtConst.MODE_REMOTE, routing.currentMode());
        assertEquals("remote", routing.recognize(request(null)).getModelName());
    }

    @Test
    public void taskCallModeWinsOverConfig() {
        routing.setMode("remote");
        assertEquals("mock", routing.recognize(request(IdtConst.MODE_MOCK)).getModelName());
        routing.setMode("mock");
        assertEquals("remote", routing.recognize(request(IdtConst.MODE_REMOTE)).getModelName());
    }

    @Test
    public void illegalModeIsRejected() {
        routing.setMode("auto");
        IdentifyResponse response = routing.recognize(request(null));
        assertFalse(response.isSuccess());
        assertEquals(String.valueOf(IdtErrorCode.MODEL_NOT_CONFIGURED), response.getErrorCode());
        try {
            routing.currentMode();
            fail("非法配置应当抛出业务异常");
        } catch (BusinessException e) {
            assertEquals(IdtErrorCode.MODEL_NOT_CONFIGURED, e.getCode());
        }
    }

    @Test
    public void taskTypeMapsToTableColumnsAndBack() {
        for (IdentifyTaskType type : IdentifyTaskType.values()) {
            assertEquals(type, IdentifyTaskType.of(type.name()));
        }
        assertEquals(IdentifyTaskType.UAV_COUNT, IdentifyTaskType.of(IdtConst.MEDIA_IMAGE, IdtConst.SUB_DRONE_COUNT));
        assertEquals(IdentifyTaskType.INDIVIDUAL_MATCH,
                IdentifyTaskType.of(IdtConst.MEDIA_IMAGE, IdtConst.SUB_INDIVIDUAL));
        assertEquals(IdentifyTaskType.AUDIO, IdentifyTaskType.of(IdtConst.MEDIA_AUDIO, IdtConst.SUB_ANIMAL));
        assertEquals(null, IdentifyTaskType.of("VIDEO"));
        assertEquals(null, IdentifyTaskType.of((String) null));
        assertFalse(IdentifyTaskType.AUDIO.isImage());
    }
}
