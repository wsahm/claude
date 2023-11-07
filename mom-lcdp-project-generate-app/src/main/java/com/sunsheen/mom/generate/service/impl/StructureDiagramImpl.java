/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureDiagramDto;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureDiagramDto.StructureDiagram;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureLineDto;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureNodeDetailDto;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureNodeDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.StructureDiagramService;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年10月27日 TODO map换位pojo，拆分
 */

@Service
public class StructureDiagramImpl implements StructureDiagramService {
    private static final String SCENE = "scene";
    private static final String SCENE_UNIT = "sceneUnit";
    private static final String PAGE = "page";

    private static final String CJ = "CJ";
    private static final String ZY = "ZY";
    private static final String NAME = "name";
    private static final String SUB_SCENE = "sub_scene";
    private static final String BEFORE = "before";
    private static final String AFTER = "after";

    private static final String AS_NAME = "as_name";
    private static final String PAGE_PAGE_FLOW = "page_page_flow";

    private static final String NODE = "node";
    private static final String LINE = "line";

    private final GlobalProperties globalProperties;

    public StructureDiagramImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful<StructureDiagramDto> getStructureDiagramDataByNode(StructureNodeDetailDto structureNodeDetailDto) {
        String projectName = structureNodeDetailDto.getProjectName();
        String meterialCode = structureNodeDetailDto.getMeterialCode();
        String type = structureNodeDetailDto.getType();
        String fullPath = structureNodeDetailDto.getFullPath();

        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

        if (CharSequenceUtil.isEmpty(meterialCode)) {
            // 只展示场景
            return getStructureDiagramOnlyScene(projectPath);
        }
        // TODO 是否需要使用策略模式，感觉可能也没必要，才三种
        if (PAGE.equals(type)) {
            Restful.<StructureDiagramDto>builder().code(Restful.CODE_ERROR).build();
        }
        if (SCENE.equals(type)) {
            return getStructureDiagramDataByScene(projectPath, meterialCode, fullPath);
        }

        return getStructureDiagramDataBySceneUnit(projectPath, meterialCode, fullPath);
    }

    private Restful<StructureDiagramDto> getStructureDiagramDataByScene(String projectPath, String meterialCode,
                                                                        String fullPath) {
        List<StructureNodeDto> subNodeList = new ArrayList<>();
        Set<StructureLineDto> subLineSet = new HashSet<>();

        List<StructureNodeDto> siblingNodeList = new ArrayList<>();
        Set<StructureLineDto> siblingLineSet = new HashSet<>();

        StructureDiagramDto result = new StructureDiagramDto();
        String bizTargetPath = Paths.get(projectPath).toString();

        // 获取场景oml
        Map<String, Object> sceneOml = findSceneReferBySceneName(bizTargetPath, meterialCode);
        String belong = sceneOml.getOrDefault("belong", "").toString();
        if (!belong.startsWith(ZY)) {
            StructureNodeDto nodeDto = assembleNodeByScene(projectPath, belong);
            result.setFront(nodeDto);
        }
        result.setCurrent(assembleNodeByScene(projectPath, meterialCode));

        Map<String, Object> before = (Map<String, Object>) sceneOml.get(BEFORE);
        List<Map<String, Object>> sonSceneList = (List<Map<String, Object>>) sceneOml.get(SUB_SCENE);
        List<Map<String, Object>> afterSceneList = (List<Map<String, Object>>) sceneOml.get(AFTER);

        String scenePath = Paths.get(bizTargetPath, meterialCode).toString();
        File[] files = FileUtil.ls(scenePath);
        // 处理场景单元
        for (File file : files) {
            if (file.isFile()) {
                continue;
            }
            String sceneUnitName = file.getName();
            StructureNodeDto nodeDto = assembleNodeBySceneUnit(projectPath, meterialCode, sceneUnitName);
            subNodeList.add(nodeDto);
            StructureLineDto lineDto = new StructureLineDto(IdUtil.fastSimpleUUID(), meterialCode, sceneUnitName);
            subLineSet.add(lineDto);
        }
        // 子场景
        Map<String, Object> sonMap = assembleStructureDiagramData(projectPath, meterialCode, true, sonSceneList);
        subNodeList.addAll((List<StructureNodeDto>) sonMap.getOrDefault(NODE, new ArrayList<>()));
        subLineSet.addAll((Set<StructureLineDto>) sonMap.getOrDefault(LINE, new HashSet<>()));
        // 同级前置
        Map<String, Object> beforeMap = assembleStructureDiagramData(projectPath, meterialCode, false,
                Collections.singletonList(before));
        siblingNodeList.addAll((List<StructureNodeDto>) beforeMap.getOrDefault(NODE, new ArrayList<>()));
        siblingLineSet.addAll((Set<StructureLineDto>) beforeMap.getOrDefault(LINE, new HashSet<>()));
        // 同级后置
        Map<String, Object> behindMap = assembleStructureDiagramData(projectPath, meterialCode, true, afterSceneList);
        siblingNodeList.addAll((List<StructureNodeDto>) behindMap.getOrDefault(NODE, new ArrayList<>()));
        siblingLineSet.addAll((Set<StructureLineDto>) behindMap.getOrDefault(LINE, new HashSet<>()));
        // 组装返回
        StructureDiagram subStructureDiagram = new StructureDiagram(subNodeList, subLineSet);
        result.setBehind(subStructureDiagram);
        StructureDiagram sblingStructureDiagram = new StructureDiagram(siblingNodeList, siblingLineSet);
        result.setSibling(sblingStructureDiagram);

        return Restful.<StructureDiagramDto>builder().data(result).build();
    }

