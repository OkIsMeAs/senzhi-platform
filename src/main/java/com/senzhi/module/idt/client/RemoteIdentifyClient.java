package com.senzhi.module.idt.client;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.senzhi.common.JsonUtil;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;

/** M3 只向 DeepSeek 官方视觉接口发送识图请求。 */
@Component("identifyClient") // 将此类注册为 Spring 组件 ("identifyClient")
public class RemoteIdentifyClient implements IdentifyClient { // 封装 DeepSeek HTTP 调用，将远程响应或失败转成项目内部结果
    private static final Logger LOG = Logger.getLogger(RemoteIdentifyClient.class); // 将「Logger.getLogger(RemoteIdentifyClient.class)」保存到当前类的日志记录器（LOG）
    private static final String ENDPOINT = "https://api.deepseek.com/chat/completions"; // 将「"https://api.deepseek.com/chat/completions"」保存到DeepSeek 识图请求地址（ENDPOINT）
    private static final int MAX_RESPONSE_BYTES = 1024 * 1024; // 将「1024 * 1024」保存到允许读取的最大模型响应字节数（MAX_RESPONSE_BYTES）

    private final String apiKey; // 声明用于保存远程模型密钥的字段或局部变量 apiKey
    private final String referenceDir; // 声明用于保存个体参考图目录的字段或局部变量 referenceDir

