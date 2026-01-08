/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.enums.PageModeEnums;
import com.sunsheen.mom.common.pojo.metadata.*;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryProcessMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataModelJsonMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.BaseSourceDto;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.reference.ObjectReferenceVo;
import com.sunsheen.mom.generate.service.DataService;
import com.sunsheen.mom.generate.service.MaterialCodeService;
import com.sunsheen.mom.generate.strategy.impl.code.ObjectCodeStrategy;
import com.sunsheen.mom.generate.utils.*;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata.FlowChildren;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.TmpService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author zhengfan
 * @date 2025年5月28日
 */
@Slf4j
@Service
public class TmpServiceImpl implements TmpService {

	private final String rootPath;

	private final DataService dataService;

	private final MaterialCodeService materialCodeService;

	private final GlobalProperties globalProperties;

	private final ApplicationContext applicationContext;

	private final PermissionTypeService permissionTypeService;
	private final SystemPermissionService permissionService;
	private final SystemUserService systemUserService;
	private final BaseSourceApi baseSourceApi;

	public TmpServiceImpl(GlobalProperties globalProperties, DataService dataService,
			MaterialCodeService materialCodeService, ApplicationContext applicationContext,
			PermissionTypeService permissionTypeService, SystemPermissionService permissionService,
			SystemUserService systemUserService, BaseSourceApi baseSourceApi) {
		this.globalProperties = globalProperties;
		this.rootPath = globalProperties.getProject().getRootPath();
		this.dataService = dataService;
		this.materialCodeService = materialCodeService;
		this.applicationContext = applicationContext;
		this.permissionTypeService = permissionTypeService;
		this.permissionService = permissionService;
		this.systemUserService = systemUserService;
		this.baseSourceApi = baseSourceApi;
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

	@Override
	public Restful<?> updateData(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		File dataFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR)
				.toFile();
		File[] files = FileUtil.ls(dataFile.getPath());
		for (File file : files) {
			if (file.isDirectory()) {
				continue;
			}
			String fileName = file.getName();
			if (!fileName.startsWith("DX.D")) {
				continue;
			}
			String code = fileName.substring(0, fileName.length() - 10);
			String newCode = materialCodeService
					.getCode(ObjectCodeStrategy.class.getAnnotation(Service.class).value(), "data").getData();
			DataMetadata dataMetadata = FileUtil.readJsonToBean(file, DataMetadata.class);
			DataModelJsonMetadata dataModelJsonMetadata = BeanUtil.copyProperties(dataMetadata,
					DataModelJsonMetadata.class);
			dataModelJsonMetadata.getMeta().setCode(newCode);
			dataModelJsonMetadata.getSource().setContent(JSON.toJSONString(dataMetadata.getSource().getAttribute()));
			FileUtil.writeString(dataModelJsonMetadata, file);

			FileUtil.rename(file, newCode + Constants.SUFFIX_DM_JSON_INFO, false);

			List<ObjectReferenceVo> data = dataService.findReference(projectName, code).getData();
			for (ObjectReferenceVo item : data) {
				delObjectDataByReference(frontWork, frontName, code, CollUtil.newArrayList(item.getCode()));
				ObjectDataUtil.addSceneObject(frontWork, frontName, CollUtil.newArrayList(newCode), null,
						item.getCode(), null);
			}
		}
		return null;
	}

	@Override
	public Restful<?> updateSaDir(String projectName) {
		String path = PathFactory.getProjectBackendCodePath(rootPath, projectName);
		String packageName = "com.sunsheen." + projectName + ".component";
		String packagePath = packageName.replace(".", File.separator);
		path += File.separator + packagePath;

		for (File file : FileUtil.ls(path)) {
			if (!file.isDirectory()) {
				continue;
			}
			for (File l : FileUtil.ls(file.toPath())) {
				String[] split = l.getName().split("\\.");
				// 修改文件中的包名
				String content = FileUtil.readString(file);
				content = content.replaceAll("com.sunsheen." + projectName + ".component." + split[0], packageName);
				FileUtil.writeString(content, l);
				// 将该文件夹下的全部文件移动到path下
				FileUtil.move(l, new File(path), true);
			}
			FileUtil.del(file);
		}
		return Restful.ok("");
	}