    private Map<String, Object> assembleStructureDiagramData(String projectPath, String meterialCode, boolean isSource,
                                                             Collection<Map<String, Object>> sceneMaps) {
        Map<String, Object> resultMap = new HashMap<>();
        List<StructureNodeDto> nodeList = new ArrayList<>();
        Set<StructureLineDto> lineSet = new HashSet<>();
        for (Map<String, Object> sceneMap : sceneMaps) {
            String sceneName = sceneMap.getOrDefault("name", "").toString();
            if (CharSequenceUtil.isEmpty(sceneName)) {
                continue;
            }

            StructureNodeDto nodeDto = assembleNodeByScene(projectPath, sceneName);
            StructureLineDto lineDto = null;
            if (isSource) {
                lineDto = new StructureLineDto(IdUtil.fastSimpleUUID(), meterialCode, sceneName);
            } else {
                lineDto = new StructureLineDto(IdUtil.fastSimpleUUID(), sceneName, meterialCode);
            }
            nodeList.add(nodeDto);
            lineSet.add(lineDto);
        }
        resultMap.put("node", nodeList);
        resultMap.put("line", lineSet);
        return resultMap;
    }

    private Restful<StructureDiagramDto> getStructureDiagramDataBySceneUnit(String projectPath, String meterialCode,
                                                                            String fullPath) {
        List<StructureNodeDto> subNodeList = new ArrayList<>();
        Set<StructureLineDto> subLineSet = new HashSet<>();
        StructureDiagramDto result = new StructureDiagramDto();
        String bizTargetPath = Paths.get(projectPath).toString();

        // 场景单元 没有同级
        int start = fullPath.indexOf(ProjectConstants.BIZ_PARENT_FOLDER) + ProjectConstants.BIZ_PARENT_FOLDER.length()
                + 1;
        int end = fullPath.indexOf(meterialCode) - 1;
        String sceneName = fullPath.substring(start, end);
        Map<String, Object> sceneUnitOml = findSceneUnitReferBySceneName(bizTargetPath, sceneName, meterialCode);
        StructureNodeDto nodeDto = assembleNodeByScene(projectPath, sceneName);
        result.setFront(nodeDto);
        result.setCurrent(assembleNodeBySceneUnit(projectPath, sceneName, meterialCode));
        // 其下级为页面
        List<Map<String, Object>> subPageList = (List<Map<String, Object>>) sceneUnitOml.get(PAGE_PAGE_FLOW);

        for (Map<String, Object> subPage : subPageList) {
            String pageName = subPage.get("page_name").toString();
            if (CharSequenceUtil.isEmpty(pageName)) {
                continue;
            }
            subNodeList.add(assembleNodeByPage(projectPath, sceneName, meterialCode, pageName));
            StructureLineDto lineDto = new StructureLineDto(IdUtil.fastSimpleUUID(), meterialCode, pageName);
            subLineSet.add(lineDto);
        }
        StructureDiagram subStructureDiagram = new StructureDiagram();
        subStructureDiagram.setEdges(subLineSet);
        subStructureDiagram.setNodes(subNodeList);
        result.setBehind(subStructureDiagram);
        return Restful.<StructureDiagramDto>builder().data(result).build();
    }