    public RemoteIdentifyClient(@Value("${DEEPSEEK_API_KEY:}") String apiKey, // 构造远程客户端并注入模型密钥，默认空字符串
                                @Value("${M3_REFERENCE_DIR:}") String referenceDir) { // 注入参考图目录配置，未设置时使用空字符串
        this.apiKey = apiKey; // 将远程模型密钥保存到远程模型密钥（apiKey）
        this.referenceDir = referenceDir; // 将个体参考图目录保存到个体参考图目录（referenceDir）
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public IdentifyResponse recognize(IdentifyRequest request) { // 执行模型识别并返回统一格式的识别响应
        long begin = System.currentTimeMillis(); // 将「System.currentTimeMillis()」保存到本次处理计时起点（begin）
        IdentifyResponse response = doRecognize(request); // 将「doRecognize(request)」保存到识别或 HTTP 响应（response）
        response.setSource(IdtConst.SOURCE_REMOTE); // 把「IdtConst.SOURCE_REMOTE」写入 response 的识别结果来源
        response.setCostMs((int) (System.currentTimeMillis() - begin)); // 把「(int) (System.currentTimeMillis() - begin)」写入 response 的耗时（毫秒）
        return response; // 把识别或 HTTP 响应作为当前方法的结果返回
    } // 结束当前代码块

    private IdentifyResponse doRecognize(IdentifyRequest request) { // 检查识图请求、访问 DeepSeek 并解析响应
        IdentifyTaskType type = request == null ? null : IdentifyTaskType.of(request.getTaskType()); // 将「request == null ? null : IdentifyTaskType.of(request.getTaskType())」保存到type
        if (type == null || !type.isImage()) { // 任务类型未知或不是图片时进入拒绝分支
            return IdentifyResponse.fail(IdtErrorCode.TASK_TYPE_INVALID, "DeepSeek 识图接口只接受图片任务"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        if (apiKey == null || apiKey.trim().isEmpty()) { // 服务端密钥缺失或全是空白时直接返回配置提示
            return IdentifyResponse.fail(IdtErrorCode.MODEL_NOT_CONFIGURED, "请先在服务端配置 DeepSeek API Key"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        if (request.getFile() == null || !request.getFile().isFile()) { // 读取图片之前确认请求包含一个实际存在的文件
            return IdentifyResponse.fail(IdtErrorCode.FILE_REQUIRED, "待识别图片不存在"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        DeepSeekVision vision = new DeepSeekVision(type, request); // 将「new DeepSeekVision(type, request)」保存到vision
        byte[] body; // 声明用于保存请求体的字段或局部变量 body
        try { // 执行可能抛出异常的操作，交由后续分支处理
            body = vision.buildRequest(referenceDir); // 将「vision.buildRequest(referenceDir)」保存到请求体（body）
        } catch (IllegalArgumentException e) { // 捕获 IllegalArgumentException 并按下方逻辑处理
            return IdentifyResponse.fail(IdtErrorCode.MODEL_NOT_CONFIGURED, e.getMessage()); // 按指定错误码和提示生成失败响应并提前返回
        } catch (IOException e) { // 捕获 IOException 并按下方逻辑处理
            return IdentifyResponse.fail(IdtErrorCode.IMAGE_UNREADABLE, "无法读取原图或个体参考图"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        HttpURLConnection connection = null; // 将空值保存到connection
        try { // 执行可能抛出异常的操作，交由后续分支处理
            connection = openConnection(); // 将「openConnection()」保存到connection
            int timeout = request.getTimeoutMs() > 0 ? request.getTimeoutMs() : 45000; // 将「request.getTimeoutMs() > 0 ? request.getTimeoutMs() : 45000」保存到timeout
            connection.setConnectTimeout(Math.min(5000, timeout)); // 将 TCP 连接建立阶段限制在 5 秒以内，且不超过本次任务指定的超时
            connection.setReadTimeout(timeout); // 设置等待模型响应数据的超时上限，参数为 timeout
            connection.setInstanceFollowRedirects(false); // 设置是否允许自动跟随重定向，参数为 false
            connection.setRequestMethod("POST"); // 指定向模型接口发起的 HTTP 方法，参数为 "POST"
            connection.setDoOutput(true); // 允许连接写入 HTTP 请求体，参数为 true
            connection.setFixedLengthStreamingMode(body.length); // 声明待发送请求体的准确字节长度，参数为 body.length
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8"); // 写入 HTTP 请求头，参数为 "Content-Type", "application/json; charset=UTF-8"
            connection.setRequestProperty("Authorization", "Bearer " + apiKey.trim()); // 写入 HTTP 请求头，参数为 "Authorization", "Bearer " + apiKey.trim()
            try (OutputStream out = connection.getOutputStream()) { // 进入可能抛出异常的操作区，退出时自动关闭括号内声明的资源
                out.write(body); // 把组装好的 JSON 请求体写入 HTTP 连接的输出流
            } // 结束当前代码块
            int status = connection.getResponseCode(); // 读取远程响应的 HTTP 状态码，用来区分成功、限流或鉴权失败
            if (status != HttpURLConnection.HTTP_OK) { // 远程接口返回非 200 时走 HTTP 错误转换，不按成功响应解析
                return httpFailure(status); // 把「httpFailure(status)」作为当前方法的结果返回
            } // 结束当前代码块
            try (InputStream input = connection.getInputStream()) { // 进入可能抛出异常的操作区，退出时自动关闭括号内声明的资源
                ByteArrayOutputStream buffer = new ByteArrayOutputStream(); // 将「new ByteArrayOutputStream()」保存到buffer
                byte[] chunk = new byte[8192]; // 将「new byte[8192]」保存到chunk
                int n; // 声明用于保存n的字段或局部变量 n
                while ((n = input.read(chunk)) != -1) { // 在 「(n = input.read(chunk)) != -1」 成立期间重复执行
                    if (buffer.size() + n > MAX_RESPONSE_BYTES) { // 在扩充响应缓冲区前检查字节量上限，避免接收超大响应
                        return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "DeepSeek 响应过大"); // 按指定错误码和提示生成失败响应并提前返回
                    } // 结束当前代码块
                    buffer.write(chunk, 0, n); // 只追加本次读到的 n 个字节，避免写入缓冲区的残余内容
                } // 结束当前代码块
                return parse(vision, buffer.toString(StandardCharsets.UTF_8.name())); // 把「parse(vision, buffer.toString(StandardCharsets.UTF_8.name()))」作为当前方法的结果返回
            } // 结束当前代码块
        } catch (SocketTimeoutException e) { // 捕获 SocketTimeoutException 并按下方逻辑处理
            return IdentifyResponse.fail(IdtErrorCode.MODEL_TIMEOUT, "DeepSeek 识图请求超时"); // 按指定错误码和提示生成失败响应并提前返回
        } catch (IOException e) { // 捕获 IOException 并按下方逻辑处理
            LOG.warn("DeepSeek 请求失败 taskId=" + request.getTaskId() + " cause=" + e.getClass().getSimpleName()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "无法连接 DeepSeek，请稍后重新识别"); // 按指定错误码和提示生成失败响应并提前返回
        } finally { // 无论是否发生异常都执行此处的清理
            if (connection != null) { // 检查 「connection != null」，条件成立时进入分支
                connection.disconnect(); // 释放 HTTP 连接
            } // 结束当前代码块
        } // 结束当前代码块
    } // 结束当前代码块

    HttpURLConnection openConnection() throws IOException { // 创建远程 HTTP 连接；单元测试可以覆盖此方法并接入本机测试服务
        return (HttpURLConnection) new URL(ENDPOINT).openConnection(); // 把「(HttpURLConnection) new URL(ENDPOINT).openConnection()」作为当前方法的结果返回
    } // 结束当前代码块

    private IdentifyResponse httpFailure(int status) { // 将远程 HTTP 状态码转换为项目识图错误
        if (status == 401 || status == 403) { // 将远程认证失败或权限不足归入密钥配置类错误
            return IdentifyResponse.fail(IdtErrorCode.MODEL_NOT_CONFIGURED, "DeepSeek 鉴权失败，请检查服务端密钥和权限"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        if (status == 402) { // 处理远程服务返回的付款或余额异常
            return IdentifyResponse.fail(IdtErrorCode.MODEL_NOT_CONFIGURED, "DeepSeek 账户余额不足"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
        return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, status == 429 // 按指定错误码和提示生成失败响应并提前返回
                ? "DeepSeek 请求过于频繁，请稍后再试" : "DeepSeek 识图请求失败（HTTP " + status + "）"); // 条件成立时选用 「"DeepSeek 请求过于频繁，请稍后再试" : "DeepSeek 识图请求失败（HTTP " + status + "）")」
    } // 结束当前代码块

    private IdentifyResponse parse(DeepSeekVision vision, String text) { // 从模型接口的响应体中读取模型输出并转成识别结果
        try { // 执行可能抛出异常的操作，交由后续分支处理
            JsonNode root = JsonUtil.mapper().readTree(text); // 将「JsonUtil.mapper().readTree(text)」保存到root
            if (root == null || root.hasNonNull("error")) { // 检查 「root == null || root.hasNonNull("error")」，条件成立时进入分支
                return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "DeepSeek 未返回有效结果"); // 按指定错误码和提示生成失败响应并提前返回
            } // 结束当前代码块
            JsonNode choice = root.path("choices").path(0); // 从 JSON 读取 "choices" 到 choice，缺失字段由后续校验处理
            JsonNode content = choice.path("message").path("content"); // 从 JSON 读取 "message" 到 content，缺失字段由后续校验处理
            if (!"stop".equals(choice.path("finish_reason").asText()) || !content.isTextual()) { // 检查 「!"stop".equals(choice.path("finish_reason").asText()) || !content.isTextual()」，条件成立时进入分支
                return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "DeepSeek 未返回完整结果"); // 按指定错误码和提示生成失败响应并提前返回
            } // 结束当前代码块
            IdentifyResponse response = vision.parseResult(JsonUtil.mapper().readTree(content.textValue())); // 将「vision.parseResult(JsonUtil.mapper().readTree(content.textValue()))」保存到识别或 HTTP 响应（response）
            response.setModelName(DeepSeekVision.MODEL); // 把「DeepSeekVision.MODEL」写入 response 的模型名称
            return response; // 把识别或 HTTP 响应作为当前方法的结果返回
        } catch (IOException | IllegalArgumentException e) { // 捕获 IOException | IllegalArgumentException 并按下方逻辑处理
            return IdentifyResponse.fail(IdtErrorCode.MODEL_RESPONSE_INVALID, "DeepSeek 返回的识图数据格式无效"); // 按指定错误码和提示生成失败响应并提前返回
        } // 结束当前代码块
    } // 结束当前代码块
} // 结束当前代码块
