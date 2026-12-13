package com.senzhi.module.sm.service.impl;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.module.geo.pojo.Workarea;
import com.senzhi.module.geo.service.GeoService;
import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.obs.service.ObservationService;
import com.senzhi.module.obs.util.ObsConstants;
import com.senzhi.module.org.service.M8Actor;
import com.senzhi.module.org.service.OrgService;
import com.senzhi.module.sm.pojo.Sample;
import com.senzhi.module.sm.service.SampleLinks;
import com.senzhi.module.sys.service.FileService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通过各模块的 Service 核对来源及权限。 */
@Service
public class SampleLinksImpl implements SampleLinks {
    private final OrgService orgs;
    private final GeoService geo;
    private final ObservationService observations;
    private final FileService files;

    public SampleLinksImpl(OrgService orgs, GeoService geo, ObservationService observations, FileService files) {
        this.orgs = orgs;
        this.geo = geo;
        this.observations = observations;
        this.files = files;
    }

    @Override
    public void resolveCollection(Sample sample, LoginUser user) {
        if (sample.getOrgId() == null && sample.getWorkareaId() == null && sample.getObservationId() == null) {
            return;
        }
        M8Actor actor = M8Actor.fromActiveRole(user);
        if (sample.getObservationId() != null) {
            applyObservation(sample, user, actor);
        }
        if (sample.getWorkareaId() != null) {
            Workarea area = geo.findWorkarea(sample.getWorkareaId(), actor);
            if (!"ACTIVE".equals(area.getStatus())) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "作业区尚未启用或已停用");
            }
            requireMatch(sample.getOrgId(), area.getOrgId(), "作业区不属于所选单位");
            sample.setOrgId(area.getOrgId());
        }
        if (sample.getOrgId() != null && !"ENABLED".equals(orgs.findOrganization(sample.getOrgId(), actor).getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "所选单位已停用");
        }
    }

    private void applyObservation(Sample sample, LoginUser user, M8Actor actor) {
        Long observationId = sample.getObservationId();
        ObsObservation observation = observations.detail(observationId);
        if (!canUse(observation, user, actor, managedOrgs(actor))) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "无权关联该观察记录");
        }
        if (!files.listBoundFileIds(ObsConstants.BIZ_OBSERVATION_MEDIA, Collections.singletonList(observationId))
                .contains(sample.getFileId())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择已绑定到该观察记录的附件");
        }
        requireMatch(sample.getOrgId(), observation.getOrgId(), "所选单位与观察记录不一致");
        requireMatch(sample.getWorkareaId(), observation.getWorkareaId(), "所选作业区与观察记录不一致");
        sample.setOrgId(observation.getOrgId());
        sample.setWorkareaId(observation.getWorkareaId());
        if (sample.getObserveTime() == null) {
            sample.setObserveTime(observation.getObserveTime());
        }
        if (observation.getTaskId() != null) {
            sample.setSource("TASK");
        }
    }

    @Override
    public List<Long> observationsByTask(LoginUser user, Long taskId) {
        M8Actor actor = M8Actor.fromActiveRole(user);
        List<Long> allowedOrgs = managedOrgs(actor);
        List<Long> ids = new ArrayList<>();
        for (ObsObservation observation : observations.listByTask(taskId)) {
            if (canUse(observation, user, actor, allowedOrgs)) {
                ids.add(observation.getId());
            }
        }
        return ids;
    }

    private List<Long> managedOrgs(M8Actor actor) {
        return actor.hasRole("ROLE_ORG_MANAGER") ? orgs.listScopedOrgIds(actor, true) : Collections.emptyList();
    }

    private static boolean canUse(ObsObservation observation, LoginUser user, M8Actor actor, List<Long> allowedOrgs) {
        return actor.isGlobal() || user.getId().equals(observation.getObserverId())
                || user.getId().equals(observation.getCreateBy()) || allowedOrgs.contains(observation.getOrgId());
    }

    private static void requireMatch(Long requested, Long actual, String message) {
        if (requested != null && !requested.equals(actual)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, message);
        }
    }
}