    private Restful<StructureDiagramDto> getStructureDiagramOnlyScene(String projectPath) {
        String bizTargetPath = Paths.get(projectPath).toString();
        File[] fileList = FileUtil.ls(bizTargetPath);

        List<StructureNodeDto> nodeList = new ArrayList<>();
        Set<StructureLineDto> lineSet = new HashSet<>();

        for (File file : fileList) {
            if (!file.isDirectory()) {
                continue;
            }
            String sceneName = file.getName();
            Map<String, Object> sceneRefer = findSceneReferBySceneName(bizTargetPath, sceneName);
            String belong = sceneRefer.getOrDefault("belong", "").toString();
            if (belong.startsWith(CJ)) {
                // 子场景
                continue;
            }
            StructureNodeDto nodeDto = assembleNodeByScene(projectPath, sceneName);
            nodeList.add(nodeDto);

            lineSet.addAll(assembleLineDtoByScene(sceneRefer, sceneName));
        }
        StructureDiagramDto structureDiagramDto = new StructureDiagramDto();
        StructureDiagram structureDiagram = new StructureDiagram();
        structureDiagram.setEdges(lineSet);
        structureDiagram.setNodes(nodeList);

        structureDiagramDto.setSibling(structureDiagram);
        return Restful.<StructureDiagramDto>builder().data(structureDiagramDto).build();
    }

    /**
     * @param projectPath
     * @param map
     * @param sceneName
     * @return
     */
    private List<StructureLineDto> assembleLineDtoByScene(Map<String, Object> map, String sceneName) {
        List<StructureLineDto> lineList = new ArrayList<>();
        StructureLineDto lineDto = new StructureLineDto();
        Map<String, Object> before = (Map<String, Object>) map.getOrDefault(BEFORE, new HashMap<>());

        String prevCode = before.getOrDefault(NAME, "").toString();
        if (CharSequenceUtil.isNotEmpty(prevCode)) {
            lineDto.setId(IdUtil.fastSimpleUUID());
            lineDto.setSource(prevCode);
            lineDto.setTarget(sceneName);
            lineList.add(lineDto);
        }

        List<Map<String, Object>> after = (List<Map<String, Object>>) map.getOrDefault(AFTER, new ArrayList<>());
        for (Map<String, Object> afterItem : after) {
            lineDto = new StructureLineDto();
            String target = afterItem.getOrDefault(NAME, "").toString();
            if (CharSequenceUtil.isEmpty(target)) {
                continue;
            }
            lineDto.setId(IdUtil.fastSimpleUUID());
            lineDto.setSource(sceneName);
            lineDto.setTarget(target);
            lineList.add(lineDto);
        }

        return lineList;
    }

    /**
     * 组装节点
     *
     * @param projectPath
     * @param sceneName
     * @return
     */
    private StructureNodeDto assembleNodeByScene(String projectPath, String sceneName) {
        Map<String, Object> sceneMap = findSceneDataBySceneName(projectPath, sceneName);
        StructureNodeDto nodeDto = new StructureNodeDto();
        nodeDto.setType(SCENE);
        nodeDto.setId(sceneName);
        nodeDto.setLabel(sceneMap.get(AS_NAME).toString());
        nodeDto.setFullPath(Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName).toString());

