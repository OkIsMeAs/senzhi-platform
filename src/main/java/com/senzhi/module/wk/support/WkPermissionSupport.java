package com.senzhi.module.wk.support;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.port.PermissionPort;

/**
 * M9 服务层数据权限校验：按标准 5.4/5.7 在写方法首行校验归属，不依赖前端隐藏按钮。
 * 判定口径：超级管理员直通；任务负责人 / 创建人 / 执行人本人可操作；单位管理员与平台管理员
 * 在受理范围内可管理；其余身份一律抛 NO_PERMISSION（10003）。
 * 模块：wk / obs　作者：M9　日期：2026-12-08
 */
@Service("wkPermissionSupport")
public class WkPermissionSupport {

    private static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_ORG_MANAGER = "ROLE_ORG_MANAGER";

    @Autowired
    private PermissionPort permissionPort;

    /** 是否具备管理身份（超管、平台管理员、单位管理员）。 */
    public boolean isManager(Long operatorId) {
        return hasAnyRole(operatorId, ROLE_SUPER_ADMIN, ROLE_ADMIN, ROLE_ORG_MANAGER);
    }

    /** 无条件断言，不满足直接抛无权限。 */
    public void require(boolean ok, String action) {
        if (!ok) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "无权" + action);
        }
    }

    /** 任务管理：超管、负责人、创建人、管理身份可操作。 */
    public void checkTaskManager(WkTask task, Long operatorId, String action) {
        require(task != null && operatorId != null && (isManager(operatorId)
                || operatorId.equals(task.getLeaderId()) || operatorId.equals(task.getCreateBy())), action);
    }

    /** 任务执行：超管、执行人、负责人、管理身份可操作。 */
    public void checkTaskExecutor(WkTask task, Long operatorId, String action) {
        require(task != null && operatorId != null && (isManager(operatorId)
                || operatorId.equals(task.getExecutorId()) || operatorId.equals(task.getLeaderId())), action);
    }

    /** 观察记录：超管、记录人、创建人、管理身份可操作。 */
    public void checkObservationWrite(ObsObservation observation, Long operatorId, String action) {
        require(observation != null && operatorId != null && (isManager(operatorId)
                || operatorId.equals(observation.getObserverId())
                || operatorId.equals(observation.getCreateBy())), action);
    }

    private boolean hasAnyRole(Long operatorId, String... roles) {
        if (operatorId == null) {
            return false;
        }
        List<String> codes = permissionPort.roleCodes(operatorId);
        if (codes == null) {
            return false;
        }
        for (String role : roles) {
            if (codes.contains(role)) {
                return true;
            }
        }
        return false;
    }
}
