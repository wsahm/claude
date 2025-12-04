package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;

import com.sunsheen.jfids.das.spring.common.utils.ResourceUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.strategy.PagePushStrategy;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.enums.PageModeEnums;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.CloudBeaverApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.CreateDatabaseParamsDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectDBDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.pojo.dto.cloudbeaver.Result;
import com.sunsheen.mom.generate.pojo.dto.project.PageAddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageLimitDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.CopyTargetDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.PageVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.PageFlowService;
import com.sunsheen.mom.generate.service.PageService;
import com.sunsheen.mom.generate.service.ProjectDBService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.generate.utils.TransformUtil;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PageServiceImpl implements PageService {


	private final CompileStrategy<PageMetadata> compileStrategy;

	private final MaterialCodeStrategy pageCodeStrategy;

	private final MaterialCodeStrategy pageFlowCodeStrategy;

	private final GlobalProperties globalProperties;

	private final String rootPath;

	private final RepositoryCodeService repositoryCodeService;

	private final DevopsService devopsService;
	
	private final BaseSourceApi baseSourceApi;

	private final PageFlowService pageFlowService;

	private final MaterialCodeStrategy materialCodeStrategy;

	private final ProjectDBService projectDBService;

	private final CloudBeaverApi cloudBeaverApi;

    private final ApplicationContext applicationContext;

    private final SystemPermissionService systemPermissionService;
    private final PermissionTypeService permissionTypeService;
    private final SystemUserService systemUserService;
	private final MaterialCodeStrategy pflowCodeStrategy;


	public PageServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
                           @Qualifier(ProjectConstants.PAGE) MaterialCodeStrategy pageCodeStrategy,
                           @Qualifier(Constants.SUFFIX_PAGE_INFO) CompileStrategy<PageMetadata> compileStrategy,
                           @Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy pageFlowCodeStrategy,
                           GlobalProperties globalProperties, RepositoryCodeService repositoryCodeService, DevopsService devopsService,
                           PageFlowService pageFlowService, BaseSourceApi baseSourceApi,
                           @Qualifier(ProjectConstants.PAGE) MaterialCodeStrategy materialCodeStrategy,
                           @Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy pflowCodeStrategy,
                           ProjectDBService projectDBService, CloudBeaverApi cloudBeaverApi,
                           ApplicationContext applicationContext, SystemPermissionService systemPermissionService,
                           PermissionTypeService permissionTypeService, SystemUserService systemUserService) {
		this.rootPath = rootPath;
		this.compileStrategy = compileStrategy;
		this.pageCodeStrategy = pageCodeStrategy;
		this.pageFlowCodeStrategy = pageFlowCodeStrategy;
		this.globalProperties = globalProperties;
		this.repositoryCodeService = repositoryCodeService;
		this.devopsService = devopsService;
		this.pageFlowService = pageFlowService;
		this.baseSourceApi = baseSourceApi;
        this.materialCodeStrategy = materialCodeStrategy;
        this.projectDBService = projectDBService;
        this.cloudBeaverApi = cloudBeaverApi;
        this.applicationContext = applicationContext;
        this.systemPermissionService = systemPermissionService;
        this.permissionTypeService = permissionTypeService;
        this.systemUserService = systemUserService;
		this.pflowCodeStrategy = pflowCodeStrategy;
    }

	@Override
	public Restful<PageMetadata.Source> get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(pageInfoPath);
		if (!file.exists()) {
			return Restful.<PageMetadata.Source>builder().msg("[" + code + "]此页面不存在").code(Restful.CODE_ERROR)
					.data(null).build();
		}

		PageMetadata pageMetadata = FileUtil.readJsonToBean(file, PageMetadata.class);
