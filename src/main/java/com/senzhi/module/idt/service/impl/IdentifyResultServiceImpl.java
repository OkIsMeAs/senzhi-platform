package com.senzhi.module.idt.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.idt.mapper.IdentifyResultMapper;
import com.senzhi.module.idt.mapper.IdentifyTaskMapper;
import com.senzhi.module.idt.pojo.IdtResult;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.service.IdentifyResultService;

/**
 * 识别结果只读服务实现。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Service("identifyResultService") // 将此业务服务注册到 Spring 容器 ("identifyResultService")
public class IdentifyResultServiceImpl implements IdentifyResultService { // 在受控权限下读取任务候选结果

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyResultMapper identifyResultMapper; // 声明用于保存identifyResultMapper的字段或局部变量 identifyResultMapper

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyTaskMapper identifyTaskMapper; // 声明用于保存identifyTaskMapper的字段或局部变量 identifyTaskMapper

    @Override // 标明该方法重写父类方法或实现接口方法
    public List<IdtResult> list(Long taskId, Long operatorId, boolean admin) { // 在权限范围内查询任务的候选结果
        if (taskId == null) { // 检查 「taskId == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少任务编号"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdtTask task = identifyTaskMapper.selectTaskById(taskId); // 将「identifyTaskMapper.selectTaskById(taskId)」保存到当前识别任务（task）
        if (task == null) { // 检查 「task == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NOT_FOUND, "识别任务不存在或已删除"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        if (!admin && !task.getSubmitterId().equals(operatorId)) { // 检查 「!admin && !task.getSubmitterId().equals(operatorId)」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能查看本人的识别结果"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return listByTask(taskId); // 把「listByTask(taskId)」作为当前方法的结果返回
    } // 结束当前代码块

    @Override // 标明该方法重写父类方法或实现接口方法
    public List<IdtResult> listByTask(Long taskId) { // 按任务主键查询全部候选结果
        if (taskId == null) { // 检查 「taskId == null」，条件成立时进入分支
            return new ArrayList<IdtResult>(); // 把「new ArrayList<IdtResult>()」作为当前方法的结果返回
        } // 结束当前代码块
        List<IdtResult> list = identifyResultMapper.listByTask(taskId); // 将「identifyResultMapper.listByTask(taskId)」保存到list
        return list == null ? new ArrayList<IdtResult>() : list; // 把「list == null ? new ArrayList<IdtResult>() : list」作为当前方法的结果返回
    } // 结束当前代码块
} // 结束当前代码块
