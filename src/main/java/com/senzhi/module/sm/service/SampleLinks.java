package com.senzhi.module.sm.service;

import com.senzhi.common.LoginUser;
import com.senzhi.common.BusinessException;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;

/**
 * M4 需要的上游服务。联调时由适配层调用 M2、M3、M7、M8、M9 的公开 Service。
 * 模块：sm，作者：M4，日期：2026-12-08。
 */
public interface SampleLinks {
    /** 报告尚未合并的跨模块依赖。 */
    static SampleLinks required(ObjectProvider<SampleLinks> provider) {
        SampleLinks service = provider.getIfAvailable();
        if (service == null) {
            throw new BusinessException(50003, "此操作需要组内服务完成联调");
        }
        return service;
    }

    /** 由 M2 检查关联物种是否有效。 */
    boolean speciesExists(Long speciesId);

    /** 由 M8 校验登录人能以该单位及作业区登记样本。 */
    void checkCollectionScope(LoginUser user, Long orgId, Long workareaId);

    /** 通过 M9 检查观察记录归属及可关联性。 */
    void checkObservation(LoginUser user, Long observationId, Long fileId);

    /** 调用 M3 IdentifyTaskService.create(AUDIO, fileId)。 */
    Long createAudioTask(LoginUser user, Long fileId);

    /** 从 M3 读取当前用户的任务状态及结果。 */
    Map<String, Object> audioTask(LoginUser user, Long taskId);

    /** 调用 M9 ObservationService.createFromAudio。 */
    Long saveAudioObservation(LoginUser user, Long taskId, String habitat, BigDecimal longitude,
                              BigDecimal latitude, String notes);

    /** 调用 M7 ExpertQuestionService.create，来源为 AUDIO。 */
    Long askAudioExpert(LoginUser user, Long taskId, String title, String content);

    /** 通过 M9 查询某任务关联且当前用户有权浏览的观察记录 ID。 */
    java.util.List<Long> observationsByTask(LoginUser user, Long taskId);
}
