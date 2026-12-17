package com.senzhi.module.idt.manager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.senzhi.common.BusinessException;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.FileService;
import com.senzhi.module.sys.service.UserService;

/**
 * 识别任务展示信息装配：补原始文件名、提交人姓名。
 * 这两项来自 sys 模块，只能经 FileService、UserService 获取；文件或用户已被删除时对方会抛异常，
 * 页面仍应能打开，所以要在这里兜住。兜异常不能发生在 service.impl 的事务里（会把共用事务标记为回滚），
 * 因此单独放在 manager 包，由 Controller 在 Service 返回之后调用。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component // 将此类注册为 Spring 组件
public class IdentifyTaskViewAssembler { // 为任务返回对象补全文件名、提交者和结果信息

    private static final Logger LOG = Logger.getLogger(IdentifyTaskViewAssembler.class); // 将「Logger.getLogger(IdentifyTaskViewAssembler.class)」保存到当前类的日志记录器（LOG）
    private static final String UNKNOWN = ""; // 将「""」保存到UNKNOWN

    @Autowired // 由 Spring 注入匹配的依赖
    private FileService fileService; // 声明用于保存共享文件服务的字段或局部变量 fileService

    @Autowired // 由 Spring 注入匹配的依赖
    private UserService userService; // 声明用于保存userService的字段或局部变量 userService

    /**
     * 补全一批任务的文件名与提交人姓名，同一文件、同一用户只查一次。
     *
     * @param list 任务视图集合，可为空
     */
    public void fill(List<IdentifyTaskVO> list) { // 补全部分任务展示字段
        if (list == null || list.isEmpty()) { // 检查 「list == null || list.isEmpty()」，条件成立时进入分支
            return; // 提前结束本方法
        } // 结束当前代码块
        Map<Long, String> fileNames = new HashMap<Long, String>(); // 将「new HashMap<Long, String>()」保存到fileNames
        Map<Long, String> userNames = new HashMap<Long, String>(); // 将「new HashMap<Long, String>()」保存到userNames
        for (IdentifyTaskVO vo : list) { // 遍历list，每次将当前元素交给 vo
            fillOne(vo, fileNames, userNames); // 填充单个任务的附件、提交者与结果摘要
        } // 结束当前代码块
    } // 结束当前代码块

    /**
     * 补全任务详情及其同文件历史记录。
     *
     * @param vo 任务详情，可为空
     */
    public void fill(IdentifyTaskVO vo) { // 补全部分任务展示字段
        if (vo == null) { // 检查 「vo == null」，条件成立时进入分支
            return; // 提前结束本方法
        } // 结束当前代码块
        Map<Long, String> fileNames = new HashMap<Long, String>(); // 将「new HashMap<Long, String>()」保存到fileNames
        Map<Long, String> userNames = new HashMap<Long, String>(); // 将「new HashMap<Long, String>()」保存到userNames
        fillOne(vo, fileNames, userNames); // 填充单个任务的附件、提交者与结果摘要
        if (vo.getHistory() != null) { // 检查 「vo.getHistory() != null」，条件成立时进入分支
            for (IdentifyTaskVO item : vo.getHistory()) { // 遍历同一输入文件的其他识别记录，每次将当前元素交给 item
                fillOne(item, fileNames, userNames); // 填充单个任务的附件、提交者与结果摘要
            } // 结束当前代码块
        } // 结束当前代码块
    } // 结束当前代码块

    private void fillOne(IdentifyTaskVO vo, Map<Long, String> fileNames, Map<Long, String> userNames) { // 填充单个任务的附件、提交者与结果摘要
        Long fileId = vo.getFileId(); // 将输入文件主键保存到输入文件主键（fileId）
        if (fileId != null) { // 检查 「fileId != null」，条件成立时进入分支
            if (!fileNames.containsKey(fileId)) { // 检查 「!fileNames.containsKey(fileId)」，条件成立时进入分支
                fileNames.put(fileId, loadFileName(fileId)); // 写入键值，参数为 fileId, loadFileName(fileId)
            } // 结束当前代码块
            vo.setFileName(fileNames.get(fileId)); // 把「fileNames.get(fileId)」写入 vo 的输入文件显示名称
        } // 结束当前代码块
        Long userId = vo.getSubmitterId(); // 将提交人主键保存到userId
        if (userId != null) { // 检查 「userId != null」，条件成立时进入分支
            if (!userNames.containsKey(userId)) { // 检查 「!userNames.containsKey(userId)」，条件成立时进入分支
                userNames.put(userId, loadUserName(userId)); // 写入键值，参数为 userId, loadUserName(userId)
            } // 结束当前代码块
            vo.setSubmitterName(userNames.get(userId)); // 把「userNames.get(userId)」写入 vo 的提交人显示名称
        } // 结束当前代码块
    } // 结束当前代码块

    private String loadFileName(Long fileId) { // 按文件主键查询原始文件名
        try { // 执行可能抛出异常的操作，交由后续分支处理
            FileInfo info = fileService.detail(fileId); // 将「fileService.detail(fileId)」保存到info
            return info == null || info.getOriginName() == null ? UNKNOWN : info.getOriginName(); // 把「info == null || info.getOriginName() == null ? UNKNOWN : info.getOriginName()」作为当前方法的结果返回
        } catch (BusinessException e) { // 捕获 BusinessException 并按下方逻辑处理
            LOG.warn("识别任务引用的文件已不可用 fileId=" + fileId + " msg=" + e.getMessage()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return UNKNOWN; // 把UNKNOWN作为当前方法的结果返回
        } // 结束当前代码块
    } // 结束当前代码块

    private String loadUserName(Long userId) { // 按用户主键查询界面显示名
        try { // 执行可能抛出异常的操作，交由后续分支处理
            SysUser user = userService.detail(userId); // 将「userService.detail(userId)」保存到user
            if (user == null) { // 检查 「user == null」，条件成立时进入分支
                return UNKNOWN; // 把UNKNOWN作为当前方法的结果返回
            } // 结束当前代码块
            String realName = user.getRealName(); // 将realName保存到realName
            return realName == null || realName.length() == 0 ? user.getUsername() : realName; // 把「realName == null || realName.length() == 0 ? user.getUsername() : realName」作为当前方法的结果返回
        } catch (BusinessException e) { // 捕获 BusinessException 并按下方逻辑处理
            LOG.warn("识别任务的提交人已不可用 userId=" + userId + " msg=" + e.getMessage()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return UNKNOWN; // 把UNKNOWN作为当前方法的结果返回
        } // 结束当前代码块
    } // 结束当前代码块
} // 结束当前代码块
