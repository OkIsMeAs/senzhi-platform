package com.sz.field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.sql.Connection;
import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.sz.common.BusinessException;
import com.sz.common.LoginUser;
import com.sz.common.PageResult;
import com.sz.field.dto.AreaQuery;
import com.sz.field.dto.SiteBatchSave;
import com.sz.field.dto.TaskQuery;
import com.sz.field.entity.FieldTask;
import com.sz.field.entity.SubArea;
import com.sz.field.entity.SurveySite;
import com.sz.field.entity.WorkArea;
import com.sz.field.service.FieldTaskService;
import com.sz.field.service.SubAreaService;
import com.sz.field.service.SurveySiteService;
import com.sz.field.service.WorkAreaService;

/**
 * P6 后端全链路集成验证：Service → Mapper XML → 真实 MySQL（senzhi_verify 库）。
 * 前置：先执行验证库初始化（stub 前置表 + sql/p6_tables.sql，见 README 验证章节）。
 * 仅测试用，不随模块合并。
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring-test.xml")
public class FieldModuleVerifyTest {

    @Autowired
    private WorkAreaService workAreaService;

    @Autowired
    private SubAreaService subAreaService;

    @Autowired
    private FieldTaskService fieldTaskService;

    @Autowired
    private SurveySiteService surveySiteService;

    @Autowired
    private DataSource dataSource;

    /**
     * 每个用例执行前重置 P6 演示数据，保证用例可重复执行、互不污染
     * （先子后父删除、先父后子插入，见 reset-demo-data.sql）。
     */
    @Before
    public void resetDemoData() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(conn, new ClassPathResource("reset-demo-data.sql"));
        }
    }

    private LoginUser viewer(Long id, Long orgId, String... roles) {
        LoginUser user = new LoginUser();
        user.setId(id);
        user.setOrgId(orgId);
        user.setRoleCodes(Arrays.asList(roles));
        return user;
    }

    private LoginUser worker() {
        return viewer(4L, 1L, "ROLE_USER", "ROLE_WORKER");
    }

    private LoginUser admin() {
        return viewer(1L, null, "ROLE_ADMIN", "ROLE_SUPER_ADMIN");
    }

    private void expectError(int code, Runnable action) {
        try {
            action.run();
            fail("应当抛出业务异常 code=" + code);
        } catch (BusinessException e) {
            assertEquals("错误码不符: " + e.getMessage(), code, e.getCode());
        }
    }

    @Test
    public void testOrgIsolation() {
        // 演示数据：单位 1 有 2 个作业区，单位 2 有 1 个
        PageResult<WorkArea> mine = workAreaService.page(new AreaQuery(), worker());
        assertEquals("本单位应只能看到 2 个作业区", 2L, mine.getTotal());
        PageResult<WorkArea> all = workAreaService.page(new AreaQuery(), admin());
        assertEquals("管理员应能看到全部 3 个作业区", 3L, all.getTotal());
    }

    @Test
    public void testSavePolygonAreaComputesCenter() {
        WorkArea area = new WorkArea();
        area.setName("验证多边形区");
        area.setAreaType("POLYGON");
        area.setBoundaryJson("[{\"lng\":116.000,\"lat\":40.000},{\"lng\":116.010,\"lat\":40.000},"
                + "{\"lng\":116.010,\"lat\":40.010},{\"lng\":116.000,\"lat\":40.010}]");
        area.setDescription("集成验证");
        workAreaService.save(area, worker());
        assertNotNull("保存后应回填主键", area.getId());
        assertNotNull("应自动计算中心点", area.getCenterLng());
        assertEquals("中心经度应为顶点均值", "116.005000", area.getCenterLng().toPlainString());
        assertEquals("中心纬度应为顶点均值", "40.005000", area.getCenterLat().toPlainString());

        // 自交多边形必须被拒绝
        WorkArea bad = new WorkArea();
        bad.setName("自交多边形");
        bad.setAreaType("POLYGON");
        bad.setBoundaryJson("[{\"lng\":0,\"lat\":0},{\"lng\":2,\"lat\":2},{\"lng\":0,\"lat\":2},{\"lng\":2,\"lat\":0}]");
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                workAreaService.save(bad, worker());
            }
        });
    }

    @Test
    public void testSaveCircleArea() {
        WorkArea area = new WorkArea();
        area.setName("验证圆形区");
        area.setAreaType("CIRCLE");
        area.setCenterLng(new java.math.BigDecimal("116.200000"));
        area.setCenterLat(new java.math.BigDecimal("40.100000"));
        area.setBoundaryJson("{\"type\":\"circle\",\"radius\":500}");
        workAreaService.save(area, worker());
        assertNotNull(area.getId());

        WorkArea noCenter = new WorkArea();
        noCenter.setName("缺圆心");
        noCenter.setAreaType("CIRCLE");
        noCenter.setBoundaryJson("{\"type\":\"circle\",\"radius\":500}");
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                workAreaService.save(noCenter, worker());
            }
        });
    }

    @Test
    public void testZoneMustInsideParent() {
        // 父区 1（东湖湿地核心区）边界内保存成功
        SubArea inside = new SubArea();
        inside.setAreaId(1L);
        inside.setName("验证分区-内");
        inside.setBoundaryJson("[{\"lng\":120.120000,\"lat\":30.225000},{\"lng\":120.125000,\"lat\":30.225000},"
                + "{\"lng\":120.125000,\"lat\":30.230000},{\"lng\":120.120000,\"lat\":30.230000}]");
        subAreaService.save(inside, worker());
        assertNotNull(inside.getId());

        // 父区外必须被拒绝
        SubArea outside = new SubArea();
        outside.setAreaId(1L);
        outside.setName("验证分区-外");
        outside.setBoundaryJson("[{\"lng\":121.000,\"lat\":31.000},{\"lng\":121.010,\"lat\":31.000},"
                + "{\"lng\":121.010,\"lat\":31.010},{\"lng\":121.000,\"lat\":31.010}]");
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                subAreaService.save(outside, worker());
            }
        });
    }

    @Test
    public void testRemoveAreaWithZonesRejected() {
        // 演示数据中作业区 1 有 2 个分区、1 项任务
        expectError(10005, new Runnable() {
            @Override
            public void run() {
                workAreaService.remove(1L, worker());
            }
        });
    }

    @Test
    public void testTaskLifecycle() {
        // 1) 新建草稿任务
        FieldTask task = new FieldTask();
        task.setAreaId(1L);
        task.setExecutorId(4L);
        task.setExecMode("GROUND");
        task.setRequirement("集成验证任务");
        fieldTaskService.save(task, worker());
        final Long taskId = task.getId();
        assertNotNull(taskId);
        assertEquals("新任务应为草稿", "DRAFT", fieldTaskService.detail(taskId, worker()).getCurrentStatus());

        // 2) 无点位直接发布 → 拒绝
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                fieldTaskService.publish(taskId, worker());
            }
        });

        // 3) 设计点位（1 条样线 + 2 个样点，样点 parentId=样线下标 0）
        SiteBatchSave batch = new SiteBatchSave();
        batch.setTaskId(taskId);
        SurveySite line = new SurveySite();
        line.setName("验证样线");
        line.setType("LINE");
        line.setLng(new java.math.BigDecimal("120.120000"));
        line.setLat(new java.math.BigDecimal("30.225000"));
        line.setParentId(0L);
        SurveySite p1 = point("验证样点1", 120.115000, 30.223000, 50, 2, 0L);
        SurveySite p2 = point("验证样点2", 120.121000, 30.227000, 50, 2, 0L);
        batch.setSites(Arrays.asList(line, p1, p2));
        surveySiteService.saveBatch(batch, worker());
        List<SurveySite> saved = surveySiteService.list(taskId, worker());
        assertEquals("应保存 3 条点位", 3, saved.size());
        for (SurveySite s : saved) {
            if ("POINT".equals(s.getType())) {
                assertTrue("样点应关联到真实样线主键", s.getParentId() != null && s.getParentId() > 0);
            }
        }

        // 4) 发布 → 锁定快照
        fieldTaskService.publish(taskId, worker());
        FieldTask published = fieldTaskService.detail(taskId, worker());
        assertEquals("PUBLISHED", published.getCurrentStatus());
        assertNotNull("发布应生成快照", published.getSnapshotJson());
        assertTrue("快照应包含点位", published.getSnapshotJson().indexOf("验证样点1") >= 0);

        // 5) 发布后不可编辑
        expectError(10005, new Runnable() {
            @Override
            public void run() {
                FieldTask edit = new FieldTask();
                edit.setId(taskId);
                edit.setAreaId(1L);
                edit.setExecutorId(4L);
                edit.setExecMode("GROUND");
                fieldTaskService.save(edit, worker());
            }
        });
        // 发布后点位不可改
        expectError(10005, new Runnable() {
            @Override
            public void run() {
                surveySiteService.saveBatch(batch, worker());
            }
        });

        // 6) 开始 → 进行中
        fieldTaskService.start(taskId, worker());
        assertEquals("RUNNING", fieldTaskService.detail(taskId, worker()).getCurrentStatus());

        // 7) P7 提交 → 待验收；P9 验收 → 已完成
        fieldTaskService.updateStatus(taskId, "WAIT_CHECK", worker());
        fieldTaskService.updateStatus(taskId, "COMPLETED", worker());
        assertEquals("COMPLETED", fieldTaskService.detail(taskId, worker()).getCurrentStatus());

        // 8) 已完成不可取消
        expectError(10005, new Runnable() {
            @Override
            public void run() {
                fieldTaskService.cancel(taskId, worker());
            }
        });
    }

    @Test
    public void testSiteValidation() {
        FieldTask task = new FieldTask();
        task.setAreaId(1L);
        task.setExecutorId(4L);
        task.setExecMode("UAV");
        fieldTaskService.save(task, worker());
        final Long taskId = task.getId();

        // 半径 < 30 拒绝
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                SiteBatchSave batch = new SiteBatchSave();
                batch.setTaskId(taskId);
                batch.setSites(Arrays.asList(point("半径过小", 120.1, 30.2, 10, 2, 0L)));
                surveySiteService.saveBatch(batch, worker());
            }
        });
        // 照片数 > 20 拒绝
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                SiteBatchSave batch = new SiteBatchSave();
                batch.setTaskId(taskId);
                batch.setSites(Arrays.asList(point("照片过多", 120.1, 30.2, 50, 30, 0L)));
                surveySiteService.saveBatch(batch, worker());
            }
        });
        // 样点 parent 不是样线 拒绝（下标 0 是 POINT）
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                SurveySite line = new SurveySite();
                line.setName("冒充样线");
                line.setType("POINT");
                line.setLng(new java.math.BigDecimal("120.1"));
                line.setLat(new java.math.BigDecimal("30.2"));
                line.setParentId(0L);
                SurveySite child = point("子样点", 120.11, 30.21, 50, 2, 0L);
                SiteBatchSave batch = new SiteBatchSave();
                batch.setTaskId(taskId);
                batch.setSites(Arrays.asList(line, child));
                surveySiteService.saveBatch(batch, worker());
            }
        });
    }

    @Test
    public void testExecutorMustBelongToAreaOrg() {
        // 作业区 1 属单位 1，执行人填 5（单位 2）→ 拒绝
        final FieldTask task = new FieldTask();
        task.setAreaId(1L);
        task.setExecutorId(5L);
        task.setExecMode("GROUND");
        expectError(10001, new Runnable() {
            @Override
            public void run() {
                fieldTaskService.save(task, worker());
            }
        });
    }

    @Test
    public void testTaskPageFillsExecutorName() {
        PageResult<FieldTask> page = fieldTaskService.page(new TaskQuery(), admin());
        assertTrue("列表不应为空", page.getTotal() > 0);
        for (FieldTask t : page.getList()) {
            assertNotNull("执行人显示名应经 P2 服务回填", t.getExecutorName());
        }
    }

    private SurveySite point(String name, double lng, double lat, int radius, int photos, Long parentId) {
        SurveySite site = new SurveySite();
        site.setName(name);
        site.setType("POINT");
        site.setLng(new java.math.BigDecimal(String.valueOf(lng)));
        site.setLat(new java.math.BigDecimal(String.valueOf(lat)));
        site.setRadius(Integer.valueOf(radius));
        site.setPhotoRequired(Integer.valueOf(photos));
        site.setPublicGranularity("ROUNDED");
        site.setParentId(parentId);
        return site;
    }
}
