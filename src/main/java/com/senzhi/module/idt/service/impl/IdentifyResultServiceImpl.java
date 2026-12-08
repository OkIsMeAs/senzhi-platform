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
@Service("identifyResultService")
public class IdentifyResultServiceImpl implements IdentifyResultService {

    @Autowired
    private IdentifyResultMapper identifyResultMapper;

    @Autowired
    private IdentifyTaskMapper identifyTaskMapper;

    @Override
    public List<IdtResult> list(Long taskId, Long operatorId, boolean admin) {
        if (taskId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缺少任务编号");
        }
        IdtTask task = identifyTaskMapper.selectTaskById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "识别任务不存在或已删除");
        }
        if (!admin && !task.getSubmitterId().equals(operatorId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能查看本人的识别结果");
        }
        return listByTask(taskId);
    }

    @Override
    public List<IdtResult> listByTask(Long taskId) {
        if (taskId == null) {
            return new ArrayList<IdtResult>();
        }
        List<IdtResult> list = identifyResultMapper.listByTask(taskId);
        return list == null ? new ArrayList<IdtResult>() : list;
    }
}
