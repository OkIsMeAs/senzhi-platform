package com.senzhi.module.idt.manager;

import static org.junit.Assert.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.idt.controller.IdentifyTaskController;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.service.impl.IdentifyTaskServiceImpl;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.idt.vo.IdtBatchResult;

public class IdentifyTaskManagementTest { // 定义 IdentifyTaskManagementTest 测试类，验证对应 M3 组件的行为
    private MockHttpSession session(String role) { // 创建携带指定角色的模拟 HTTP 会话
        MockHttpSession session = new MockHttpSession(); // 将「new MockHttpSession()」保存到登录会话（session）
        LoginUser user = new LoginUser(); // 将「new LoginUser()」保存到user
        user.setRoleCodes(Collections.singletonList(role)); // 把「Collections.singletonList(role)」写入 user 的roleCodes
        user.setId(8L); // 把8L写入 user 的记录主键
        session.setAttribute(SessionKeys.LOGIN_USER, user); // 把「SessionKeys.LOGIN_USER, user」写入 session 的attribute
        return session; // 把登录会话作为当前方法的结果返回
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void onlyFailedTasksAreRetriedOnceEach() { // 验证仅失败任务被逐条重新提交
        final List<Long> submitted = new ArrayList<Long>(); // 将「new ArrayList<Long>()」保存到submitted
        IdentifyTaskController controller = new IdentifyTaskController(); // 将「new IdentifyTaskController()」保存到controller
        ReflectionTestUtils.setField(controller, "identifyTaskService", new IdentifyTaskServiceImpl() { // 通过反射给被测对象注入测试依赖或配置，参数为 controller, "identifyTaskService", new IdentifyTaskServiceImpl(
            public IdtTask getTask(Long id) { // 提供读取当前识别任务的方法
                if (id == 4L) { return null; } // 检查 「id == 4L」，条件成立时进入分支
                IdtTask task = new IdtTask(); // 将「new IdtTask()」保存到当前识别任务（task）
                task.setStatus(id == 1L ? "SUCCESS" : id == 2L ? "PROCESSING" : "FAILED"); // 把「id == 1L ? "SUCCESS" : id == 2L ? "PROCESSING" : "FAILED"」写入 task 的处理状态
                return task; // 把当前识别任务作为当前方法的结果返回
            } // 结束当前代码块
            public IdtTask submitRetry(Long id, Long operator, boolean admin, String client) { // 校验原任务后重用原文件提交新任务
                assertTrue(admin); // 断言 admin 符合该测试的预期
                assertEquals(Long.valueOf(8), operator); // 断言 Long.valueOf(8), operator 符合该测试的预期
                if (id == 5L) { throw new BusinessException("文件不可用"); } // 检查 「id == 5L) { throw new BusinessException("文件不可用"」，条件成立时进入分支
                submitted.add(id); // 向集合追加元素，参数为 id
                return new IdtTask(); // 把「new IdtTask()」作为当前方法的结果返回
            } // 结束当前代码块
        }); // 关闭回调体并结束外层方法调用
        IdtBatchResult result = controller.batchRetry(new Long[]{1L, 2L, 3L, 4L, 5L, 3L}, // 将「controller.batchRetry(new Long[]{1L, 2L, 3L, 4L, 5L, 3L},」保存到处理结果（result）
                session("ROLE_ADMIN")).getData(); // 传入管理员会话并取出批量重试响应的数据部分
        assertEquals(Collections.singletonList(3L), submitted); // 断言 Collections.singletonList(3L), submitted 符合该测试的预期
        assertEquals(1, result.getSuccessCount()); // 断言 1, result.getSuccessCount( 符合该测试的预期
        assertEquals(4, result.getFailCount()); // 断言 4, result.getFailCount( 符合该测试的预期
        assertEquals("文件不可用", result.getFailList().get(3).getReason()); // 断言 "文件不可用", result.getFailList().get(3).getReason( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void rejectsNonAdminBeforeReadingTasks() { // 验证非管理员在读取管理数据前就被拒绝
        try { // 执行可能抛出异常的操作，交由后续分支处理
            new IdentifyTaskController().batchRetry(new Long[]{3L}, session("ROLE_USER")); // 以普通用户身份尝试批量重试，验证该入口会拒绝越权
            fail("应拒绝普通用户批量重试"); // 记录任务失败原因与耗时
        } catch (BusinessException ex) { // 捕获 BusinessException 并按下方逻辑处理
            assertEquals(ErrorCode.NO_PERMISSION, ex.getCode()); // 断言 ErrorCode.NO_PERMISSION, ex.getCode( 符合该测试的预期
        } // 结束当前代码块
        try { // 执行可能抛出异常的操作，交由后续分支处理
            new IdentifyTaskServiceImpl().statistics(new IdentifyTaskQuery(), 8L, false); // 以普通用户权限调用任务统计，验证在访问数据前就拒绝请求
            fail("应拒绝普通用户读取全站统计"); // 记录任务失败原因与耗时
        } catch (BusinessException ex) { // 捕获 BusinessException 并按下方逻辑处理
            assertEquals(ErrorCode.NO_PERMISSION, ex.getCode()); // 断言 ErrorCode.NO_PERMISSION, ex.getCode( 符合该测试的预期
        } // 结束当前代码块
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void csvPreservesUnicodeAndQuotesAndEscapesFormulas() { // 验证 CSV 保留 Unicode、正确转义引号并防止公式解析
        StringWriter output = new StringWriter(); // 将「new StringWriter()」保存到output
        IdentifyTaskVO task = new IdentifyTaskVO(); // 将「new IdentifyTaskVO()」保存到当前识别任务（task）
        task.setFileName(" =1+1.jpg"); // 把「" =1+1.jpg"」写入 task 的输入文件显示名称
        task.setTopSpeciesName("赤狐,\"候选\""); // 把「"赤狐,\"候选\""」写入 task 的首选候选的中文名
        new IdentifyTaskCsv(new PrintWriter(output)).write(task); // 把测试任务写入内存中的 CSV，供下面核对导出内容
        String csv = output.toString(); // 将「output.toString()」保存到csv
        assertTrue(csv.startsWith("\uFEFF")); // 断言 csv.startsWith("\uFEFF" 符合该测试的预期
        assertTrue(csv.contains("\"' =1+1.jpg\"")); // 断言 csv.contains("\"' =1+1.jpg\"" 符合该测试的预期
        assertTrue(csv.contains("\"赤狐,\"\"候选\"\"\"")); // 断言 csv.contains("\"赤狐,\"\"候选\"\"\"" 符合该测试的预期
    } // 结束当前代码块
} // 结束当前代码块
