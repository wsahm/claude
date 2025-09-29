package com.sunsheen.mom.generate.strategy.impl.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.enums.ActivityEnums;
import com.sunsheen.mom.generate.pojo.enums.ViewMenuEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.generate.utils.TransformUtil;

import cn.hutool.core.collection.CollUtil;
import jakarta.annotation.Resource;

@Slf4j
@Service(ProjectConstants.TREE_VIEW)
public class TreeViewStrategy implements ViewStrategy<TreeViewDto> {

	@Resource
	private ViewStrategy<TreeViewDto> unitViewStrategy;

	@Autowired
	private String rootPath;
    @Resource
    private GlobalProperties globalProperties;
    @Resource
    private SystemPermissionService systemPermissionService;

    @Resource
    private DomainService domainService;

	@Override
	public TreeViewDto view(String rootPath, String projectName, String nodeCode) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		TreeViewDto result = new TreeViewDto();
		result.setCode(projectName);
		result.setName(projectName);
		List<TreeViewDto> children = new ArrayList<>();
		result.setChildren(children);
		OmlMetadata oml = OmlUtil.readOml(workPath, frontName);
		Map<String, OmlMetadata.Reference> ref = oml.getReference();

		for (ViewMenuEnums menuEnum : ViewMenuEnums.values()) {
			Reference reference = ref.get(menuEnum.getKey());
			// 不存在就创建一个
			if (Objects.isNull(reference) || reference.getCode().equals(ViewMenuEnums.VCS.getKey())) {
                reference = initReference(menuEnum, rootPath, projectName, ref);
                if (Objects.isNull(reference)) {
                    continue;
                }
			}
			if (menuEnum.equals(ViewMenuEnums.ENTERPRISE)) {
				TreeViewDto treeViewDto = new TreeViewDto(reference.getCode(), reference.getName());
				treeViewDto.setChildren(buildChildrenNode(reference.getCode(), ref));
				children.add(treeViewDto);
			}
			if (menuEnum.equals(ViewMenuEnums.FACTORY_OPERATIONS)) {
				TreeViewDto treeViewDto = new TreeViewDto(reference.getCode(), reference.getName(),
						buildFactoryNode(reference.getCode(), ref, projectName));
				children.add(treeViewDto);
			}
			if (menuEnum.equals(ViewMenuEnums.MODEL)) {
				TreeViewDto treeViewDto = new TreeViewDto(reference.getCode(), reference.getName());
				treeViewDto.setChildren(buildChildrenNode(reference.getCode(), ref));
				children.add(treeViewDto);
			}
            if (menuEnum.equals(ViewMenuEnums.VCS)) {
                TreeViewDto treeViewDto = new TreeViewDto(reference.getCode(), reference.getName());
                treeViewDto.setChildren(buildChildrenNode(reference.getCode(), ref));
                children.add(treeViewDto);
            }
		}

