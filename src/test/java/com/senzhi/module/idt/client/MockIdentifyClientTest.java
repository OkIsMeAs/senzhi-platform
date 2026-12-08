package com.senzhi.module.idt.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigInteger;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.constant.IdtErrorCode;

/**
 * 模拟识别规则测试：确定性、候选与分值、个体编号、计数标注、演示用失败样例。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class MockIdentifyClientTest {

    private static final String MD5_A = "0123456789abcdef0123456789abcdef";
    private static final String MD5_B = "ffeeddccbbaa99887766554433221100";

    private MockIdentifyClient client;
    private PresetIdtSpeciesProvider provider;

    @Before
    public void setUp() {
        provider = new PresetIdtSpeciesProvider();
        client = new MockIdentifyClient();
        client.setSpeciesProvider(provider);
    }

    private IdentifyRequest request(String taskType, String md5, String name) {
        IdentifyRequest request = new IdentifyRequest();
        request.setTaskId(Long.valueOf(1L));
        request.setTaskType(taskType);
        request.setMd5(md5);
        request.setOriginName(name);
        request.setImageWidth(Integer.valueOf(1200));
        request.setImageHeight(Integer.valueOf(900));
        request.setTimeoutMs(8000);
        return request;
    }

    @Test
    public void sameFileGivesSameResult() {
        IdentifyResponse first = client.recognize(request("ANIMAL_IMAGE", MD5_A, "a.jpg"));
        IdentifyResponse second = client.recognize(request("ANIMAL_IMAGE", MD5_A, "renamed.png"));
        assertTrue(first.isSuccess());
        assertEquals(first.getCandidates().size(), second.getCandidates().size());
        for (int i = 0; i < first.getCandidates().size(); i++) {
            assertEquals(first.getCandidates().get(i).getName(), second.getCandidates().get(i).getName());
        }
    }

    @Test
    public void threeCandidatesWithFixedScoresStartingAtMd5Mod() {
        IdentifyResponse response = client.recognize(request("ANIMAL_IMAGE", MD5_A, "a.jpg"));
        List<IdentifyCandidate> candidates = response.getCandidates();
        assertEquals(3, candidates.size());
        assertEquals(0.95D, candidates.get(0).getScore(), 1e-9);
        assertEquals(0.82D, candidates.get(1).getScore(), 1e-9);
        assertEquals(0.61D, candidates.get(2).getScore(), 1e-9);
        List<IdtSpeciesRef> pool = provider.listByCategory(IdtConst.CATEGORY_ANIMAL);
        int start = new BigInteger(MD5_A, 16).mod(BigInteger.valueOf(pool.size())).intValue();
        for (int i = 0; i < 3; i++) {
            assertEquals(i + 1, candidates.get(i).getRank());
            assertEquals(pool.get((start + i) % pool.size()).getName(), candidates.get(i).getName());
        }
        assertEquals(IdtConst.SOURCE_SIMULATED, response.getSource());
        assertEquals(IdtConst.MODEL_NAME_MOCK, response.getModelName());
        assertNull(response.getTargetCount());
        assertTrue(response.getBoxes().isEmpty());
    }

    @Test
    public void plantTaskUsesPlantPool() {
        IdentifyResponse response = client.recognize(request("PLANT_IMAGE", MD5_A, "a.jpg"));
        List<IdtSpeciesRef> plants = provider.listByCategory(IdtConst.CATEGORY_PLANT);
        boolean found = false;
        for (IdtSpeciesRef ref : plants) {
            if (ref.getName().equals(response.getCandidates().get(0).getName())) {
                found = true;
            }
        }
        assertTrue(found);
    }

    @Test
    public void individualMatchCarriesIndividualNo() {
        IdentifyResponse response = client.recognize(request("INDIVIDUAL_MATCH", MD5_B, "a.jpg"));
        for (IdentifyCandidate candidate : response.getCandidates()) {
            assertNotNull(candidate.getIndividualNo());
            assertTrue(candidate.getIndividualNo().matches("IND-\\d{4}"));
        }
        assertNull(client.recognize(request("ANIMAL_IMAGE", MD5_B, "a.jpg")).getCandidates().get(0).getIndividualNo());
    }

    @Test
    public void uavCountBoxesStayInsideImageAndDoNotOverlap() {
        String[] md5s = {MD5_A, MD5_B, "00000000000000000000000000000000", "ffffffffffffffffffffffffffffffff",
            "d41d8cd98f00b204e9800998ecf8427e", "9e107d9d372bb6826bd81d3542a419d6"};
        for (String md5 : md5s) {
            IdentifyResponse response = client.recognize(request("UAV_COUNT", md5, "a.jpg"));
            List<IdentifyBox> boxes = response.getBoxes();
            assertTrue(md5, boxes.size() >= 3 && boxes.size() <= 8);
            assertEquals(Integer.valueOf(boxes.size()), response.getTargetCount());
            for (int i = 0; i < boxes.size(); i++) {
                IdentifyBox a = boxes.get(i);
                assertTrue(md5, a.getX() >= 0 && a.getY() >= 0 && a.getW() > 0 && a.getH() > 0);
                assertTrue(md5, a.getX() + a.getW() <= 1200 && a.getY() + a.getH() <= 900);
                for (int j = i + 1; j < boxes.size(); j++) {
                    IdentifyBox b = boxes.get(j);
                    boolean apart = a.getX() + a.getW() <= b.getX() || b.getX() + b.getW() <= a.getX()
                            || a.getY() + a.getH() <= b.getY() || b.getY() + b.getH() <= a.getY();
                    assertTrue(md5 + " 框 " + i + " 与 " + j + " 重叠", apart);
                }
            }
        }
    }

    @Test
    public void errorSampleFails() {
        IdentifyResponse response = client.recognize(request("ANIMAL_IMAGE", MD5_A, "SZ-MOCK-ERROR-1.jpg"));
        assertFalse(response.isSuccess());
        assertEquals(String.valueOf(IdtErrorCode.MODEL_CALL_FAILED), response.getErrorCode());
        assertEquals(IdtConst.SOURCE_SIMULATED, response.getSource());
    }

    @Test
    public void timeoutSampleReallyWaitsPastTimeout() {
        IdentifyRequest request = request("ANIMAL_IMAGE", MD5_A, "sz-mock-timeout.jpg");
        request.setTimeoutMs(100);
        long begin = System.currentTimeMillis();
        IdentifyResponse response = client.recognize(request);
        long cost = System.currentTimeMillis() - begin;
        assertFalse(response.isSuccess());
        assertEquals(String.valueOf(IdtErrorCode.MODEL_TIMEOUT), response.getErrorCode());
        assertTrue("应当等待超过超时阈值，实际 " + cost, cost >= 100);
    }

    @Test
    public void badInputFailsInsteadOfThrowing() {
        assertFalse(client.recognize(null).isSuccess());
        assertFalse(client.recognize(request("NOT_A_TYPE", MD5_A, "a.jpg")).isSuccess());
        assertFalse(client.recognize(request("ANIMAL_IMAGE", "not-md5", "a.jpg")).isSuccess());
        assertFalse(client.recognize(request("ANIMAL_IMAGE", null, "a.jpg")).isSuccess());
    }

    @Test
    public void emptyPoolFails() {
        client.setSpeciesProvider(new IdtSpeciesProvider() {
            @Override
            public List<IdtSpeciesRef> listByCategory(String category) {
                return new java.util.ArrayList<IdtSpeciesRef>();
            }
        });
        IdentifyResponse response = client.recognize(request("ANIMAL_IMAGE", MD5_A, "a.jpg"));
        assertEquals(String.valueOf(IdtErrorCode.CANDIDATE_POOL_EMPTY), response.getErrorCode());
    }
}
