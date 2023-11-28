package com.sunsheen.mom.generate.strategy.impl.view;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.PlanViewDto;
import com.sunsheen.mom.generate.pojo.dto.view.PlanViewDto.StructureDiagram;
import com.sunsheen.mom.generate.pojo.dto.view.PlanViewDto.StructureLineDto;
import com.sunsheen.mom.generate.pojo.dto.view.PlanViewDto.StructureNodeDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

import java.util.*;

@Service(ProjectConstants.PLAN_VIEW)
public class PlanViewStrategy implements ViewStrategy<PlanViewDto> {
    private static final String SCENE = ProjectConstants.SCENE;
    private static final String SCENE_UNIT = ProjectConstants.SCENE_UNIT;
    private static final String PAGE = ProjectConstants.PAGE;
    private static final String PAGE_FLOW = ProjectConstants.PAGE_FLOW;


    @Override
    public PlanViewDto view(String rootPath,String projectName, String nodeCode) {
        OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();

        if (CharSequenceUtil.isEmpty(nodeCode)) {
            // 查询出所有场景
            return getStructureDiagramOnlyScene(ref);
        }

        if (nodeCode.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
            return new PlanViewDto();
        }

        return getStructureDiagram(nodeCode, ref);
    }

    /**
     * 每次只查三级，不然，可以递归
     *
     * @param nodeCode
     * @param ref
     * @return
     */
    private PlanViewDto getStructureDiagram(String nodeCode, Map<String, Reference> ref) {
        PlanViewDto planViewDto = new PlanViewDto();
        // 当前
        Reference self = ref.getOrDefault(nodeCode, new Reference());
        StructureNodeDto current = convertReferenceToStructureNode(self);
        planViewDto.setCurrent(current);
        // 父级
        String parentCode = self.getBelong();
        StructureNodeDto front = convertReferenceToStructureNode(ref.getOrDefault(parentCode, new Reference()));
        planViewDto.setFront(front);
        // 同级
        StructureDiagram sibling = getStructureDiagramByParentCode(parentCode, ref);
        // 子级
        StructureDiagram behind = getStructureDiagramByParentCode(nodeCode, ref);
        planViewDto.setBehind(behind);
        planViewDto.setSibling(sibling);

        return planViewDto;
    }

    /**
     * 根据父code组装
     *
     * @param nodeCode
     * @param ref
     * @return
     */
    private StructureDiagram getStructureDiagramByParentCode(String nodeCode, Map<String, Reference> ref) {
        // 场景就不判断页面，场景单元就不判断场景
        if (nodeCode.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            return getStructureDiagramBySceneCode(nodeCode, ref);
        }
        return getStructureDiagramByUnitCode(nodeCode, ref);
    }

