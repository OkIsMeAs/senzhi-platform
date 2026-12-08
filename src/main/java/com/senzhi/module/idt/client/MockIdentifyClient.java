package com.senzhi.module.idt.client;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.senzhi.common.ErrorCode;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;

/**
 * 模拟识别实现（model.mode=mock，默认）。规则见 5.9 节：按任务类型选候选池，
 * 以文件 MD5 对池大小取模得到起点，连续取 3 个候选，分值固定 0.95、0.82、0.61。
 * 结果只取决于任务类型与文件内容，与图片画面无关，可重复验证；来源一律标 SIMULATED。
 * 为演示异常场景，文件名含 sz-mock-timeout 时真实等待到超时，含 sz-mock-error 时直接返回失败。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component("mockIdentifyClient")
public class MockIdentifyClient implements IdentifyClient {

    /** 文件名含此标记时模拟超时。 */
    public static final String MARK_TIMEOUT = "sz-mock-timeout";
    /** 文件名含此标记时模拟调用失败。 */
    public static final String MARK_ERROR = "sz-mock-error";

    private static final Logger LOG = Logger.getLogger(MockIdentifyClient.class);
    private static final double[] SCORES = {0.95D, 0.82D, 0.61D};
    private static final Pattern MD5_PATTERN = Pattern.compile("[0-9a-fA-F]{32}");
    private static final int GRID = 3;
    private static final int[] GRID_STEPS = {1, 2, 4, 5, 7, 8};
    private static final int DEFAULT_SIDE = 1000;

    @Autowired
    private IdtSpeciesProvider speciesProvider;

    @Override
    public IdentifyResponse recognize(IdentifyRequest request) {
        long begin = System.currentTimeMillis();
        IdentifyResponse response = doRecognize(request);
        response.setSource(IdtConst.SOURCE_SIMULATED);
        response.setModelName(IdtConst.MODEL_NAME_MOCK);
        response.setCostMs((int) (System.currentTimeMillis() - begin));
        LOG.info("模拟识别完成 taskId=" + (request == null ? null : request.getTaskId())
                + " success=" + response.isSuccess() + " costMs=" + response.getCostMs());
        return response;
    }

    private IdentifyResponse doRecognize(IdentifyRequest request) {
        if (request == null) {
            return IdentifyResponse.fail(ErrorCode.PARAM_ERROR, "识别请求不能为空");
        }
        IdentifyTaskType type = IdentifyTaskType.of(request.getTaskType());
        if (type == null) {
            return IdentifyResponse.fail(IdtErrorCode.TASK_TYPE_INVALID, "不支持的识别任务类型");
        }
        String md5 = request.getMd5();
        if (md5 == null || !MD5_PATTERN.matcher(md5).matches()) {
            return IdentifyResponse.fail(ErrorCode.PARAM_ERROR, "文件摘要缺失，无法执行模拟识别");
        }
        String name = request.getOriginName() == null ? "" : request.getOriginName().toLowerCase();
        if (name.indexOf(MARK_TIMEOUT) >= 0) {
            return simulateTimeout(request);
        }
        if (name.indexOf(MARK_ERROR) >= 0) {
            return IdentifyResponse.fail(IdtErrorCode.MODEL_CALL_FAILED, "模拟接口返回失败（演示用样例）");
        }
        List<IdtSpeciesRef> pool = speciesProvider.listByCategory(type.getSpeciesCategory());
        if (pool == null || pool.isEmpty()) {
            return IdentifyResponse.fail(IdtErrorCode.CANDIDATE_POOL_EMPTY, "图鉴中暂无可用于识别的候选物种");
        }
        IdentifyResponse response = new IdentifyResponse();
        response.setCandidates(pickCandidates(type, md5, pool));
        if (type == IdentifyTaskType.UAV_COUNT) {
            String label = response.getCandidates().get(0).getName();
            List<IdentifyBox> boxes = buildBoxes(md5, request.getImageWidth(), request.getImageHeight(), label);
            response.setBoxes(boxes);
            response.setTargetCount(Integer.valueOf(boxes.size()));
        }
        return response;
    }

    /** 起点为 MD5 对池大小取模，依次取 3 个；池不足 3 个时有几个取几个。 */
    private List<IdentifyCandidate> pickCandidates(IdentifyTaskType type, String md5, List<IdtSpeciesRef> pool) {
        int size = pool.size();
        int start = new BigInteger(md5, 16).mod(BigInteger.valueOf(size)).intValue();
        List<IdentifyCandidate> candidates = new ArrayList<IdentifyCandidate>();
        for (int i = 0; i < SCORES.length && i < size; i++) {
            IdtSpeciesRef ref = pool.get((start + i) % size);
            IdentifyCandidate candidate = new IdentifyCandidate();
            candidate.setSpeciesId(ref.getSpeciesId());
            candidate.setName(ref.getName());
            candidate.setScientificName(ref.getScientificName());
            candidate.setScore(SCORES[i]);
            candidate.setRank(i + 1);
            if (type == IdentifyTaskType.INDIVIDUAL_MATCH) {
                int no = (byteAt(md5, i * 2) * 256 + byteAt(md5, i * 2 + 1)) % 10000;
                candidate.setIndividualNo(String.format("IND-%04d", Integer.valueOf(no)));
            }
            candidates.add(candidate);
        }
        return candidates;
    }

    /**
     * 生成 3—8 个互不重叠的矩形框：把图片划成 3×3 网格，按 MD5 决定占用哪些格子与框在格内的位置。
     */
    private List<IdentifyBox> buildBoxes(String md5, Integer imageWidth, Integer imageHeight, String label) {
        int width = imageWidth == null || imageWidth.intValue() <= 0 ? DEFAULT_SIDE : imageWidth.intValue();
        int height = imageHeight == null || imageHeight.intValue() <= 0 ? DEFAULT_SIDE : imageHeight.intValue();
        int cells = GRID * GRID;
        int count = 3 + byteAt(md5, 0) % 6;
        int offset = byteAt(md5, 1) % cells;
        int step = GRID_STEPS[byteAt(md5, 2) % GRID_STEPS.length];
        int cellW = width / GRID;
        int cellH = height / GRID;
        List<IdentifyBox> boxes = new ArrayList<IdentifyBox>();
        for (int k = 0; k < count; k++) {
            int cell = (offset + k * step) % cells;
            int w = Math.max(1, cellW * (40 + byteAt(md5, 3 + k) % 30) / 100);
            int h = Math.max(1, cellH * (40 + byteAt(md5, 4 + k) % 30) / 100);
            int x = (cell % GRID) * cellW + (cellW - w) * (byteAt(md5, 5 + k) % 100) / 100;
            int y = (cell / GRID) * cellH + (cellH - h) * (byteAt(md5, 6 + k) % 100) / 100;
            boxes.add(new IdentifyBox(x, y, w, h, label));
        }
        return boxes;
    }

    private IdentifyResponse simulateTimeout(IdentifyRequest request) {
        long wait = request.getTimeoutMs() > 0 ? request.getTimeoutMs() + 2000L : 10000L;
        try {
            Thread.sleep(wait);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.info("模拟超时被调用方中断 taskId=" + request.getTaskId());
        }
        return IdentifyResponse.fail(IdtErrorCode.MODEL_TIMEOUT, "模拟接口超时（演示用样例）");
    }

    /** 取 MD5 第 index 个字节（0—255），下标循环使用。 */
    private int byteAt(String md5, int index) {
        int pos = (index % 16) * 2;
        return Integer.parseInt(md5.substring(pos, pos + 2), 16);
    }

    void setSpeciesProvider(IdtSpeciesProvider speciesProvider) {
        this.speciesProvider = speciesProvider;
    }
}