//        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
//        PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
//        //页面逻辑流内容转换到页面上
//        List<PageComponentsTreeMetadata> sourceTree = pageMetadata.getSource().getComponentsTree();
//        List<PageCompMetadata> pageCompMetadata = Optional.ofNullable(pageMetadata.getComponent()).orElse(new ArrayList<>());
//        TransformUtil.transformPageFlowJsMethod(file.getParent(), sourceTree, pageCompMetadata);
		PageMetadata.Source page = pageMetadata.getSource();
		page.setOriginal(
				Optional.ofNullable(pageMetadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.<PageMetadata.Source>builder().msg("页面[" + code + "]读取成功").data(page).build();
	}

	@Override
	public Restful findComp(String projectName, String code, String type) {
		Restful<PageMetadata.Source> sourceRestful = get(projectName, code);
		if (sourceRestful.isSuccess()) {
			PageMetadata.Source source = sourceRestful.getData();
			List<String> data = source.getTypes().stream().filter(item -> item.getType().equals(type)).findFirst()
					.orElse(new PageMetadata.Type()).getKeys();
			return Restful.builder().data(data).build();
		}

		return sourceRestful;
	}

	@Override
	public Restful list(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 获取项目的oml文件内容
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		if (Objects.isNull(omlMetadata)) {
			return Restful.error("项目[" + projectName + "]不存在", null);
		}
		// 筛选出页面
		List<PageDto> list = new ArrayList<>();
		omlMetadata.getReference().forEach((key, value) -> {
			if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				PageDto pageDto = new PageDto();
				pageDto.setCode(key);
				pageDto.setName(value.getName());
				list.add(pageDto);
			}
		});
		// 为了满足学校需求 TODO 未来后端发布可移除
		FileUtil.writeString(list,
				Paths.get(frontWork, frontName, ProjectConstants.WEB_PARENT_FOLDER, "page-code-name.json"));
		return Restful.okWithData(list);
	}

	@Override
	public Restful<?> find(PageLimitDto limitDto) {
		String projectName = limitDto.getProjectName();
		String pageName = limitDto.getName();
		String keyword = limitDto.getKeyword();
		String type = limitDto.getType();
		String parentCode = limitDto.getParentCode();
		boolean isTree = limitDto.isTree();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 获取项目的oml文件内容
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		if (Objects.isNull(omlMetadata)) {
			return Restful.error("项目[" + projectName + "]不存在", null);
		}
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		List<OmlMetadata.Reference> list = referenceMap.values().stream().filter(item -> {
			if (!item.getCode().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				return false;
			}
			List<Boolean> conditions = new ArrayList<>();
			if (StrUtil.isNotBlank(parentCode)) {
				conditions.add(item.getBelong().equals(parentCode));
			}
			if (StrUtil.isNotBlank(keyword)) {
				conditions.add(item.getName().contains(keyword) || item.getCode().contains(keyword));
			}
			if (StrUtil.isNotBlank(pageName)) {
				conditions.add(item.getName().contains(pageName));
			}
			return conditions.stream().allMatch(condition -> condition);
		}).toList();
		if (StrUtil.isBlank(type)) {
			if (isTree) {
				List<TreeViewDto> treeViewDtos = TransformUtil.transformPageRefToTree(list, referenceMap);
				return Restful.okWithData(treeViewDtos);
			}
			return Restful.okWithData(list);
		}
		list = list.stream().filter(item-> {
			String code = item.getCode();
			String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, item.getBelong(), code);
			if (!FileUtil.exist(pageInfoPath)) {
				return false;
			}
			PageMetadata pageMetadata= FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
			PageModeEnums pageModeEnums = pageMetadata.getSource().getMode();
			if (pageModeEnums == null) {
				return type.equals(PageModeEnums.ORDINARY.getCode());
			}
			return type.equals( pageModeEnums.getCode());

		}).toList();
		if (isTree) {
			List<TreeViewDto> treeViewDtos = TransformUtil.transformPageRefToTree(list, referenceMap);
			return Restful.okWithData(treeViewDtos);
		}
		
		return Restful.okWithData(list);
	}

	@Override
	public Restful<?> setParent(String projectName, String code, String parentCode) {
		// 校验父级是否存在是否为场景单元
		if (!parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			return Restful.error("父级[" + parentCode + "]不是场景单元");
		}
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		if (!omlMetadata.getReference().containsKey(parentCode)) {
			return Restful.error("父级[" + parentCode + "]不存在");
		}
		// 校验code是否为页面是否存在
		if (!code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
			return Restful.error("[" + code + "]不是页面");
		}
		if (!omlMetadata.getReference().containsKey(code)) {
			return Restful.error("父级[" + parentCode + "]不存在");
		}
		OmlMetadata.Reference reference = omlMetadata.getReference().get(code);
		// 修改oml文件
		OmlUtil.updBelong(workPath, frontName, code, parentCode);
		// 修改元文件中的父级
		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, reference.getBelong(), code);
		PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
		pageMetadata.getReference().setBelong(parentCode);
		FileUtil.writeString(pageMetadata, pageInfoPath);
		// 修改页面元数据路径
		String path = PathFactory.getWebProjectPageDirPath(rootPath, projectName, reference.getBelong(), code);
		String newPath = PathFactory.getWebProjectPageDirPath(rootPath, projectName, parentCode, code);
		FileUtil.move(new File(path), new File(newPath), true);
		// 原来的场景单元逻辑图中删除该页面,包括其下的页面逻辑流
		List<String> list = OmlUtil.findChild(omlMetadata.getReference(), code);
		list.add(code);
		ProjectUtil.delSceneUnitNode(rootPath, projectName, reference.getBelong(), list);
		// 在新的场景单元逻辑图中添加该页面
		for (String resourceCode : list) {
			OmlMetadata.Reference ref = omlMetadata.getReference().get(resourceCode);
			if (Objects.isNull(ref)) {
				continue;
			}
			if (resourceCode.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				AddDto addDto = AddDto.builder()
						.projectName(projectName)
						.parentCode(parentCode)
						.name(ref.getName())
						.code(resourceCode).build();
				ProjectUtil.addSceneUnitPageNode(rootPath, projectName, addDto);
				continue;
			}
			AddDto addDto = AddDto.builder()
					.projectName(projectName)
					.parentCode(code)
					.name(ref.getName())
					.code(resourceCode).build();
			ProjectUtil.addSceneUnitPageFlowNode(rootPath, projectName, addDto, parentCode);
		}
		return Restful.ok("修改成功");
	}

	@Override
	public Restful<?> publish(String projectName, List<ProjectPublishDto> publishDtos, String msg) {
        ProjectTypeEnums projectType = ProjectUtil.getProjectType(projectName);
        PagePushStrategy strategy = SpringContextUtil.getBean("push-page-" + projectType.getType(), PagePushStrategy.class);
        strategy.push(projectName, publishDtos, msg, 1);
        return Restful.ok("发布成功");
	}

	@Override
	public Restful<?> upload(PageDto pageDto) {
		String projectName = pageDto.getProjectName();
		String code = pageDto.getCode();

		File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
		try {
			File zip = zipFile(temp, projectName, code);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType("page");
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(pageDto.getName());
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() == Restful.CODE_OK) {
                // 增加工程引用该页面的记录
                ProjectUtil.projectReferenceRecord(baseSourceApi, projectName, code, code);
				return Restful.builder().msg("上传成功").build();
			} else {
				throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
			}
		} finally {
			// 清空tmp目录
			FileUtil.clean(temp.getParentFile());
		}
	}

	@Override
	public Restful<?> copyBaseSource(String projectName, String pageId, String parentCode) {
		// 生成页面的物质编码
		String code = materialCodeStrategy.getCode();
        // 查询页面信息
        ResponseEntity<Restful<PageResourceVo>> response = baseSourceApi.findByPageId(pageId);
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            return Restful.error("页面[" + pageId + "]不存在", null);
        }
        PageResourceVo data = response.getBody().getData();
        // 从基础资源库中下载对应的页面
        Resource resource = baseSourceApi.downloadFile(pageId);
        if (Objects.isNull(resource) || !resource.exists()) {
            return Restful.error("基础资源[" + pageId + "]不存在", null);
        }
		// 记录引用关系
		List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
        String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, parentCode) + resource.getFilename();
		try {
			// 从输出流中获取到文件信息
			ZipUtil.unzip(resource.getInputStream(), new File(tmpPath), StandardCharsets.UTF_8);

			// 处理页面的info
			File file = Paths.get(tmpPath, data.getCode() + Constants.SUFFIX_PAGE_INFO).toFile();
            if (!file.exists()) {
                return Restful.error("基础资源[" + pageId + "]不存在", null);
            }
            PageMetadata metadata = FileUtil.readJsonToBean(file, PageMetadata.class);
			// 设置引用关系
			ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
					.refCode(code)
					.resourceCode(metadata.getMeta().getCode())
					.resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
			refItems.add(refItem);
            //保存其中的页面
            Map<String, String> oldNewCodeMap = new HashMap<>();
            copyPageTmpToTarget(parentCode, tmpPath, oldNewCodeMap, projectName);
			ProjectUtil.copyTmpToPage(projectName, data.getCode(), rootPath, parentCode, tmpPath, oldNewCodeMap);
            // 扫描本次下载的资源替换其中旧的code
            ProjectUtil.replaceResourceCode(rootPath, projectName, oldNewCodeMap);
        }catch (Exception e) {
			log.error("复制基础资源失败", e);
			return Restful.error("基础资源[" + pageId + "]下载失败", null);
		}finally {
            FileUtil.del(new File(tmpPath).getParent());
        }
		// 增加工程引用该页面的记录
		try{
			baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
		}catch (Exception e) {
			log.error("增加工程引用[{}]页面的记录失败", pageId, e);
		}
		return Restful.ok("复制成功", code);
	}

    private void copyPageTmpToTarget(String parentCode, String tmpPath, Map<String, String> oldNewCodeMap, String projectName) {
        tmpPath = tmpPath + File.separator + "page";
        if (!FileUtil.exist(tmpPath)) {
            return;
        }
        for (File file : FileUtil.ls(tmpPath)) {
            //  不是目录则跳过 不是页面目录跳过
            if (!file.isDirectory() || !file.getName().startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                continue;
            }
            // 目录的名称是页面的code
            String oldPageCode = file.getName();
            // 处理其页面逻辑流
            ProjectUtil.copyTmpToPage(projectName, oldPageCode, rootPath, parentCode, file.getAbsolutePath(), oldNewCodeMap);
        }

    }

    @Override
	public Restful<?> findBaseSource() {
		return baseSourceApi.find().getBody();
	}

	@Override
	public Restful<?> deleteFields(PageDto pageDto) {
		String projectName = pageDto.getProjectName();
		String pageCode = pageDto.getCode();

		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		OmlMetadata.Reference reference = omlMetadata.getReference().get(pageCode);
		// 校验页面是否存在
		if (Objects.isNull(reference)) {
			return Restful.error("页面[" + pageCode + "]不存在");
		}
		String belong = OmlUtil.findBelong(workPath, frontName, pageCode);
		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, belong, pageCode);
		if (!FileUtil.exist(pageInfoPath)) {
			return Restful.error("页面[" + pageCode +"]元数据文件丢失");
		}
		PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
		// 校验页面的开发模式
		if (!PageModeEnums.GENERATE_DB.equals(pageMetadata.getSource().getMode())) {
			return Restful.error("页面[" + pageCode + "]不是生成数据库模式");
		}
		// 区分出要删除字段的表
		List<PageMetadata.TableConfig> tableConfigs = findDeleteFieldTable(pageMetadata.getSource().getTableConfigs(), pageDto.getPageDto().getTableConfigs());
		// 组装请求参数
		// 获取项目选择的数据库
		ProjectDBDto dbDto = projectDBService.getProjectDB(projectName).getData();
		List<CreateDatabaseParamsDto> list = transformCreateDatabaseParams(tableConfigs, projectName, dbDto, belong);
		log.info("调用删除表字段接口的参数: {}", JSON.toJSONString(list));
		// 调用保存或者修改接口
		if (list.isEmpty()) {
			return Restful.ok("删除成功");
		}
		Result<?> result = cloudBeaverApi.deleteFields(list).getBody();
		if (!result.isSuccess()) {
			return Restful.error(result.getMessage());
		}
		pageMetadata.setSource(pageDto.getPageDto());
		FileUtil.writeString(pageMetadata, pageInfoPath);
		return Restful.ok("删除成功");
	}



	/**
	 * 获取需要删除的字段
	 * @param oldTableConfigs
	 * @param newTableConfigs
	 * @return
	 */
	private List<PageMetadata.TableConfig> findDeleteFieldTable(List<PageMetadata.TableConfig> oldTableConfigs, List<PageMetadata.TableConfig> newTableConfigs) {
		if (Objects.isNull(oldTableConfigs) || Objects.isNull(newTableConfigs)) {
			return new ArrayList<>();
		}
		List<PageMetadata.TableConfig> result = new ArrayList<>();
		for (PageMetadata.TableConfig tableConfig : oldTableConfigs) {
			Optional<PageMetadata.TableConfig> optional = newTableConfigs.stream().filter(item -> item.getTableName().equals(tableConfig.getTableName())).findFirst();
			if (optional.isEmpty()) {
				continue;
			}
			PageMetadata.TableConfig newTableConfig = optional.get();
			if (Objects.isNull(newTableConfig.getFields()) || Objects.isNull(tableConfig.getFields())) {
				continue;
			}
			List<PageMetadata.Field> delFields = new ArrayList<>();
			for (PageMetadata.Field field : tableConfig.getFields()) {
				boolean present = newTableConfig.getFields().stream().anyMatch(item -> item.getName().equals(field.getName()));
				if (present) {
					continue;
				}
				delFields.add(field);
			}
			if (!delFields.isEmpty()) {
				PageMetadata.TableConfig delTableConfig = BeanUtil.copyProperties(tableConfig, PageMetadata.TableConfig.class);
				delTableConfig.setFields(delFields);
				delTableConfig.setFromTables(new ArrayList<>());
				result.add(delTableConfig);
			}
			// 处理子表
			result.addAll(findDeleteFieldTable(tableConfig.getFromTables(), newTableConfig.getFromTables()));
		}
		return result;
	}

	@Override
	public Restful copy(PageDto pageDto) {
		String projectName = pageDto.getProjectName();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String sourcePageCode = pageDto.getCode();
		String sourceUnitCode = OmlUtil.findBelong(frontWork, frontName, sourcePageCode);
		CopyTargetDto copyTarget = pageDto.getCopyTarget();
		String targetUnitCode = copyTarget.getBelong();
		String targetPageCode = pageCodeStrategy.getCode();

		// 生成源文件夹路径和目标文件夹路径
		Path sourcePath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sourceUnitCode,
				sourcePageCode);
		Path targetPath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, targetUnitCode,
				targetPageCode);

		FileUtil.copyContent(sourcePath,targetPath);

		// 修改 page.info 名称与内容
		Path pageInfoPath = targetPath.resolve(sourcePageCode + Constants.SUFFIX_PAGE_INFO);
		PageMetadata pageMetadata = FileUtil.readJsonToBean(pageInfoPath, PageMetadata.class);
		pageMetadata.getMeta().setCode(targetPageCode);
		pageMetadata.getReference().setBelong(targetUnitCode);
		if (StrUtil.isNotEmpty(pageDto.getName())){
			pageMetadata.getMeta().setName(pageDto.getName());
		}
		FileUtil.writeString(pageMetadata,pageInfoPath);
		FileUtil.rename(pageInfoPath,targetPageCode + Constants.SUFFIX_PAGE_INFO,true);
		pageInfoPath = targetPath.resolve(targetPageCode + Constants.SUFFIX_PAGE_INFO);
		// 写入oml文件
		OmlUtil.add(frontWork, frontName, targetPageCode, pageMetadata.getMeta().getName(), targetUnitCode);

		// 修改 pflo.info 内容
        try {
			Path finalPageInfoPath = pageInfoPath;
			Files.list(targetPath).filter(path -> path.toString().endsWith(Constants.SUFFIX_PFLO_INFO))
					.forEach(pfloPath->{
						String targetFloCode = pageFlowCodeStrategy.getCode();
						PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(pfloPath, PageFlowMetadata.class);
						String oldCode = pageFlowMetadata.getMeta().getCode();
						pageFlowMetadata.getMeta().setCode(targetFloCode);
						pageFlowMetadata.getReference().setBelong(targetPageCode);
						// 写入文件
						FileUtil.writeString(pageFlowMetadata, pfloPath);
						Path rename = FileUtil.rename(pfloPath, targetFloCode + Constants.SUFFIX_PFLO_INFO, true);
						// 更改PL文件内容中的code
						String plReplace = FileUtil.readString(rename.toString()).replace(oldCode, targetFloCode).replace(oldCode.replace('.', '_'), targetFloCode.replace('.', '_'));
						FileUtil.writeString(plReplace, rename);

						// 修改 page.info 中 PL 相关字段
						String pageStr = FileUtil.readString(finalPageInfoPath.toString());
						String replace = pageStr.replace(oldCode, targetFloCode).replace(oldCode.replace('.', '_'), targetFloCode.replace('.', '_'));
						FileUtil.writeString(replace, finalPageInfoPath);
						ProjectUtil.addSceneUnitPageFlowNode(rootPath,projectName,new AddDto(targetPageCode,projectName,targetFloCode,pageFlowMetadata.getMeta().getName(),pageFlowMetadata.getMeta().getDescribe(),pageFlowMetadata.getMeta().getCreator()),targetUnitCode);
						// 写入oml文件
						OmlUtil.add(frontWork, frontName, targetFloCode, pageFlowMetadata.getMeta().getName(), targetPageCode);
					});
        } catch (IOException e) {
			throw new RuntimeException("页面逻辑流文件复制异常",e);
        }
		ProjectUtil.addSceneUnitPageNode(rootPath, projectName, new AddDto(targetUnitCode,projectName,targetPageCode,pageDto.getName(),pageMetadata.getMeta().getDescribe(),pageMetadata.getMeta().getCreator()));
        return Restful.<String>builder().msg("页面复制成功").build();
	}

	/**
	 * @param temp
	 * @param projectName
	 * @param code
	 * @return
	 */
	private File zipFile(File temp, String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        String unitCode = OmlUtil.findBelong(omlMetadata.getReference(), code);
        // 场景编码
        String sceneCode = OmlUtil.findBelong(omlMetadata.getReference(), unitCode);
        // 读取场景元数据
        String sceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(sceneInfoPath), SceneMetadata.class);
        String mainBizDomain = sceneMetadata.getReference().getMainBizDomain();
        String mainBizDomainType = sceneMetadata.getReference().getMainBizDomainType();

        String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, unitCode, code);
        PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
        // 域和域类型使用场景的
        pageMetadata.getReference().setMainBizDomain(mainBizDomain);
        pageMetadata.getReference().setMainBizDomainType(mainBizDomainType);
        FileUtil.writeString(pageMetadata, Paths.get(temp.getAbsolutePath(), code + Constants.SUFFIX_PAGE_INFO).toFile());
        // 找到该页面下全部的逻辑流
        List<String> pageFlows = OmlUtil.findChildren(omlMetadata.getReference(), code);
        pageFlows.addAll(ProjectUtil.getPageFlowRefs(pageFlows, omlMetadata));
        Set<String> codeSet = new CopyOnWriteArraySet<>();
        pageFlows.stream().distinct().forEach(item -> {
            OmlMetadata.Reference reference = omlMetadata.getReference().get(item);
            if (Objects.isNull(reference)) {
                return;
            }
            String pageCode = reference.getBelong();
            OmlMetadata.Reference pageReference = omlMetadata.getReference().get(pageCode);
            if (Objects.isNull(pageReference)) {
                return;
            }
            // 域和域类型使用场景的
            ProjectUtil.copyPageFlowToTmp(omlMetadata, item, pageCode, rootPath,
                    projectName, temp.getAbsolutePath(), mainBizDomain, mainBizDomainType, codeSet);
            /*String flowUnitCode = pageReference.getBelong();
            String flowInfoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, pageCode, item, flowUnitCode);
            PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(new File(flowInfoPath), PageFlowMetadata.class);
            pageFlowMetadata.getReference().setBelong(code);
            FileUtil.writeString(pageFlowMetadata, Path.of(temp.getAbsolutePath(), item + Constants.SUFFIX_PFLO_INFO));*/
        });
        // copy页面逻辑流中引用的页面和逻辑流
        ProjectUtil.copyPageFlowPageRef(rootPath, projectName, unitCode, temp, codeSet, mainBizDomain, mainBizDomainType);
        ProjectUtil.copyPageFlowRef(rootPath, projectName, unitCode, temp, codeSet, mainBizDomain, mainBizDomainType);
        return ZipUtil.zip(temp);
	}

	@Override
	public Restful web(String projectName) {
		OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
		if (Objects.isNull(omlMetadata)) {
			return Restful.error("项目[" + projectName + "]不存在", null);
		}
		List<PageVo> list = new ArrayList<>();
		// 组装返回值
		omlMetadata.getReference().forEach((key, value) -> {
			if (!key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				return;
			}
			PageVo pageVo = new PageVo();
			pageVo.setCode(key);
			pageVo.setName(value.getName());
			// 访问的url规则是网关地址 + 项目名 + 菜单项的路由
			String url = PathFactory.getWebProjectUrl(globalProperties.getGateway().getUrl(), projectName, key);
			pageVo.setUrl(url);
			list.add(pageVo);
		});
		return Restful.okWithData(list);
	}

	@Override
	public Restful getSystem(String projectName, String code) {
		PageMetadata pageMetadata = FileUtil
				.readJsonToBean(Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
						ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, code), PageMetadata.class);
		return Restful.builder().data(pageMetadata).msg("页面[" + code + "]获取成功").build();
	}

	@Override
	public Restful create(PageAddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String sceneUnitCode = addDto.getParentCode();
		// 创建场景文件夹和文件
//		OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, sceneUnitCode);
//		String sceneCode = ref.getBelong();
//		File file = ProjectUtil.createFile(rootPath, projectName, sceneCode, sceneUnitCode,
//				code + Constants.SUFFIX_PAGE_INFO);

		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(pageInfoPath);
		// 将场景信息文件写入到.page.info文件内
		PageMetadata.Meta meta = BeanUtil.copyProperties(addDto, PageMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);

		PageMetadata.Reference reference = new PageMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		PageMetadata pageMetadata = new PageMetadata();
		pageMetadata.setMeta(meta);
		pageMetadata.setReference(reference);
		pageMetadata.setSource(new PageMetadata.Source());
		pageMetadata.getSource().setOriginal(OriginalEnums.create.name());
		pageMetadata.getSource().setMode(addDto.getMode());
		FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode());
		// 找到其上一级，在上一级的结构图中加入该页面节点
		ProjectUtil.addSceneUnitPageNode(rootPath, projectName, addDto);
		// 如果是自动表单页面则新增一个保存数据的逻辑流
		if (addDto.getMode().equals(PageModeEnums.GENERATE_DB)) {
            try {
				String content = ResourceUtil.readUtf8Str("template/pflow/auto-from-save-template.info");
				PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
				String pflowCode = pflowCodeStrategy.getCode();
				pageFlowMetadata.getMeta().setCode(pflowCode);
				pageFlowMetadata.getMeta().setName("保存数据");
				pageFlowMetadata.getReference().setBelong(code);
				String infoPath = PathFactory.getWebProjectPageFlowInfoPath(rootPath, projectName, code, pflowCode, sceneUnitCode);
				FileUtil.writeString(pageFlowMetadata, infoPath);
				OmlUtil.add(frontWork, frontName, pflowCode, "保存数据", code);
			} catch (Exception e) {
                log.error("自动表单页面保存数据逻辑流模板文件不存在");
            }
        }
        // 加新增通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                        .projectName(projectName).parentCode(sceneUnitCode)
                        .resourceCode(code).resourceName(addDto.getName())
                        .operate(ResourceOperateEnums.INSERT).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
		// 通知其他的应用
