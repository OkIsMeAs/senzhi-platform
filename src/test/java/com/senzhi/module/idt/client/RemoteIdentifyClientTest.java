package com.senzhi.module.idt.client;

import static org.junit.Assert.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.file.Files;
import java.util.Base64;
import javax.imageio.ImageIO;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.senzhi.common.JsonUtil;
import com.senzhi.module.idt.constant.IdtErrorCode;
import com.sun.net.httpserver.HttpServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class RemoteIdentifyClientTest { // 定义 RemoteIdentifyClientTest 测试类，验证对应 M3 组件的行为
    @Rule public TemporaryFolder files = new TemporaryFolder(); // 将下方资源注册成 JUnit 规则，由测试框架管理生命周期 ();
    private HttpServer server; // 声明用于保存server的字段或局部变量 server
    private RemoteIdentifyClient client; // 声明用于保存client的字段或局部变量 client
    private final IdentifyRequest request = new IdentifyRequest(); // 将「new IdentifyRequest()」保存到当前请求（request）
    private File references; // 声明用于保存references的字段或局部变量 references
    private volatile String content; // 声明用于保存消息内容的字段或局部变量 content
    private volatile int status = 200; // 将200保存到处理状态（status）
    private volatile JsonNode received; // 声明用于保存received的字段或局部变量 received
    private volatile String authorization; // 声明用于保存authorization的字段或局部变量 authorization

    @Before // 每个测试用例执行前运行此初始化方法
    public void start() throws Exception { // 准备或清理本用例使用的临时资源
        references = files.newFolder("references"); // 将「files.newFolder("references")」保存到references
        File image = files.newFile("private-name.png"); // 将「files.newFile("private-name.png")」保存到image
        ImageIO.write(new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB), "png", image); // 生成 640×480 的 PNG 测试图片写入临时文件
        request.setFile(image); // 把image写入 request 的待处理文件
        request.setMimeType("image/png"); // 把「"image/png"」写入 request 的文件的 MIME 类型
        request.setTaskType("ANIMAL_IMAGE"); // 把「"ANIMAL_IMAGE"」写入 request 的识别任务类型编码
        request.setImageWidth(640); // 把640写入 request 的输入图宽度
        request.setImageHeight(480); // 把480写入 request 的输入图高度
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); // 将「HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)」保存到server
        server.createContext("/chat/completions", exchange -> { // 在本地测试服务上挂载模型请求路径，以拦截并检查客户端发出的请求
            authorization = exchange.getRequestHeaders().getFirst("Authorization"); // 将「exchange.getRequestHeaders().getFirst("Authorization")」保存到authorization
            received = JsonUtil.mapper().readTree(exchange.getRequestBody()); // 将「JsonUtil.mapper().readTree(exchange.getRequestBody())」保存到received
            ObjectNode root = JsonUtil.mapper().createObjectNode(); // 将「JsonUtil.mapper().createObjectNode()」保存到root
            root.putArray("choices").addObject().put("finish_reason", "stop") // 向 JSON 对象添加或设置字段 "choices").addObject().put("finish_reason", "stop"
                    .putObject("message").put("content", content); // 向 JSON 对象添加或设置字段 "message").put("content", content
            byte[] data = JsonUtil.mapper().writeValueAsBytes(root); // 将「JsonUtil.mapper().writeValueAsBytes(root)」保存到data
            exchange.sendResponseHeaders(status, data.length); // 让本地测试服务返回预设 HTTP 状态与实际响应体长度
            exchange.getResponseBody().write(data); // 把构造好的 JSON 字节写给本地测试客户端
            exchange.close(); // 调用 close 获取或更新当前处理所需的数据
        }); // 关闭回调体并结束外层方法调用
        server.start(); // 启动本地模拟 HTTP 服务
        client = new RemoteIdentifyClient("test-token", references.getPath()) { // 将「new RemoteIdentifyClient("test-token", references.getPath()) {」保存到client
            @Override // 标明该方法重写父类方法或实现接口方法
            HttpURLConnection openConnection() throws IOException { // 创建远程 HTTP 连接；单元测试可以覆盖此方法并接入本机测试服务
                return (HttpURLConnection) new URL("http://127.0.0.1:" + server.getAddress().getPort() // 把「(HttpURLConnection) new URL("http://127.0.0.1:" + server.getAddress().getPort()」作为当前方法的结果返回
                        + "/chat/completions").openConnection(); // 补充提示词或字符串的这一行内容
            } // 结束当前代码块
        }; // 结束当前代码块
    } // 结束当前代码块

    @After // 每个测试用例结束后运行此清理方法
    public void stop() { // 准备或清理本用例使用的临时资源
        if (server != null) { // 检查 「server != null」，条件成立时进入分支
            server.stop(0); // 立即关闭该测试创建的本地 HTTP 服务
        } // 结束当前代码块
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void sendsActualImageAndRanksReturnedCandidates() throws Exception { // 验证发送的是真实图片内容且候选按置信度排序
        content = "{\"candidates\":[{\"name\":\"甲\",\"score\":0.24}," // 将「"{\"candidates\":[{\"name\":\"甲\",\"score\":0.24},"」保存到消息内容（content）
                + "{\"name\":\"乙\",\"scientificName\":\"B\",\"score\":0.87,\"speciesId\":42}]}"; // 补充提示词或字符串的这一行内容
        IdentifyResponse result = client.recognize(request); // 将「client.recognize(request)」保存到处理结果（result）
        assertTrue(result.getErrorMsg(), result.isSuccess()); // 断言 result.getErrorMsg(), result.isSuccess( 符合该测试的预期
        assertEquals("REMOTE", result.getSource()); // 断言 "REMOTE", result.getSource( 符合该测试的预期
        assertEquals("deepseek-flash", received.path("model").asText()); // 断言 "deepseek-flash", received.path("model").asText( 符合该测试的预期
        assertEquals("Bearer test-token", authorization); // 断言 "Bearer test-token", authorization 符合该测试的预期
        String url = received.at("/messages/1/content/1/image_url/url").asText(); // 将「received.at("/messages/1/content/1/image_url/url").asText()」保存到url
        assertEquals("data:image/png;base64," + Base64.getEncoder().encodeToString( // 断言 "data:image/png;base64," + Base64.getEncoder().encodeToString( 符合该测试的预期
                Files.readAllBytes(request.getFile().toPath())), url); // 把文件内容读入字节数组，参数为 request.getFile().toPath())), url
        assertFalse(received.toString().contains(request.getFile().getName())); // 断言 received.toString().contains(request.getFile().getName( 符合该测试的预期
        IdentifyCandidate first = result.getCandidates().get(0); // 将「result.getCandidates().get(0)」保存到first
        assertEquals("乙", first.getName()); // 断言 "乙", first.getName( 符合该测试的预期
        assertEquals("B", first.getScientificName()); // 断言 "B", first.getScientificName( 符合该测试的预期
        assertEquals(1, first.getRank()); // 断言 1, first.getRank( 符合该测试的预期
        assertNull(first.getSpeciesId()); // 断言 first.getSpeciesId( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void validatesPlantResponses() { // 验证植物识图响应的结构和字段
        request.setTaskType("PLANT_IMAGE"); // 把「"PLANT_IMAGE"」写入 request 的识别任务类型编码
        content = "{\"candidates\":[{\"name\":\"银杏\",\"score\":0.92}]}"; // 将「"{\"candidates\":[{\"name\":\"银杏\",\"score\":0.92}]}"」保存到消息内容（content）
        assertTrue(client.recognize(request).isSuccess()); // 断言 client.recognize(request).isSuccess( 符合该测试的预期
        assertTrue(received.at("/messages/1/content/0/text").asText().contains("植物")); // 断言 received.at("/messages/1/content/0/text").asText().contains("植物" 符合该测试的预期
        for (String invalid : new String[] {"bad", "{}", "{\"candidates\":[{\"score\":0.4}]}", // 遍历「new String[] {"bad", "{}", "{\"candidates\":[{\"score\":0.4}]}"」，每次将当前元素交给 invalid
                "{\"candidates\":[{\"name\":\"银杏\",\"score\":5}]}"}) { // 补充提示词或字符串的这一行内容
            content = invalid; // 将invalid保存到消息内容（content）
            assertEquals("40013", client.recognize(request).getErrorCode()); // 断言 "40013", client.recognize(request).getErrorCode( 符合该测试的预期
        } // 结束当前代码块
        content = "{\"candidates\":[]}"; // 将「"{\"candidates\":[]}"」保存到消息内容（content）
        assertEquals("40015", client.recognize(request).getErrorCode()); // 断言 "40015", client.recognize(request).getErrorCode( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void countRequiresConsistentBoxesAndConvertsToPixels() { // 验证标注框数量校验及坐标换算
        request.setTaskType("UAV_COUNT"); // 把「"UAV_COUNT"」写入 request 的识别任务类型编码
        content = "{\"targetCount\":1,\"boxes\":[{\"x\":500,\"y\":250,\"w\":500,\"h\":250}]}"; // 将「"{\"targetCount\":1,\"boxes\":[{\"x\":500,\"y\":250,\"w\":500,\"h\":250}]}"」保存到消息内容（content）
        IdentifyResponse result = client.recognize(request); // 将「client.recognize(request)」保存到处理结果（result）
        assertEquals(Integer.valueOf(1), result.getTargetCount()); // 断言 Integer.valueOf(1), result.getTargetCount( 符合该测试的预期
        assertEquals(320, result.getBoxes().get(0).getX()); // 断言 320, result.getBoxes().get(0).getX( 符合该测试的预期
        assertEquals(120, result.getBoxes().get(0).getH()); // 断言 120, result.getBoxes().get(0).getH( 符合该测试的预期
        content = "{\"targetCount\":0,\"boxes\":[]}"; // 将「"{\"targetCount\":0,\"boxes\":[]}"」保存到消息内容（content）
        assertTrue(client.recognize(request).isSuccess()); // 断言 client.recognize(request).isSuccess( 符合该测试的预期
        for (String invalid : new String[] {"{}", "{\"targetCount\":1,\"boxes\":[]}", // 遍历「new String[] {"{}", "{\"targetCount\":1,\"boxes\":[]}"」，每次将当前元素交给 invalid
                "{\"targetCount\":1,\"boxes\":[{\"x\":500,\"y\":0,\"w\":501,\"h\":50}]}"}) { // 补充提示词或字符串的这一行内容
            content = invalid; // 将invalid保存到消息内容（content）
            assertEquals("40013", client.recognize(request).getErrorCode()); // 断言 "40013", client.recognize(request).getErrorCode( 符合该测试的预期
        } // 结束当前代码块
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void matchMustReferToAnActualReferencePhoto() throws Exception { // 验证模型返回的序号必须指向实际发送过的参考图
        request.setTaskType("INDIVIDUAL_MATCH"); // 把「"INDIVIDUAL_MATCH"」写入 request 的识别任务类型编码
        assertEquals("40014", client.recognize(request).getErrorCode()); // 断言 "40014", client.recognize(request).getErrorCode( 符合该测试的预期
        assertNull(received); // 断言 received 符合该测试的预期
        Files.copy(request.getFile().toPath(), new File(references, "鹿-203.png").toPath()); // 复制测试图片生成有已知个体编号的参考图
        content = "{\"candidates\":[{\"name\":\"梅花鹿\",\"referenceIndex\":1,\"score\":0.91}]}"; // 将「"{\"candidates\":[{\"name\":\"梅花鹿\",\"referenceIndex\":1,\"score\":0.91}]}"」保存到消息内容（content）
        assertEquals("鹿-203", client.recognize(request).getCandidates().get(0).getIndividualNo()); // 断言 "鹿-203", client.recognize(request).getCandidates().get(0).getIndividualNo( 符合该测试的预期
        assertFalse(received.toString().contains("鹿-203")); // 断言 received.toString().contains("鹿-203" 符合该测试的预期
        assertTrue(received.at("/messages/1/content/3/image_url/url").isTextual()); // 断言 received.at("/messages/1/content/3/image_url/url").isTextual( 符合该测试的预期
        content = content.replace("Index\":1", "Index\":2"); // 将「content.replace("Index\":1", "Index\":2")」保存到消息内容（content）
        assertEquals("40013", client.recognize(request).getErrorCode()); // 断言 "40013", client.recognize(request).getErrorCode( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void failuresNeverGenerateCandidatesOrExposeProviderMessages() { // 验证失败不会产生候选，也不会把远程服务原始消息返回给调用者
        assertEquals(String.valueOf(IdtErrorCode.MODEL_NOT_CONFIGURED), // 断言 String.valueOf(IdtErrorCode.MODEL_NOT_CONFIGURED), 符合该测试的预期
                new RemoteIdentifyClient("", "").recognize(request).getErrorCode()); // 在未配置密钥的客户端中发起识别，取得预期的错误码
        assertNull(received); // 断言 received 符合该测试的预期
        status = 401; // 将401保存到处理状态（status）
        content = "test-token"; // 将「"test-token"」保存到消息内容（content）
        IdentifyResponse result = client.recognize(request); // 将「client.recognize(request)」保存到处理结果（result）
        assertFalse(result.isSuccess()); // 断言 result.isSuccess( 符合该测试的预期
        assertTrue(result.getCandidates().isEmpty()); // 断言 result.getCandidates().isEmpty( 符合该测试的预期
        assertFalse(result.getErrorMsg().contains(content)); // 断言 result.getErrorMsg().contains(content 符合该测试的预期
        status = 503; // 将503保存到处理状态（status）
        assertEquals("40012", client.recognize(request).getErrorCode()); // 断言 "40012", client.recognize(request).getErrorCode( 符合该测试的预期
    } // 结束当前代码块
} // 结束当前代码块
