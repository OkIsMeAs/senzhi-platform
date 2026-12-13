package com.senzhi.module.sm.service.impl;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.service.SpeciesService;
import com.senzhi.module.obs.util.ObsConstants;
import com.senzhi.module.sm.mapper.SampleMapper;
import com.senzhi.module.sm.pojo.Sample;
import com.senzhi.module.sm.query.SampleQuery;
import com.senzhi.module.sm.service.SampleLinks;
import com.senzhi.module.sm.service.SampleService;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** 样本登记、权限与统计。模块：sm，作者：M4，日期：2026-12-08。 */
@Service
public class SampleServiceImpl implements SampleService {
    private final SampleMapper mapper;
    private final FileService files;
    private final SpeciesService species;
    private final SampleLinks links;

    public SampleServiceImpl(SampleMapper mapper, FileService files, SpeciesService species,
                             SampleLinks links) {
        this.mapper = mapper;
        this.files = files;
        this.species = species;
        this.links = links;
    }

    /** 按物种、介质和单位查询当前用户可见的样本。 */
    public PageResult<Sample> page(SampleQuery query, LoginUser user) {
        restrict(query, user);
        long total = mapper.count(query);
        int last = (int) Math.min(Integer.MAX_VALUE / query.getPageSize(), (total + query.getPageSize() - 1) / query.getPageSize());
        query.setPageNum(Math.min(query.getPageNum(), Math.max(1, last)));
        List<Sample> rows = mapper.page(query);
        for (Sample row : rows) {
            setFileName(row);
        }
        return PageResult.of(query, total, rows);
    }

    /** 根据登录身份查看样本详情。 */
    public Sample detail(Long id, LoginUser user) {
        Sample sample = readable(id, user);
        setFileName(sample);
        return sample;
    }

