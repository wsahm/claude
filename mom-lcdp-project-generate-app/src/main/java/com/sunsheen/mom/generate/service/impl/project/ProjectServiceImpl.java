package com.sunsheen.mom.generate.service.impl.project;

import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cn.hutool.core.util.*;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.deepoove.poi.data.PictureType;
import com.deepoove.poi.data.Pictures;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.chromedriver.renderer.service.ChromeDriverImageService;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.common.pojo.metadata.*;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.utils.DocxUtils;
import com.sunsheen.mom.generate.api.*;
import com.sunsheen.mom.generate.pojo.dto.container.JobStatusDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcProjectDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcTaskAchieveDto;
import com.sunsheen.mom.generate.pojo.dto.pm.DeleteProcessDefinitionTypeParams;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionTypeDto;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.dto.project.copy.CopyProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ServiceDto;
import com.sunsheen.mom.generate.pojo.dto.source.IndustryDto;
import com.sunsheen.mom.generate.pojo.enums.*;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.pojo.vo.*;
import com.sunsheen.mom.generate.strategy.impl.project.ProProjectCreateStrategy;
import com.sunsheen.mom.generate.utils.*;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.pojo.Node;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.ProjectException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.QueryRefInfoDto;
import com.sunsheen.mom.common.pojo.dto.das.EntityDto;
import com.sunsheen.mom.common.pojo.dto.das.ResultDto;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.common.pojo.vo.QueryRefInfoVo;
import com.sunsheen.mom.devops.pojo.enums.JenkinsBuildStatusEnums;
import com.sunsheen.mom.devops.pojo.queue.JenkinsLastBuildDto;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfigCommon;
import com.sunsheen.mom.generate.pojo.dto.project.PublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.enums.DBTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.DeployEnums;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.ServiceVersionEnums;
import com.sunsheen.mom.generate.pojo.enums.web.DisplayEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.FactoryCreateStrategy;
import com.sunsheen.mom.generate.strategy.ProjectDeleteStrategy;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.strategy.WebStrtegy;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.json.JSONUtil;
import cn.hutool.setting.yaml.YamlUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {

	private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

	private final GlobalProperties globalProperties;

	private final GogsProperties gogsProperties;

	private final RepositoryService repositoryService;

	private final JenkinsService jenkinsService;

	private final ApplicationContext applicationContext;

	private final String rootPath;

	private final NotificationService notificationService;

	private final BaseSourceApi baseSourceApi;

	private final String backendPath;

	private final RepositoryCodeService repositoryCodeService;

	private final VcsCodeService vcsCodeService;

	private final RegistryApi registryApi;

	private final MomrcApi momrcApi;
	private final DevopsService devopsService;
    private final ContainerApi containerApi;
    private final PermissionTypeService permissionTypeService;
    private final SystemPermissionService systemPermissionService;
    private final SystemUserService systemUserService;
	private final ProProjectCreateStrategy pro;
    private final PmApi pmApi;
    private final ChromeDriverImageService chromeDriverImageService;
    private final GlobalProperties.WebProperties webProperties;
	/**
	 * 获取项目发布状态前置等待时间
	 */
	@Value("${mom.wait-time:2000}")
	private Long waitTime;

	public ProjectServiceImpl(@Nullable RepositoryService repositoryService, @Nullable GogsProperties gogsProperties,
                              @Nullable JenkinsService jenkinsService, GlobalProperties globalProperties,
                              ApplicationContext applicationContext, NotificationService notificationService, BaseSourceApi baseSourceApi,
                              RepositoryCodeService repositoryCodeService, VcsCodeService vcsCodeService, RegistryApi registryApi,
                              MomrcApi momrcApi, DevopsService devopsService, ContainerApi containerApi,
                              PermissionTypeService permissionTypeService, SystemPermissionService systemPermissionService,
                              SystemUserService systemUserService, ProProjectCreateStrategy pro, PmApi pmApi,
                              ChromeDriverImageService chromeDriverImageService) {
		this.globalProperties = globalProperties;
		this.repositoryService = repositoryService;
		this.jenkinsService = jenkinsService;
		this.rootPath = globalProperties.getProject().getRootPath();
		this.applicationContext = applicationContext;
		this.gogsProperties = gogsProperties;
		this.notificationService = notificationService;
		this.baseSourceApi = baseSourceApi;
		this.backendPath = globalProperties.getProject().getBackendPath();
		this.repositoryCodeService = repositoryCodeService;
		this.vcsCodeService = vcsCodeService;
		this.registryApi = registryApi;
		this.momrcApi = momrcApi;
		this.devopsService = devopsService;
        this.containerApi = containerApi;
        this.permissionTypeService = permissionTypeService;
        this.systemPermissionService = systemPermissionService;
        this.systemUserService = systemUserService;
		this.pro = pro;
        this.pmApi = pmApi;
        this.chromeDriverImageService = chromeDriverImageService;
        this.webProperties = globalProperties.getWeb();
    }

	@Override
	public Restful list(PageProjectDto pageProjectDto) {
		String viewType = "description";
		String view = pageProjectDto.getView();
		if (StrUtil.isNotEmpty(view)) {
			viewType = pageProjectDto.getView();
		}
		ProjectListStrategy projectListStrategy = applicationContext.getBean(viewType, ProjectListStrategy.class);
		return projectListStrategy.list(pageProjectDto);
	}

	@Override
	public Restful findProjectByCode(String projectName) {
		File dotProjectFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PROJECT).toFile();
		if (dotProjectFile.exists()) {
			BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile, BaseProjectMetadata.class);
			ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
			return Restful.builder().count(1).data(projectListVo).msg("查询工程详情").build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).msg("[projectName]工程不存在").build();
	}

	@Override
	public Restful create(ProjectCreateDto projectCreateDto) {
        // 校验工程是否重复
        if (ProjectUtil.isExist(rootPath, projectCreateDto.getProjectName())) {
            return Restful.error("工程已存在");
        }
		if (StrUtil.isBlank(projectCreateDto.getLowCodePlatformVersion())) {
			projectCreateDto.setLowCodePlatformVersion("0.4");
		}
		// 设置创建人
		JWTPayload jwtPayload = JWTUtil.getJwtPayload();
		projectCreateDto.setCreator(jwtPayload.getAccount());
        // 创建pm的类型之后的场景单元创建的类型将归类到该分类下
        ProcessDefinitionTypeDto typeDto = new ProcessDefinitionTypeDto();
        typeDto.setId(projectCreateDto.getProjectName());
        typeDto.setText(projectCreateDto.getProjectAsName());
        typeDto.setSequence(0);
        typeDto.setGrade(0);
        try {
            pmApi.addDefinitionType(typeDto);
        }catch (FeignException e) {
            return Restful.error("创建流程类型失败:" + e.getMessage());
        }

		CreateProjectStrategy createProjectStrategy = applicationContext.getBean(projectCreateDto.getProjectMode(),
				CreateProjectStrategy.class);
		try {

            Restful restful = createProjectStrategy.createProject(projectCreateDto);
			if (restful.getCode() == Restful.CODE_ERROR) {
				return restful;
			}

            // 加新增通知
            ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                    .projectName(projectCreateDto.getProjectName())
                    .resourceCode(projectCreateDto.getProjectName())
                    .resourceName(projectCreateDto.getProjectAsName())
                    .operate(ResourceOperateEnums.INSERT).build();
            applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, "project"));


			return restful;
		} catch (RuntimeException e) {
			logger.error("创建工程失败", e);
			delete(projectCreateDto.getProjectName(), projectCreateDto.getCreator());
			throw new ProjectException(e.getMessage(), e.fillInStackTrace());
		}
	}

	@Override
	public Restful update(BaseProjectMetadata baseProjectMetadata) {
		String projectName = baseProjectMetadata.getProjectName();
		File projectFile = Paths.get(rootPath, baseProjectMetadata.getProjectName()).toFile();
		if (!projectFile.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		File dotProjectFile = Paths.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_PROJECT).toFile();
		String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
		ProjectBaseSourceMetadata originProjectBaseSourceMetadata = JSONUtil.toBean(contents,
				ProjectBaseSourceMetadata.class);
		originProjectBaseSourceMetadata.setUpdateTime(baseProjectMetadata.getUpdateTime());
		originProjectBaseSourceMetadata.setDescription(baseProjectMetadata.getDescription());
		originProjectBaseSourceMetadata.setProjectAsName(baseProjectMetadata.getProjectAsName());
		originProjectBaseSourceMetadata.setIcon(baseProjectMetadata.getIcon());
		originProjectBaseSourceMetadata.setParent(baseProjectMetadata.getParent());
		originProjectBaseSourceMetadata.setUrl(baseProjectMetadata.getUrl());
		originProjectBaseSourceMetadata.setGatewayUrl(baseProjectMetadata.getGatewayUrl());
		originProjectBaseSourceMetadata.setServiceUrl(baseProjectMetadata.getServiceUrl());
		String oldIamUrl = originProjectBaseSourceMetadata.getIamUrl();
		String newIamUrl = baseProjectMetadata.getIamUrl();
		if (StrUtil.isBlank(newIamUrl)) {
			newIamUrl = globalProperties.getIam().getUrl();
		}
		originProjectBaseSourceMetadata.setIamUrl(newIamUrl);
		ProjectUtil.writeDotProject(rootPath, originProjectBaseSourceMetadata, projectName);
//		if (StrUtil.isEmpty(oldIamUrl)) {
//			oldIamUrl = globalProperties.getIam().getUrl();
//		}
//		if (!newIamUrl.equals(oldIamUrl)) {
//			// IAM地址变更后,需要同步历史权限数据
//			syncIam(projectName, oldIamUrl, newIamUrl);
//		}

        // 加修改通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).resourceCode(projectName)
                .resourceName(baseProjectMetadata.getProjectAsName())
                .operate(ResourceOperateEnums.UPDATE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, "project"));


		return Restful.builder().msg("工程目录修改成功").build();
	}

	@Override
	public Restful build(String projectName, String type) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		if (StrUtil.isEmpty(type)) {
			OmlUtil.buildOml(applicationContext, frontWork, frontName);
		} else {
			OmlUtil.updateOml(applicationContext, frontWork, frontName, type);
		}

		return Restful.builder().msg("工程编译成功").build();
	}

	@Override
	public Restful<?> publish(PublishDto publishDto) {
		String type = publishDto.getType();
		String projectName = publishDto.getProjectName();
		if (type.equals(DeployEnums.BACKEND.getCode()) || type.equals(DeployEnums.ALL.getCode())) {
			String backendName = StringFactory.getProjectBackendName(projectName);
			jenkinsService.buildJob(backendName, new HashMap<>());
//			vcsCodeService.push(projectName, type);
		}
		return Restful.builder().build();
	}

	@Override
	public SseEmitter getJobConsoleText(String projectName, Integer type) {
		return devopsService.getJobConsole(projectName, type);
	}

	@Override
	public Restful findProjectByNames(List<String> projectNames) {
		List<ProjectListVo> vos = new ArrayList<>();
		for (String projectName : projectNames) {
			File dotProjectFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PROJECT).toFile();
			if (dotProjectFile.exists()) {
				BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile,
						BaseProjectMetadata.class);
				ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
				vos.add(projectListVo);
			}
		}
		return Restful.okWithData(vos);
	}

	@Override
	public Restful<List<QueryRefInfoVo>> getMaterialTree(List<QueryRefInfoDto> queryRefInfoDtos) {
		// 按照项目分组
		Map<String, List<QueryRefInfoDto>> projectGroup = queryRefInfoDtos.stream()
				.collect(Collectors.groupingBy(QueryRefInfoDto::getProjectName));
		// 每个项目分开处理
		List<QueryRefInfoVo> vos = new ArrayList<>();
		projectGroup.forEach((projectName, queryRefInfoDtoList) -> {
			// 读取项目的.project文件
			String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
			String frontName = StringFactory.getProjectFrontName(projectName);
			File dotProjectFile = Paths.get(workPath, ProjectConstants.DOT_PROJECT).toFile();
			if (!dotProjectFile.exists()) {
				return;
			}
			BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile, BaseProjectMetadata.class);
			// 读取项目的oml文件
			OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
			QueryRefInfoVo vo = new QueryRefInfoVo();
			vo.setProjectName(projectName);
			vo.setCode(projectName);
			vo.setName(projectBaseSource.getProjectAsName());
			vo.setCodePath(projectName);
			vo.setNamePath(projectBaseSource.getProjectAsName());
			// 记录路径
			StringBuilder codePath = new StringBuilder(projectName);
			StringBuilder namePath = new StringBuilder(projectBaseSource.getProjectAsName());
			// 获取code与对象的映射
			Map<String, QueryRefInfoDto> map = queryRefInfoDtoList.stream()
					.collect(Collectors.toMap((item) -> item.getProjectName() + "-" + item.getCode(),
							Function.identity(), (first, second) -> first));
			vo.setChild(getMaterialTree(map, ProjectConstants.FACTORY_OPERATIONS, projectName, codePath, namePath,
					omlMetadata));
			vos.add(vo);
		});
		return Restful.okWithData(vos);
	}

	/**
	 *
	 * @param map
	 * @param parent
	 * @param projectName
	 * @param codePath
	 * @param namePath
	 * @param metadata
	 * @return
	 */
	private List<QueryRefInfoVo> getMaterialTree(Map<String, QueryRefInfoDto> map, String parent, String projectName,
			StringBuilder codePath, StringBuilder namePath, OmlMetadata metadata) {
		List<String> child = OmlUtil.findChild(metadata.getReference(), parent);
		List<QueryRefInfoVo> vos = new ArrayList<>();
		for (String code : child) {
			Reference reference = metadata.getReference().get(code);
			StringBuilder copyCodePath = new StringBuilder(codePath + "=>" + code);
			StringBuilder copyNamePath = new StringBuilder(namePath + "=>" + reference.getName());
			// 创建vo
			QueryRefInfoVo vo = new QueryRefInfoVo();
			vo.setProjectName(projectName);
			vo.setCodePath(copyCodePath.toString());
			vo.setNamePath(copyNamePath.toString());
			vo.setName(reference.getName());
			vo.setCode(code);
			// 获取子级
			vo.setChild(getMaterialTree(map, code, projectName, copyCodePath, copyNamePath, metadata));
			// 如果该code在map中或者存在子级则添加到vos中
			if (map.containsKey(projectName + "-" + code) || !vo.getChild().isEmpty()) {
				vos.add(vo);
			}
		}
		return vos;
	}

	@Override
	public Restful history() {
		if (ObjectUtil.isEmpty(gogsProperties)) {
			return Restful.builder().data(new ArrayList<>()).msg("未关联GIT仓库,无法获取历史项目").build();
		}
		String userName = gogsProperties.getUsername();
		List<BaseProjectMetadata> workspaces = ProjectUtil.getWorkspaceProject(rootPath);
		List<ProjectListVo> projectListVos = BeanUtil.copyToList(workspaces, ProjectListVo.class);
		Restful<List<ReposDto>> restful = repositoryService.getAllRepos();
		List<ReposDto> repos = restful.getData();
		for (ReposDto repo : repos) {
			ReposDto.Owner owner = repo.getOwner();
			if (!userName.equals(owner.getUsername())) {
				continue;
			}
			ProjectListVo plv = new ProjectListVo();
			plv.setProjectName(repo.getName());
			plv.setProjectAsName(repo.getDescription());
			plv.setCreateTime(DateUtil.parse(repo.getCreatedAt().toString()).getTime());
			plv.setUpdateTime(DateUtil.parse(repo.getUpdatedAt().toString()).getTime());
			plv.setIcon("");
			plv.setSourceType(ProjectListVo.SOURCE_TYPE_GOGS);
			if (!projectListVos.contains(plv)) {
				projectListVos.add(plv);
			}
		}
		return Restful.builder().msg("获取历史工程成功").data(projectListVos).count(projectListVos.size()).build();
	}

	@Override
	public Restful<?> initNavigation(String projectName) {
		File projectFile = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName)).toFile();
		if (!projectFile.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		File dotProjectFile = Paths
				.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
				.toFile();
		String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
		ProjectBaseSourceMetadata originProjectBaseSourceMetadata = JSONUtil.toBean(contents,
				ProjectBaseSourceMetadata.class);
		String iamUrl = ObjectUtil.defaultIfBlank(originProjectBaseSourceMetadata.getIamUrl(),
				globalProperties.getIam().getUrl());
		syncIam(originProjectBaseSourceMetadata, iamUrl);

		return Restful.builder().build();
	}

	@Override
	public Restful<?> saveDbConfigCommon(String projectName, List<DbConfigCommon> configList) {
		if (Objects.isNull(configList) || configList.isEmpty()) {
			return Restful.error("数据源信息不能为空", "");
		}
		// 校验工程是否存在
		String projectWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		if (!FileUtil.exist(projectWork)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		// 获取后端配置信息
		String ymlPath = PathFactory.getProjectBackendConfigPath(rootPath, projectName);
		if (!FileUtil.exist(ymlPath)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程配置文件缺失").build();
		}
		// 先pull代码，如果存在冲突则本地强制覆盖远程
		Restful pullRestful = repositoryCodeService.pull(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectBackendName(projectName));
		if (Restful.CODE_OK != pullRestful.getCode()) {
			return pullRestful;
		}
		Dict dict = YamlUtil.loadByPath(ymlPath);
		Map<String, Object> database = (Map) ((Map) dict.get("hearken")).get("database");
		// 只保留default配置
		for (String key : database.keySet()) {
			if ("default".equals(key)) {
				continue;
			}
			database.remove(key);
		}
		// 设置上传的值
		for (DbConfigCommon config : configList) {
			database.put("driver-class-name", config.getDriverClassName());
			database.put("url", config.getUrl());
			database.put("username", config.getUsername());
			database.put("password", config.getPassword());
			database.put("dialect", config.getDialect());
		}

		try {
			YamlUtil.dump(dict, new FileWriter(ymlPath));
			// 推送最新代码
			Restful<Commit> restful = repositoryCodeService
					.commitAndPush(PathFactory.getProjectBackendWork(rootPath, projectName), "", "更新数据源信息");
			if (restful.getCode() == Restful.CODE_ERROR) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]推送配置文件失败").build();
			}
		} catch (IOException e) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]配置文件保存失败").build();
		}
		return Restful.ok("[" + projectName + "]数据源保存成功");
	}

	@Override
	public Restful<?> saveDbConfig(String projectName, List<DbConfig> configList) {
		if (Objects.isNull(configList) || configList.isEmpty()) {
			return Restful.error("数据源信息不能为空", "");
		}
		// 校验工程是否存在
		String projectWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		if (!FileUtil.exist(projectWork)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		// 获取后端配置信息
		String ymlPath = PathFactory.getProjectBackendConfigPath(rootPath, projectName);
		if (!FileUtil.exist(ymlPath)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程配置文件缺失").build();
		}
		// 先pull代码，如果存在冲突则本地强制覆盖远程
		Restful pullRestful = repositoryCodeService.pull(PathFactory.getProjectBackendWork(rootPath, projectName),
				projectName + "-backend");
		if (Restful.CODE_OK != pullRestful.getCode()) {
			return pullRestful;
		}
		Dict dict = YamlUtil.loadByPath(ymlPath);
		// 删除数据源信息留下默认的
		for (ServiceVersionEnums version : ServiceVersionEnums.values()) {
			Map<String, Object> map = YmlUtil.getYmlConfigByParamsPath(dict, version.getYmlConfigPath());
			List<String> keysToRemove = new ArrayList<>();
			// 删除除了默认配置的数据源信息
			for (String key : map.keySet()) {
				Map<String, Object> child = (Map<String, Object>) map.get(key);
				// 判断其是否为数据源信息
				if (child.isEmpty() || Objects.isNull(child.get("driver-class-name"))) {
					continue;
				}
				// 判断其是否为默认数据源信息，如果是则跳过
				if (version.getDefaultConfigName().equals(key)) {
					continue;
				}
				keysToRemove.add(key);
			}
			for (String key : keysToRemove) {
				map.remove(key);
			}
		}
		// 在项目的描述文件中找到使用低代码平台的版本
		ServiceVersionEnums serviceVersion = ProjectUtil.getProjectServiceVersion(rootPath, projectName);

		for (DbConfig config : configList) {
			// 获取到不同版本需要填写数据库连接信息的路径
			String[] dbs = config.getDbName().split(" ");
			for (String db : dbs) {
				Map<String, Object> database = YmlUtil.getYmlConfigByParamsPath(dict, serviceVersion.getYmlConfigPath()
						+ '.' + StringFactory.getProjectDataSourceName(config.getDataName(), db));
				DBTypeEnums dbType = config.getType();
				database.put("driver-class-name", dbType.getDriverClassName());
				database.put("url", String.format(dbType.getUrl(), config.getHost(), config.getPort(), db));
				database.put("username", config.getUsername());
				database.put("password", config.getPassword());
				database.put("dialect", dbType.getDialect());
			}
		}
		try {
			YamlUtil.dump(dict, new FileWriter(ymlPath));
			// 推送最新代码
			Restful<Commit> restful = repositoryCodeService
					.commitAndPush(PathFactory.getProjectBackendWork(rootPath, projectName), "", "更新数据源信息");
			if (restful.getCode() == Restful.CODE_ERROR) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]推送配置文件失败").build();
			}
		} catch (IOException e) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]配置文件保存失败").build();
		}
		return Restful.ok("[" + projectName + "]数据源保存成功");
	}


	@Override
	public Restful<?> getProjectPublishStatus(String projectName) {
		// 先查询Jenkins构建状态
		Restful<JenkinsLastBuildDto> restful = jenkinsService.getLastBuild(projectName);
		ProjectPublishStatusVo.ProjectPublishStatusVoBuilder builder = ProjectPublishStatusVo.builder();
		if (restful.getCode() == Restful.CODE_ERROR) {
			return Restful.error("[" + projectName + "]查询Jenkins构建状态失败",
					builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		// 拿到返回值中的第一个就是最近的构建
		if (Objects.isNull(restful.getData())) {
			return Restful.error("[" + projectName + "]没有构建",
					builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		JenkinsLastBuildDto jenkinsLastBuildDto = restful.getData();
		// 判断其状态
		if (JenkinsBuildStatusEnums.AWAIT.getStatus().equals(jenkinsLastBuildDto.getResult())) {
			return Restful.error(restful.getMsg(), builder.status(jenkinsLastBuildDto.getResult()).progress(5).build());
		}
		if (StrUtil.isEmpty(jenkinsLastBuildDto.getResult()) && jenkinsLastBuildDto.getStatus()) {
			int progress = calBuildProgress(jenkinsLastBuildDto);
			return Restful.error("[" + projectName + "]构建中",
					builder.status(JenkinsBuildStatusEnums.BUILD.getStatus()).progress(progress).build());
		}
		if (jenkinsLastBuildDto.getStatus()) {
			int progress = calBuildProgress(jenkinsLastBuildDto);
			return Restful.error("[" + projectName + "]构建后置处理中",
					builder.status(JenkinsBuildStatusEnums.BUILD.getStatus()).progress(progress).build());
		}
		// 如果状态不是成功则直接返回
		if (!JenkinsBuildStatusEnums.SUCCESS.getStatus().equals(jenkinsLastBuildDto.getResult())) {
			return Restful.error("[" + projectName + "]构建为不通过，状态为：[" + jenkinsLastBuildDto.getResult() + "]",
					builder.status(jenkinsLastBuildDto.getResult()).progress(0).build());
		}
		// 如果是构建成功则去管控中心查看其运行的状态
		ResponseEntity<EntityDto> response = registryApi.searchApp(projectName);
		if (!response.getStatusCode().equals(HttpStatus.OK)) {
			return Restful.error("[" + projectName + "]查询管控中心状态失败",
					builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
        if (Objects.isNull(response.getBody()) || !response.getBody().getStatus()) {
            return Restful.error("[" + projectName + "]查询管控中心状态失败",
                    builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
        }
		List<Node> data = JSON.parseArray(JSON.toJSONString(response.getBody().getData()), Node.class);
		if (data.isEmpty()) {
			return Restful.error("管控中心中没有[" + projectName + "]",
					builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		// 取第一条
		Node node = data.getFirst();
		// 判断其状态
		if (!node.getStatus().equals(Node.STATUS_RUNNING)) {
			return Restful.error("管控中心中[" + projectName + "]状态为：[" + node.getStatus() + "]",
					builder.status(node.getStatus()).progress(90).build());
		}
		return Restful.ok("应用已发布", builder.progress(100).build());
	}

	/**
	 * 估算构建进度
	 * 
	 * @param jenkinsLastBuildDto
	 * @return
	 */
	private int calBuildProgress(JenkinsLastBuildDto jenkinsLastBuildDto) {
		// 计算构建进度
		long estimatedDuration = jenkinsLastBuildDto.getEstimatedDuration();
		// 构建运行时间
		long duration = System.currentTimeMillis() - jenkinsLastBuildDto.getTimestamp();
		if (jenkinsLastBuildDto.getTimestamp().equals(0L)) {
			duration = 0L;
		}
		return Math.min((int) (duration * 75 / estimatedDuration), 75) + 5;
	}

	@Override
	public SseEmitter getProjectPublishStatusStream(String projectName) throws InterruptedException {
		Thread.sleep(waitTime);
		SseEmitter sseEmitter = new SseEmitter(-1L);
        ProjectTypeEnums projectType = ProjectUtil.getProjectType(projectName);
        ExecutorService executorService = Executors.newSingleThreadExecutor();
		RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
		executorService.execute(() -> {
			try {
				RequestContextHolder.setRequestAttributes(requestAttributes);
				int unknownCount = 0;
				while (true) {
					Thread.sleep(1000L);
                    if (projectType.equals(ProjectTypeEnums.CONFORMITY)) {
                        Entity<JobStatusDto> entity = containerApi.getJobPercentage(projectName);
                        if (!entity.getStatus() || Objects.isNull(entity.getData())) {
                            sseEmitter.send(Restful.error("查询失败，原因:" + entity.getMsg()));
                            break;
                        }
                        JobStatusDto data = entity.getData();
                        if (!data.getStatus().equals(0)) {
                            sseEmitter.send(Restful.error(data.getMsg()));
                            break;
                        }
                        if (!data.getStatus().equals(1)) {
                            sseEmitter.send(Restful.ok(data.getMsg()));
                            break;
                        }
                        sseEmitter.send(Restful.ok(data.getMsg(), data.getPercentage()));
                        continue;
                    }

					Restful<?> restful = this.getProjectPublishStatus(StringFactory.getProjectDevopsName(projectName));
					// 返回为 ok 则结束循环
					if (restful.getCode() == Restful.CODE_OK) {
						sseEmitter.send(restful);
						break;
					}
					// 未知状态则进行三次重试
					if (restful.getData().equals(JenkinsBuildStatusEnums.UNKNOWN.getStatus())) {
						unknownCount++;
						if (unknownCount >= 3) {
							sseEmitter.send(restful);
							break;
						}
						continue;
					}
					unknownCount = 0;
					// 是错误状态则结束循环
					if (restful.getData().equals(JenkinsBuildStatusEnums.ABORTED.getStatus())) {
						sseEmitter.send(Restful.error("应用暂停构建", restful.getData()));
						break;
					}
					if (restful.getData().equals(JenkinsBuildStatusEnums.FAILURE.getStatus())) {
						sseEmitter.send(Restful.error("应用构建失败", restful.getData()));
						break;
					}
					if (restful.getData().equals(Node.STATUS_STOPPING) || restful.getData().equals(Node.STATUS_EXIT)
							|| restful.getData().equals(Node.STATUS_EXIT_EXP)) {
						sseEmitter.send(Restful.error("应用已停止", restful.getData()));
						break;
					}
					if (restful.getData().equals(JenkinsBuildStatusEnums.BUILD.getStatus())) {
						sseEmitter.send(restful);
						continue;
					}
					sseEmitter.send(Restful.error("应用发布中", restful.getData()));
				}
			} catch (Exception e) {
				logger.error("获取应用状态失败，原因：" + e.getMessage());
				try {
					sseEmitter.send(Restful.error("获取应用状态失败", e.getMessage()));
				} catch (IOException ex) {
					e.printStackTrace();
				}
			} finally {
				sseEmitter.complete();
				RequestContextHolder.resetRequestAttributes();
			}
		});
		return sseEmitter;
	}
	@Override
	public Restful<List<ManageNodeVo>> getDeployableNodes() {
		ResponseEntity<ResultDto> manageNodes = registryApi.getManageNodes();
		if (!manageNodes.getStatusCode().equals(HttpStatus.OK) || Objects.isNull(manageNodes.getBody())) {
			return Restful.error("获取节点失败", null);
		}
		List<ManageNodeVo> data = JSON.parseArray(JSON.toJSONString(manageNodes.getBody().getData()),
				ManageNodeVo.class);
		// 节点管理器名称加上ip区分
		for (ManageNodeVo node : data) {
			node.setAppName(node.getIp() + "-" + node.getAppName());
		}
		return Restful.okWithData(data);
	}

	@Override
	public Restful<?> initFactoryStructure(String projectName, String mrcSceneId) {
		ResponseEntity<Restful<List<MrcSceneDto>>> mrcSceneTree = momrcApi.getMrcSceneTree(mrcSceneId);
		if (!mrcSceneTree.getStatusCode().equals(HttpStatus.OK) || Objects.isNull(mrcSceneTree.getBody())) {
			return Restful.error("获取场景树失败", null);
		}
		if (!NumberUtil.equals(mrcSceneTree.getBody().getCode(), HttpStatus.OK.value())) {
			return Restful.error("获取场景树失败：" + mrcSceneTree.getBody().getMsg(), null);
		}
		List<MrcSceneDto> list = mrcSceneTree.getBody().getData();

		Map<Long, String> mrcSceneIdMap = new HashMap<>();
		buildMrcSceneTree(list, mrcSceneIdMap, projectName);

		return Restful.ok("初始化成功");
	}

	/**
	 * 构建专业-->工厂树
	 * 
	 * @param list
	 */
	private void buildMrcSceneTree(List<MrcSceneDto> list, Map<Long, String> mrcSceneIdMap, String projectName) {
		if (Objects.isNull(list) || list.isEmpty()) {
			return;
		}
		// oml文件中加一个工厂模型
		OmlUtil.add(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.FACTORY_OPERATIONS, "工厂业务运行", "");

		for (MrcSceneDto mrcSceneDto : list) {
			FactoryCreateStrategy strategy = SpringContextUtil
					.getBean(mrcSceneDto.getType().getCreateStrategyBeanName(), FactoryCreateStrategy.class);
			strategy.create(projectName, mrcSceneDto, mrcSceneIdMap);

			buildMrcSceneTree(mrcSceneDto.getChildren(), mrcSceneIdMap, projectName);
		}
	}

	/**
	 * @param projectBaseSourceMetadata
	 * @param iamUrl
	 */
	private void syncIam(ProjectBaseSourceMetadata projectBaseSourceMetadata, String iamUrl) {
		String projectName = projectBaseSourceMetadata.getProjectName();
		URI iamUri = URI.create(iamUrl);
		// 删除原有数据
		Restful<com.sunsheen.mom.system.pojo.IamTypeDto> dasResponse = permissionTypeService.findTypeByCode(projectName);
		if (dasResponse.isSuccess() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
            permissionTypeService.delTypeByCode(projectName);
		}
		// 添加IAM权限类型
		addIamType(projectBaseSourceMetadata, iamUri);
		// 扫描本地数据
		addIamPermission(projectBaseSourceMetadata, iamUri);

	}

	/**
	 * @param projectBaseSourceMetadata
	 * @param iamUri
	 */
	private void addIamPermission(ProjectBaseSourceMetadata projectBaseSourceMetadata, URI iamUri) {
		String projectName = projectBaseSourceMetadata.getProjectName();
		OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> ref = oml.getReference();
		for (String key : ref.keySet()) {
			OmlMetadata.Reference omlRef = ref.get(key);
			String code = omlRef.getCode();
			String name = omlRef.getName();
			if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				IamUtil.addIamPermissionGroup(globalProperties, systemPermissionService, permissionTypeService, systemUserService, projectName, code, name);
				IamUtil.addIamPermission(globalProperties, systemPermissionService, permissionTypeService, systemUserService, projectName, code);
			}
		}

	}

	/**
	 * @param projectBaseSourceMetadata
	 * @param iamUri
	 */
	private void addIamType(ProjectBaseSourceMetadata projectBaseSourceMetadata, URI iamUri) {
		String projectName = projectBaseSourceMetadata.getProjectName();
		String projectAsName = projectBaseSourceMetadata.getProjectAsName();
		IamTypeDto iamTypeDto = new IamTypeDto();
		iamTypeDto.setCode(projectName);
		iamTypeDto.setName(projectAsName);
		iamTypeDto.setType("1");
		permissionTypeService.addType(iamTypeDto);
	}

	/**
	 * 移动biz下image文件夹到web/public中
	 */
	private void moveImage(String projectName, String bucketPath) {
		Path target = Paths.get(rootPath, projectName, ProjectConstants.WEB_PUBLIC_PARENT_FOLDER,
				ProjectConstants.PROJECT_IMAGE_BUCKET);
		FileUtil.del(target);
		Path source = FileUtil.mkdir(Paths.get(rootPath, projectName, bucketPath));
		FileUtil.copyContent(source, target);
	}

	/**
	 * 改变图片路径
	 * 
	 * @param projectName
	 * @param componentsMap
	 */
	private void changeImgPath(String projectName, List<Map<String, Object>> componentsMap) {
		String replacePath = globalProperties.getFileServer().getEndpointHost() + projectName;
		componentsMap.forEach(component -> {
			String source = JSONUtil.toJsonStr(component);
			source = source.replaceAll(replacePath, "/" + projectName + "-front");
			component.clear();
			Map<String, Object> map = JSONUtil.toBean(source, Map.class);
			component.putAll(map);
		});
	}

	private void syncIam(String projectName, String oldIamUrl, String newIamUrl) {
		URI oldlUri = URI.create(oldIamUrl);
		URI newUri = URI.create(newIamUrl);
		// 先获取旧数据，避免旧数据不可访问，删除了新数据
		IamTypeDto oldIamTypeDto = permissionTypeService.findTypeByCode(projectName).getData();
		List<PermissionsDto> permissionsDtos = systemPermissionService.findPermissionByType(oldIamTypeDto.getId()).getData();

		// 先判断新的iam中是否有这个权限类型,有的话就删除
		Restful<IamTypeDto> dasResponse = permissionTypeService.findTypeByCode(projectName);
		if (dasResponse.isSuccess() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
            permissionTypeService.delTypeByCode(projectName);
		}
		// 拿到最新的权限类型
		IamTypeDto newIamType = permissionTypeService.addType(oldIamTypeDto).getData();
		// 将全选数据加入到新的数据库中
		addPermissions(newUri, newIamType, null, permissionsDtos);
	}

	private void addPermissions(URI newUri, IamTypeDto newIamType, PermissionsDto parent,
			List<PermissionsDto> permissionsDtos) {
		if (ObjectUtil.isNotEmpty(parent)) {
			parent.setChildren(null);
		}
		for (PermissionsDto permissionsDto : permissionsDtos) {
			permissionsDto.setParent(parent);
			permissionsDto.setType(newIamType);
            systemPermissionService.addPermissions(permissionsDto);
			if (CollUtil.isNotEmpty(permissionsDto.getChildren())) {
				addPermissions(newUri, newIamType, permissionsDto, permissionsDto.getChildren());
			}
		}
	}

	/**
	 * @param omlMeta
	 * @param pageMetadata
	 * @param pagePathMap
	 * @param componentsMap
	 * @param componentsTree
	 * @param projectName
	 * @param code           每个页面处理逻辑
	 */
//	private void dealPage(OmlMetadata omlMeta, PageMetadata pageMetadata, MultiValueMap<String, String> pagePathMap,
//			List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree, String projectName,
//			String code) {
//		File pageInfoFile = getPageInfoFile(omlMeta, projectName, code);
//		// 获取页面的顶级场景
//		OmlMetadata.Reference sceneReference = getTopSceneWithPage(omlMeta, projectName, code);
//		// 页面本身数据
//		PageMetadata.Source pageSource = pageMetadata.getSource();
//		addPagePathMap(pagePathMap, code, pageMetadata.getMeta().getName(), sceneReference);
//		addPageComponentsMap(componentsMap, pageSource.getComponentsMap());
//		// 页面逻辑流内容转换到页面文件上
//		List<PageComponentsTreeMetadata> sourceTree = Optional.ofNullable(pageSource.getComponentsTree())
//				.orElse(new ArrayList<>());
//		List<PageCompMetadata> pageCompMetadata = Optional.ofNullable(pageMetadata.getComponent())
//				.orElse(new ArrayList<>());
//		TransformUtil.transformPageFlowJsMethod(pageInfoFile.getParent(), sourceTree, pageCompMetadata);
//		addComponentsTree(componentsTree, sourceTree, code);
//
//	}

	/**
	 * 获取页面顶级场景
	 */
	private Reference getTopSceneWithPage(OmlMetadata omlMeta, String projectName, String code) {
		String sceneUnitCode = omlMeta.getReference().get(code).getBelong();
		OmlMetadata.Reference sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneUnitCode);
		// 获取页面的顶级场景
		String sceneBelong = sceneReference.getBelong();
		while (!sceneBelong.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
			sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneBelong);
			sceneBelong = sceneReference.getBelong();
		}
		return sceneReference;
	}

	/**
	 * 获取页面元数据
	 */
//	private PageMetadata getPageMetadata(OmlMetadata omlMeta, String projectName, String code) {
//		File pageInfoFile = getPageInfoFile(omlMeta, projectName, code);
//		if (!pageInfoFile.exists()) {
//			return null;
//		}
//		String content = FileUtil.readString(pageInfoFile, CharsetUtil.CHARSET_UTF_8);
//		// JSONUtil.toBean(content, PageMetadata.class);
//		PageMetadata pageMetadata = JSON.parseObject(content, PageMetadata.class);
//		if (pageMetadata == null) {
//			return pageMetadata;
//		}
//		PageMetadata.Source pageSource = pageMetadata.getSource();
//		// 页面元数据为空
//		if (pageSource == null || CharSequenceUtil.isEmpty(pageSource.getVersion())) {
//			pageSource = PageUtil.getBlankPageMetadata().getSource();
//			pageMetadata.setSource(pageSource);
//		}
//		return pageMetadata;
//	}

	/**
	 * 向组件树中增加值
	 */
//	private void addComponentsTree(List<Map<String, Object>> componentsTree,
//			List<PageComponentsTreeMetadata> sourceTree, String code) {
//		List<Map<String, Object>> componetTree = convertedComponentsTree(sourceTree);
//		if (CollUtil.isNotEmpty(componetTree)) {
//			Map<String, Object> validPageComponetsTree = componetTree.get(0);
//			Map<String, String> router = new HashMap<>();
//			router.put("router", code);
//			validPageComponetsTree.put("meta", router);
//			// validPageComponetsTree.put("fileName", pageName);
//			validPageComponetsTree.put("fileName", code);
//			componentsTree.add(validPageComponetsTree);
//		}
//	}

//	private List<Map<String, Object>> convertedComponentsTree(List<PageComponentsTreeMetadata> sourceTree) {
//		if (CollUtil.isEmpty(sourceTree)) {
//			return new ArrayList<>();
//		}
//		List<Map<String, Object>> componetsTree = new ArrayList<>();
//		for (PageComponentsTreeMetadata componentsTreeMetadata : sourceTree) {
//			componetsTree.add(BeanUtil.beanToMap(componentsTreeMetadata));
//		}
//		return componetsTree;
//	}

	@Override
	public Restful delete(String projectName, String creator) {
        //删除pm类型
        try {
            pmApi.deleteDefinitionType(new DeleteProcessDefinitionTypeParams(projectName));
        }catch (Exception e) {
            logger.error("删除pm类型[{}]失败", projectName, e);
        }

		ProjectTypeEnums type = ProjectUtil.getProjectType(projectName);
		ProjectDeleteStrategy strategy = SpringContextUtil.getBean("delete-" + type.getType(),
				ProjectDeleteStrategy.class);
		strategy.run(projectName, creator);
		return Restful.builder().msg("[" + projectName + "]删除成功!").build();
	}

	@Override
	public Restful view(String projectName, String type, String nodeCode) {
		ViewStrategy viewStrategy = applicationContext.getBean(type, ViewStrategy.class);
		ViewBaseDto viewBaseDto = viewStrategy.view(rootPath, projectName, nodeCode);
		return Restful.<ViewBaseDto>builder().msg("工程视图读取成功").data(viewBaseDto).build();
	}

	@Override
	public Restful<WebConfigDto> web(String projectName) {
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB)
				.toFile();
		file = FileUtil.touch(file);
		WebConfigDto webConfigDto = FileUtil.readJsonToBean(file, WebConfigDto.class);
		if (webConfigDto == null) {
			webConfigDto = new WebConfigDto();
			webConfigDto.setDisplay(DisplayEnums.SINGLE.getValue());
			webConfigDto.setLogin(ProjectConstants.LOGIN_JSON);
			FileUtil.writeString(JSONUtil.toJsonStr(webConfigDto), file, CharsetUtil.CHARSET_UTF_8);
		}
		return Restful.<WebConfigDto>builder().msg("获取工程前端配置成功").data(webConfigDto).build();
	}

	@Override
	public Restful web(WebConfigDto webConfigDto) {
		String projectName = webConfigDto.getProjectName();
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB)
				.toFile();
		file = FileUtil.touch(file);
		FileUtil.writeString(JSONUtil.toJsonStr(webConfigDto), file, CharsetUtil.CHARSET_UTF_8);
		return Restful.builder().msg("配置工程前端成功").build();
	}

	@Override
	public Restful web(String projectName, String mode) {
		WebStrtegy webStrtegy = applicationContext.getBean(mode, WebStrtegy.class);
		return webStrtegy.getWebData(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
	}

	@Override
	public Restful<ReqHierachyVo> findReqHierarchy(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// TODO 从业务流程图获取场景关联数据
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();

		List<ReqHierachyVo.Scene> scenes = buildReqHScene(referenceMap, projectName);
		List<ReqHierachyVo.SceneUnit> sceneUnits = buildReqHSceneUnit(referenceMap);
		List<ReqHierachyVo.Interface> interfaces = buildInterfaces(projectName);
		List<ReqHierachyVo.Role> roles = buildHReqRole(projectName);
		List<ReqHierachyVo.DataObject> objects = buildReqHObject(referenceMap);
		ReqHierachyVo res = new ReqHierachyVo(scenes, sceneUnits, interfaces, roles, objects);
		return Restful.okWithData(res);
	}

    @Override
    public Restful<List<PermissionsDto>> getProjectPermissions(String projectName) {
        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        Restful<IamTypeDto> typeResponse = permissionTypeService.findTypeByCode(globalProperties.getIam().getProjectPermissionTypeCode());
        if (Objects.isNull(typeResponse) || !typeResponse.isSuccess() || Objects.isNull(typeResponse.getData())) {
            logger.error("IAM中项目权限管理类型不存在");
            return Restful.error("IAM中项目权限管理类型不存在");
        }
        String accountId = JWTUtil.getJwtPayload().getAccount();
        Restful<List<String>> codeResult = systemPermissionService.codesByAccountAndType(accountId, globalProperties.getIam().getProjectPermissionTypeCode());
        if (Objects.isNull(codeResult) || !codeResult.isSuccess() || Objects.isNull(codeResult.getData())) {
            return Restful.okWithData(new ArrayList<>());
        }
        List<String> codes = codeResult.getData();
        Restful<List<PermissionsDto>> response = systemPermissionService.findAllPermission(typeResponse.getData().getId());
        if (Objects.isNull(response) || !response.isSuccess() || Objects.isNull(response.getData())) {
            return Restful.okWithData(new ArrayList<>());
        }

        List<PermissionsDto> list = response.getData().stream().filter(item -> {
            if (Objects.isNull(item.getParent())) {
                return false;
            }
            if (!codes.contains(item.getParent().getCode() + ":" + item.getCode())) {
                return false;
            }
            return projectName.equals(item.getParent().getCode());
        }).toList();
        return Restful.okWithData(list);
    }

    @Override
    public Restful<List<ProjectResourceCountVo>> getProjectResourceCount(String projectName) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        List<ProjectResourceCountVo> list = Arrays.stream(ResourceTypeEnums.values()).map(item -> {
            int count = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), item.getResourceCodePrefix()).size();
            return new ProjectResourceCountVo(item.getName(), count);
        }).toList();
        return Restful.okWithData(list);
    }

    @Override
    public Restful all() {
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        return Restful.okWithData(projects);
    }

    @Override
    public Restful<?> getProjectById(String projectId) {
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        BaseProjectMetadata metadata = projects.stream().filter(item -> {
            if (StrUtil.isEmpty(item.getId())) {
                return false;
            }
            return item.getId().equals(projectId);
        }).findFirst().orElseThrow(() -> new DasException("项目不存在"));
        return Restful.okWithData(metadata);
    }

    @Override
    public Restful<?> createFromDevise(String task, String projectId) {
        // 处理传递两个taskId spring将其拼接在一起的情况
        String taskId = task.split(",")[0];
        // 校验该项目是否已经创建
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        Optional<BaseProjectMetadata> metadata = projects.stream().filter(item -> {
            return taskId.equals(item.getTaskId());
        }).findFirst();
        if (metadata.isPresent()) {
            return Restful.error("项目已存在", metadata);
        }
        // 从任务平台中获取设计平台上传的工程结构
        Restful<List<MrcTaskAchieveDto>> taskAchieve = momrcApi.getTaskAchieve(taskId);
        if (!Objects.equals(taskAchieve.getCode(), 200)) {
            return Restful.error(taskAchieve.getMsg());
        }
        if (Objects.isNull(taskAchieve.getData()) || taskAchieve.getData().isEmpty()) {
            logger.error("任务平台中没有[{}]任务", taskId);
            return Restful.error("任务平台中不存在对应的任务");
        }
        MrcTaskAchieveDto data = taskAchieve.getData().getFirst();
        String tmpPath = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey()).toString();
        String projectName = "";
        try {
            try {
                // 下载工程文件
                Resource resource = momrcApi.downloadFile(data.getFileUrl());
                ZipUtil.unzip(resource.getInputStream(), new File(tmpPath), StandardCharsets.UTF_8);
            }catch (Exception e) {
                logger.error("下载工程文件失败", e);
                return Restful.error("下载工程文件失败");
            }
            // 创建工程
            projectName = createFromDevise(taskId, tmpPath, projectId);
            // 创建工程结构数据
            Map<String, String> newOldCodeMap = new HashMap<>();
            ProjectUtil.createFromDeviseProjectData(rootPath, projectName, tmpPath, newOldCodeMap);
            // 构建oml
            build(projectName, "");
            // 替换旧的code
            ProjectUtil.replaceResourceCode(rootPath, projectName, newOldCodeMap);
            // 读取该项目的描述文件
            BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
            return Restful.ok("创建成功", project);
        }catch (Exception e) {
            logger.error("获取设计平台的项目信息创建项目[{}]失败，创建任务id[{}]", projectId, taskId, e);
            if (StrUtil.isNotBlank(projectName)) {
                delete(projectName, "");
            }
            throw e;
        }finally {
            FileUtil.del(tmpPath);
        }

    }

    @Override
    public Restful<?> copyProject(CopyProjectDto copyProjectDto) {
        File file = new File(PathFactory.getProjectWorkPath(rootPath, copyProjectDto.getProjectName()));
        // 校验复制的项目是否存在
        if (!file.exists()) {
            return Restful.error("复制的项目不存在");
        }
        File projectInfoFile = Paths.get(rootPath, copyProjectDto.getProjectName(), ProjectConstants.DOT_PROJECT).toFile();
        //校验项目描述文件是否存在
        if (!FileUtil.exist(projectInfoFile)) {
            return Restful.error("复制的项目不存在");
        }
        BaseProjectMetadata metadata = FileUtil.readJsonToBean(projectInfoFile, BaseProjectMetadata.class);
        // 先创建目标工程
        ProjectCreateDto dto = BeanUtil.copyProperties(metadata, ProjectCreateDto.class);
        dto.setDeployNodes(copyProjectDto.getTargetProjectDeployNodes());
        dto.setProjectName(copyProjectDto.getTargetProjectName());
        dto.setProjectAsName(copyProjectDto.getTargetProjectAsName());
        dto.setDescription(copyProjectDto.getTargetProjectDesc());
        create(dto);
        // 再覆盖目标工程中的文件
        File targetProjectFile = new File(PathFactory.getProjectWorkPath(rootPath, copyProjectDto.getTargetProjectName()));
        FileUtil.mkdir(targetProjectFile);
        // 前端只复制biz目录
        String bizPath = PathFactory.getProjectFrontWork(rootPath, copyProjectDto.getProjectName()) + File.separator + ProjectConstants.BIZ_PARENT_FOLDER;
        File targetBizFile = new File(PathFactory.getProjectFrontWork(rootPath, copyProjectDto.getTargetProjectName()) + File.separator + ProjectConstants.BIZ_PARENT_FOLDER);
        FileUtil.copy(bizPath, targetBizFile.getParent(), true);
        // 不覆盖后端，直接自己生成
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, copyProjectDto.getProjectName()), StringFactory.getProjectFrontName(copyProjectDto.getProjectName()));
        List<Reference> list = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA);
        for (Reference sa : list) {
            // 读服务装配
            String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, copyProjectDto.getProjectName(), sa.getBelong(), sa.getCode());
            if (!FileUtil.exist(infoPath)) {
                continue;
            }
            ServiceAssembleMetadata serviceAssembleMetadata = FileUtil.readJsonToBean(new File(infoPath), ServiceAssembleMetadata.class);
            if (StrUtil.isBlank(serviceAssembleMetadata.getSource().getClassName())) {
                continue;
            }
            ProjectUtil.updJavaFile(copyProjectDto.getTargetProjectName(), serviceAssembleMetadata.getSource().getClassName(),
                    serviceAssembleMetadata.getSource().getClassName(), serviceAssembleMetadata.getSource().getContent(), rootPath);
            if (Objects.isNull(serviceAssembleMetadata.getSource().getDependencies())) {
                continue;
            }
            ProjectUtil.updPomFile(serviceAssembleMetadata.getSource().getDependencies(), serviceAssembleMetadata.getSource().getDependencies(),
                    copyProjectDto.getTargetProjectName(), rootPath);
        }
        return Restful.ok("复制成功");
    }

	@Override
	public Restful<File> exportProjectModel(String projectName) {
		BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		Document xml = XmlUtil.createXml("project");
		List<Reference> list = omlMetadata.getReference().values().stream().filter(item -> StrUtil.isBlank(item.getBelong())).toList();
		Element element = XmlUtil.getRootElement(xml);
		for (Reference item : list) {
			if (item.getCode().startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
				continue;
			}
			writeProjectModel(element, omlMetadata, item, projectName);
		}
		// 写入文件
		File file = Paths.get(workPath, "tmp", StrUtil.getPrimaryKey(), project.getProjectAsName() + ".xml").toFile();
		XmlUtil.toFile(xml, file.getAbsolutePath());
		return Restful.okWithData(file);
	}

    @Override
    public Restful<File> exportProjectSceneUsage(String projectName) {
        BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        Map<String, Object> data = new HashMap<>();
        data.put("projectName", project.getProjectAsName());
        data.put("year", DateUtil.year(new Date()));
        data.put("month", DateUtil.month(new Date()) + 1);
        String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, projectName);
        FileUtil.mkdir(tmpPath);
        // 获取主业务域分类数据
        Restful<List<IndustryDto>> apiIndustryResult = baseSourceApi.getIndustryAll();
        if (!apiIndustryResult.isSuccess()) {
            return Restful.error(apiIndustryResult.getMsg());
        }
        Map<String, String> industryMap = apiIndustryResult.getData().stream().collect(Collectors.toMap(IndustryDto::getId, IndustryDto::getIndustryName));
        // 拿到全部场景
        data.put("sceneList", getSceneData(omlMetadata, projectName, industryMap));
        // 生成报告
        File file = Paths.get(tmpPath, projectName + ".docx").toFile();
        return generate(data, file, ProjectConstants.SCENE_REORT_TEMPLATE, tmpPath);
    }
    @Override
    public Restful<File> batchExportProjectScenesUsage(List<String> projects) {
        Map<String, Object> data = new HashMap<>();
        data.put("projectName", "");
        data.put("year", DateUtil.year(new Date()));
        data.put("month", DateUtil.month(new Date()) + 1);
        String tmpPath = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey()).toString();
        FileUtil.mkdir(tmpPath);
        // 获取主业务域分类数据
        Restful<List<IndustryDto>> apiIndustryResult = baseSourceApi.getIndustryAll();
        if (!apiIndustryResult.isSuccess()) {
            return Restful.error(apiIndustryResult.getMsg());
        }
        Map<String, String> industryMap = apiIndustryResult.getData().stream().collect(Collectors.toMap(IndustryDto::getId, IndustryDto::getIndustryName));

        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        List<Map<String, Object>> sceneList = new CopyOnWriteArrayList<>();
        for (String project : projects) {
            executor.submit(()-> {
                try {
                    if (!ProjectUtil.isExist(rootPath, project)) {
                        return;
                    }
                    String workPath = PathFactory.getProjectWorkPath(rootPath, project);
                    String frontName = StringFactory.getProjectFrontName(project);
                    OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
                    sceneList.addAll(getSceneData(omlMetadata, project, industryMap));
                }catch (Exception e) {
                    logger.error("获取项目场景数据失败", e);
                }
            });
        }
        executor.shutdown();
        try {
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
        }catch (Exception e) {
            logger.error("获取场景数据失败", e);
            throw new RuntimeException(e);
        }
        data.put("sceneList", sceneList);
        // 生成报告
        File file = Paths.get(tmpPath,  "场景使用说明.docx").toFile();
        return generate(data, file, ProjectConstants.SCENE_REORT_TEMPLATE, tmpPath);
    }



    private List<Map<String, Object>> getSceneData(OmlMetadata omlMetadata, String projectName, Map<String, String> industryMap) {
        List<Reference> list = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SCENE_CODE_PREFIX_CJ);
        List<Map<String, Object>> sceneList = new ArrayList<>();
        for (Reference reference : list) {
            // 拿到描述文件
            String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, reference.getCode());
            if (!FileUtil.exist(infoPath)) {
                continue;
            }
            SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(infoPath), SceneMetadata.class);
            SceneMetadata.Source source = sceneMetadata.getSource();
            SceneMetadata.Reference ref = sceneMetadata.getReference();
            if (Objects.isNull(source) || Objects.isNull(ref)) {
                continue;
            }
            // 组装生成报告的数据
            Map<String, Object> scene = new HashMap<>();
            scene.put("name", sceneMetadata.getMeta().getName());
            scene.put("desc", sceneMetadata.getMeta().getDescribe());
            scene.put("preScene", source.getPreScene().getOrDefault("name", ""));
            scene.put("mainBizDomainType", industryMap.getOrDefault(ref.getMainBizDomainType(), ""));
            scene.put("mainBizDomain", source.getMainBizDomain().getOrDefault("name", ""));
            scene.put("mainBizObject", source.getMainBizObject().getOrDefault("name", ""));
            String associateDomain = source.getAssociateDomain().stream().map(item -> item.getOrDefault("name", "").toString())
                    .collect(Collectors.joining(","));
            scene.put("associateDomain", associateDomain);
            // 生成状态图
            String url = webProperties.getUrl() + "/hearken_lowcode/system/scene/show.vue?code=" + reference.getCode() + "&project=" + projectName;
            byte[] img = chromeDriverImageService.generateImage(url);
            scene.put("img", DocxUtils.getAutoFitImage(img));
            // 获取对象数据
            handlerObjectDataMetadata(rootPath, projectName, scene, source.getObjectData());
            // 获取改场景下的场景单元
            List<String> units = OmlUtil.findChild(omlMetadata.getReference(), reference.getCode());
            List<Map<String, Object>> unitsList = new ArrayList<>();
            for (int i = 0; i < units.size(); i++) {
                String unit = units.get(i);
                String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, unit);
                if (!FileUtil.exist(unitInfoPath)) {
                    continue;
                }
                SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
                Map<String, Object> unitMap = new HashMap<>();
                unitMap.put("index", i + 1);
                unitMap.put("name", sceneUnitMetadata.getMeta().getName());
                unitMap.put("desc", sceneUnitMetadata.getMeta().getDescribe());
                unitsList.add(unitMap);
            }
            scene.put("row_units", unitsList);
            sceneList.add(scene);
        }
        return sceneList;
    }

    @Override
    public Restful<File> exportProjectSceneUnitUsage(String projectName) {
        BaseProjectMetadata project = ProjectUtil.readDotProject(rootPath, projectName);
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        Map<String, Object> data = new HashMap<>();
        data.put("projectName", project.getProjectAsName());
        data.put("year", DateUtil.year(new Date()));
        data.put("month", DateUtil.month(new Date()) + 1);
        String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, projectName);
        FileUtil.mkdir(tmpPath);
        // 获取全部业务域
        List<Reference> domains = new ArrayList<>();
        domains.addAll(OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SUB_DOMAIN_CODE_PREFIX_ZY));
        domains.addAll(OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.DOMAIN_CODE_PREFIX_YW));
        Map<String, Reference> domainMap = domains.stream().collect(Collectors.toMap(Reference::getCode, item -> item));
        data.put("unitList", getSceneUnitData(omlMetadata, projectName, domainMap, new ArrayList<>()));
        // 生成报告
        File file = Paths.get(tmpPath, projectName + ".docx").toFile();
        return generate(data, file, ProjectConstants.SCENE_UNIT_REORT_TEMPLATE, tmpPath);
    }

    @Override
    public Restful<File> batchExportProjectSceneUnitsUsage(List<String> projects, MultipartFile file) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("projectName", "");
        data.put("year", DateUtil.year(new Date()));
        data.put("month", DateUtil.month(new Date()) + 1);
        String tmpPath = Paths.get(rootPath, "tmp", StrUtil.getPrimaryKey()).toString();
        FileUtil.mkdir(tmpPath);
        // 解析文件内容获取到需要导出的场景单元
        ExcelReader reader = ExcelUtil.getReader(file.getInputStream(), "指标5.4.2-场景单元200个");
        List<String> names = reader.read().stream().map(item -> {
            return item.size() >= 6 ? item.get(5).toString() : "";
        }).filter(StrUtil::isNotBlank).toList();

        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        List<Map<String, Object>> unitList = new CopyOnWriteArrayList<>();
        for (String project : projects) {
            executor.submit(()-> {
                try {
                    if (!ProjectUtil.isExist(rootPath, project)) {
                        return;
                    }
                    String workPath = PathFactory.getProjectWorkPath(rootPath, project);
                    String frontName = StringFactory.getProjectFrontName(project);
                    OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
                    // 获取全部业务域
                    List<Reference> domains = new ArrayList<>();
                    domains.addAll(OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SUB_DOMAIN_CODE_PREFIX_ZY));
                    domains.addAll(OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.DOMAIN_CODE_PREFIX_YW));
                    Map<String, Reference> domainMap = domains.stream().collect(Collectors.toMap(Reference::getCode, item -> item));
                    unitList.addAll(getSceneUnitData(omlMetadata, project, domainMap, names));
                }catch (Exception e) {
                    logger.error("获取项目场景单元数据失败", e);
                }
            });
        }
        executor.shutdown();
        try {
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
        }catch (Exception e) {
            logger.error("获取场景单元数据失败", e);
            throw new RuntimeException(e);
        }
        data.put("unitList", unitList);
        // 生成报告
        File report = Paths.get(tmpPath,  "场景单元使用说明.docx").toFile();
        return generate(data, report, ProjectConstants.SCENE_UNIT_REORT_TEMPLATE, tmpPath);
    }

    @Override
    public Restful<List<RefInfoDto>> getCodeInfo(List<QueryRefParams> params) {
        Map<String, List<QueryRefParams>> map = params.stream().collect(Collectors.groupingBy(QueryRefParams::getProjectName));
        List<RefInfoDto> list = map.entrySet().stream().flatMap(entry -> {
            if (!ProjectUtil.isExist(rootPath, entry.getKey())) {
                return Stream.empty();
            }
            String workPath = PathFactory.getProjectWorkPath(rootPath, entry.getKey());
            String frontName = StringFactory.getProjectFrontName(entry.getKey());
            BaseProjectMetadata projectMetadata = ProjectUtil.readDotProject(rootPath, entry.getKey());
            OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
            return entry.getValue().stream().map(item -> {
                RefInfoDto dto = new RefInfoDto();
                dto.setProjectName(entry.getKey());
                dto.setProjectAsName(projectMetadata.getProjectAsName());
                dto.setCode(item.getCode());
                Reference reference = omlMetadata.getReference().get(item.getCode());
                if (Objects.nonNull(reference)) {
                    dto.setCodeName(reference.getName());
                }
                return dto;
            });
        }).toList();
        return Restful.okWithData(list);
    }

    private List<Map<String, Object>> getSceneUnitData(OmlMetadata omlMetadata, String projectName, Map<String, Reference> domainMap, List<String> names) {
        List<Reference> list = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SCENE_UNIT_CODE_PREFIX_DY);
        List<Map<String, Object>> unitList = new CopyOnWriteArrayList<>();
        ThreadPoolExecutor executor = new ThreadPoolExecutor(3, 5, 1000, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(), Thread.ofVirtual().factory());
        for (Reference reference : list) {
            executor.execute(() -> {
                if (!names.isEmpty() && !names.contains(reference.getName())) {
                    return;
                }
                // 拿到描述文件
                String infoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, reference.getCode());
                if (!FileUtil.exist(infoPath)) {
                    return;
                }
                SceneUnitMetadata unitMetadata = FileUtil.readJsonToBean(new File(infoPath), SceneUnitMetadata.class);
                SceneUnitMetadata.Source source = unitMetadata.getSource();
                SceneUnitMetadata.Reference ref = unitMetadata.getReference();
                if (Objects.isNull(source) || Objects.isNull(ref)) {
                    return;
                }
                // 组装生成报告的数据
                Map<String, Object> unit = new HashMap<>();
                unit.put("name", unitMetadata.getMeta().getName());
                unit.put("desc", unitMetadata.getMeta().getDescribe());
                // 主业务域
                unit.put("mainBizDomain", domainMap.getOrDefault(ref.getMainBizDomain(), new Reference()).getName());
                // 生成状态图
                String url = webProperties.getUrl() + "/hearken_lowcode/system/sceneUnit/show.vue?code=" + reference.getCode() + "&project=" + projectName;
                byte[] img = chromeDriverImageService.generateImage(url);
                unit.put("img", DocxUtils.getAutoFitImage(img));
                // 获取对象数据
                handlerObjectDataMetadata(rootPath, projectName, unit, ref.getObjectData());
                // 获取场景单元下的页面
                handlerPageReportData(unit, omlMetadata, reference.getCode(), projectName);
                // 获取场景单元下的服务装配
                handlerAssembleReportData(unit, omlMetadata, reference.getCode(), projectName);
                // 获取场景单元下的数据模型
                handlerModelReportData(unit, omlMetadata, reference.getCode(), projectName);
                unitList.add(unit);
            });
        }
        try {
            executor.shutdown();
            executor.awaitTermination(Integer.MAX_VALUE, TimeUnit.SECONDS);
        }catch (Exception e) {
            logger.error("获取场景单元数据失败", e);
            throw new DasException(e);
        }
        return unitList;
    }
    private void handlerModelReportData(Map<String, Object> data, OmlMetadata omlMetadata, String code, String projectName) {
        List<String> childs = OmlUtil.findChild(omlMetadata.getReference(), code);
        List<String> codes = childs.stream().filter(item -> item.startsWith(Constants.DATA_MODEL_PREFIX_DM)).toList();
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < codes.size(); i++) {
            String item = codes.get(i);
            // 找到页面信息
            String path = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, item);
            if (!FileUtil.exist(path)) {
                continue;
            }
            DataModelMetadata metadata  = FileUtil.readJsonToBean(new File(path), DataModelMetadata.class);
            Map<String, Object> model = new HashMap<>();
            model.put("index", i + 1);
            model.put("name", metadata.getMeta().getName());
            model.put("desc", metadata.getMeta().getDescribe());
            list.add(model);
        }
        data.put("row_models", list);
    }
    private void handlerAssembleReportData(Map<String, Object> data, OmlMetadata omlMetadata, String code, String projectName) {
        List<String> childs = OmlUtil.findChild(omlMetadata.getReference(), code);
        List<String> codes = childs.stream().filter(item -> item.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)).toList();
        List<Map<String, Object>> assembleList = new ArrayList<>();
        for (int i = 0; i < codes.size(); i++) {
            String item = codes.get(i);
            // 找到页面信息
            String assembleInfoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, projectName, code, item);
            if (!FileUtil.exist(assembleInfoPath)) {
                continue;
            }
            ServiceAssembleMetadata metadata  = FileUtil.readJsonToBean(new File(assembleInfoPath), ServiceAssembleMetadata.class);
            Map<String, Object> service = new HashMap<>();
            service.put("index", i + 1);
            service.put("name", metadata.getMeta().getName());
            service.put("desc", metadata.getMeta().getDescribe());
            assembleList.add(service);
        }
        data.put("row_services", assembleList);
    }
    private void handlerPageReportData(Map<String, Object> data, OmlMetadata omlMetadata, String code, String projectName) {
        List<String> childs = OmlUtil.findChild(omlMetadata.getReference(), code);
        List<String> pages = childs.stream().filter(item -> item.startsWith(Constants.PAGE_CODE_PREFIX_PG)).toList();
        List<Map<String, Object>> pageList = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            String pageCode = pages.get(i);
            // 找到页面信息
            String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, code, pageCode);
            if (!FileUtil.exist(pageInfoPath)) {
                continue;
            }
            PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
            Map<String, Object> page = new HashMap<>();
            page.put("index", i + 1);
            page.put("name", pageMetadata.getMeta().getName());
            page.put("desc", pageMetadata.getMeta().getDescribe());
            pageList.add(page);
        }
        data.put("row_pages", pageList);
    }
    private Restful<File> generate(Map<String, Object> data, File out, String templatePath, String tmpPath) {
        try {
            ClassPathResource resource = new ClassPathResource(templatePath);
            File input = FileUtil.writeFromStream(resource.getInputStream(), Paths.get(tmpPath, "template.docx").toFile());
            DocxUtils.generate(input.getAbsolutePath(), out.getAbsolutePath(), data);
            return Restful.okWithData(out);
        } catch (IOException e) {
            logger.error("生成报告失败", e);
            return Restful.error("生成报告失败，原因：" + e.getMessage());
        }
    }
    private void handlerObjectDataMetadata(String rootPath, String projectName, Map<String, Object> data, ObjectDataMetadata objectData) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        ObjectDataDto objectDataDto = ObjectDataUtil.transformObjectDataMetadataToDto(workPath, frontName, objectData);
        data.put("roles", objectDataDto.getRole().stream().map(RoleDto.RoleContent::getName).collect(Collectors.joining(",")));
        data.put("models", objectDataDto.getData().stream().map(DataDto.DataContent::getName).collect(Collectors.joining(",")));
        data.put("internalInterface", objectDataDto.getService().stream().filter(item -> "in".equals(item.getType()))
                .map(ServiceDto.ServiceContent::getName).collect(Collectors.joining(",")));
        data.put("externalInterface", objectDataDto.getService().stream().filter(item -> !"in".equals(item.getType()))
                .map(ServiceDto.ServiceContent::getName).collect(Collectors.joining(",")));
    }

    private void writeProjectModel(Element parentNode, OmlMetadata omlMetadata, Reference item, String projectName) {
		if (Objects.isNull(item)) {
			return;
		}
		String nodeName = "";
		try {
			ResourceTypeEnums enums = ResourceTypeEnums.startsWithCodePrefix(item.getCode());
			nodeName = enums.getCode();
		}catch (Exception e) {
			nodeName = item.getCode();
		}
		// 创建子节点
		Element node = XmlUtil.appendChild(parentNode, nodeName);
		List<String> excludeField = List.of("dataModelMeta", "model", "services", "pageFlow", "service");
		BeanUtil.beanToMap(item).forEach((key, value) -> {
			if (Objects.isNull(value) || excludeField.contains(key)) {
				return;
			}
			node.setAttribute(key, value.toString());
		});
		// 处理场景单元下的数据模型
		if (Objects.nonNull(item.getModel())) {
			for (String code : item.getModel()) {
				Reference reference = omlMetadata.getReference().get(code);
				writeProjectModel(node, omlMetadata, reference, projectName);
			}
		}
		// 处理场景下的服务角色等
		if (item.getCode().startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			String path = PathFactory.getProjectSceneInfoPath(rootPath, projectName, item.getCode());
			if (FileUtil.exist(path)) {
				SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(path), SceneMetadata.class);
				writeObjectData(node, omlMetadata, projectName, sceneMetadata.getReference().getObjectData());
			}
		}
		// 处理场景单元下的服务角色等
		if (item.getCode().startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			String path = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, item.getCode());
			if (FileUtil.exist(path)) {
				SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(path), SceneUnitMetadata.class);
				writeObjectData(node, omlMetadata, projectName, metadata.getReference().getObjectData());
			}
		}
		// 处理子节点
		List<String> list = OmlUtil.findChild(omlMetadata.getReference(), item.getCode());
		for (String code : list) {
			Reference reference = omlMetadata.getReference().get(code);
			writeProjectModel(node, omlMetadata, reference, projectName);
		}
	}

	private void writeObjectData(Element parentNode, OmlMetadata omlMetadata, String projectName, ObjectDataMetadata objectData) {
		if (Objects.isNull(objectData)) {
			return;
		}
		if (Objects.nonNull(objectData.getRole())) {
			objectData.getRole().forEach(code -> {
				String infoPath = PathFactory.getProjectRoleInfoPath(rootPath, projectName, code);
				if (FileUtil.exist(infoPath)) {
					RoleMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), RoleMetadata.class);
					Reference reference = new Reference();
					reference.setCode(metadata.getMeta().getCode());
					reference.setName(metadata.getMeta().getName());
					reference.setBelong(metadata.getReference().getBelong());
					writeProjectModel(parentNode, omlMetadata, reference, projectName);
				}
			});
		}
		if (Objects.nonNull(objectData.getData())) {
			objectData.getData().forEach(code -> {
				String infoPath = PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, code);
				if (FileUtil.exist(infoPath)) {
					DataModelMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), DataModelMetadata.class);
					Reference reference = new Reference();
					reference.setCode(metadata.getMeta().getCode());
					reference.setName(metadata.getMeta().getName());
					reference.setBelong(metadata.getReference().getBelong());
					writeProjectModel(parentNode, omlMetadata, reference, projectName);
				}
			});
		}
		if (Objects.nonNull(objectData.getService())) {
			objectData.getService().forEach(service -> {
				String infoPath = PathFactory.getProjectServiceInfoPath(rootPath, projectName, service.getCode());
				if (FileUtil.exist(infoPath)) {
					ServiceMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), ServiceMetadata.class);
					Reference reference = new Reference();
					reference.setCode(metadata.getMeta().getCode());
					reference.setName(metadata.getMeta().getName());
					reference.setBelong(metadata.getReference().getBelong());
					writeProjectModel(parentNode, omlMetadata, reference, projectName);
				}
			});
		}
	}

	/**
     * 从设计平台创建项目
     * @param taskId
     * @param tmpPath
     * @return
     */
    private String createFromDevise(String taskId, String tmpPath, String projectId) {
        Restful<MrcProjectDto> result = momrcApi.getMrcEngineering(projectId);
        if (!Objects.equals(result.getCode(), 200)) {
            logger.error("获取工程信息失败{}", result.getMsg());
            throw new ProjectException("获取工程信息失败");
        }
        MrcProjectDto projectDto = result.getData();
        ProjectCreateDto dto = new ProjectCreateDto();
        dto.setId(projectDto.getId());
        dto.setTaskId(taskId);
        dto.setProjectName(projectDto.getCode() + "_" + RandomUtil.randomString(4));
        dto.setProjectAsName(projectDto.getName());
        dto.setDescription(projectDto.getDescription());
        dto.setProjectMode(ProjectConstants.PROJECT_MODE_BASE);
        dto.setType(ProjectTypeEnums.SEPARATE.getType());
        // 部署节点 默认取hkdas的第一个，后续要修改由用户修改
        List<ManageNodeVo> data = getDeployableNodes().getData();
        if (data.isEmpty()) {
            throw new ProjectException("没有可用的部署节点");
        }
        ManageNodeVo vo = data.getFirst();
        dto.setDeployNodes(vo.getAppId());
        create(dto);
        return dto.getProjectName();
    }


    /**
	 * @param referenceMap
	 * @return
	 */

	/**
	 * @param referenceMap
	 * @return
	 */
	private List<ReqHierachyVo.Scene> buildReqHScene(Map<String, Reference> referenceMap, String projectName) {
		List<OmlMetadata.Reference> sceneReferences = OmlUtil.findReferencesStartsWith(referenceMap,
				Constants.SCENE_CODE_PREFIX_CJ);
		List<ReqHierachyVo.Scene> res = sceneReferences.stream().map(refer -> {
			ReqHierachyVo.Scene item = new ReqHierachyVo.Scene();
			item.setId(refer.getCode());
			item.setName(refer.getName());
			// TODO 提供工具方法
			SceneMetadata sceneMetadata = FileUtil.readJsonToBean(
					Paths.get(PathFactory.getProjectSceneInfoPath(rootPath, projectName, refer.getCode())),
					SceneMetadata.class);
			item.setBusinessDomain(sceneMetadata.getSource().getMainBizDomain().getOrDefault("name", "").toString());

			return item;
		}).toList();
		return res;
	}

	/**
	 * @param referenceMap
	 * @return
	 */
	private List<ReqHierachyVo.SceneUnit> buildReqHSceneUnit(Map<String, Reference> referenceMap) {
		List<OmlMetadata.Reference> unitReferences = OmlUtil.findReferencesStartsWith(referenceMap,
				Constants.SCENE_UNIT_CODE_PREFIX_DY);
		List<ReqHierachyVo.SceneUnit> res = unitReferences.stream().map(refer -> {
			ReqHierachyVo.SceneUnit item = new ReqHierachyVo.SceneUnit();
			item.setId(refer.getCode());
			item.setName(refer.getName());
			item.setBelongingScene(refer.getBelong());

			return item;

		}).toList();
		return res;
	}

	private List<ReqHierachyVo.Interface> buildInterfaces(String projectName) {

		String modelPath = PathFactory.getProjectModelPaht(rootPath, projectName);
		File modelDir = new File(modelPath);
		File[] files = modelDir.listFiles(item -> item.getName().startsWith(Constants.SERVICE_CODE_PREFIX_DX_V));
		List<ReqHierachyVo.Interface> res = new ArrayList<>();
		for (File file : files) {
			ServiceMetadata metadata = FileUtil.readJsonToBean(file, ServiceMetadata.class);
			ReqHierachyVo.Interface item = new ReqHierachyVo.Interface();
			item.setName(metadata.getMeta().getName());
			item.setUrl(metadata.getSource().getBind());
			res.add(item);
		}

		return res;

	}

	private List<ReqHierachyVo.Role> buildHReqRole(String projectName) {
		String modelPath = PathFactory.getProjectModelPaht(rootPath, projectName);
		File modelDir = new File(modelPath);
		File[] roleFiles = modelDir.listFiles(item -> item.getName().startsWith(Constants.ROLE_CODE_PREFIX_DX_R));
		List<ReqHierachyVo.Role> res = new ArrayList<>();
		for (File roleFile : roleFiles) {
			RoleMetadata metadata = FileUtil.readJsonToBean(roleFile, RoleMetadata.class);
			ReqHierachyVo.Role item = new ReqHierachyVo.Role();
			item.setName(metadata.getMeta().getName());
			res.add(item);
		}

		return res;
	}

	private List<ReqHierachyVo.DataObject> buildReqHObject(Map<String, Reference> referenceMap) {
		List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(referenceMap,
				Constants.DATA_CODE_PREFIX_DX_D);
		List<ReqHierachyVo.DataObject> res = references.stream().map(refer -> {
			ReqHierachyVo.DataObject item = new ReqHierachyVo.DataObject();
			item.setName(refer.getName());
			return item;
		}).toList();

		return res;
	}
}
