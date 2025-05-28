/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.TmpService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;

/**
 * @author zhengfan
 * @date 2025年5月28日
 */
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