		return result;
	}

    private Reference initReference(ViewMenuEnums menuEnum, String rootPath, String projectName,
                                    Map<String, Reference> ref) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        Reference reference = new Reference();
        reference.setName(menuEnum.getName());
        reference.setCode(menuEnum.getKey());
        reference.setBelong("");
        OmlUtil.add(workPath, frontName, menuEnum.getKey(), reference);
        // 不是代码托管则直接创建
        if (!menuEnum.equals(ViewMenuEnums.VCS)) {
            ref.put(menuEnum.getKey(), reference);
            return reference;
        }
        // 如果是则需要检查是否有iam权限
        if (!globalProperties.getIam().getEnable()) {
            ref.put(menuEnum.getKey(), reference);
            return reference;
        }
        JWTPayload jwtPayload = JWTUtil.getJwtPayload();
        Restful<List<String>> resp = systemPermissionService.codesByAccountAndType(jwtPayload.getAccount(), globalProperties.getIam().getProjectPermissionTypeCode());
        if (!resp.isSuccess()) {
            log.error("用户信息获取失败, 原因：{}", resp.getMsg());
            throw new DasException("用户信息获取失败");
        }
        // 寻找是否有项目.gogs的权限
        if (!resp.getData().contains(projectName + ".gogs")) {
            return null;
        }
        ref.put(menuEnum.getKey(), reference);
        return reference;
    }

    /**
	 * 获取企业运营管控的子节点
	 * @param code
	 * @param ref
	 * @return
	 */
	private List<TreeViewDto> buildEnterpriseChildrenNode(String code, Map<String, Reference> ref) {
		List<TreeViewDto> children = new ArrayList<>();
		ref.forEach((key, value) -> {
			if (!key.startsWith(Constants.PRO_F_VIEW_CODE_PREFIX_PFV)) {
				return;
			}
			TreeViewDto treeViewDto = new TreeViewDto(value.getCode(), value.getName());
			treeViewDto.addAttachment(CREATE_TIME, value.getCreateTime());
			treeViewDto.addAttachment("belong", value.getBelong());
			children.add(treeViewDto);
		});
		return children;
	}

	private List<TreeViewDto> buildFactoryNode(String code, Map<String, OmlMetadata.Reference> ref,
			String projectName) {
		List<TreeViewDto> data = buildChildrenFactoryNode(code, ref, projectName);
		sortByCreateTime(data);
		return data;

	}

	private void sortByCreateTime(List<TreeViewDto> data) {
		if (CollUtil.isEmpty(data)) {
			return;
		}
        CollUtil.sort(data, (o1, o2) -> {
            if (Objects.isNull(o1.getAttachments()) || Objects.isNull(o2.getAttachments())) {
                return 0;
            }
            long sub = o2.getAttachmentLong(CREATE_TIME) - o1.getAttachmentLong(CREATE_TIME);
            if (sub > 0L) {
                return 1;
            }
            if (sub == 0L) {
                return 0;
            }
            return -1;
        });
		for (TreeViewDto item : data) {
			sortByCreateTime(item.getChildren());
		}
	}

	/**
	 * 获取传入节点及其所有子节点
	 *
	 * @param code
	 * @param ref
	 * @return
	 */
	private List<TreeViewDto> buildChildrenFactoryNode(String code, Map<String, OmlMetadata.Reference> ref,
			String projectName) {
		List<TreeViewDto> children = new ArrayList<>();
		TreeViewDto factoryNode = buildFactoryProcessNode();
		TreeViewDto viewNode = buildFactoryViewNode();
		TreeViewDto modelNode = buildFactoryModelNode();
		TreeViewDto businessSceneNode = buildFactorySceneNode();
		// 到工厂级
		if (code.startsWith(Constants.PRO_FACTORY_CODE_PREFIX_PROF)) {
			children.add(modelNode);
			children.add(viewNode);
			children.add(factoryNode);
			children.add(businessSceneNode);
		}
        Restful<List<ViewDto>> restful = domainService.list(projectName);
        List<ViewDto> domainList = restful.getData();

		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (!code.equals(belong)) {
				continue;
			}
			if (key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW) || key.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
				continue;
			}

			// 对场景单元做特殊处理，后续根据活动分组
			if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				List<TreeViewDto> viewDtos = unitViewStrategy.view(key, ref);
				for (TreeViewDto view : viewDtos) {
					view.setAttachments(
							Map.of("activity", Objects.isNull(value.getActivity()) ? "" : value.getActivity()));
				}
				children.addAll(viewDtos);
				continue;
			}
			TreeViewDto treeViewDto = new TreeViewDto();
			treeViewDto.setCode(key);
			treeViewDto.setName(value.getName());
			treeViewDto.addAttachment(CREATE_TIME, value.getCreateTime());
			treeViewDto.setChildren(buildChildrenFactoryNode(key, ref, projectName));
			// 对工厂业务流程做特殊处理
			if (key.startsWith(Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR)) {
				factoryNode.getChildren().add(treeViewDto);
				continue;
			}
			// 工厂视图
			if (key.startsWith(Constants.PRO_FACTORY_VIEW_CODE_PREFIX_PFR)) {
				viewNode.getChildren().add(treeViewDto);
				continue;
			}
			// 工厂模型
			if (key.startsWith(Constants.PRO_FACTORY_MODEL_CODE_PREFIX_PFR)) {
				modelNode.getChildren().add(treeViewDto);
				continue;
			}
			if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
                // 场景需要增加所属主业务域
                if (StrUtil.isNotBlank(value.getDomain())) {
                    treeViewDto.addAttachment("domainName", getDomainNameByCode(value.getDomain(), domainList));
                }
				businessSceneNode.getChildren().add(treeViewDto);
				continue;
			}
			children.add(treeViewDto);
		}

		return children;
	}

    private Object getDomainNameByCode(String domain, List<ViewDto> domainList) {
        for (ViewDto item : domainList) {
            if (item.getCode().equals(domain)) {
                return item.getName();
            }
        }
        return "";
    }

    private TreeViewDto buildFactoryModelNode() {
		TreeViewDto res = new TreeViewDto();
		res.setCode("factory-model");
		res.setName("工厂模型");
		res.setChildren(new ArrayList<>());

		return res;
	}

	/**
	 * @return
	 */
	private TreeViewDto buildFactoryViewNode() {
		TreeViewDto factoryNode = new TreeViewDto();
		factoryNode.setCode("factory-view");
		factoryNode.setName("工厂视图");
		factoryNode.setChildren(new ArrayList<>());

		return factoryNode;
	}

	/**
	 * @return
	 */
	private TreeViewDto buildFactorySceneNode() {
		TreeViewDto res = new TreeViewDto();
		res.setCode("factory-scene");
		res.setName("业务场景");
		res.setChildren(new ArrayList<>());
		return res;
	}

	/**
	 * @return
	 */
	private TreeViewDto buildFactoryProcessNode() {
		TreeViewDto factoryNode = new TreeViewDto();
		factoryNode.setCode(Constants.PRO_FACTORY_PROCESS_NODE_CODE);
		factoryNode.setName("工厂业务流程");
		factoryNode.setChildren(new ArrayList<>());

		return factoryNode;
	}

	/**
	 * 获取工厂业务运行下所有子节点
	 */
	private List<TreeViewDto> buildFactoryNode(String code, Map<String, OmlMetadata.Reference> ref) {
		List<TreeViewDto> res = new ArrayList<>();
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
			List<TreeViewDto> children = key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW) ? buildSceneNode(key, ref)
					: key.startsWith(Constants.PROFESSIONAL_CODE_PREFIX_PRO)
							|| key.startsWith(Constants.PRO_FACTORY_CODE_PREFIX_PROF) ? buildFactoryNode(key, ref)
									: new ArrayList<>();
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
		List<TreeViewDto> domainChildren = Optional.ofNullable(doaminTreeViewDto.getChildren())
				.orElse(new ArrayList<>());
		domainChildren.add(treeViewDto);
		doaminTreeViewDto.setChildren(domainChildren);
		return doaminTreeViewDto;
	}

	/**
	 * 获取指定工工厂下的节点
	 * 
	 * @param code
	 * @param ref
	 * @param domainMap
	 * @return
	 */
	private List<TreeViewDto> buildSceneNode(String code, Map<String, OmlMetadata.Reference> ref) {
		List<TreeViewDto> res = new ArrayList<>();
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			OmlMetadata.Reference value = entry.getValue();
			String belong = value.getBelong();
			if (code.equals(belong) && key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				Map<String, TreeViewDto> activityMap = ActivityEnums.findAllEnums().stream()
						.map(TransformUtil::transform).collect(Collectors.toMap(TreeViewDto::getCode, v -> v));
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.setChildren(buildUnitChildrenNode(key, ref, activityMap));
				res.add(treeViewDto);
			}
		}
		return res;

	}

	/**
	 * 组装oml中节点
	 *
	 * @param code
	 * @param ref
	 * @return
	 */
	private List<TreeViewDto> buildUnitChildrenNode(String code, Map<String, OmlMetadata.Reference> ref,
			Map<String, TreeViewDto> activityMap) {
		for (Map.Entry<String, OmlMetadata.Reference> entry : ref.entrySet()) {
			String key = entry.getKey();
			Reference value = entry.getValue();
			String belong = value.getBelong();
			if (code.equals(belong) && key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				String activity = value.getActivity();
				TreeViewDto activityViewDto = activityMap.getOrDefault(activity, new TreeViewDto());
				List<TreeViewDto> itemChildren = Optional.ofNullable(activityViewDto.getChildren())
						.orElse(new ArrayList<>());
				TreeViewDto treeViewDto = new TreeViewDto();
				treeViewDto.setCode(key);
				treeViewDto.setName(value.getName());
				treeViewDto.setChildren(buildChildrenNode(key, ref));
				itemChildren.add(treeViewDto);
				activityViewDto.setChildren(itemChildren);
			}
		}
		return activityMap.values().stream().toList();
	}

	/**
	 * 获取传入节点及其所有子节点
	 * 
	 * @param code
	 * @param ref
	 * @return
	 */
	private List<TreeViewDto> buildChildrenNode(String code, Map<String, OmlMetadata.Reference> ref) {
		List<TreeViewDto> children = new ArrayList<>();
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

}
