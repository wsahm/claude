/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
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
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureNodeDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.StructureDiagramService;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年10月27日 TODO map换位pojo，拆分
 */

@Service
public class StructureDiagramImpl implements StructureDiagramService {
	private static final String SCENE = "scene";
	private static final String SCENE_UNIT = "sceneUnit";

	private static final String CJ = "CJ";
	private static final String NAME = "name";

	private final GlobalProperties globalProperties;

	public StructureDiagramImpl(GlobalProperties globalProperties) {
		this.globalProperties = globalProperties;
	}

	@Override
	public Restful<StructureDiagramDto> getStructureDiagramById(String projectName, String meterialCode) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

		if (CharSequenceUtil.isEmpty(meterialCode)) {
			return getStructureDiagramScene(projectPath);
		}
		return null;
	}

	Restful<StructureDiagramDto> getStructureDiagramScene(String projectPath) {
		String bizTargetPath = Paths.get(projectPath, ProjectConstants.BIZ_TRAGET_PARENT_FOLDER).toString();

		List<String> fileNameList = FileUtil.listFileNames(bizTargetPath);
		List<StructureNodeDto> nodeList = new ArrayList<>();
		Set<StructureLineDto> lineSet = new HashSet<>();

		for (String fileName : fileNameList) {
			File omlFile = FileUtil.touch(fileName + ProjectConstants.SUFFIX_SCEN_OML);

			String omlString = FileUtil.readString(omlFile, StandardCharsets.UTF_8);
			Map<String, Object> map = JSONUtil.toBean(omlString, Map.class);
			String belong = map.getOrDefault("belong", "").toString();

			if (belong.startsWith(CJ)) {
				// 子场景
				continue;
			}
			StructureNodeDto nodeDto = assembleNodeByScene(projectPath, fileName);
			nodeList.add(nodeDto);
			
			lineSet.addAll(assembleLineDto(map, fileName));
		}
		StructureDiagramDto structureDiagramDto = new StructureDiagramDto();
		StructureDiagram structureDiagram = new StructureDiagram();
		structureDiagram.setEdges(lineSet);
		structureDiagram.setNodes(nodeList);
		
		structureDiagramDto.setSibling(structureDiagram);;
		return Restful.<StructureDiagramDto>builder().data(structureDiagramDto).build();
	}

	/**
	 * 
	 * @param projectPath
	 * @param map
	 * @param sceneName
	 * @return
	 */
	List<StructureLineDto> assembleLineDto(Map<String, Object> map, String sceneName) {

		List<StructureLineDto> lineList = new ArrayList<>();
		StructureLineDto lineDto = new StructureLineDto();
		Map<String, Object> before = (Map<String, Object>) map.getOrDefault("before", new HashMap<>());

		String prevCode = before.getOrDefault(NAME, "").toString();
		lineDto.setSource(prevCode);
		lineDto.setTarget(sceneName);
		lineList.add(lineDto);	
		List<Map<String, Object>> after =  (List<Map<String, Object>>) map.getOrDefault("after", new ArrayList<>());
		for (Map<String, Object> afterItem : after) {
			lineDto = new StructureLineDto();
			String target = afterItem.getOrDefault(NAME, "").toString();
			lineDto.setSource(sceneName);
			lineDto.setTarget(target);
			lineList.add(lineDto);
		}

		return lineList;
	}

	StructureNodeDto assembleNodeByScene(String projectPath, String sceneName) {
		Map<String, Object> sceneMap = findSceneDataBySceneName(projectPath, sceneName);
		StructureNodeDto nodeDto = new StructureNodeDto();
		nodeDto.setType(SCENE);
		nodeDto.setId(sceneName);
		nodeDto.setLabel(sceneMap.get("as_name").toString());
		nodeDto.setFullPath(Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName).toString());

		return nodeDto;
	}

	/**
	 * oml数据
	 * 
	 * @param bizTargetPath
	 * @param sceneName
	 * @return
	 */
	Map<String, Object> findSceneReferBySceneName(String bizTargetPath, String sceneName) {
		String scenePath = Paths.get(bizTargetPath, sceneName).toString();

		String omlString = FileUtil.readString(scenePath, StandardCharsets.UTF_8);
		Map<String, Object> map = JSONUtil.toBean(omlString, Map.class);

		return map;
	}

	/**
	 * 场景元数据
	 * 
	 * @param projejectPath
	 * @param sceneName
	 * @return
	 */
	Map<String, Object> findSceneDataBySceneName(String projectPath, String sceneName) {
		String scenePath = Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName,
				sceneName + ProjectConstants.SUFFIX_SCEN_INFO).toString();

		String sceneDataString = FileUtil.readString(scenePath, StandardCharsets.UTF_8);
		Map<String, Object> map = JSONUtil.toBean(sceneDataString, Map.class);

		return (Map<String, Object>) map.getOrDefault("meta", new HashMap<>());
	}
}
