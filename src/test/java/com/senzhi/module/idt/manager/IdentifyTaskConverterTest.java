package com.senzhi.module.idt.manager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import com.senzhi.module.idt.client.IdentifyBox;
import com.senzhi.module.idt.client.IdentifyCandidate;
import com.senzhi.module.idt.client.IdentifyResponse;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.pojo.IdtResult;
import com.senzhi.module.idt.vo.IdentifyCandidateVO;
import com.senzhi.module.idt.vo.IdentifyTaskVO;

/**
 * 结果转换测试：模型响应落成结果行、候选汇总、标注解析、快照。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskConverterTest {

    private IdentifyCandidate candidate(String name, double score, int rank) {
        IdentifyCandidate candidate = new IdentifyCandidate();
        candidate.setName(name);
        candidate.setScore(score);
        candidate.setRank(rank);
        return candidate;
    }

    @Test
    public void rowsHaveExactlyOneTopCarryingCountAndBoxes() {
        List<IdentifyCandidate> candidates = new ArrayList<IdentifyCandidate>();
        candidates.add(candidate("梅花鹿", 0.82D, 2));
        candidates.add(candidate("东北虎", 0.95D, 1));
        candidates.add(candidate("猞猁", 0.61D, 3));
        List<IdentifyBox> boxes = new ArrayList<IdentifyBox>();
        boxes.add(new IdentifyBox(10, 20, 30, 40, "东北虎"));
        IdentifyResponse response = new IdentifyResponse();
        response.setCandidates(candidates);
        response.setBoxes(boxes);
        response.setTargetCount(Integer.valueOf(1));
        response.setSource(IdtConst.SOURCE_SIMULATED);

        List<IdtResult> rows = IdentifyTaskConverter.toRows(Long.valueOf(9L), Long.valueOf(5L), response);
        assertEquals(3, rows.size());
        int tops = 0;
        for (IdtResult row : rows) {
            assertEquals(Long.valueOf(9L), row.getTaskId());
            assertEquals(Long.valueOf(5L), row.getCreateBy());
            assertEquals(IdtConst.SOURCE_SIMULATED, row.getSource());
            if (row.getIsTop().intValue() == 1) {
                tops++;
                assertEquals("东北虎", row.getSpeciesName());
                assertEquals(new BigDecimal("0.95000"), row.getScore());
                assertEquals(Integer.valueOf(1), row.getTargetCount());
                assertEquals(1, IdentifyTaskConverter.parseBoxes(row.getBoxesJson()).size());
            } else {
                assertNull(row.getTargetCount());
                assertNull(row.getBoxesJson());
            }
        }
        assertEquals(1, tops);
    }

    @Test
    public void responseWithoutCandidatesStillGetsOneTopRow() {
        IdentifyResponse response = new IdentifyResponse();
        response.setTargetCount(Integer.valueOf(4));
        response.setSource(IdtConst.SOURCE_REMOTE);
        List<IdtResult> rows = IdentifyTaskConverter.toRows(Long.valueOf(9L), null, response);
        assertEquals(1, rows.size());
        assertEquals(Integer.valueOf(1), rows.get(0).getIsTop());
        assertEquals(Integer.valueOf(1), rows.get(0).getRankNo());
        assertEquals(Integer.valueOf(4), rows.get(0).getTargetCount());
        assertNull(rows.get(0).getSpeciesName());
    }

    @Test
    public void summarizeCopiesTopCandidateToTask() {
        IdentifyCandidateVO second = new IdentifyCandidateVO();
        second.setName("梅花鹿");
        second.setIsTop(Integer.valueOf(0));
        IdentifyCandidateVO top = new IdentifyCandidateVO();
        top.setName("东北虎");
        top.setScore(new BigDecimal("0.95000"));
        top.setIsTop(Integer.valueOf(1));
        top.setTargetCount(Integer.valueOf(2));
        top.setSource(IdtConst.SOURCE_SIMULATED);
        top.setBoxesJson("[{\"x\":1,\"y\":2,\"w\":3,\"h\":4,\"label\":\"东北虎\"},{\"x\":5,\"y\":6,\"w\":7,\"h\":8}]");
        List<IdentifyCandidateVO> list = new ArrayList<IdentifyCandidateVO>();
        list.add(second);
        list.add(top);
        IdentifyTaskVO vo = new IdentifyTaskVO();
        vo.setMediaType(IdtConst.MEDIA_IMAGE);
        vo.setSubType(IdtConst.SUB_DRONE_COUNT);
        vo.setCandidates(list);

        IdentifyTaskConverter.fillType(vo);
        IdentifyTaskConverter.summarize(vo);
        assertEquals("UAV_COUNT", vo.getTaskType());
        assertEquals("无人机计数", vo.getTaskTypeName());
        assertEquals("东北虎", vo.getTopSpeciesName());
        assertEquals(new BigDecimal("0.95000"), vo.getTopScore());
        assertEquals(Integer.valueOf(2), vo.getTargetCount());
        assertEquals(2, vo.getBoxes().size());
        assertEquals(5, vo.getBoxes().get(1).getX());
        assertTrue(vo.isSimulated());
    }

    @Test
    public void brokenBoxesJsonIsTreatedAsNoBoxes() {
        assertTrue(IdentifyTaskConverter.parseBoxes(null).isEmpty());
        assertTrue(IdentifyTaskConverter.parseBoxes("  ").isEmpty());
        assertTrue(IdentifyTaskConverter.parseBoxes("{not json").isEmpty());
    }

    @Test
    public void snapshotKeepsKeyFieldsButNotInternalColumns() {
        IdentifyTaskVO vo = new IdentifyTaskVO();
        vo.setId(Long.valueOf(9L));
        vo.setTaskNo("T-20261208-001");
        vo.setStatus(IdtConst.STATUS_SUCCESS);
        IdentifyCandidateVO top = new IdentifyCandidateVO();
        top.setName("东北虎");
        top.setBoxesJson("[]");
        List<IdentifyCandidateVO> list = new ArrayList<IdentifyCandidateVO>();
        list.add(top);
        vo.setCandidates(list);
        String json = IdentifyTaskConverter.snapshot(vo);
        assertTrue(json, json.indexOf("\"taskNo\":\"T-20261208-001\"") >= 0);
        assertTrue(json, json.indexOf("东北虎") >= 0);
        assertTrue(json, json.indexOf("snapshotTime") >= 0);
        assertTrue(json, json.indexOf("boxesJson") < 0);
    }
}
