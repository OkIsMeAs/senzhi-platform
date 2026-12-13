package com.senzhi.module.idt.client;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.senzhi.common.JsonUtil;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;

/**
 * 远程识别实现（model.mode=remote）：POST JSON 到 model.endpoint，请求头带 X-Api-Key。
 * 超时、非 200、解析失败一律返回失败并附响应摘要，不降级为成功（5.9 节）。
 * 地址与密钥只从服务端配置读取，不写日志、不进响应。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component("remoteIdentifyClient")
public class RemoteIdentifyClient implements IdentifyClient {

    private static final Logger LOG = Logger.getLogger(RemoteIdentifyClient.class);
    private static final int DEFAULT_TIMEOUT_MS = 8000;
    private static final int CONNECT_TIMEOUT_MS = 3000;
    private static final int DIGEST_LENGTH = 200;

    @Value("${model.endpoint:}")
    private String endpoint;

    @Value("${model.appKey:}")
    private String appKey;

    @Override
    public IdentifyResponse recognize(IdentifyRequest request) {
        long begin = System.currentTimeMillis();
        IdentifyResponse response = doRecognize(request);
        response.setSource(IdtConst.SOURCE_REMOTE);
        response.setCostMs((int) (System.currentTimeMillis() - begin));
        LOG.info("远程识别完成 taskId=" + (request == null ? null : request.getTaskId())
                + " success=" + response.isSuccess() + " costMs=" + response.getCostMs());
        return response;
    }

    private IdentifyResponse doRecognize(IdentifyRequest request) {
        if (isBlank(endpoint)) {
            return IdentifyResponse.fail(IdtErrorCode.MODEL_NOT_CONFIGURED, "未配置远程模型地址（model.endpoint）");
        }
        if (request == null || request.getFile() == null || !request.getFile().exists()) {
            return IdentifyResponse.fail(IdtErrorCode.FILE_REQUIRED, "待识别文件不存在，无法调用远程模型");
        }
        int timeout = request.getTimeoutMs() > 0 ? request.getTimeoutMs() : DEFAULT_TIMEOUT_MS;
        HttpURLConnection connection = null;
        try {
            byte[] body = buildBody(request).getBytes("UTF-8");
            connection = (HttpURLConnection) new URL(endpoint.trim()).openConnection();
            connection.setConnectTimeout(Math.min(CONNECT_TIMEOUT_MS, timeout));
            connection.setReadTimeout(timeout);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            if (!isBlank(appKey)) {
                connection.setRequestProperty("X-Api-Key", appKey.trim());
            }
            OutputStream out = connection.getOutputStream();
            try {
                out.write(body);
            } finally {
                out.close();
            }
            int status = connection.getResponseCode();
            String text = readText(status == HttpURLConnection.HTTP_OK
                    ? connection.getInputStream() : connection.getErrorStream());
            if (status != HttpURLConnection.HTTP_OK) {
                return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED,
                        "远程模型返回 HTTP " + status + "，响应摘要：" + digest(text));
            }
            return parse(text, IdentifyTaskType.of(request.getTaskType()));
        } catch (SocketTimeoutException e) {
            LOG.warn("远程模型超时 taskId=" + request.getTaskId() + "：" + e.getMessage());
            return IdentifyResponse.fail(IdtErrorCode.MODEL_TIMEOUT, "远程模型调用超时（超过 " + timeout + " 毫秒）");
        } catch (IOException e) {
            LOG.warn("远程模型不可达 taskId=" + request.getTaskId(), e);
            return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED,
                    "远程模型不可达：" + e.getClass().getSimpleName());
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String buildBody(IdentifyRequest request) throws IOException {
        ObjectNode node = JsonUtil.mapper().createObjectNode();
        node.put("taskId", request.getTaskId());
        node.put("taskType", request.getTaskType());
        node.put("fileName", request.getOriginName());
        node.put("md5", request.getMd5());
        node.put("contentBase64", Base64.getEncoder().encodeToString(Files.readAllBytes(request.getFile().toPath())));
        return node.toString();
    }

    /** 解析统一返回结构；非计数任务必须至少有一个候选，分值必须落在 0—1。 */
    private IdentifyResponse parse(String text, IdentifyTaskType type) {
        JsonNode root;
        try {
            root = JsonUtil.mapper().readTree(text);
        } catch (IOException e) {
            LOG.warn("远程模型响应不是合法 JSON：" + digest(text));
            return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "远程模型响应无法解析，响应摘要：" + digest(text));
        }
        if (root == null || !root.isObject()) {
            return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "远程模型响应无法解析，响应摘要：" + digest(text));
        }
        IdentifyResponse response = new IdentifyResponse();
        List<IdentifyCandidate> candidates = new ArrayList<IdentifyCandidate>();
        JsonNode array = root.get("candidates");
        if (array != null && array.isArray()) {
            for (int i = 0; i < array.size(); i++) {
                JsonNode item = array.get(i);
                double score = item.path("score").asDouble(-1D);
                if (score < 0D || score > 1D) {
                    return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "远程模型返回的置信度不在 0—1 范围内");
                }
                IdentifyCandidate candidate = new IdentifyCandidate();
                candidate.setSpeciesId(item.hasNonNull("speciesId") ? Long.valueOf(item.get("speciesId").asLong()) : null);
                candidate.setName(textOf(item, "name"));
                candidate.setScientificName(textOf(item, "scientificName"));
                candidate.setIndividualNo(textOf(item, "individualNo"));
                candidate.setScore(score);
                candidate.setRank(item.path("rank").asInt(i + 1));
                candidates.add(candidate);
            }
        }
        if (candidates.isEmpty() && type != IdentifyTaskType.UAV_COUNT) {
            return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "远程模型未返回任何候选结果");
        }
        response.setCandidates(candidates);
        if (root.hasNonNull("targetCount")) {
            response.setTargetCount(Integer.valueOf(root.get("targetCount").asInt()));
        }
        response.setBoxes(parseBoxes(root.get("boxes")));
        response.setModelName(textOf(root, "modelName"));
        return response;
    }

    private List<IdentifyBox> parseBoxes(JsonNode array) {
        List<IdentifyBox> boxes = new ArrayList<IdentifyBox>();
        if (array == null || !array.isArray()) {
            return boxes;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonNode item = array.get(i);
            boxes.add(new IdentifyBox(item.path("x").asInt(), item.path("y").asInt(),
                    item.path("w").asInt(), item.path("h").asInt(), textOf(item, "label")));
        }
        return boxes;
    }

    private String textOf(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }

    private String readText(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int len;
            while ((len = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, len);
            }
            return new String(buffer.toByteArray(), "UTF-8");
        } finally {
            in.close();
        }
    }

    private String digest(String text) {
        if (text == null || text.length() == 0) {
            return "（空）";
        }
        String flat = text.replaceAll("\\s+", " ").trim();
        return flat.length() <= DIGEST_LENGTH ? flat : flat.substring(0, DIGEST_LENGTH) + "…";
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }

    void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    void setAppKey(String appKey) {
        this.appKey = appKey;
    }
}
