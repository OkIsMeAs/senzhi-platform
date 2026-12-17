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
public class IdentifyTaskConverterTest { // 定义 IdentifyTaskConverterTest 测试类，验证对应 M3 组件的行为

    private IdentifyCandidate candidate(String name, double score, int rank) { // 构造一条用于测试的识别候选
        IdentifyCandidate candidate = new IdentifyCandidate(); // 将「new IdentifyCandidate()」保存到当前候选（candidate）
        candidate.setName(name); // 把名称写入 candidate 的名称
        candidate.setScore(score); // 把模型给出的置信度写入 candidate 的模型给出的置信度
        candidate.setRank(rank); // 把候选排名写入 candidate 的候选排名
        return candidate; // 把当前候选作为当前方法的结果返回
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void rowsHaveExactlyOneTopCarryingCountAndBoxes() { // 验证只有首选结果行携带计数和标注框
        List<IdentifyCandidate> candidates = new ArrayList<IdentifyCandidate>(); // 将「new ArrayList<IdentifyCandidate>()」保存到识别候选列表（candidates）
        candidates.add(candidate("梅花鹿", 0.82D, 2)); // 向集合追加元素，参数为 candidate("梅花鹿", 0.82D, 2)
        IdentifyCandidate tiger = candidate("东北虎", 0.95D, 1); // 将「candidate("东北虎", 0.95D, 1)」保存到tiger
        tiger.setScientificName("Panthera tigris altaica"); // 把「"Panthera tigris altaica"」写入 tiger 的物种学名
        candidates.add(tiger); // 向集合追加元素，参数为 tiger
        candidates.add(candidate("猞猁", 0.61D, 3)); // 向集合追加元素，参数为 candidate("猞猁", 0.61D, 3)
        List<IdentifyBox> boxes = new ArrayList<IdentifyBox>(); // 将「new ArrayList<IdentifyBox>()」保存到目标标注框列表（boxes）
        boxes.add(new IdentifyBox(10, 20, 30, 40, "东北虎")); // 向集合追加元素，参数为 new IdentifyBox(10, 20, 30, 40, "东北虎")
        IdentifyResponse response = new IdentifyResponse(); // 将「new IdentifyResponse()」保存到识别或 HTTP 响应（response）
        response.setCandidates(candidates); // 把识别候选列表写入 response 的识别候选列表
        response.setBoxes(boxes); // 把目标标注框列表写入 response 的目标标注框列表
        response.setTargetCount(Integer.valueOf(1)); // 把「Integer.valueOf(1)」写入 response 的航拍目标总数
        response.setSource(IdtConst.SOURCE_REMOTE); // 把「IdtConst.SOURCE_REMOTE」写入 response 的识别结果来源

        List<IdtResult> rows = IdentifyTaskConverter.toRows(Long.valueOf(9L), Long.valueOf(5L), response); // 将「IdentifyTaskConverter.toRows(Long.valueOf(9L), Long.valueOf(5L), response)」保存到待处理的记录行（rows）
        assertEquals(3, rows.size()); // 断言 3, rows.size( 符合该测试的预期
        int tops = 0; // 将0保存到tops
        for (IdtResult row : rows) { // 遍历待处理的记录行，每次将当前元素交给 row
            assertEquals(Long.valueOf(9L), row.getTaskId()); // 断言 Long.valueOf(9L), row.getTaskId( 符合该测试的预期
            assertEquals(Long.valueOf(5L), row.getCreateBy()); // 断言 Long.valueOf(5L), row.getCreateBy( 符合该测试的预期
            assertEquals(IdtConst.SOURCE_REMOTE, row.getSource()); // 断言 IdtConst.SOURCE_REMOTE, row.getSource( 符合该测试的预期
            if (row.getIsTop().intValue() == 1) { // 检查 「row.getIsTop().intValue() == 1」，条件成立时进入分支
                tops++; // 把 tops 更新一个单位，供下一次迭代使用
                assertEquals("东北虎", row.getSpeciesName()); // 断言 "东北虎", row.getSpeciesName( 符合该测试的预期
                assertEquals("Panthera tigris altaica", row.getScientificName()); // 断言 "Panthera tigris altaica", row.getScientificName( 符合该测试的预期
                assertEquals(new BigDecimal("0.95000"), row.getScore()); // 断言 new BigDecimal("0.95000"), row.getScore( 符合该测试的预期
                assertEquals(Integer.valueOf(1), row.getTargetCount()); // 断言 Integer.valueOf(1), row.getTargetCount( 符合该测试的预期
                assertEquals(1, IdentifyTaskConverter.parseBoxes(row.getBoxesJson()).size()); // 断言 1, IdentifyTaskConverter.parseBoxes(row.getBoxesJson()).size( 符合该测试的预期
            } else { // 前面条件均未满足时走此分支
                assertNull(row.getTargetCount()); // 断言 row.getTargetCount( 符合该测试的预期
                assertNull(row.getBoxesJson()); // 断言 row.getBoxesJson( 符合该测试的预期
            } // 结束当前代码块
        } // 结束当前代码块
        assertEquals(1, tops); // 断言 1, tops 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void responseWithoutCandidatesStillGetsOneTopRow() { // 验证没有候选的响应也可用一条首选行保存任务级结果
        IdentifyResponse response = new IdentifyResponse(); // 将「new IdentifyResponse()」保存到识别或 HTTP 响应（response）
        response.setTargetCount(Integer.valueOf(4)); // 把「Integer.valueOf(4)」写入 response 的航拍目标总数
        response.setSource(IdtConst.SOURCE_REMOTE); // 把「IdtConst.SOURCE_REMOTE」写入 response 的识别结果来源
        List<IdtResult> rows = IdentifyTaskConverter.toRows(Long.valueOf(9L), null, response); // 将「IdentifyTaskConverter.toRows(Long.valueOf(9L), null, response)」保存到待处理的记录行（rows）
        assertEquals(1, rows.size()); // 断言 1, rows.size( 符合该测试的预期
        assertEquals(Integer.valueOf(1), rows.get(0).getIsTop()); // 断言 Integer.valueOf(1), rows.get(0).getIsTop( 符合该测试的预期
        assertEquals(Integer.valueOf(1), rows.get(0).getRankNo()); // 断言 Integer.valueOf(1), rows.get(0).getRankNo( 符合该测试的预期
        assertEquals(Integer.valueOf(4), rows.get(0).getTargetCount()); // 断言 Integer.valueOf(4), rows.get(0).getTargetCount( 符合该测试的预期
        assertNull(rows.get(0).getSpeciesName()); // 断言 rows.get(0).getSpeciesName( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void summarizeCopiesTopCandidateToTask() { // 验证首选候选被复制到任务摘要
        IdentifyCandidateVO second = new IdentifyCandidateVO(); // 将「new IdentifyCandidateVO()」保存到second
        second.setName("梅花鹿"); // 把「"梅花鹿"」写入 second 的名称
        second.setIsTop(Integer.valueOf(0)); // 把「Integer.valueOf(0)」写入 second 的是否为最高排名候选
        IdentifyCandidateVO top = new IdentifyCandidateVO(); // 将「new IdentifyCandidateVO()」保存到top
        top.setName("东北虎"); // 把「"东北虎"」写入 top 的名称
        top.setScore(new BigDecimal("0.95000")); // 把「new BigDecimal("0.95000")」写入 top 的模型给出的置信度
        top.setIsTop(Integer.valueOf(1)); // 把「Integer.valueOf(1)」写入 top 的是否为最高排名候选
        top.setTargetCount(Integer.valueOf(2)); // 把「Integer.valueOf(2)」写入 top 的航拍目标总数
        top.setSource(IdtConst.SOURCE_REMOTE); // 把「IdtConst.SOURCE_REMOTE」写入 top 的识别结果来源
        top.setBoxesJson("[{\"x\":1,\"y\":2,\"w\":3,\"h\":4,\"label\":\"东北虎\"},{\"x\":5,\"y\":6,\"w\":7,\"h\":8}]"); // 把「"[{\"x\":1,\"y\":2,\"w\":3,\"h\":4,\"label\":\"东北虎\"},{\"x\":5,\"y\":6,\"w\":7,\"h\":8}]"」写入 top 的目标标注框的 JSON
        List<IdentifyCandidateVO> list = new ArrayList<IdentifyCandidateVO>(); // 将「new ArrayList<IdentifyCandidateVO>()」保存到list
        list.add(second); // 向集合追加元素，参数为 second
        list.add(top); // 向集合追加元素，参数为 top
        IdentifyTaskVO vo = new IdentifyTaskVO(); // 将「new IdentifyTaskVO()」保存到供接口返回的任务或候选对象（vo）
        vo.setMediaType(IdtConst.MEDIA_IMAGE); // 把「IdtConst.MEDIA_IMAGE」写入 vo 的媒体类型
        vo.setSubType(IdtConst.SUB_DRONE_COUNT); // 把「IdtConst.SUB_DRONE_COUNT」写入 vo 的识别子类型
        vo.setCandidates(list); // 把list写入 vo 的识别候选列表

        IdentifyTaskConverter.fillType(vo); // 调用 fillType，把存储的媒体类型和子类型转换为展示任务类型
        IdentifyTaskConverter.summarize(vo); // 调用 summarize，用首选候选填充任务摘要
        assertEquals("UAV_COUNT", vo.getTaskType()); // 断言 "UAV_COUNT", vo.getTaskType( 符合该测试的预期
        assertEquals("无人机计数", vo.getTaskTypeName()); // 断言 "无人机计数", vo.getTaskTypeName( 符合该测试的预期
        assertEquals("东北虎", vo.getTopSpeciesName()); // 断言 "东北虎", vo.getTopSpeciesName( 符合该测试的预期
        assertEquals(new BigDecimal("0.95000"), vo.getTopScore()); // 断言 new BigDecimal("0.95000"), vo.getTopScore( 符合该测试的预期
        assertEquals(Integer.valueOf(2), vo.getTargetCount()); // 断言 Integer.valueOf(2), vo.getTargetCount( 符合该测试的预期
        assertEquals(2, vo.getBoxes().size()); // 断言 2, vo.getBoxes().size( 符合该测试的预期
        assertEquals(5, vo.getBoxes().get(1).getX()); // 断言 5, vo.getBoxes().get(1).getX( 符合该测试的预期
        assertEquals(IdtConst.SOURCE_REMOTE, vo.getSource()); // 断言 IdtConst.SOURCE_REMOTE, vo.getSource( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void brokenBoxesJsonIsTreatedAsNoBoxes() { // 验证无效的框 JSON 按无标注框处理
        assertTrue(IdentifyTaskConverter.parseBoxes(null).isEmpty()); // 断言 IdentifyTaskConverter.parseBoxes(null).isEmpty( 符合该测试的预期
        assertTrue(IdentifyTaskConverter.parseBoxes("  ").isEmpty()); // 断言 IdentifyTaskConverter.parseBoxes("  ").isEmpty( 符合该测试的预期
        assertTrue(IdentifyTaskConverter.parseBoxes("{not json").isEmpty()); // 断言 IdentifyTaskConverter.parseBoxes("{not json").isEmpty( 符合该测试的预期
    } // 结束当前代码块

    @Test // 把下面的方法注册为 JUnit 测试用例
    public void snapshotKeepsKeyFieldsButNotInternalColumns() { // 验证快照仅保留约定字段
        IdentifyTaskVO vo = new IdentifyTaskVO(); // 将「new IdentifyTaskVO()」保存到供接口返回的任务或候选对象（vo）
        vo.setId(Long.valueOf(9L)); // 把「Long.valueOf(9L)」写入 vo 的记录主键
        vo.setTaskNo("T-20261208-001"); // 把「"T-20261208-001"」写入 vo 的业务任务编号
        vo.setStatus(IdtConst.STATUS_SUCCESS); // 把「IdtConst.STATUS_SUCCESS」写入 vo 的处理状态
        IdentifyCandidateVO top = new IdentifyCandidateVO(); // 将「new IdentifyCandidateVO()」保存到top
        top.setName("东北虎"); // 把「"东北虎"」写入 top 的名称
        top.setBoxesJson("[]"); // 把「"[]"」写入 top 的目标标注框的 JSON
        List<IdentifyCandidateVO> list = new ArrayList<IdentifyCandidateVO>(); // 将「new ArrayList<IdentifyCandidateVO>()」保存到list
        list.add(top); // 向集合追加元素，参数为 top
        vo.setCandidates(list); // 把list写入 vo 的识别候选列表
        String json = IdentifyTaskConverter.snapshot(vo); // 将「IdentifyTaskConverter.snapshot(vo)」保存到json
        assertTrue(json, json.indexOf("\"taskNo\":\"T-20261208-001\"") >= 0); // 断言 json, json.indexOf("\"taskNo\":\"T-20261208-001\"") >= 0 符合该测试的预期
        assertTrue(json, json.indexOf("东北虎") >= 0); // 断言 json, json.indexOf("东北虎") >= 0 符合该测试的预期
        assertTrue(json, json.indexOf("snapshotTime") >= 0); // 断言 json, json.indexOf("snapshotTime") >= 0 符合该测试的预期
        assertTrue(json, json.indexOf("boxesJson") < 0); // 断言 json, json.indexOf("boxesJson") < 0 符合该测试的预期
    } // 结束当前代码块
} // 结束当前代码块
