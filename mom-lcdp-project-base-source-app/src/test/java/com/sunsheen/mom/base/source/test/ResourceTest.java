package com.sunsheen.mom.base.source.test;

import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@SpringBootTest
public class ResourceTest {
    @Resource
    private RecommendService recommendService;
    private static final Integer MAX_SIZE = 100;

    @Resource
    private SceneUnitService unitService;
    @Resource
    private ResourceComponentRepository resourceComponentRepository;
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    private ReferenceRepository referenceRepository;
    @Test
    public void handlerData() {
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> list = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.businessComponent.name());
        List<ResourceComponent> componentList = new ArrayList<>();
        for (com.sunsheen.mom.base.source.pojo.entity.Resource resource : list) {
            componentList.add(new ResourceComponent(resource.getName() + ResourceComponentEnums.businessComponentSuffix.getValue(), resource.getId(), ResourceComponentEnums.businessComponentType.getValue()));
            List<Reference> childList = referenceRepository.findByParent(resource);
            boolean flow = childList.stream().anyMatch(ref -> Objects.nonNull(ref.getResource())
                    && ref.getResource().getResourceType().getCode().equals(ResourceTypeEnums.pageFlowSystemComponent.name()));
            if (flow) {
                componentList.add(new ResourceComponent(resource.getName() + ResourceComponentEnums.pageFlowSystemComponentSuffix.getValue(), resource.getId(), ResourceComponentEnums.pageFlowSystemComponentType.getValue()));
            }
            boolean assemble = childList.stream().anyMatch(ref -> Objects.nonNull(ref.getResource())
                    && ref.getResource().getResourceType().getCode().equals(ResourceTypeEnums.assemble.name()));
            if (assemble) {
                componentList.add(new ResourceComponent(resource.getName() + ResourceComponentEnums.serviceAssembleSuffix.getValue(), resource.getId(), ResourceComponentEnums.serviceAssembleType.getValue()));
            }
        }
        // 先删除全部数据
        resourceComponentRepository.deleteAll();
        resourceComponentRepository.saveAll(componentList);
    }

    /**
     * 高性能复杂刀具管控借用申请管理构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn1() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "向管理部门提交临时借用专用工具或工装的正式申请流程");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 高性能复杂刀具管控归还续借管理构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn2() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "对已借出的工装办理归还手续，并更新其库存与状态信息。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 机器可用性和故障的加工调度零件跟踪查询构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn3() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "在系统中检索特定零件从入库到装配或使用的全流程踪迹。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 机器可用性和故障的加工调度工序派工构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn4() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "业务场景车间计划，工序派工");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 零件物流规则配送物流区域维护构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn5() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "对物流中心内各功能区域的划分、属性及用途进行日常管理。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 零件物流规则配送物流区域与计算机绑定构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn6() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "将特定的物流作业区域与负责管理的计算机终端进行关联配置");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 飞行机务准备预先飞行机务准备构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn7() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "试飞-飞行计划管理-预先飞行机务准备");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 飞行机务准备关联AO构件推荐核心处理延时测试
     */
    @Test
    public void recommendXn8() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "向管理部门提交临时借用专用工具或工装的正式申请流程");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 飞行机务准备日飞行计划申请构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn9() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "日飞行任务计划申请管理");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 飞行机务准备机务准备作业计划编排构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn10() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "向管理部门提交临时借用专用工具或工装的正式申请流程");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全局制造资源约束下的多专业/多级计划协同AO配送计划管理构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn11() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "对装配工艺指令所需物料的配送进行规划、调度与跟踪的管理。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全局制造资源约束下的多专业/多级计划协同AO配套计划管理构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn12() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "对装配工艺指令所需的全部资源进行规划和协调的管理过程");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全局制造资源约束下的多专业/多级计划协同日计划管理WP（日计划-101）构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn13() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "对每日工作任务进行规划、分配、执行与跟踪的闭环管理。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全局制造资源约束下的多专业/多级计划协同现场物料接收构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn14() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "在生产现场对送达的物料进行核对、清点并完成交接确认。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全全局制造资源约束下的多专业/多级计划协同AO配套定位收构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn15() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "确定装配工艺指令所需配套物料在仓库或现场的具体存储位置");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全局制造资源约束下的多专业/多级计划协同AO配套出库推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn16() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "根据装配工艺指令，将其所需的全套物料从配套库区发放出库");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }
    /**
     * 全局制造资源约束下的多专业/多级计划协同AO配送构件推荐核心处理延时单元测试
     */
    @Test
    public void recommendXn17() {
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            List<RecommendVo> list = recommendService.find("sceneUnit", "将装配工艺指令所需的物料，按计划配送到指定的生产工位。");
            assert !list.isEmpty();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + totalTime / MAX_SIZE + "ms");
    }

}