    /** 登记当前用户已有的媒体，同一内容只保留一条样本。 */
    public Sample saveFromMedia(Sample input, LoginUser user) {
        if (input.getFileId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请上传或选择附件");
        }
        FileInfo file = files.detail(input.getFileId());
        if (!user.getId().equals(file.getUploaderId())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能登记自己的附件");
        }
        checkSpecies(input.getSpeciesId());
        links.resolveCollection(input, user);
        String ext = file.getExt().toLowerCase(Locale.ROOT);
        if (!ext.matches("jpg|jpeg|png|wav|mp3")) {
            throw new BusinessException(50001, "样本支持 JPG、PNG、WAV 和 MP3");
        }
        String mediaType = ext.equals("wav") || ext.equals("mp3") ? "AUDIO" : "IMAGE";
        input.setSampleNo("SM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 28));
        input.setCollectorId(user.getId());
        input.setMediaType(mediaType);
        input.setIdentifyStatus(input.getSpeciesId() == null ? "PENDING" : "IDENTIFIED");
        input.setDurationSec(null);
        if ("AUDIO".equals(mediaType) && "wav".equals(ext)) {
            input.setDurationSec(AudioServiceImpl.wavSeconds(files.loadPhysicalFile(file.getId())));
        }
        if (!"MOBILE".equals(input.getSource()) && !"TASK".equals(input.getSource())) {
            input.setSource("WEB");
        }
        List<Long> matchingFiles = files.checkAndLockContent(file);
        matchingFiles.remove(file.getId());
        mapper.insert(input);
        Sample saved = mapper.findByFile(file.getId());
        if (saved == null || !saved.getCollectorId().equals(user.getId())) {
            throw new BusinessException(50002, "附件已登记为其他用户的样本");
        }
        boolean created = input.getSampleNo().equals(saved.getSampleNo());
        if ((created || saved.isDeleted()) && !matchingFiles.isEmpty()
                && mapper.findByFileIds(matchingFiles) != null) {
            throw new BusinessException(50002, "相同内容的媒体已登记为样本");
        }
        if (saved.isDeleted()) {
            mapper.restore(saved.getId(), user.getId());
            saved = mapper.find(saved.getId());
        }
        if (created) {
            files.bind(file.getId(), "SAMPLE", saved.getId(), 0, user.getId());
        } else if (attachCollection(saved, input)) {
            saved = mapper.find(saved.getId());
        }
        saved.setFileName(file.getOriginName());
        return saved;
    }

    private boolean attachCollection(Sample saved, Sample input) {
        requireCompatibleScope(saved.getOrgId(), input.getOrgId());
        requireCompatibleScope(saved.getWorkareaId(), input.getWorkareaId());
        boolean added = (saved.getOrgId() == null && input.getOrgId() != null)
                || (saved.getWorkareaId() == null && input.getWorkareaId() != null)
                || (saved.getObservationId() == null && input.getObservationId() != null);
        if (added) {
            mapper.attachCollection(saved.getId(), input);
        }
        return added;
    }

    private static void requireCompatibleScope(Long saved, Long requested) {
        if (saved != null && requested != null && !saved.equals(requested)) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "样本已登记到其他单位或作业区");
        }
    }

    /** 关联或解除物种，修改后回到待审核。 */
    public void updateSpeciesLink(Long id, Long speciesId, LoginUser user) {
        writable(id, user);
        checkSpecies(speciesId);
        if (mapper.relate(id, speciesId, user.getId()) != 1) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "样本已经删除");
        }
    }

    /** 平台管理员审核待审样本。 */
    public void audit(Long id, String outcome, LoginUser user) {
        if (!SampleService.isAdmin(user)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "需要平台管理员权限");
        }
        if (!"APPROVED".equals(outcome) && !"REJECTED".equals(outcome)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择审核结论");
        }
        if (mapper.audit(id, outcome, user.getId()) != 1) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "样本已处理或已删除");
        }
    }

    /** 按样本权限逻辑删除；保留被观察记录引用的样本。 */
    public void remove(Long id, LoginUser user) {
        writable(id, user);
        if (mapper.remove(id, user.getId()) != 1) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "样本已被引用或已删除");
        }
    }

    /** 逐条处理本页选择项并报告失败原因。 */
    public Map<String, Object> batchRemove(List<Long> ids, LoginUser user) {
        if (ids.isEmpty() || ids.size() > 100) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择 1 至 100 条样本");
        }
        List<Map<String, Object>> failures = new ArrayList<Map<String, Object>>();
        int succeeded = 0;
        for (Long id : new LinkedHashSet<Long>(ids)) {
            try {
                remove(id, user);
                succeeded++;
            } catch (BusinessException e) {
                Map<String, Object> failure = new LinkedHashMap<String, Object>();
                failure.put("id", id);
                failure.put("reason", e.getMessage());
                failures.add(failure);
            }
        }
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("successCount", succeeded);
        result.put("failCount", failures.size());
        result.put("failItems", failures);
        return result;
    }

    /** 提供给物种详情的有效样本统计，空分类返回 0。 */
    public long countBySpecies(Long speciesId, String mediaType) {
        if (speciesId == null || !("IMAGE".equals(mediaType) || "AUDIO".equals(mediaType))) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "物种或介质参数无效");
        }
        return mapper.countBySpecies(speciesId, mediaType);
    }

    /** 按日期、物种与介质统计当前可见且通过审核的样本。 */
    public List<Map<String, Object>> statistics(SampleQuery query, Date start, Date end, LoginUser user) {
        if (start != null && end != null && !start.before(end)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "开始日期必须早于结束日期");
        }
        restrict(query, user);
        return mapper.statistics(query, start, end);
    }

    /** 为任务样本中心按 M9 返回的可见观察记录查样本。 */
    public List<Sample> listByTask(Long taskId, LoginUser user) {
        List<Long> observations = links.observationsByTask(user, taskId);
        if (observations.isEmpty()) {
            return Collections.emptyList();
        }
        SampleQuery query = new SampleQuery();
        restrict(query, user);
        List<Long> fileIds = files.listBoundFileIds(ObsConstants.BIZ_OBSERVATION_MEDIA, observations);
        return mapper.byObservation(observations, fileIds, query);
    }

    private void restrict(SampleQuery query, LoginUser user) {
        Long unit = "ROLE_ORG_MANAGER".equals(user.getActiveRole()) ? user.getOrgId() : null;
        query.restrictTo(user.getId(), unit, SampleService.isAdmin(user));
    }

    private Sample readable(Long id, LoginUser user) {
        Sample sample = mapper.find(id);
        if (sample == null || !(user.getId().equals(sample.getCollectorId()) || SampleService.isAdmin(user)
                || "ROLE_ORG_MANAGER".equals(user.getActiveRole()) && user.getOrgId() != null
                && user.getOrgId().equals(sample.getOrgId()))) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "样本不存在或不可见");
        }
        return sample;
    }

    private void writable(Long id, LoginUser user) {
        Sample sample = readable(id, user);
        if (!user.getId().equals(sample.getCollectorId()) && !SampleService.isAdmin(user)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "当前身份不能修改该样本");
        }
    }

    private void setFileName(Sample sample) {
        try {
            sample.setFileName(files.detail(sample.getFileId()).getOriginName());
        } catch (BusinessException e) {
            if (e.getCode() != ErrorCode.FILE_NOT_FOUND) {
                throw e;
            }
            sample.setFileName("附件已不可用");
        }
    }

    private void checkSpecies(Long speciesId) {
        if (speciesId != null) {
            try {
                species.detailPublished(speciesId);
            } catch (BusinessException ex) {
                if (ex.getCode() == KnErrorCode.SPECIES_NOT_FOUND) {
                    throw new BusinessException(ErrorCode.NOT_FOUND, "物种不存在或尚未发布");
                }
                throw ex;
            }
        }
    }

}
