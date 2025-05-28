/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata.FlowChildren;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.TmpService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @date 2025年5月28日
 */
@Slf4j
@Service
public class TmpServiceImpl implements TmpService {

	private final String rootPath;

	private final IamApi iamApi;

	public TmpServiceImpl(GlobalProperties globalProperties, IamApi iamApi) {

		this.rootPath = globalProperties.getProject().getRootPath();
		this.iamApi = iamApi;
	}

	@Override
	public Restful<?> changeScene(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(frontWork, frontName,
				Constants.SCENE_CODE_PREFIX_CJ);
		if (CollUtil.isEmpty(references)) {
			return Restful.error("场景不存在");
		}
		for (OmlMetadata.Reference reference : references) {
			String belong = reference.getBelong();
			if (StrUtil.isNotEmpty(belong) && belong.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
				String factoryCode = OmlUtil.findBelong(frontWork, frontName, belong);
				String sceneCode = reference.getCode();
				Path path = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, sceneCode,
						sceneCode + Constants.SUFFIX_SCEN_INFO);
				SceneMetadata metadata = FileUtil.readJsonToBean(path, SceneMetadata.class);
				metadata.getReference().setBelong(factoryCode);
				FileUtil.writeString(metadata, path);
			}
		}
		return Restful.ok("初始化成功");
	}

	@Override
	public Restful<?> changeSceneUnit(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		Map<String, Reference> referenceMap = omlMetadata.getReference();
		List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(referenceMap,
				Constants.SCENE_UNIT_CODE_PREFIX_DY);
		if (CollUtil.isEmpty(references)) {
			return Restful.error("场景单元不存在");
		}
		for (OmlMetadata.Reference reference : references) {
			String unitCode = reference.getCode();
			List<String> pageCodes = OmlUtil.findChild(frontWork, frontName, unitCode).stream()
					.filter(item -> item.startsWith(Constants.PAGE_CODE_PREFIX_PG)).toList();
			if (CollUtil.isEmpty(pageCodes)) {
				continue;
			}
			Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode,
					unitCode + Constants.SUFFIX_UNIT_INFO);
			if (!path.toFile().exists()) {
				log.error(path + "不存在");
				continue;
			}
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(path, SceneUnitMetadata.class);
			SceneUnitMetadata.Flow flow = Optional.ofNullable(metadata.getSource().getFlow())
					.orElse(new SceneUnitMetadata.Flow());
			List<SceneUnitMetadata.FlowChildren> flowChildren = new ArrayList<>();
			List<SceneUnitMetadata.Edge> edges = new ArrayList<>();
			flow.setChildren(flowChildren);
			flow.setEdges(edges);

			for (String pageCode : pageCodes) {
				OmlMetadata.Reference pageReference = OmlUtil.findReference(referenceMap, pageCode);
				SceneUnitMetadata.FlowChildren pageChild = transformUnitPageNode(pageReference);
				flowChildren.add(pageChild);
				List<String> pageFlowCodes = OmlUtil.findChild(frontWork, frontName, pageCode);
				if (CollUtil.isEmpty(pageFlowCodes)) {
					continue;
				}
				for (String pageFlowCode : pageFlowCodes) {
					OmlMetadata.Reference pageFlowReference = OmlUtil.findReference(referenceMap, pageFlowCode);
					SceneUnitMetadata.FlowChildren pageFlowChild = transformUnitPageFlowNode(pageFlowReference);
					flowChildren.add(pageFlowChild);

					SceneUnitMetadata.Edge edge = new SceneUnitMetadata.Edge();
					edge.setSource(pageCode);
					edge.setTarget(pageFlowCode);
					edge.setId(pageCode + pageFlowCode);
					edges.add(edge);
				}
			}
			metadata.getSource().setFlow(flow);
			FileUtil.writeString(metadata, path);
		}

		return Restful.builder().build();
	}

	/**
	 * @param pageFlowReference
	 * @return
	 */
	private FlowChildren transformUnitPageFlowNode(Reference pageFlowReference) {
		SceneUnitMetadata.FlowChildren pageFlowChild = new SceneUnitMetadata.FlowChildren();
		pageFlowChild.setAsName(pageFlowReference.getName());
		pageFlowChild.setLabel(pageFlowReference.getName());
		pageFlowChild.setId(pageFlowReference.getCode());
		pageFlowChild.setShape(ProjectConstants.PAGE_FLOW);
		pageFlowChild.setWidth(180);
		pageFlowChild.setHeight(32);
		return pageFlowChild;
	}

	/**
	 * @param pageReference
	 * @return
	 */
	private FlowChildren transformUnitPageNode(Reference pageReference) {
		SceneUnitMetadata.FlowChildren pageChild = new SceneUnitMetadata.FlowChildren();
		pageChild.setAsName(pageReference.getName());
		pageChild.setLabel(pageReference.getName());
		pageChild.setId(pageReference.getCode());
		pageChild.setShape(ProjectConstants.PAGE);
		pageChild.setWidth(160);
		pageChild.setHeight(140);
		return pageChild;
	}

	@Override
	public Restful<?> copyIamData(String type, String oldIamUrl, String newIamUrl) {
		URI oldlUri = URI.create(oldIamUrl);
		URI newUri = URI.create(newIamUrl);
		// 先获取旧数据，避免旧数据不可访问，删除了新数据
		IamTypeDto oldIamTypeDto = iamApi.findTypeByCode(oldlUri, type).getBody().getData();
		List<PermissionsDto> permissionsDtos = iamApi.findPermissionByType(oldlUri, oldIamTypeDto.getId()).getBody()
				.getData();

		// 先判断新的iam中是否有这个权限类型,有的话就删除
		DasResponse<IamTypeDto> dasResponse = iamApi.findTypeByCode(newUri, type).getBody();
		if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
			iamApi.delTypeByCode(newUri, type);
		}
		// 拿到最新的权限类型
		IamTypeDto newIamType = iamApi.addType(newUri, oldIamTypeDto).getBody().getData();
		// 将全选数据加入到新的数据库中
		addPermissions(newUri, newIamType, null, permissionsDtos);
		return Restful.ok(newIamUrl);
	}

	private void addPermissions(URI newUri, IamTypeDto newIamType, PermissionsDto parent,
			List<PermissionsDto> permissionsDtos) {
		if (ObjectUtil.isNotEmpty(parent)) {
			parent.setChildren(null);
		}
		for (PermissionsDto permissionsDto : permissionsDtos) {
			permissionsDto.setParent(parent);
			permissionsDto.setType(newIamType);
			iamApi.addPermissions(newUri, permissionsDto);
			if (CollUtil.isNotEmpty(permissionsDto.getChildren())) {
				addPermissions(newUri, newIamType, permissionsDto, permissionsDto.getChildren());
			}
		}
	}

}
