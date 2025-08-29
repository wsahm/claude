package com.sunsheen.mom.generate.strategy.impl.compile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.sunsheen.mom.system.service.PermissionService;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.utils.IamUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;

/**
 * 场景单元编译成oml的解析类
 */
@Slf4j
@Service(Constants.SUFFIX_UNIT_INFO)
public class SceneUnitCompileStrategy implements CompileStrategy<SceneUnitMetadata> {

	private final GlobalProperties globalProperties;

	private final BaseSourceApi baseSourceApi;

	private final String rootPath;
    private final SystemPermissionService systemPermissionService;
    private final PermissionTypeService permissionTypeService;
    private final SystemUserService systemUserService;

	public SceneUnitCompileStrategy(GlobalProperties globalProperties, BaseSourceApi baseSourceApi,
                                    SystemPermissionService systemPermissionService, PermissionTypeService permissionTypeService, SystemUserService systemUserService) {
		this.globalProperties = globalProperties;
		this.baseSourceApi = baseSourceApi;
		this.rootPath = globalProperties.getProject().getRootPath();
        this.systemPermissionService = systemPermissionService;
        this.permissionTypeService = permissionTypeService;
        this.systemUserService = systemUserService;
    }

	@Override
	public OmlMetadata.Reference compile(String path) {
		SceneUnitMetadata metadata = getMetadata(path, SceneUnitMetadata.class);
        if (metadata == null) {
            log.error("{}为空", path);
            return null;
        }
		OmlMetadata.Reference reference = new OmlMetadata.Reference();
		reference.setCode(metadata.getMeta().getCode());
		reference.setName(metadata.getMeta().getName());
		reference.setCreateTime(metadata.getMeta().getCreateTime());
		reference.setOriginal(
				Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
		String belong = metadata.getReference().getBelong();
		if (StrUtil.isEmpty(belong)) {
			belong = Paths.get(path).getParent().getParent().getFileName().toString();
		}
		reference.setModel(Optional.ofNullable(metadata.getReference().getDataModels())
				.orElse(new ArrayList<>()).stream().collect(Collectors.toSet()));
		reference.setBelong(belong);
		return reference;
	}

	@Override
	public BaseSourceDownload downBaseSource(BaseSourceDownload baseSourceDownload) {
		String version = baseSourceDownload.getSourceVersion();
		String code = baseSourceDownload.getSourceCode();
		File destinationFile = Paths
				.get(globalProperties.getBaseSource().getLocalPath(), code, version, code + ProjectConstants.SUFFIX_HPK)
				.toFile();
		if (!destinationFile.exists()) {
			// 资源不存在再去下载
			String id = baseSourceDownload.getId();
			Resource resource = baseSourceApi.downloadFile(id);
			if (resource != null && resource.exists()) {
				try (InputStream inputStream = resource.getInputStream()) {
					FileUtil.writeFromStream(inputStream, destinationFile);
					baseSourceDownload.setIsDownSuccess(true);
				} catch (IOException e) {
					baseSourceDownload.setIsDownSuccess(false);
				}
			} else {
				baseSourceDownload.setIsDownSuccess(false);
			}
		}
		return baseSourceDownload;
	}

	@Override
	public void loadScene(BaseSourceDownload baseSourceDownload, String projectName, String sceneCode) {
		String outDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR).toString();
		if (ProjectConstants.SCENE_UNIT.equals(baseSourceDownload.getSourceType())) {
			String code = baseSourceDownload.getSourceCode();
			Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, code,
					code + Constants.SUFFIX_UNIT_INFO);
			// 场景单元在当前当前存在或在其他场景存在
			if (path.toFile().exists() || OmlUtil.exist(rootPath, projectName, code)) {
				return;
			}
			// 解压场景单元hpk
			String hpkFilePath = Paths.get(globalProperties.getBaseSource().getLocalPath(), code,
					baseSourceDownload.getSourceVersion(), code + ProjectConstants.SUFFIX_HPK).toString();
			ZipUtil.unzip(hpkFilePath, Paths.get(outDir, code).toString());
			moveObjectContent(outDir, code, projectName);
			moveSceneContent(outDir, code, sceneCode, projectName);
			// 处理域信息
			loadDomainInfo(outDir, code, projectName);
			// 清空目录
			FileUtil.clean(outDir);
		}
	}

	@Override
	public void buildMeta(List<BaseSourceDownload> baseSourceDownloads, String projectName, String sceneCode) {
		for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
			String code = baseSourceDownload.getSourceCode();
			buildMeta(projectName, sceneCode, code);
		}
	}

	@Override
	public ObjectDataMetadata getObjectDataMetadata(String projectName, String sceneCode, String code) {
		String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, code,
				code + Constants.SUFFIX_UNIT_INFO).toString();
		SceneUnitMetadata sceneUnitMetadata = getMetadata(path, SceneUnitMetadata.class);
		return sceneUnitMetadata.getReference().getObjectData();
	}

	@Override
	public boolean infoFileExist(String projectName, String sceneCode, String code) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, code,
				code + Constants.SUFFIX_UNIT_INFO).toFile();
		return file.exists();
	}

	@Override
	public void delete(String projectName, String sceneCode, String code) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, code).toFile();
		// 删文件
		FileUtil.del(file);
		// 删除.oml文件内容
		List<String> codeList = OmlUtil.delete(rootPath, projectName, code);
		// 删除IAM中权限
		IamUtil.deleteIamPermission(globalProperties, systemPermissionService, projectName, codeList);
	}

	@Override
	public void addPermission(String projectName, String sceneCode, String newCode) {
		IamUtil.addIamPermission(globalProperties, systemPermissionService, permissionTypeService, systemUserService, projectName, sceneCode, newCode);
	}

	private void buildMeta(String projectName, String sceneCode, String sceneUnitCode) {
		Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode,
				sceneUnitCode + Constants.SUFFIX_UNIT_INFO);
		SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(path, SceneUnitMetadata.class);
		// 表示来源是基础资源库
		sceneUnitMetadata
				.setSource(Optional.ofNullable(sceneUnitMetadata.getSource()).orElse(new SceneUnitMetadata.Source()));
		sceneUnitMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
		sceneUnitMetadata.getReference().setBelong(sceneCode);
		FileUtil.writeString(sceneUnitMetadata, path);
		File[] sceneUnitFiles = FileUtil.ls(path.getParent());
		for (File unitFile : sceneUnitFiles) {
			String unitName = unitFile.getName();
			if (unitName.startsWith(Constants.PAGE_CODE_PREFIX_PG) && unitFile.isFile()) {
				Path pagePath = Paths.get(unitFile.getPath());
				PageMetadata pageMetadata = FileUtil.readJsonToBean(pagePath, PageMetadata.class);
				pageMetadata.setSource(Optional.ofNullable(pageMetadata.getSource()).orElse(new PageMetadata.Source()));
				pageMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
				FileUtil.writeString(pageMetadata, pagePath);
			} else if (unitName.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL) && unitFile.isFile()) {
				Path plPath = Paths.get(unitFile.getPath());
				PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(plPath, PageFlowMetadata.class);
				pageFlowMetadata.setSource(
						Optional.ofNullable(pageFlowMetadata.getSource()).orElse(new PageFlowMetadata.Source()));
				pageFlowMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
				FileUtil.writeString(pageFlowMetadata, plPath);
			}
		}
	}

	/**
	 * 移动场景文件
	 */
	private void moveSceneContent(String tmpPath, String sceneUnitCode, String sceneCode, String projectName) {
		String scenePath = Paths.get(tmpPath, sceneUnitCode).toString();
		// 场景单元在场景下
		Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ,
				sceneCode);
		File[] files = FileUtil.ls(scenePath);
		for (File file : files) {
			if (file.isDirectory() && file.getName().startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				// 移动场景目录
				FileUtil.move(file.toPath(), target, false);
			}
		}
	}

	/**
	 * 移动对象文件，临时目录移动至工程目录
	 */
	private void moveObjectContent(String tmpPath, String sceneName, String projectName) {
		Path src = Paths.get(tmpPath, sceneName, Constants.MODEL_DIR);
		if (!FileUtil.exist(src.toFile())) {
			return;
		}
		Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ,
				Constants.MODEL_DIR);
		// 移动对象目录
		FileUtil.moveContent(src, target, true);
	}

	/**
	 * 处理域信息
	 */
	private void loadDomainInfo(String tmpPath, String sceneName, String projectName) {
		Path tmpDomain = Paths.get(tmpPath, sceneName, Constants.DOMAIN_FILENAME);
		Path bizDomain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH);
		Map<String, DomainMetadata> tmpMap = FileUtil.readJsonToMap(tmpDomain, DomainMetadata.class);
		Map<String, DomainMetadata> bizMap = FileUtil.readJsonToMap(bizDomain, DomainMetadata.class);
		bizMap.putAll(tmpMap);
		FileUtil.writeString(bizMap, bizDomain);
	}

}
