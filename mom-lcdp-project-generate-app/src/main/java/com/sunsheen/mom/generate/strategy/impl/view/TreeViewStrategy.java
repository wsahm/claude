package com.sunsheen.mom.generate.strategy.impl.view;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.enums.ActivityEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.TransformUtil;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;

@Service(ProjectConstants.TREE_VIEW)
public class TreeViewStrategy implements ViewStrategy<TreeViewDto> {

	@Override
	public TreeViewDto view(String rootPath, String projectName, String nodeCode) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
		if (!file.exists()) {
			return null;
		}
		String domainData = FileUtil.readUtf8String(file);

		Map<String, DomainMetadata> domainMap = JSONUtil.toBean(domainData,
				new TypeReference<Map<String, DomainMetadata>>() {
				}, false);

		TreeViewDto result = new TreeViewDto();
		result.setCode(projectName);
		result.setName(projectName);
		Set<TreeViewDto> children = new HashSet<>();
		result.setChildren(children);
		OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> ref = oml.getReference();

		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (key.equals(ProjectConstants.ENTERPRISE)) {
				TreeViewDto treeViewDto = new TreeViewDto(value.getCode(), value.getName());
				children.add(treeViewDto);
			}
			if (key.equals(ProjectConstants.FACTORY)) {
				TreeViewDto treeViewDto = new TreeViewDto(value.getCode(), value.getName(),
						buildFactoryNode(ProjectConstants.FACTORY, ref, domainMap));

				children.add(treeViewDto);

			}
			if (key.equals(ProjectConstants.MODEL)) {
				TreeViewDto treeViewDto = new TreeViewDto(value.getCode(), value.getName());
				children.add(treeViewDto);
			}

		}
		return result;
	}

	/**
	 * @param assembleChildrenNode
	 * @return
	 */
	private Set<TreeViewDto> buildFactoryNode(String code, Map<String, OmlMetadata.Reference> ref,
			Map<String, DomainMetadata> domainMap) {
		Set<TreeViewDto> res = new HashSet<>();
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			OmlMetadata.Reference value = entry.getValue();
			String belong = value.getBelong();
			if (!belong.equals(code)) {
				continue;
			}
			TreeViewDto treeViewDto = new TreeViewDto();
			treeViewDto.setCode(key);
			treeViewDto.setName(value.getName());
			Set<TreeViewDto> children = key.startsWith(Constants.PRO_FACTORY_CODE_PREFIX_PROF)
					? buildSceneNode(key, ref, domainMap)
					: key.startsWith(Constants.PROFESSIONAL_CODE_PREFIX_PRO) ? buildFactoryNode(key, ref, domainMap)
							: new HashSet<>();
			treeViewDto.setChildren(children);
			res.add(treeViewDto);
		}

		return res;
	}

	/**
	 * 组装域节点
	 *
	 * @param treeViewDto       其子节点
	 * @param code              编码
	 * @param domainTreeViewMap
	 * @return
	 */
	private TreeViewDto getDomainTreeViewDto(TreeViewDto treeViewDto, String code,
			Map<String, TreeViewDto> domainTreeViewMap) {
		TreeViewDto doaminTreeViewDto = domainTreeViewMap.get(code);
		Set<TreeViewDto> domainChildren = Optional.ofNullable(doaminTreeViewDto.getChildren()).orElse(new HashSet<>());
		domainChildren.add(treeViewDto);
		doaminTreeViewDto.setChildren(domainChildren);
		return doaminTreeViewDto;
	}

	/**
	 * 转为域节点
	 * 
	 * @param domainMap
	 * @return
	 */
	private Set<TreeViewDto> transform(Map<String, DomainMetadata> domainMap) {
		Set<TreeViewDto> result = new HashSet<>();
		Map<String, TreeViewDto> viewMap = new HashMap<>();
		for (Map.Entry<String, DomainMetadata> entry : domainMap.entrySet()) {
			String key = entry.getKey();
			DomainMetadata domainMetadata = entry.getValue();
			// 这里必须转一下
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

	/**
	 * 遍历域数据转为返回节点Map
	 *
	 * @param domainMap
	 * @return
	 */
	private Map<String, TreeViewDto> convertDomainMetadataMapToTreeViewDtoMap(Map<String, DomainMetadata> domainMap) {
		Map<String, TreeViewDto> result = new HashMap<>();
		for (Map.Entry<String, DomainMetadata> entry : domainMap.entrySet()) {
			// 这里必须转一下
			DomainMetadata domainMetadata = entry.getValue();
			TreeViewDto treeViewDto = TransformUtil.transform(domainMetadata);
			result.put(entry.getKey(), treeViewDto);
		}
		return result;
	}

	private Set<TreeViewDto> buildChildrenNode(String code, Map<String, OmlMetadata.Reference> ref) {
		Set<TreeViewDto> children = new HashSet<>();
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (code.equals(belong)) {
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.setChildren(buildChildrenNode(key, ref));
				children.add(treeViewDto);
			}

		}
		return children;
	}

	/**
	 * 获取指定工工厂下的节点
	 * 
	 * @param code
	 * @param ref
	 * @param domainMap
	 * @return
	 */
	private Set<TreeViewDto> buildSceneNode(String code, Map<String, OmlMetadata.Reference> ref,
			Map<String, DomainMetadata> domainMap) {
		Set<TreeViewDto> res = new HashSet<>();
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			OmlMetadata.Reference value = entry.getValue();
			String belong = value.getBelong();
			if (code.equals(belong) && key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				Map<String, TreeViewDto> domainTreeViewMap = convertDomainMetadataMapToTreeViewDtoMap(domainMap);
				Map<String, TreeViewDto> activityMap = ActivityEnums.findAllEnums().stream()
						.map(TransformUtil::transform).collect(Collectors.toMap(TreeViewDto::getCode, v -> v));
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.setChildren(buildUnitChildrenNode(key, ref, activityMap));
				TreeViewDto subDoaminTreeViewDto = getDomainTreeViewDto(treeViewDto, value.getDomain(),
						domainTreeViewMap);
				DomainMetadata subDomainMetadata = domainMap.get(value.getDomain());
				String subDomainBelong = subDomainMetadata.getReference().getBelong();
				TreeViewDto domainTreeViewDto = getDomainTreeViewDto(subDoaminTreeViewDto, subDomainBelong,
						domainTreeViewMap);
				res.add(domainTreeViewDto);
			}
		}
		res.addAll(transform(domainMap));
		res.forEach(item -> item.setChildren(item.getChildren().stream().map(child -> child.getChildren())
				.flatMap(Set::stream).collect(Collectors.toSet())));
		return res;

	}

	/**
	 * 组装oml中节点
	 *
	 * @param code
	 * @param ref
	 * @return
	 */
	private Set<TreeViewDto> buildUnitChildrenNode(String code, Map<String, OmlMetadata.Reference> ref,
			Map<String, TreeViewDto> activityMap) {
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (code.equals(belong) && key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				String activity = value.getActivity();
				TreeViewDto activityViewDto = activityMap.getOrDefault(activity, new TreeViewDto());
				Set<TreeViewDto> itemChildren = activityViewDto.getChildren();
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.setChildren(buildChildrenNode(key, ref));
				itemChildren.add(treeViewDto);
				activityViewDto.setChildren(itemChildren);

			}
		}
		return activityMap.values().stream().collect(Collectors.toSet());
	}

}