//		notificationService(projectName, sceneCode, code, name);
		return Restful.builder().msg("页面新建[" + name + "]成功").build();
	}

	private void notificationService(String projectName, String sceneCode, String code, String name) {
		// 将页面信息地址添加到IAM里面
		addIamPermission(projectName, sceneCode, code, name);
		// 添加页面与场景关联关系
//        addIamPermissionPermissionGroup(projectName, code);
	}

	@Override
	public Restful save(PageDto pageSaveDto) {
		String projectName = pageSaveDto.getProjectName();
		String code = pageSaveDto.getCode();

		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		PageMetadata.Source pageContentDto = pageSaveDto.getPageDto();
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(pageInfoPath);
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此页面不存在").data(code).build();
		}

		PageMetadata pageMetadata = FileUtil.readJsonToBean(file, PageMetadata.class);
        if (Objects.isNull(pageMetadata) || Objects.isNull(pageMetadata.getSource())) {
            throw new DasException("页面信息不完整");
        }
		// 不允许修改开发模式
		pageContentDto.setMode(pageMetadata.getSource().getMode());
		pageMetadata.setSource(pageContentDto);
		long now = System.currentTimeMillis();
		pageMetadata.getMeta().setUpdateTime(now);
		if (PageModeEnums.GENERATE_DB.equals(pageMetadata.getSource().getMode())) {
			// 获取项目选择的数据库
			ProjectDBDto dbDto = projectDBService.getProjectDB(projectName).getData();
			List<CreateDatabaseParamsDto> list = transformCreateDatabaseParams(pageContentDto.getTableConfigs(), projectName, dbDto, sceneUnitCode);
			log.info("调用创建表接口的参数: {}", JSON.toJSONString(list));
			// 调用保存或者修改接口
			Result<List<Result.TableInfoResult<CreateDatabaseParamsDto>>> result = cloudBeaverApi.manage(list).getBody();
			if (Objects.isNull(result) || !result.isSuccess()) {
				log.error("创建表失败，原因：{}", result.getMessage());
				return Restful.error("创建表失败，原因：" + result.getMessage());
			}
			List<PageMetadata.TableConfig> tableConfigs = result.getResults().stream().map(info -> {
                return BeanUtil.copyProperties(info.getTableInfo(), PageMetadata.TableConfig.class);
			}).toList();
			pageMetadata.getSource().setTableConfigs(tableConfigs);
		}
		// 写入文件
		FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        // 加修改通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).parentCode(sceneUnitCode)
                .resourceCode(code).resourceName(pageMetadata.getMeta().getName())
                .operate(ResourceOperateEnums.UPDATE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));