    /**
     * 父code为场景时
     *
     * @param nodeCode
     * @param ref
     * @return
     */
    private StructureDiagram getStructureDiagramBySceneCode(String nodeCode, Map<String, Reference> ref) {
        StructureDiagram result = new StructureDiagram();
        List<StructureNodeDto> nodes = new ArrayList<>();
        Set<StructureLineDto> edges = new HashSet<>();
        result.setEdges(edges);
        result.setNodes(nodes);
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
                continue;
            }
            Reference reference = entry.getValue();
            if (nodeCode.equals(reference.getBelong())) {
                StructureNodeDto nodeDto = convertReferenceToStructureNode(reference);
                nodes.add(nodeDto);
                Set<StructureLineDto> lineDtos = assembleLineDtoByScene(reference, ref);
                edges.addAll(lineDtos);
                edges.add(new StructureLineDto(IdUtil.fastSimpleUUID(), nodeCode, reference.getCode()));
            }
        }
        return result;
    }

    /**
     * 父code为场景单元时
     *
     * @param nodeCode
     * @param ref
     * @return
     */
    private StructureDiagram getStructureDiagramByUnitCode(String nodeCode, Map<String, Reference> ref) {
        StructureDiagram result = new StructureDiagram();
        List<StructureNodeDto> nodes = new ArrayList<>();
        Set<StructureLineDto> edges = new HashSet<>();
        result.setEdges(edges);
        result.setNodes(nodes);
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                continue;
            }
            Reference reference = entry.getValue();
            if (nodeCode.equals(reference.getBelong())) {
                StructureNodeDto nodeDto = convertReferenceToStructureNode(reference);
                nodes.add(nodeDto);
                Set<StructureLineDto> lineDtos = assembleLineDtoByScene(reference, ref);
                edges.addAll(lineDtos);
                edges.add(new StructureLineDto(IdUtil.fastSimpleUUID(), nodeCode, reference.getCode()));
            }
        }
        return result;
    }

    /**
     * 将reference转化为节点
     *
     * @param reference
     * @return
     */
    private StructureNodeDto convertReferenceToStructureNode(Reference reference) {
        String code = reference.getCode();
        if (CharSequenceUtil.isEmpty(code)) {
            return null;
        }
        StructureNodeDto nodeDto = new StructureNodeDto();
        nodeDto.setId(code);
        nodeDto.setLabel(reference.getName());
        if (code.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            nodeDto.setType(SCENE);
        } else if (code.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            nodeDto.setType(SCENE_UNIT);
        } else if (code.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
            nodeDto.setType(PAGE);
        } else if (code.startsWith(ProjectConstants.PAGE_FLOW_CODE_PREFIX_PL)) {
            nodeDto.setType(PAGE_FLOW);
        }
        return nodeDto;
    }

    /**
     * 第一次获取
     *
     * @param ref
     * @return
     */
    private PlanViewDto getStructureDiagramOnlyScene(Map<String, OmlMetadata.Reference> ref) {
        PlanViewDto planViewDto = new PlanViewDto();
        StructureDiagram structureDiagram = new StructureDiagram();
        planViewDto.setSibling(structureDiagram);
        List<StructureNodeDto> nodeList = new ArrayList<>();
        Set<StructureLineDto> lineSet = new HashSet<>();
        structureDiagram.setNodes(nodeList);
        structureDiagram.setEdges(lineSet);

        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                continue;
            }
            OmlMetadata.Reference reference = entry.getValue();
            String belong = reference.getBelong();
            String sceneCode = reference.getCode();
            if (belong.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                continue;
            }
            StructureNodeDto structureNodeDto = new StructureNodeDto();
            structureNodeDto.setId(sceneCode);
            structureNodeDto.setLabel(reference.getName());
            structureNodeDto.setType(SCENE);
            nodeList.add(structureNodeDto);
            lineSet.addAll(assembleLineDtoByScene(reference, ref));
        }

        return planViewDto;
    }


    /**
     * 获取连接线，完整，包括连接到它的，和它连接其他的
     *
     * @param reference
     * @param ref
     * @return
     */
    private Set<StructureLineDto> assembleLineDtoByScene(OmlMetadata.Reference reference,
                                                         Map<String, OmlMetadata.Reference> ref) {
        Set<StructureLineDto> lineSet = new HashSet<>();
        String prev = reference.getPre();
        if (CharSequenceUtil.isNotEmpty(prev)) {
            StructureLineDto lineDto = new StructureLineDto(IdUtil.fastSimpleUUID(), prev, reference.getCode());
            lineSet.add(lineDto);
        }
        Set<StructureLineDto> afterLineDtos = getAfterLineDto(reference.getCode(), ref);
        if (CollUtil.isNotEmpty(afterLineDtos)) {
            lineSet.addAll(afterLineDtos);
        }
        return lineSet;
    }

    /**
     * 获取连接线，不完整，只有它作为source的，根据prev
     *
     * @param source
     * @param ref
     * @return
     */
    private Set<StructureLineDto> getAfterLineDto(String source, Map<String, OmlMetadata.Reference> ref) {
        Set<StructureLineDto> lineSet = new HashSet<>();
        int index = source.indexOf(".");
        if (index == -1) {
            return lineSet;
        }
        // 获取编码前缀
        String prefix = source.substring(0, index);
        for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
            String key = entry.getKey();
            // 只遍历前缀相同，节省性能
            if (!key.startsWith(prefix)) {
                continue;
            }
            OmlMetadata.Reference reference = entry.getValue();
            if (source.equals(reference.getPre())) {
                StructureLineDto lineDto = new StructureLineDto(IdUtil.fastSimpleUUID(), source, reference.getCode());
                lineSet.add(lineDto);
            }
        }

        return lineSet;
    }

}
