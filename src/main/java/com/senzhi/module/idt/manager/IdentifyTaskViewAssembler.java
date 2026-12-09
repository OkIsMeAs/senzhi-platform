package com.senzhi.module.idt.manager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.senzhi.common.BusinessException;
import com.senzhi.module.idt.client.IdtSpeciesProvider;
import com.senzhi.module.idt.client.IdtSpeciesRef;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.vo.IdentifyCandidateVO;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.FileService;
import com.senzhi.module.sys.service.UserService;

/**
 * 识别任务展示信息装配：补原始文件名、提交人姓名、候选物种的学名。
 * 这两项来自 sys 模块，只能经 FileService、UserService 获取；文件或用户已被删除时对方会抛异常，
 * 页面仍应能打开，所以要在这里兜住。兜异常不能发生在 service.impl 的事务里（会把共用事务标记为回滚），
 * 因此单独放在 manager 包，由 Controller 在 Service 返回之后调用。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component
public class IdentifyTaskViewAssembler {

    private static final Logger LOG = Logger.getLogger(IdentifyTaskViewAssembler.class);
    private static final String UNKNOWN = "";

    @Autowired
    private FileService fileService;

    @Autowired
    private UserService userService;

    @Autowired
    private IdtSpeciesProvider speciesProvider;

    /**
     * 补全一批任务的文件名与提交人姓名，同一文件、同一用户只查一次。
     *
     * @param list 任务视图集合，可为空
     */
    public void fill(List<IdentifyTaskVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> fileNames = new HashMap<Long, String>();
        Map<Long, String> userNames = new HashMap<Long, String>();
        for (IdentifyTaskVO vo : list) {
            fillOne(vo, fileNames, userNames);
        }
    }

    /**
     * 补全任务详情及其同文件历史记录。
     *
     * @param vo 任务详情，可为空
     */
    public void fill(IdentifyTaskVO vo) {
        if (vo == null) {
            return;
        }
        Map<Long, String> fileNames = new HashMap<Long, String>();
        Map<Long, String> userNames = new HashMap<Long, String>();
        fillOne(vo, fileNames, userNames);
        fillScientificName(vo.getCandidates());
        if (vo.getHistory() != null) {
            for (IdentifyTaskVO item : vo.getHistory()) {
                fillOne(item, fileNames, userNames);
            }
        }
    }

    private void fillOne(IdentifyTaskVO vo, Map<Long, String> fileNames, Map<Long, String> userNames) {
        Long fileId = vo.getFileId();
        if (fileId != null) {
            if (!fileNames.containsKey(fileId)) {
                fileNames.put(fileId, loadFileName(fileId));
            }
            vo.setFileName(fileNames.get(fileId));
        }
        Long userId = vo.getSubmitterId();
        if (userId != null) {
            if (!userNames.containsKey(userId)) {
                userNames.put(userId, loadUserName(userId));
            }
            vo.setSubmitterName(userNames.get(userId));
        }
    }

    /** idt_result 只存中文名，学名按名称从候选物种池里补；池里找不到的保持为空。 */
    private void fillScientificName(List<IdentifyCandidateVO> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        Map<String, String> names = new HashMap<String, String>();
        collect(names, speciesProvider.listByCategory(IdtConst.CATEGORY_ANIMAL));
        collect(names, speciesProvider.listByCategory(IdtConst.CATEGORY_PLANT));
        for (IdentifyCandidateVO candidate : candidates) {
            if (candidate.getScientificName() == null && candidate.getName() != null) {
                candidate.setScientificName(names.get(candidate.getName()));
            }
        }
    }

    private void collect(Map<String, String> names, List<IdtSpeciesRef> refs) {
        if (refs == null) {
            return;
        }
        for (IdtSpeciesRef ref : refs) {
            if (ref.getName() != null && ref.getScientificName() != null) {
                names.put(ref.getName(), ref.getScientificName());
            }
        }
    }

    private String loadFileName(Long fileId) {
        try {
            FileInfo info = fileService.detail(fileId);
            return info == null || info.getOriginName() == null ? UNKNOWN : info.getOriginName();
        } catch (BusinessException e) {
            LOG.warn("识别任务引用的文件已不可用 fileId=" + fileId + " msg=" + e.getMessage());
            return UNKNOWN;
        }
    }

    private String loadUserName(Long userId) {
        try {
            SysUser user = userService.detail(userId);
            if (user == null) {
                return UNKNOWN;
            }
            String realName = user.getRealName();
            return realName == null || realName.length() == 0 ? user.getUsername() : realName;
        } catch (BusinessException e) {
            LOG.warn("识别任务的提交人已不可用 userId=" + userId + " msg=" + e.getMessage());
            return UNKNOWN;
        }
    }
}