//        // 存储页面构件信息
//        PageMetadata pm = compileStrategy.analyzeCompMetadata(JSON.toJSONString(source.getComponentsTree()));
//        List<PageCompMetadata> pageCompMetadata = pm.getComponent();
//        pageMetadata.setComponent(pageCompMetadata);
//        // 将关系映射文件写入写入oml文件
//        Set<String> pageFlow = new HashSet<>();
//        Set<String> service = new HashSet<>();
//        for (PageCompMetadata pcm : pageCompMetadata) {
//            pageFlow.addAll(Optional.ofNullable(pcm.getReference().getPageFlow()).orElse(new ArrayList<>()));
//            service.addAll(Optional.ofNullable(pcm.getReference().getService()).orElse(new ArrayList<>()));
//        }
//        OmlUtil.updReferenceByPageAndPageFlow(rootPath, projectName, code, pageFlow, service);
//        // 写入文件
//        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        // 加页面权限

		return Restful.builder().msg("页面[" + code + "]保存成功").build();
	}

	/**
	 * 转换创建数据库参数
	 * @param tableConfigs
	 * @param projectName
	 * @param dbDto
	 * @param sceneUnitCode
	 * @return
	 */
	private List<CreateDatabaseParamsDto> transformCreateDatabaseParams(List<PageMetadata.TableConfig> tableConfigs, String projectName,
																		ProjectDBDto dbDto, String sceneUnitCode) {
		if (Objects.isNull(tableConfigs) || tableConfigs.isEmpty()) {
			return new ArrayList<>();
		}
		List<CreateDatabaseParamsDto> list = new ArrayList<>();
		for (PageMetadata.TableConfig tableConfig : tableConfigs) {
			CreateDatabaseParamsDto dto = BeanUtil.toBean(tableConfig, CreateDatabaseParamsDto.class);
			dto.setPersistenceUnit(dbDto.getCode());
			dto.setProjectName(projectName);
			dto.setCode(sceneUnitCode);
			dto.setFromTables(transformCreateDatabaseParams(tableConfig.getFromTables(), projectName, dbDto, sceneUnitCode));
			list.add(dto);
		}
		return list;
	}

	@Override
	public Restful saveSystem(PageDto pageSaveDto) {
		String projectName = pageSaveDto.getProjectName();
		String code = pageSaveDto.getCode();
//        PageDto.PageContentDto pageDto = pageSaveDto.getPageDto();
//        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, code).toFile();
//        PageMetadata pageMetadata = FileUtil.readJsonToBean(file, PageMetadata.class);
//        PageMetadata.Source source = BeanUtil.copyProperties(pageDto, PageMetadata.Source.class);
//        // 存储源数据
//        pageMetadata.setSource(source);
//        // 写入文件
//        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
		return Restful.builder().msg("页面[" + code + "]保存成功").build();
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, sceneUnitCode, code);
		PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode, code).toFile();
        // 删除与该页面绑定的逻辑流
		pageFlowService.deleteByParentCode(projectName, code);
        // 删文件
		FileUtil.del(file);

		// 找到页面下的页面逻辑流
		List<String> children = OmlUtil.findChildren(frontWork, frontName, code);
		// 删除该页面逻辑流
		ProjectUtil.delSceneUnitNode(rootPath, projectName, sceneUnitCode, children);
		// 删除.oml文件内容
		List<String> codes = OmlUtil.delete(frontWork, frontName, code);
		// 删除页面则删除父级中的结构图中的节点
		ProjectUtil.delSceneUnitNode(rootPath, projectName, sceneUnitCode, code);
		// 如果删除的页面中的引用版本不为空代表该页面是下载基础资源库中的，需要删除引用关系
		if (StrUtil.isNotBlank(pageMetadata.getReference().getBaseResourceVersion())) {
			baseSourceApi.deleteProjectReferenceRecord(projectName, codes);
		}
        // 加删除通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).resourceCode(code)
                .operate(ResourceOperateEnums.DELETE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));

		return Restful.builder().msg("页面[" + code + "]删除成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
//		String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
		String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, sceneUnitCode, code);
		File file = new File(pageInfoPath);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, file.toPath(), name);
		// 修改父级场景单元结构图中的节点名称
		ProjectUtil.renameSceneUnitNode(rootPath, projectName, sceneUnitCode, code, name);
        // 加修改通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).parentCode(sceneUnitCode)
                .resourceCode(code).resourceName(name)
                .operate(ResourceOperateEnums.UPDATE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
		return Restful.builder().msg("页面重命名成功[" + code + "]").build();
	}

	private void addIamPermission(String projectName, String sceneCode, String pageCode, String pageName) {
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		PermissionsDto parent = systemPermissionService.findPermissionByCode(sceneCode, projectName).getData();
		IamTypeDto iamTypeDto = permissionTypeService.findTypeByCode(projectName).getData();
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setParent(parent);
		permissionsDto.setType(iamTypeDto);
		permissionsDto.setCode(pageCode);
		permissionsDto.setName(pageName);
		permissionsDto.setHref(pageCode);
		systemPermissionService.addPermissions(permissionsDto);

		// 绑定
		String token = TokenUtil.getToken();
		Restful<IamAccountDto> responseEntity = systemUserService.findUserByToken(token, token);
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Arrays.asList(permissionId));
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
			systemPermissionService.addRolePermission(rolePermissionDto);
		}

	}

}
