package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneFlowMetadata.Line;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto.LineDto;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto.NodeDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.enums.ActivityEnums;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.enums.PmNodeTypeEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.resource.ResourceUtil;

public class TransformUtil {

	/**
	 * Flow的元数据转换为dto数据
	 *
	 * @param metadataFlow
	 * @return
	 */
//	public static SceneUnitDto.Flow transformFlowMetadataToDto(SceneUnitMetadata.Flow metadataFlow) {
//		SceneUnitDto.Flow dtoFlow = BeanUtil.copyProperties(metadataFlow, SceneUnitDto.Flow.class);
//		return dtoFlow;
//	}

	/**
	 * Flow的dto数据转换为元数据
	 *
	 * @param dtoFlow
	 * @return
	 */
//	public static SceneUnitMetadata.Flow transformFlowDtoToMetadata(SceneUnitDto.Flow dtoFlow) {
//		SceneUnitMetadata.Flow metadataFlow = BeanUtil.copyProperties(dtoFlow, SceneUnitMetadata.Flow.class);
//		return metadataFlow;
//	}

	/**
	 * 转换页面逻辑流的数据
	 */
//    public static void transformPageFlowJsMethod(String parentPath, List<PageComponentsTreeMetadata> sourceTree, List<PageCompMetadata> pageCompMetadata) {
//
//        for (PageCompMetadata comp : pageCompMetadata) {
//            PageCompMetadata.Reference pcr = comp.getReference();
//            List<String> flow = Optional.ofNullable(pcr.getPageFlow()).orElse(new ArrayList<>());
//            transformPageFlow(parentPath, sourceTree, flow);
//        }
//    }
//
//    private static void transformPageFlow(String parentPath, List<PageComponentsTreeMetadata> sourceTree, List<String> flow) {
//        for (String s : flow) {
//            if (StrUtil.isEmpty(s)) {
//                continue;
//            }
//            String key = s.replace(".", "_");
//            File flowFile = Paths.get(parentPath, s + Constants.SUFFIX_PFLO_INFO).toFile();
//            for (PageComponentsTreeMetadata componentsTreeMetadata : sourceTree) {
//                Map<String, JsMethodMetadata> jsMethodMetadataMaps = componentsTreeMetadata.getMethods();
//                if (!flowFile.exists()) {
//                    jsMethodMetadataMaps.remove(key);
//                    continue;
//                }
//                String flowText = FileUtil.readString(flowFile, CharsetUtil.CHARSET_UTF_8);
//                PageFlowMetadata pageFlowMetadata = JSON.parseObject(flowText, PageFlowMetadata.class);
//                JsMethodMetadata jsMethodMetadata = Optional.ofNullable(pageFlowMetadata.getSource().getJsMethod()).orElse(new JsMethodMetadata());
//                jsMethodMetadataMaps.put(key, jsMethodMetadata);
//                List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
//                if (CollUtil.isNotEmpty(pageFlows)) {
//                    transformPageFlow(parentPath, sourceTree, pageFlows);
//                }
//            }
//        }
//    }

	public static DataModelMetadata transform(Path path) {
		File file = path.toFile();
		String fileName = file.getName();
		DataModelMetadata metadata = new DataModelMetadata();
		DataModelMetadata.Meta meta = new DataModelMetadata.Meta();
		long dateTime = System.currentTimeMillis();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		meta.setName(fileName);
		meta.setFileName(fileName);
		DataModelMetadata.Reference reference = new DataModelMetadata.Reference();
		reference.setBelong(Constants.MODEL_CODE);
		DataModelMetadata.Source source = new DataModelMetadata.Source();
		source.setOriginal(OriginalEnums.create.name());
		source.setContent(FileUtil.readString(file));
		metadata.setMeta(meta);
		metadata.setSource(source);
		metadata.setReference(reference);
		return metadata;
	}

	public static TreeViewDto transform(ActivityEnums enums) {
		TreeViewDto treeViewDto = new TreeViewDto();
		treeViewDto.setCode(enums.name());
		treeViewDto.setName(enums.name());
		treeViewDto.setChildren(new ArrayList<>());
		return treeViewDto;
	}

	public static TreeViewDto transform(DomainMetadata metadata) {
		TreeViewDto viewDto = new TreeViewDto();
		DomainMetadata.Meta meta = metadata.getMeta();
		viewDto.setCode(meta.getCode());
		viewDto.setName(meta.getName());
		viewDto.setChildren(new ArrayList<>());
		return viewDto;
	}

	public static Set<TreeViewDto> transform(Map<String, DomainMetadata> domainMap) {
		Set<TreeViewDto> result = new HashSet<>();
		Map<String, TreeViewDto> viewMap = new HashMap<>();
		for (Map.Entry<String, DomainMetadata> entry : domainMap.entrySet()) {
			String key = entry.getKey();
			DomainMetadata domainMetadata = entry.getValue();
			TreeViewDto treeViewDto = TransformUtil.transform(domainMetadata);
			if (entry.getKey().startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
				result.add(treeViewDto);
				viewMap.put(key, treeViewDto);
			} else if (key.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
				TreeViewDto domainDto = viewMap.getOrDefault(domainMetadata.getReference().getBelong(),
						new TreeViewDto());
				List<TreeViewDto> children = Optional.ofNullable(domainDto.getChildren()).orElse(new ArrayList<>());
				children.add(treeViewDto);
				domainDto.setChildren(children);
			}

		}
		return result;
	}