        return nodeDto;
    }

    private StructureNodeDto assembleNodeBySceneUnit(String projectPath, String sceneName, String sceneUnitName) {
        Map<String, Object> sceneMap = findSceneUnitDataBySceneUnitName(projectPath, sceneName, sceneUnitName);
        StructureNodeDto nodeDto = new StructureNodeDto();
        nodeDto.setType(SCENE_UNIT);
        nodeDto.setId(sceneUnitName);

        nodeDto.setLabel(sceneMap.get(AS_NAME).toString());
        nodeDto.setFullPath(
                Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName, sceneUnitName).toString());

        return nodeDto;
    }

    private StructureNodeDto assembleNodeByPage(String projectPath, String sceneName, String sceneUnitName,
                                                String pageName) {
        Map<String, Object> sceneMap = findPageDataByName(projectPath, sceneName, sceneUnitName, pageName);
        StructureNodeDto nodeDto = new StructureNodeDto();
        nodeDto.setType(PAGE);
        nodeDto.setId(pageName);
        nodeDto.setLabel(sceneMap.get(AS_NAME).toString());
        nodeDto.setFullPath(Paths
                .get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName, sceneUnitName, pageName).toString());

        return nodeDto;
    }

    /**
     * 场景oml数据
     *
     * @param bizTargetPath
     * @param sceneName
     * @return
     */
    private Map<String, Object> findSceneReferBySceneName(String bizTargetPath, String sceneName) {
        String scenePath = Paths.get(bizTargetPath, sceneName).toString();

        String omlString = FileUtil.readString(scenePath, StandardCharsets.UTF_8);
        Map<String, Object> map = JSONUtil.toBean(omlString, Map.class);

        return map;
    }

    /**
     * 场景单元oml数据
     *
     * @param bizTargetPath
     * @param sceneName
     * @return
     */
    private Map<String, Object> findSceneUnitReferBySceneName(String bizTargetPath, String sceneName,
                                                              String sceneUnitName) {
        String unitPath = Paths
                .get(bizTargetPath, sceneName, sceneUnitName)
                .toString();

        String omlString = FileUtil.readString(unitPath, StandardCharsets.UTF_8);
        Map<String, Object> map = JSONUtil.toBean(omlString, Map.class);

        return map;
    }

    /**
     * 场景元数据
     *
     * @param sceneName
     * @return
     */
    private Map<String, Object> findSceneDataBySceneName(String projectPath, String sceneName) {
        String scenePath = Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName,
                sceneName + ProjectConstants.SUFFIX_SCEN_INFO).toString();

        String sceneDataString = FileUtil.readString(scenePath, StandardCharsets.UTF_8);
        Map<String, Object> map = JSONUtil.toBean(sceneDataString, Map.class);

        return (Map<String, Object>) map.getOrDefault("meta", new HashMap<>());
    }

    private Map<String, Object> findSceneUnitDataBySceneUnitName(String projectPath, String sceneName,
                                                                 String sceneUnitName) {
        String scenePath = Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName, sceneUnitName,
                sceneUnitName + ProjectConstants.SUFFIX_UNIT_INFO).toString();

        String sceneDataString = FileUtil.readString(scenePath, StandardCharsets.UTF_8);
        Map<String, Object> map = JSONUtil.toBean(sceneDataString, Map.class);

        return (Map<String, Object>) map.getOrDefault("meta", new HashMap<>());
    }

    private Map<String, Object> findPageDataByName(String projectPath, String sceneName, String sceneUnitName,
                                                   String pageName) {
        String scenePath = Paths
                .get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName, sceneUnitName, pageName + ".page.info")
                .toString();

        String sceneDataString = FileUtil.readString(scenePath, StandardCharsets.UTF_8);
        Map<String, Object> map = JSONUtil.toBean(sceneDataString, Map.class);

        return (Map<String, Object>) map.getOrDefault("meta", new HashMap<>());
    }
}
