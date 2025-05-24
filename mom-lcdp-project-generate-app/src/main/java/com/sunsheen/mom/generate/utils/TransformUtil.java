package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.enums.ActivityEnums;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;

import cn.hutool.core.bean.BeanUtil;

public class TransformUtil {

	/**
	 * Flow的元数据转换为dto数据
	 *
	 * @param metadataFlow
	 * @return
	 */
	public static SceneUnitDto.Flow transformFlowMetadataToDto(SceneUnitMetadata.Flow metadataFlow) {
		SceneUnitDto.Flow dtoFlow = BeanUtil.copyProperties(metadataFlow, SceneUnitDto.Flow.class);
		return dtoFlow;
	}

	/**
	 * Flow的dto数据转换为元数据
	 *
	 * @param dtoFlow
	 * @return
	 */
	public static SceneUnitMetadata.Flow transformFlowDtoToMetadata(SceneUnitDto.Flow dtoFlow) {
		SceneUnitMetadata.Flow metadataFlow = BeanUtil.copyProperties(dtoFlow, SceneUnitMetadata.Flow.class);
		return metadataFlow;
	}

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
		treeViewDto.setChildren(new HashSet<>());
		return treeViewDto;
	}

	public static TreeViewDto transform(DomainMetadata metadata) {
		TreeViewDto viewDto = new TreeViewDto();
		DomainMetadata.Meta meta = metadata.getMeta();
		viewDto.setCode(meta.getCode());
		viewDto.setName(meta.getName());
		viewDto.setChildren(new HashSet<>());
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
				Set<TreeViewDto> children = Optional.ofNullable(domainDto.getChildren()).orElse(new HashSet<>());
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
}