	public static Map<String, TreeViewDto> transformToMap(Map<String, DomainMetadata> domainMap) {
		Map<String, TreeViewDto> result = new HashMap<>();
		for (Map.Entry<String, DomainMetadata> entry : domainMap.entrySet()) {
			DomainMetadata domainMetadata = entry.getValue();
			TreeViewDto treeViewDto = TransformUtil.transform(domainMetadata);
			result.put(entry.getKey(), treeViewDto);
		}
		return result;
	}

	public static DefinitionDto transform(SceneMetadata sceneMetadata) {
		SceneFlowMetadata flow = sceneMetadata.getSource().getFlow();
		String uniqueKey = "newProcess_" + sceneMetadata.getMeta().getCreateTime();
	
		DefinitionDto definitionDto = new DefinitionDto();
		definitionDto.setName(sceneMetadata.getMeta().getName() + "流程");
		definitionDto.setState(1);
		definitionDto.setVersion(1);
		definitionDto.setUniquekey(uniqueKey);
		definitionDto.setDescription(sceneMetadata.getMeta().getCode()+"场景流程");
		definitionDto.setParams(null);
		definitionDto.setId("");
		DefinitionDto.DefinitionContentDto definitionContentDto = new DefinitionDto.DefinitionContentDto();
		Map<String, NodeDto> nodes = transformFlowNode(flow.getNodes());
		Map<String, LineDto> lines = transformFlowLines(flow.getLines(), nodes.keySet());
		definitionContentDto.setUniquekey(uniqueKey);
		definitionContentDto.setAreas(new HashMap<>());
		definitionContentDto.setNodes(nodes);
		definitionContentDto.setLines(lines);
		definitionDto.setContent(JSONUtil.toJsonStr(definitionContentDto));
		return definitionDto;
	}

	/**
	 * @param lines
	 * @return
	 */
	private static Map<String, LineDto> transformFlowLines(Map<String, Line> lines, Set<String> nodeKeys) {
		Map<String, LineDto> res = new HashMap<>();
		for (Map.Entry<String, SceneFlowMetadata.Line> entry : lines.entrySet()) {
			String key = entry.getKey();
			SceneFlowMetadata.Line line = entry.getValue();
			String fromNodeKey = line.getFrom().getCell();
			String toNodeKey = line.getTo().getCell();
			if (!nodeKeys.contains(fromNodeKey) || !nodeKeys.contains(toNodeKey)) {
				continue;
			}
			DefinitionDto.LineDto lineDto = new DefinitionDto.LineDto();
			lineDto.setFrom(fromNodeKey);
			lineDto.setTo(toNodeKey);
			lineDto.setName(line.getLabel());
			lineDto.setLp("");
			res.put(key, lineDto);
		}
		return res;
	}

	public static Map<String, NodeDto> transformFlowNode(Map<String, SceneFlowMetadata.Node> nodes) {
		Map<String, NodeDto> pmNodes = new HashMap<>();
		DefinitionDto.NodeConfigDto nodeConfigDto = new DefinitionDto.NodeConfigDto();
		String template = ResourceUtil
				.readUtf8Str(ProjectConstants.PM_TEMPLATE_CLASSPATH + ProjectConstants.DEFAULT_NODE_PARAMS_JSON);
		nodeConfigDto.setParams(JSONUtil.toListMap(template));
		for (Map.Entry<String, SceneFlowMetadata.Node> entry : nodes.entrySet()) {
			String nodeKey = entry.getKey();
			SceneFlowMetadata.Node node = entry.getValue();
			String nodeType = node.getNodeType();
			if (!PmNodeTypeEnums.exist(nodeType)) {
				continue;
			}
			NodeDto nodeDto = new NodeDto();
			nodeDto.setKey(nodeKey);
			nodeDto.setName(node.getData().getName());
			nodeDto.setType(PmNodeTypeEnums.findEnumByFlowNodeType(nodeType).getPmNodeType());
			nodeDto.setLeft(node.getPosition().getX());
			nodeDto.setTop(node.getPosition().getY());
			if (nodeType.equals(PmNodeTypeEnums.TASK.getSceneFlowNodeType())) {
				nodeDto.setConfig(nodeConfigDto);
			}

			pmNodes.put(nodeKey, nodeDto);
		}
		return pmNodes;
	}

	/**
	 * @param list
	 * @param referenceMap
	 * @return
	 */
	public static List<TreeViewDto> transformPageRefToTree(List<OmlMetadata.Reference> pageRefs, Map<String, OmlMetadata.Reference> referenceMap) {
		Map<String, List<OmlMetadata.Reference>> unitRefMap = pageRefs.stream().collect(Collectors.groupingBy(OmlMetadata.Reference::getBelong));
		return unitRefMap.entrySet().stream().map(entry->{
			String code = entry.getKey();
			TreeViewDto treeViewDto = new TreeViewDto();
			treeViewDto.setCode(code);
			OmlMetadata.Reference unitReference = referenceMap.get(code);
			if (unitReference == null) {
				treeViewDto.setName(code);
			} else {
				treeViewDto.setName(unitReference.getName());
			}
			
			treeViewDto.setChildren(transform(entry.getValue()));
			return treeViewDto;
		}).toList();
	}

	/**
	 * @param value
	 * @return
	 */
	private static List<TreeViewDto> transform(List<OmlMetadata.Reference> values) {
		if (CollUtil.isEmpty(values)) {
			return new ArrayList<>();
		}
		return values.stream().map(item->{
			TreeViewDto treeViewDto = new TreeViewDto();
			treeViewDto.setCode(item.getCode());
			treeViewDto.setName(item.getName());
			return treeViewDto;
		}).toList();
	}
}