	@Override
	public Restful<?> initPageMode(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		List<Reference> references = OmlUtil.findReferencesStartsWith(frontWork, frontName,
				Constants.PAGE_CODE_PREFIX_PG);
		for (Reference reference : references) {
			String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, reference.getBelong(),
					reference.getCode());
			PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
			if (Objects.isNull(pageMetadata.getSource().getMode())) {
				pageMetadata.getSource().setMode(PageModeEnums.ORDINARY);
				FileUtil.writeString(pageMetadata, pageInfoPath);
			}
		}
		return Restful.ok("初始化成功");
	}

	@Override
	public Restful<?> addAllProjectPermission() {
		List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
		for (BaseProjectMetadata project : projects) {
			ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder().projectName(project.getProjectName())
					.resourceCode(project.getProjectName()).resourceName(project.getProjectAsName())
					.operate(ResourceOperateEnums.INSERT).build();
			applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, "project"));
		}

		return Restful.ok("初始化成功");
	}

	@Override
	public Restful<?> initPageAuth(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		List<Reference> references = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.SCENE_CODE_PREFIX_CJ);
		for (Reference reference : references) {
			ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder().projectName(projectName)
					.resourceCode(reference.getCode()).resourceName(reference.getName())
					.operate(ResourceOperateEnums.INSERT).build();
			applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, reference.getCode()));
			List<String> sceneUnits = OmlUtil.findChildren(omlMetadata.getReference(), reference.getCode());
			sceneUnits = sceneUnits.stream().filter(item -> item.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY))
					.toList();
			for (String sceneUnit : sceneUnits) {
				Reference unit = omlMetadata.getReference().get(sceneUnit);
				ResourceOperateDto sceneUnitOperateDto = ResourceOperateDto.builder().projectName(projectName)
						.parentCode(reference.getCode()).resourceCode(unit.getCode()).resourceName(unit.getName())
						.operate(ResourceOperateEnums.INSERT).build();
				applicationContext.publishEvent(new ResourceOperateEvent(this, sceneUnitOperateDto, sceneUnit));
				List<String> pages = OmlUtil.findChildren(omlMetadata.getReference(), sceneUnit);
				pages = pages.stream().filter(item -> item.startsWith(Constants.PAGE_CODE_PREFIX_PG)).toList();
				for (String pageCode : pages) {
					Reference page = omlMetadata.getReference().get(pageCode);
					ResourceOperateDto pageOperateDto = ResourceOperateDto.builder().projectName(projectName)
							.parentCode(sceneUnit).resourceCode(page.getCode()).resourceName(page.getName())
							.operate(ResourceOperateEnums.INSERT).build();
					applicationContext.publishEvent(new ResourceOperateEvent(this, pageOperateDto, pageCode));
				}
			}
		}

		return null;
	}

	@Override
	public Restful<?> initProjectBtnAuth() {
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			throw new DasException("用户未登录！！！");
		}
		List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);

		for (BaseProjectMetadata project : projects) {
			List<String> ids = new ArrayList<>();
			URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, project.getProjectName());

			Restful<PermissionsDto> response = permissionService.findPermissionByCode(project.getProjectName(),
					globalProperties.getIam().getProjectPermissionTypeCode());
			if (!response.isSuccess() || Objects.isNull(response.getData())) {
				continue;
			}
			Restful<IamTypeDto> restful = permissionTypeService
					.findTypeByCode(globalProperties.getIam().getProjectPermissionTypeCode());
			if (!restful.isSuccess()) {
				return restful;
			}
			PermissionsDto parent = response.getData();
			for (GlobalProperties.initPageBtn btn : globalProperties.getIam().getInitPageBtnList()) {
				Restful<PermissionsDto> exits = permissionService.findPermissionByCode(
						project.getProjectName() + "." + btn.getSuffix(),
						globalProperties.getIam().getProjectPermissionTypeCode());
				if (Objects.nonNull(exits) && exits.isSuccess() && Objects.nonNull(exits.getData())) {
					continue;
				}
				PermissionsDto btnPermissionsDto = new PermissionsDto();
				btnPermissionsDto.setId(StrUtil.getPrimaryKey());
				btnPermissionsDto.setCode(project.getProjectName() + "." + btn.getSuffix());
				btnPermissionsDto.setName(btn.getName());
				btnPermissionsDto.setParent(parent);
				btnPermissionsDto.setType(restful.getData());
				btnPermissionsDto.setHref(btnPermissionsDto.getCode());
				permissionService.addPermissions(btnPermissionsDto);
				ids.add(btnPermissionsDto.getId());
			}
			if (ids.isEmpty()) {
				continue;
			}

			RolePermissionDto rolePermissionDto = new RolePermissionDto();
			rolePermissionDto.setPermissionGroupId(ids);

			Restful<IamAccountDto> userResp = systemUserService.findUserByToken(token, token);
			List<IamAccountDto.RoleEntity> roleEntities = userResp.getData().getRoles();
			roleEntities = roleEntities.stream().filter(item -> !"root".equals(item.getCode())).toList();
			for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
				String roleId = roleEntity.getId();
				rolePermissionDto.setRoleId(roleId);
				permissionService.addRolePermission(rolePermissionDto);
			}
		}

		return Restful.ok("");
	}

	@Override
	public Restful<?> settle(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		for (String key : omlMetadata.getReference().keySet()) {
			if (!key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
				continue;
			}
			Reference reference = omlMetadata.getReference().get(key);
			Reference unit = omlMetadata.getReference().get(reference.getBelong());
			if (Objects.isNull(unit)) {
				continue;
			}
			String flowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName,
					reference.getBelong(), key, unit.getBelong());
			if (!FileUtil.exist(flowInfoPath)) {
				continue;
			}
			String content = FileUtil.readString(flowInfoPath);
			PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
			if (!Objects.isNull(pageFlowMetadata.getMeta())) {
				continue;
			}
			PageFlowMetadata.Source source = JSON.parseObject(content, PageFlowMetadata.Source.class);
			pageFlowMetadata = new PageFlowMetadata();
			PageFlowMetadata.Meta meta = new PageFlowMetadata.Meta();
			meta.setName(reference.getName());
			meta.setCode(reference.getCode());
			meta.setCreateTime(System.currentTimeMillis());
			meta.setUpdateTime(System.currentTimeMillis());
			meta.setVersion("1.0");
			pageFlowMetadata.setMeta(meta);
			pageFlowMetadata.setSource(source);

			PageFlowMetadata.Reference ref = new PageFlowMetadata.Reference();
			ref.setBelong(reference.getBelong());
			pageFlowMetadata.setReference(ref);
			FileUtil.writeString(pageFlowMetadata, flowInfoPath);
		}
		return Restful.ok("");
	}

	@Override
	public Restful<?> setCodeBySceneUnitDirName(String projectName) {
		String frontWork = PathFactory.getProjectFrontWork(rootPath, projectName);
		String unit = frontWork + File.separator + ProjectConstants.BIZ_PARENT_UNIT;
		for (File unitDir : FileUtil.ls(unit)) {
			if (!unitDir.isDirectory()) {
				continue;
			}
			String code = unitDir.getName();
			if (!code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				continue;
			}
			File file = Paths.get(unitDir.getAbsolutePath(), code + Constants.SUFFIX_UNIT_INFO).toFile();
			if (!FileUtil.exist(file)) {
				continue;
			}
			SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(file, SceneUnitMetadata.class);
			sceneUnitMetadata.getMeta().setCode(code);
			FileUtil.writeString(sceneUnitMetadata, file);
		}
		return Restful.ok("");
	}

	@Override
	public Restful<?> initSceneDomain(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		for (String key : omlMetadata.getReference().keySet()) {
			if (!key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				continue;
			}
			Reference reference = omlMetadata.getReference().get(key);
			String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, key);
			if (!FileUtil.exist(infoPath)) {
				continue;
			}
			SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(infoPath), SceneMetadata.class);
			reference.setDomain(sceneMetadata.getReference().getMainBizDomain());
		}
		OmlUtil.writeOml(omlMetadata, workPath, frontName);
		return Restful.ok("");
	}

	@Override
	public Restful<?> updateUnitResourceName(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		// 处理页面
		for (Reference reference : OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.PAGE_CODE_PREFIX_PG)) {
			String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, reference.getBelong(),
					reference.getCode());
			if (!FileUtil.exist(pageInfoPath)) {
				continue;
			}
			Reference unit = omlMetadata.getReference().get(reference.getBelong());
			if (Objects.isNull(unit)) {
				continue;
			}
			PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
			if (pageMetadata.getMeta().getName().startsWith(unit.getName() + "-")) {
				continue;
			}
			pageMetadata.getMeta().setName(unit.getName() + "-" + pageMetadata.getMeta().getName());
			omlMetadata.getReference().get(reference.getCode()).setName(pageMetadata.getMeta().getName());
			// 写入文件
			FileUtil.writeString(pageMetadata, pageInfoPath);
		}
		// 处理服务装配
		for (Reference reference : OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
			String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName,
					reference.getBelong(), reference.getCode());
			if (!FileUtil.exist(infoPath)) {
				continue;
			}
			Reference unit = omlMetadata.getReference().get(reference.getBelong());
			if (Objects.isNull(unit)) {
				continue;
			}
			ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(new File(infoPath),
					ServiceAssembleMetadata.class);
			if (metadata.getMeta().getName().startsWith(unit.getName() + "-")) {
				continue;
			}
			metadata.getMeta().setName(unit.getName() + "-" + metadata.getMeta().getName());
			omlMetadata.getReference().get(reference.getCode()).setName(metadata.getMeta().getName());
			// 写入文件
			FileUtil.writeString(metadata, infoPath);
		}
		// 处理页面逻辑流
		for (Reference reference : OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
			Reference page = omlMetadata.getReference().get(reference.getBelong());
			if (Objects.isNull(page)) {
				continue;
			}
			String infoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, reference.getBelong(),
					reference.getCode(), page.getBelong());
			if (!FileUtil.exist(infoPath)) {
				continue;
			}
			PageFlowMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), PageFlowMetadata.class);
			if (metadata.getMeta().getName().startsWith(page.getName() + "-")) {
				continue;
			}
			metadata.getMeta().setName(page.getName() + "-" + metadata.getMeta().getName());
			omlMetadata.getReference().get(reference.getCode()).setName(metadata.getMeta().getName());
			// 写入文件
			FileUtil.writeString(metadata, infoPath);
		}
		OmlUtil.writeOml(omlMetadata, workPath, frontName);
		return Restful.ok("");
	}

	@Override
	public Restful<File> exportRepeatApi() {
		Map<String, Integer> apiCountMap = new ConcurrentHashMap<>();
		// 找到全部项目
		List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
		Map<String, OmlMetadata> projectMap = new ConcurrentHashMap<>();
		List<PageFlowUrlDto> urls = new CopyOnWriteArrayList<>();
		ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
		for (BaseProjectMetadata project : projects) {
			executor.execute(() -> {
				List<PageFlowUrlDto> list = parsePageFlowUrl(project.getProjectName(), true);
				urls.addAll(list);
				for (PageFlowUrlDto url : list) {
					Integer count = apiCountMap.getOrDefault(url.getUrl(), 0);
					apiCountMap.put(url.getUrl(), count + 1);
				}
				String workPath = PathFactory.getProjectWorkPath(rootPath, project.getProjectName());
				String frontName = StringFactory.getProjectFrontName(project.getProjectName());
				OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
				projectMap.put(project.getProjectName(), omlMetadata);
			});
		}
		try {
			executor.shutdown();
			executor.awaitTermination(10, TimeUnit.MINUTES);
		} catch (Exception e) {
			e.printStackTrace();
		}
		List<String> repeatUrls = new ArrayList<>();
		for (Map.Entry<String, Integer> entry : apiCountMap.entrySet()) {
			if (entry.getValue() < 2) {
				continue;
			}
			if (StrUtil.isBlank(entry.getKey())) {
				continue;
			}
			repeatUrls.add(entry.getKey());
		}
		File file = Paths.get(rootPath, "tmp", "逻辑流调用重复接口统计.xlsx").toFile();
		FileUtil.del(file);
		ExcelWriter writer = ExcelUtil.getWriter(file);
		// 写表头
		writer.writeRow(CollUtil.toList("接口名称", "调用次数", "逻辑流所在位置"));
		for (String repeatUrl : repeatUrls) {
			List<PageFlowUrlDto> list = urls.stream().filter(item -> item.getUrl().equals(repeatUrl)).toList();
			for (int i = 0; i < list.size(); i++) {
				PageFlowUrlDto dto = list.get(i);
				// 拿到逻辑流的路径
				OmlMetadata omlMetadata = projectMap.get(dto.getProjectName());
				String path = dto.getProjectName() + "==>" + findPageFlowPath(omlMetadata, dto.getCode());
				if (i == 0) {
					writer.writeRow(CollUtil.toList(repeatUrl, apiCountMap.get(repeatUrl), path));
					continue;
				}
				writer.writeRow(CollUtil.toList("", "", path));
			}
		}
		writer.autoSizeColumnAll();
		writer.close();
		return Restful.okWithData(file);
	}

	@Override
	public Restful<?> addSaToLogicFlow(String projectName) {
		List<PageFlowUrlDto> list = parsePageFlowUrl(projectName, false);
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		for (PageFlowUrlDto dto : list) {
			boolean urlFlag = dto.getUrl().matches(".*?/(json|data|file)/[^/]+\\.(json|data|file)$");
			boolean saExits = dto.getUrl().matches(".*?/(json|data|file)/[^/]+SA\\.(json|data|file)$");
			if (!urlFlag || saExits) {
				continue;
			}
			// 修改页面逻辑流元数据中的url
			Reference pageFlow = omlMetadata.getReference().get(dto.getCode());
			if (Objects.isNull(pageFlow)) {
				continue;
			}
			Reference page = omlMetadata.getReference().get(pageFlow.getBelong());
			if (Objects.isNull(page)) {
				continue;
			}
			String infoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, page.getCode(),
					dto.getCode(), page.getBelong());
			if (!FileUtil.exist(infoPath)) {
				continue;
			}
			try {
				String content = FileUtil.readString(infoPath);
				String preUrl = dto.getUrl().substring(0, dto.getUrl().lastIndexOf("."));
				content = content.replace(dto.getUrl(), preUrl + "SA.json");
				FileUtil.writeString(content, infoPath);
			} catch (Exception e) {
				log.error("覆盖[{}] [{}]逻辑流的url[{}]时失败", dto.getProjectName(), dto.getCode(), dto.getUrl());
			}

		}
		return Restful.ok("覆盖成功");
	}

	@Override
	public Restful<?> addComponentUse(MultipartFile file) throws Exception {
		if (!file.getOriginalFilename().endsWith(".xlsx") && !file.getOriginalFilename().endsWith(".xls")) {
			return Restful.error("请上传excel文件");
		}
		// 记录引用关系
		Map<String, List<ProjectReferenceRecordDto.RefItem>> refRecordMap = new ConcurrentHashMap<>();
		// 获取全部项目
		List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
		// 解析
		ExcelReader reader = ExcelUtil.getReader(file.getInputStream(), "指标3.3.5清单-淞幸72");
		List<List<Object>> content = reader.read(1);
		// 拿使用的场景
		Map<String, OmlMetadata> omlMetadataMap = new ConcurrentHashMap<>();
		ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
		for (int i = 0; i < content.size(); i++) {
			int index = i;
			executor.execute(() -> {
				try {
					List<Object> row = content.get(index);
					if (row.size() < 13) {
						return;
					}
					// 拿到资源库中资源的名称
					String resourceCode = row.get(12).toString().trim();
					if (StrUtil.isBlank(resourceCode)) {
						return;
					}
					// 根据资源名称获取到资源
					List<BaseSourceDto> list = new ArrayList<>();
					for (String code : resourceCode.split(",")) {
						try {
							Restful<BaseSourceDto> restful = baseSourceApi.findLatestByCode(code.trim());
							if (!restful.isSuccess()) {
								continue;
							}
							list.add(restful.getData());
						} catch (Exception e) {
							log.error("资源库中没有[" + code + "]");
						}
					}

					String sceneContent = row.get(3).toString();
					String[] sceneList = row.get(3).toString().split("\n");
					// 第一个是项目名
					String projectName = row.get(6).toString().trim();
					// 拿到项目的信息
					BaseProjectMetadata project = projects.stream()
							.filter(item -> item.getProjectAsName().contains(projectName)).findFirst().orElse(null);
					if (Objects.isNull(project)) {
						throw new RuntimeException("设置的使用场景中项目[" + projectName + "]不存在");
					}
					List<ProjectReferenceRecordDto.RefItem> refItems = refRecordMap.get(projectName);
					if (Objects.isNull(refItems)) {
						refItems = new ArrayList<>();
						refRecordMap.put(projectName, refItems);
					}
					// 获取项目的oml
					OmlMetadata omlMetadata = omlMetadataMap.get(projectName);
					if (Objects.isNull(omlMetadata)) {
						String workPath = PathFactory.getProjectWorkPath(rootPath, project.getProjectName());
						String frontName = StringFactory.getProjectFrontName(project.getProjectName());
						omlMetadata = OmlUtil.readOml(workPath, frontName);
						omlMetadataMap.put(projectName, omlMetadata);
					}
					for (String scene : sceneList) {
						String[] params = scene.split("->");
						if (params.length < 2) {
							continue;
						}
						// 第一个是场景名
						String sceneName = params[0].trim();
						Reference sceneRef = findByName(omlMetadata, sceneName, Constants.SCENE_CODE_PREFIX_CJ);
						if (Objects.isNull(sceneRef)) {
							continue;
						}
						// 第二个是场景单元名
						String sceneUnitName = params[1];
						// 使用正则表达式去掉sceneUnitName中的 (*)
						sceneUnitName = sceneUnitName.replaceAll("\\([^)]*\\)", "").trim();
						Reference sceneUnitRef = findByName(omlMetadata, sceneUnitName,
								Constants.SCENE_UNIT_CODE_PREFIX_DY, sceneRef.getCode());
						if (Objects.isNull(sceneUnitRef)) {
							continue;
						}
						// 增加引用
						for (BaseSourceDto baseSourceDto : list) {
							ProjectReferenceRecordDto.RefItem refItem = new ProjectReferenceRecordDto.RefItem(
									sceneUnitRef.getCode(), baseSourceDto.getCode(), baseSourceDto.getVersion());
							refItems.add(refItem);
						}
					}
				} catch (Exception e) {
					log.error("解析第{}行数据失败", index + 1, e);
				}
			});

		}

		executor.shutdown();
		executor.awaitTermination(1, TimeUnit.DAYS);

		// 增加工程引用该场景单元的记录
		/*
		 * refRecordMap.forEach((projectName, refItems) -> { try{
		 * baseSourceApi.insertProjectReferenceRecord(new
		 * ProjectReferenceRecordDto(projectName, refItems)); }catch (Exception e) {
		 * log.error("增加工程引用失败", e); } });
		 */

		return Restful.ok("导入成功");
	}

	@Override
	public Restful<File> exportProjectCodeLine(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String projectPath = new File(workPath).getAbsolutePath();
		String frontWork = PathFactory.getProjectFrontWork(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
        List<Reference> sceneRefs = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
                Constants.SCENE_CODE_PREFIX_CJ);
		// 找到全部的场景单元
		List<Reference> references = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.SCENE_UNIT_CODE_PREFIX_DY);
		File file = Paths
				.get(rootPath, projectName, "tmp", StrUtil.getPrimaryKey(), project.getProjectAsName() + ".xlsx")
				.toFile();
		ExcelWriter writer = ExcelUtil.getWriter(file);
		writer.writeHeadRow(Arrays.asList("场景", "场景单元", "资源名称", "文件名", "总代码行数", "自定义代码行数", "自动生成率", "资源路径"));
		int index = 1;
		int projectTotal = 0;
		int projectCustom = 0;
        // 统计业务流程
        for (Reference pfp : OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR)) {
            String infoPath = PathFactory.getProjectFactoryProcessInfoPath(workPath, frontName, pfp.getBelong(), pfp.getCode());
            if (!FileUtil.exist(infoPath)) {
                continue;
            }
            File infoFile = new File(infoPath);
            String path = infoFile.getAbsolutePath().replace(projectPath, "");
            FactoryProcessMetadata metadata = FileUtil.readJsonToBean(infoFile, FactoryProcessMetadata.class);
            String content = JSON.toJSONString(metadata.getSource(), SerializerFeature.PrettyFormat);
            writer.writeRow(List.of("", "", pfp.getName(), infoFile.getName(), content.split("\r\n|\r|\n").length, "0", "1.00", path));
            index++;
        }
        // 统计场景
        for (Reference scene : sceneRefs) {
            List<String> units = OmlUtil.findChild(omlMetadata.getReference(), scene.getCode());
            for (String unitCode : units) {
                if (!unitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                    continue;
                }
                Reference unit = omlMetadata.getReference().get(unitCode);
                // 找子资源
                int unitTotal = 0;
                int unitCustom = 0;
                int startUnitIndex = index;
                for (String code : OmlUtil.findChild(omlMetadata.getReference(), unit.getCode())) {
                    Reference reference = omlMetadata.getReference().get(code);
                    if (Objects.isNull(reference)) {
                        continue;
                    }
                    // 页面
                    int total = 0;
                    int custom = 0;
                    if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                        File dir = Paths.get(frontWork, ProjectConstants.WEB_SRC_VIEWS_PARENT_FOLDER, code).toFile();
                        if (!FileUtil.exist(dir)) {
                            continue;
                        }
                        // 开始行数
                        int startLine = index;
                        for (File pageFile : FileUtil.ls(dir)) {
                            CodeLineDto dto = scanFile(pageFile);
                            List<Object> lines = new ArrayList<>();
                            lines.add(scene.getName());
                            lines.add(unit.getName());
                            lines.add(reference.getName());
                            lines.add(pageFile.getName());
                            lines.add(dto.getTotal());
                            lines.add(dto.getCustom());
                            String lv = unitTotal == 0 ? "1.00" : String.format("%.6f", (double) (dto.getTotal() - dto.getCustom()) / dto.getTotal());
                            lines.add(lv);
                            String pagePath = pageFile.getAbsolutePath().replace(projectPath, "");
                            lines.add(pagePath);
                            writer.writeRow(lines);
                            total += dto.getTotal();
                            custom += dto.getCustom();
                            index++;
                        }
                        // 合并单元格
                        writer.merge(startLine, index - 1, 2, 2, reference.getName(), null);
                    }
                    // 服务装配
                    if (code.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
                        // 找元数据文件
                        String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName,
                                unit.getCode(), code);
                        if (!FileUtil.exist(infoPath)) {
                            continue;
                        }
                        ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(new File(infoPath),
                                ServiceAssembleMetadata.class);
                        File path = new File(PathFactory.getProjectBackendCodeFilePath(rootPath, projectName,
                                metadata.getSource().getClassName()));
                        if (!FileUtil.exist(path)) {
                            continue;
                        }
                        CodeLineDto dto = scanFile(path);
                        String saPath = path.getAbsolutePath().replace(projectPath, "");
                        String lv = unitTotal == 0 ? "1.00" : String.format("%.6f", (double) (dto.getTotal() - dto.getCustom()) / dto.getTotal());
                        writer.writeRow(List.of(scene.getName(), unit.getName(), reference.getName(), path.getName(),
                                dto.getTotal(), dto.getCustom(), lv, saPath));
                        index++;
                        total += dto.getTotal();
                        custom += dto.getCustom();
                    }
                    unitTotal += total;
                    unitCustom += custom;
                }
                if (Objects.nonNull(unit.getModel())) {
                    for (String code : unit.getModel()) {
                        Reference reference = omlMetadata.getReference().get(code);
                        if (Objects.isNull(reference)) {
                            continue;
                        }
                        // dm文件
                        if (code.startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
                            String infoPath = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code);
                            if (!FileUtil.exist(infoPath)) {
                                continue;
                            }
                            DataModelMetadata metadata = FileUtil.readJsonToBean(new File(infoPath),
                                    DataModelMetadata.class);
                            File path = new File(PathFactory.getProjectBackendDataModelPath(rootPath, projectName,
                                    metadata.getMeta().getPath(), metadata.getMeta().getName()));
                            if (!FileUtil.exist(path)) {
                                continue;
                            }
                            CodeLineDto dto = scanFile(path);
                            unitTotal += dto.getTotal();
                            unitCustom += dto.getCustom();
                            String saPath = path.getAbsolutePath().replace(projectPath, "");
                            String lv = unitTotal == 0 ? "1.00" : String.format("%.6f", (double) (dto.getTotal() - dto.getCustom()) / dto.getTotal());
                            writer.writeRow(List.of(scene.getName(), unit.getName(), reference.getName(), path.getName(),
                                    dto.getTotal(), dto.getCustom(), lv, saPath));
                            index++;
                        }
                    }
                }
                writer.flush();
                // 合并单元格
                if (Objects.equals(startUnitIndex, index)) {
                    continue;
                }
                String lv = unitTotal == 0 ? "1.00" : String.format("%.6f", (double) (unitTotal - unitCustom) / unitTotal);
                if (index - startUnitIndex > 1) {
                    writer.merge(startUnitIndex, index - 1, 0, 0, scene.getName(), null);
                    writer.merge(startUnitIndex, index - 1, 1, 1, unit.getName(), null);
                    writer.merge(startUnitIndex, index - 1, 6, 6, lv, null);
                }
                projectTotal += unitTotal;
                projectCustom += unitCustom;
            }
            // 写场景状态图的行数
            String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, scene.getCode());
            File sceneInfoFile = new File(infoPath);
            SceneMetadata sceneMetadata = FileUtil.readJsonToBean(sceneInfoFile, SceneMetadata.class);
            String pagePath = sceneInfoFile.getAbsolutePath().replace(projectPath, "");
            SceneFlowMetadata flow = sceneMetadata.getSource().getFlow();
            if (Objects.isNull(flow)) {
                continue;
            }
            String content = JSON.toJSONString(flow, SerializerFeature.PrettyFormat);
            writer.writeRow(List.of(scene.getName(), "", "状态图", sceneInfoFile.getName(), content.split("\r\n|\r|\n").length, "0", "1.00", pagePath));
            index++;
        }
		writer.flush();
		writer.autoSizeColumnAll();
		writer.close();
		return Restful.okWithData(file);
	}

	@Override
	public Restful<?> renamePageLogicFlow(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);

		List<Reference> list = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.PAGE_FLOW_CODE_PREFIX_PL);
		for (Reference reference : list) {
			// 页面
			Reference page = omlMetadata.getReference().get(reference.getBelong());
			if (Objects.isNull(page)) {
				continue;
			}
			Reference sceneUnit = omlMetadata.getReference().get(page.getBelong());
			if (Objects.isNull(sceneUnit)) {
				continue;
			}
			// 页面逻辑流元数据
			String infoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, page.getCode(), reference.getCode(), sceneUnit.getCode());
			if (!FileUtil.exist(infoPath)) {
				continue;
			}
			PageFlowMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), PageFlowMetadata.class);
			String name = metadata.getMeta().getName();
			// 如果页面逻辑流名以页面名开头就跳过
			if (name.startsWith(page.getName())) {
				continue;
			}
			String newName = page.getName() + "-" + name;
			metadata.getMeta().setName(newName);
			FileUtil.writeString(metadata, infoPath);
			omlMetadata.getReference().get(reference.getCode()).setName(newName);
			// 修改场景单元逻辑图
			ProjectUtil.renameSceneUnitNode(rootPath, projectName, sceneUnit.getCode(), reference.getCode(), newName);
		}
		OmlUtil.writeOml(omlMetadata, workPath, frontName);
		return Restful.ok("修改成功");
	}

	@Override
	public Restful<?> renamePage(String projectName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		// 先修改页面名
		for (Reference reference : OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.PAGE_CODE_PREFIX_PG)) {
			// 场景单元
			Reference sceneUnit = omlMetadata.getReference().get(reference.getBelong());
			if (Objects.isNull(sceneUnit)) {
				continue;
			}
			// 页面元数据
			String infoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, sceneUnit.getCode(), reference.getCode());
			if (!FileUtil.exist(infoPath)) {
				continue;
			}
			PageMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), PageMetadata.class);
			String name = metadata.getMeta().getName();
			// 如果页面名以场景单元名开头就跳过
			if (name.startsWith(sceneUnit.getName())) {
				continue;
			}
			String newName = sceneUnit.getName() + "-" + name;
			metadata.getMeta().setName(newName);
			FileUtil.writeString(metadata, infoPath);
			omlMetadata.getReference().get(reference.getCode()).setName(newName);
			// 修改父级场景单元结构图中的节点名称
			ProjectUtil.renameSceneUnitNode(rootPath, projectName, sceneUnit.getCode(), reference.getCode(), name);
		}
		OmlUtil.writeOml(omlMetadata, workPath, frontName);
		return Restful.ok("修改成功");
	}

    @Override
    public Restful<?> initProjectBtnAuth(String projectName) {
        String token = TokenUtil.getToken();
        if (StrUtil.isEmpty(token)) {
            throw new DasException("用户未登录！！！");
        }
        BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);

        List<String> ids = new ArrayList<>();
        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, project.getProjectName());

        Restful<PermissionsDto> response = permissionService.findPermissionByCode(project.getProjectName(),
                globalProperties.getIam().getProjectPermissionTypeCode());
        if (!response.isSuccess() || Objects.isNull(response.getData())) {
            return Restful.error("不存在对应的工程");
        }
        Restful<IamTypeDto> restful = permissionTypeService
                .findTypeByCode(globalProperties.getIam().getProjectPermissionTypeCode());
        if (!restful.isSuccess()) {
            return restful;
        }
        PermissionsDto parent = response.getData();
        for (GlobalProperties.initPageBtn btn : globalProperties.getIam().getInitPageBtnList()) {
            Restful<PermissionsDto> exits = permissionService.findPermissionByCode(
                    project.getProjectName() + "." + btn.getSuffix(),
                    globalProperties.getIam().getProjectPermissionTypeCode());
            if (Objects.nonNull(exits) && exits.isSuccess() && Objects.nonNull(exits.getData())) {
                continue;
            }
            PermissionsDto btnPermissionsDto = new PermissionsDto();
            btnPermissionsDto.setId(StrUtil.getPrimaryKey());
            btnPermissionsDto.setCode(project.getProjectName() + "." + btn.getSuffix());
            btnPermissionsDto.setName(btn.getName());
            btnPermissionsDto.setParent(parent);
            btnPermissionsDto.setType(restful.getData());
            btnPermissionsDto.setHref(btnPermissionsDto.getCode());
            permissionService.addPermissions(btnPermissionsDto);
            ids.add(btnPermissionsDto.getId());
        }
        if (ids.isEmpty()) {
            return Restful.ok("");
        }

        RolePermissionDto rolePermissionDto = new RolePermissionDto();
        rolePermissionDto.setPermissionGroupId(ids);

        Restful<IamAccountDto> userResp = systemUserService.findUserByToken(token, token);
        List<IamAccountDto.RoleEntity> roleEntities = userResp.getData().getRoles();
        roleEntities = roleEntities.stream().filter(item -> !"root".equals(item.getCode())).toList();
        for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
            String roleId = roleEntity.getId();
            rolePermissionDto.setRoleId(roleId);
            permissionService.addRolePermission(rolePermissionDto);
        }

        return Restful.ok("");
    }

    @Override
    public Restful<Map<String, OmlMetadata>> getOml(List<String> projects) {
        Map<String, OmlMetadata> map = new HashMap<>();
        for (String projectName : projects) {
            String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
            String frontName = StringFactory.getProjectFrontName(projectName);
            map.put(projectName, OmlUtil.readOml(workPath, frontName));
        }
        return Restful.okWithData(map);
    }

    @Data
	public static class CodeLineDto {

		private int total;

		private int custom;
		
		private int ai;
	}

	/**
	 * 统计自定义代码行数
	 * 
	 * @param file
	 * @return
	 */
	private CodeLineDto scanFile(File file) {
		CodeLineDto codeLineDto = new CodeLineDto();
		List<String> lines = FileUtil.readUtf8Lines(file);
		int total = lines.size();
		int custom = 0;
		int ai = 0;
		// 申请栈
		Stack<Integer> customStack = new Stack<>();
		Stack<Integer> aiStack = new Stack<>();
		for (int i = 0; i < total; i++) {
			String item = lines.get(i);
			if (StrUtil.isEmpty(item)) {
				continue;
			}
			if (item.contains("/* 自定义开始 */")) {
				customStack.push(i);
			}
			if (item.contains("/* AI生成代码开始 */")) {
				aiStack.push(i);
			}
			if (item.contains("/* 自定义结束 */")) {
				if (customStack.isEmpty()) {
					continue;
				}
				Integer start = customStack.pop();
				if (customStack.isEmpty()) {
					custom += (i - start);
				}
			}
			if (item.contains("/* AI生成代码结束 */")) {
				if (customStack.isEmpty()) {
					continue;
				}
				Integer start = aiStack.pop();
				if (aiStack.isEmpty()) {
					ai += (i - start);
				}
			}
			
		}
		codeLineDto.setTotal(total);
		codeLineDto.setCustom(custom);
		codeLineDto.setAi(ai);
		return codeLineDto;
	}

	private Reference findByName(OmlMetadata omlMetadata, String name, String prefix) {
		return omlMetadata.getReference().values().stream()
				.filter(item -> item.getName().equals(name) && item.getCode().startsWith(prefix)).findFirst()
				.orElse(null);
	}

	private Reference findByName(OmlMetadata omlMetadata, String name, String prefix, String belong) {
		return omlMetadata
				.getReference().values().stream().filter(item -> item.getName().equals(name)
						&& item.getCode().startsWith(prefix) && belong.equals(item.getBelong()))
				.findFirst().orElse(null);
	}

	/**
	 * 找到逻辑流的路径
	 * 
	 * @param omlMetadata
	 * @param code
	 * @return
	 */
	private String findPageFlowPath(OmlMetadata omlMetadata, String code) {
		Reference reference = omlMetadata.getReference().get(code);
		if (Objects.isNull(reference)) {
			return "";
		}
		if (StrUtil.isBlank(reference.getBelong())) {
			return reference.getName();
		}
		String pageFlowPath = findPageFlowPath(omlMetadata, reference.getBelong());
		if (StrUtil.isBlank(pageFlowPath)) {
			return reference.getName();
		}
		return pageFlowPath + "==>" + reference.getName();
	}

	private List<PageFlowUrlDto> parsePageFlowUrl(String projectName, boolean isProjectPre) {
		List<PageFlowUrlDto> result = new CopyOnWriteArrayList<>();
		// 找项目中的逻辑流
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		List<Reference> pls = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.PAGE_FLOW_CODE_PREFIX_PL);
		// 遍历逻辑流
		ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
		for (Reference pl : pls) {
			executor.execute(() -> {
				try {
					// 找该逻辑流所在页面
					Reference page = omlMetadata.getReference().get(pl.getBelong());
					if (Objects.isNull(page)) {
						return;
					}
					// 拿到逻辑流的元数据
					String flowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName,
							page.getCode(), pl.getCode(), page.getBelong());
					if (!FileUtil.exist(flowInfoPath)) {
						return;
					}
					PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(new File(flowInfoPath),
							PageFlowMetadata.class);
					if (Objects.isNull(pageFlowMetadata.getSource())
							|| Objects.isNull(pageFlowMetadata.getSource().getNodes())) {
						return;
					}
					// 遍历节点，找到有url属性的节点
					ExecutorService nodeExecutor = Executors.newVirtualThreadPerTaskExecutor();
					for (PageFlowMetadata.Node node : pageFlowMetadata.getSource().getNodes()) {
						nodeExecutor.execute(() -> {
							if (Objects.isNull(node.getData()) || Objects.isNull(node.getData().get("params"))) {
								return;
							}
							// 只处理HKDAS.POST1
							if (!"HKDAS.POST1".equals(node.getType())) {
								return;
							}
							Object params = node.getData().get("params");
							if (!(params instanceof List list)) {
								return;
							}
							for (Object item : list) {
								if (!(item instanceof Map map)) {
									return;
								}
								Object url = map.get("name");
								if (Objects.isNull(url) || !"url".equals(url)) {
									return;
								}
								Object urlValue = map.get("value");
								if (Objects.isNull(urlValue)) {
									return;
								}
								String value = urlValue.toString();
								if (!value.startsWith("http://") && !value.startsWith("https://") && isProjectPre) {
									value = "/" + StringFactory.getProjectBackendName(projectName) + value;
								}
								PageFlowUrlDto dto = new PageFlowUrlDto(value, pl.getCode(), projectName);
								result.add(dto);
							}
						});
					}
					nodeExecutor.shutdown();
					nodeExecutor.awaitTermination(10, TimeUnit.MINUTES);
				} catch (Exception e) {
					log.error("解析[{}][{}]逻辑流时失败", projectName, pl.getCode(), e);
				}
			});
		}
		try {
			executor.shutdown();
			executor.awaitTermination(10, TimeUnit.MINUTES);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class PageFlowUrlDto {
		private String url;
		private String code;
		private String projectName;
	}

	public static void delObjectDataByReference(String rootPath, String projectName, String code,
			List<String> reference) {
		for (String ref : reference) {
			if (ref.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				Path scene = Paths.get(rootPath, projectName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, ref,
						ref + Constants.SUFFIX_SCEN_INFO);
				SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
				ObjectDataMetadata objectData = sceneMetadata.getSource().getObjectData();
				ObjectDataMetadata newFlowData = delObjectData(objectData, code);
				sceneMetadata.getSource().setObjectData(newFlowData);
				sceneMetadata.getReference().setObjectData(newFlowData);
				Map<String, ObjectDataMetadata> flowDataMetadataMap = sceneMetadata.getSource().getFlowData();
				sceneMetadata.getSource().setFlowData(delObjectData(flowDataMetadataMap, code));
				FileUtil.writeString(sceneMetadata, scene);
			} else if (ref.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				Path unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, ref,
						ref + Constants.SUFFIX_UNIT_INFO);
				SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(unit, SceneUnitMetadata.class);
				ObjectDataMetadata objectData = sceneUnitMetadata.getReference().getObjectData();
				ObjectDataMetadata newFlowData = delObjectData(objectData, code);
				sceneUnitMetadata.getReference().setObjectData(newFlowData);
				Map<String, ObjectDataMetadata> flowDataMetadataMap = sceneUnitMetadata.getSource().getFlowData();
				sceneUnitMetadata.getSource().setFlowData(delObjectData(flowDataMetadataMap, code));
				FileUtil.writeString(sceneUnitMetadata, unit);
			}
		}
	}

	private static ObjectDataMetadata delObjectData(ObjectDataMetadata flowDataMetadata, String code) {
		if (code.startsWith("DX.D")) {
			List<String> newData = flowDataMetadata.getData().stream().filter(data -> !code.equals(data)).toList();
			flowDataMetadata.setData(newData);
		}
		return flowDataMetadata;
	}

	private static Map<String, ObjectDataMetadata> delObjectData(Map<String, ObjectDataMetadata> flowDataMetadataMap,
			String code) {
		for (String key : flowDataMetadataMap.keySet()) {
			ObjectDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
			delObjectData(flowDataMetadata, code);
		}
		return flowDataMetadataMap;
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
		IamTypeDto oldIamTypeDto = permissionTypeService.findTypeByCode(type).getData();
		List<PermissionsDto> permissionsDtos = permissionService.findPermissionByType(oldIamTypeDto.getId()).getData();

		// 先判断新的iam中是否有这个权限类型,有的话就删除
		Restful<IamTypeDto> restful = permissionTypeService.findTypeByCode(type);
		if (!restful.isSuccess() && ObjectUtil.isNotEmpty(restful.getData())) {
			permissionTypeService.delTypeByCode(type);
		}
		// 拿到最新的权限类型
		IamTypeDto newIamType = permissionTypeService.addType(oldIamTypeDto).getData();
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
			permissionService.addPermissions(permissionsDto);
			if (CollUtil.isNotEmpty(permissionsDto.getChildren())) {
				addPermissions(newUri, newIamType, permissionsDto, permissionsDto.getChildren());
			}
		}
	}

}
