package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import com.sunsheen.jfids.das.spring.common.utils.ObjectUtil;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.generate.pojo.dto.BaseSourceDto;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.ReUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.SceneException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.SceneFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDataDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DataModelService;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SceneCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SceneUnitCodeStrategy;
import com.sunsheen.mom.generate.utils.ObjectDataUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.generate.utils.TmpUtil;
import com.sunsheen.mom.generate.utils.TransformUtil;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SceneServiceImpl implements SceneService {

	private static final String DESCIP = "descip";

	private static final String DYNAMIC = "dynamic";

	/**
	 * 无状态的场景匹配正则表达式
	 */
	private static final String STATELESS_SCENE_CODE_REGULAR = "CJ\\.0\\.0000\\.0000\\.0000\\.0\\.0000\\.0000\\.0\\.0000\\.[A-Z]{4}";

	private final BaseSourceApi baseSourceApi;


	private final GlobalProperties globalProperties;

	private final DomainService domainService;

	private final String rootPath;

	private final MaterialCodeStrategy sceneCodeStrategy;

	private final MaterialCodeStrategy sceneUnitCodeStrategy;

	private final PmApi pmApi;

	private final ApplicationContext applicationContext;

    private final DataModelService dataModelService;

    private final SystemPermissionService systemPermissionService;
    private final PermissionTypeService permissionTypeService;
    private final SystemUserService systemUserService;

	public SceneServiceImpl(BaseSourceApi baseSourceApi, GlobalProperties globalProperties, 
                            DomainService domainService, SceneCodeStrategy sceneCodeStrategy,
                            SceneUnitCodeStrategy sceneUnitCodeStrategy, PmApi pmApi,
                            ApplicationContext applicationContext, DataModelService dataModelService,
                            SystemPermissionService systemPermissionService, PermissionTypeService permissionTypeService,
                            SystemUserService systemUserService) {
		this.baseSourceApi = baseSourceApi;
		this.globalProperties = globalProperties;
		this.domainService = domainService;
		this.rootPath = globalProperties.getProject().getRootPath();
		this.sceneCodeStrategy = sceneCodeStrategy;
		this.sceneUnitCodeStrategy = sceneUnitCodeStrategy;
		this.pmApi = pmApi;
		this.applicationContext = applicationContext;
        this.dataModelService = dataModelService;
        this.systemPermissionService = systemPermissionService;
        this.permissionTypeService = permissionTypeService;
        this.systemUserService = systemUserService;
    }

	@Override
	public Restful getAll(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String path = Paths.get(frontWork, frontName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
		String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
		OmlMetadata metadata = JSON.parseObject(text, OmlMetadata.class);
		Map<String, OmlMetadata.Reference> referenceMap = metadata.getReference();
		List<OmlMetadata.Reference> result = new ArrayList<>();
		for (String key : referenceMap.keySet()) {
			if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				OmlMetadata.Reference r = referenceMap.get(key);
				result.add(r);
			}
		}
		return Restful.builder().data(result).build();
	}

	@Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, code,
				code + Constants.SUFFIX_SCEN_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此场景不存在").data(code).build();
		}
		String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
		SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);
		SceneDto.SceneContent sceneContent = BeanUtil.copyProperties(sceneMetadata.getMeta(),
				SceneDto.SceneContent.class);
		SceneMetadata.Source source = Optional.ofNullable(sceneMetadata.getSource()).orElse(new SceneMetadata.Source());
		sceneContent.setFlow(getFlowData(sceneMetadata, projectName));
		// sceneContent.setBizFlow(source.getBizFlow());
		sceneContent.setArguments(source.getArguments());
		sceneContent.setPreScene(source.getPreScene());
		sceneContent.setAssociateDomain(source.getAssociateDomain());
		sceneContent.setMainBizDomain(source.getMainBizDomain());
		sceneContent.setMainBizObject(source.getMainBizObject());
        sceneContent.setMainBizDomainType(sceneMetadata.getReference().getMainBizDomainType());
		sceneContent.setOriginal(Optional.ofNullable(source.getOriginal()).orElse(OriginalEnums.create.name()));
		sceneContent
				.setFlowData(ObjectDataUtil.transformFlowDataMetadataToDto(frontWork, frontName, source.getFlowData()));
		ObjectDataDto objectDataDto = ObjectDataUtil.transformObjectDataMetadataToDto(frontWork, frontName,
				source.getObjectData());
		sceneContent.setObjectData(objectDataDto);
		return Restful.builder().msg("读取场景内容成功").data(sceneContent).build();
	}

    /**
     * 获取场景的流程数据
     * @param sceneMetadata
     * @return
     */
    private SceneFlowMetadata getFlowData(SceneMetadata sceneMetadata, String projectName) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        // 获取属于该场景下的全部场景单元
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        List<String> child = OmlUtil.findChild(omlMetadata.getReference(), sceneMetadata.getMeta().getCode());
        child = child.stream().filter(key -> key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)).toList();
        Map<String, SceneFlowMetadata.Node> nodes = sceneMetadata.getSource().getFlow().getNodes();
        if (Objects.isNull(nodes)) {
            nodes = new HashMap<>();
            sceneMetadata.getSource().getFlow().setNodes(nodes);
        }
        // 循环全部场景单元，如果在场景流程图中存在则不动，不存在就加一个节点
        for (String code : child) {
            OmlMetadata.Reference reference = omlMetadata.getReference().get(code);
            if (Objects.isNull(reference)) {
                continue;
            }
            boolean flag = nodes.values().stream().anyMatch(node -> {
                return Objects.nonNull(node.getData()) && code.equals(node.getData().getCode());
            });
            // 存在就跳过
            if (flag) {
                continue;
            }
            // 添加节点
            SceneFlowMetadata.Node node = new SceneFlowMetadata.Node();
            node.setNodeType("unit-node");
            // 坐标怎么生成
            SceneFlowMetadata.Position position = new SceneFlowMetadata.Position();
            // 随机0 - 890为x
            position.setX(RandomUtil.randomInt(0, 890));
            // 随机0 - 190为Y
            position.setY(RandomUtil.randomInt(0, 190));
            node.setPosition(position);
            // 参数
            SceneFlowMetadata.Parameter parameter = new SceneFlowMetadata.Parameter();
            parameter.setCode(code);
            parameter.setName(reference.getName());
            parameter.setContextMenu(Map.of("open", false, "align", Map.of()));
            node.setData(parameter);
            nodes.put(UUID.fastUUID().toString(), node);
        }
        String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneMetadata.getMeta().getCode());
        FileUtil.writeString(sceneMetadata, infoPath);
        return sceneMetadata.getSource().getFlow();
    }

    @Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		Path path = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, code,
				code + Constants.SUFFIX_SCEN_INFO);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, path, name);
		String belong = OmlUtil.findBelong(frontWork, frontName, code);
		if (StrUtil.isNotEmpty(belong) && belong.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			// 修改父级:场景内的bizFlow数据
			ProjectUtil.updSceneBizFlow(frontWork, frontName, belong, code, name);
		}
        // 加修改通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).parentCode(belong)
                .resourceCode(code).resourceName(name)
                .operate(ResourceOperateEnums.UPDATE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
		return Restful.builder().msg("场景重命名成功[" + code + "]").build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String parentCode = Optional.ofNullable(addDto.getParentCode()).orElse("");
		if (!parentCode.startsWith(Constants.PRO_FACTORY_CODE_PREFIX_PROF)) {
			return Restful.error(parentCode + "不是工厂");
		}

		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 创建场景文件夹和文件

		File sceneInfo = ProjectUtil.createFile(frontWork, frontName, ProjectConstants.BIZ_FACTORY_SCENE_DIR, code,
				code + Constants.SUFFIX_SCEN_INFO);

		// 将场景信息文件写入到.scen.info文件内
		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		SceneMetadata.Reference reference = new SceneMetadata.Reference();
		reference.setBelong(parentCode);
		if (!ReUtil.isMatch(STATELESS_SCENE_CODE_REGULAR, code)) {
//			String belongDomain = domainService.findBelongDomain(projectName, parentCode).getData();
//			String belongSubDomain = domainService.findBelongSubDomain(projectName, parentCode).getData();
//			reference.setBelongDomain(belongDomain);
//			reference.setMainBizDomain(OmlUtil.getDomain(rootPath, projectName, parentCode));
//			reference.setBelongSubDomain(belongSubDomain);

		}
		SceneMetadata sceneMetadata = new SceneMetadata();
		sceneMetadata.setMeta(meta);
		sceneMetadata.setReference(reference);
		sceneMetadata.setSource(loadSource(projectName, code, parentCode));
		FileUtil.writeString(sceneMetadata, sceneInfo);
		// 写入.oml文件

		OmlUtil.add(frontWork, frontName, code, name, parentCode);
		// addIamPermissionGroup(projectName, code, name);

        // 加权限
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).parentCode(parentCode)
                .resourceCode(code).resourceName(addDto.getName())
                .operate(ResourceOperateEnums.INSERT).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
		return Restful.builder().msg("场景新建[" + name + "]成功").data(addDto).build();
	}

	@Override
	public Restful save(SceneDto sceneDto) {
		String projectName = sceneDto.getProjectName();
		String code = sceneDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		SceneDto.SceneContent sceneContent = sceneDto.getScene();
		String path = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, code,
				code + Constants.SUFFIX_SCEN_INFO).toString();

		String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
		try {
			SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
			// 组装source
			SceneMetadata.Source source = setSceneSource(sceneMetadata.getSource(), sceneContent);
			sceneMetadata.setSource(source);
			// 从source中读取出来解析完放入ref
			SceneMetadata.Reference reference = setSceneReference(projectName, sceneMetadata.getReference(), source);
            reference.setMainBizDomainType(sceneContent.getMainBizDomainType());
			sceneMetadata.setReference(reference);
			// 获取新的物质编码
//			String newCode = sceneCodeStrategy.update(code, reference.getMainBizDomain(),
//					reference.getMainBizObject().substring(3));
//			SceneMetadata.Meta meta = setSceneMeta(newCode, sceneMetadata.getMeta(), sceneContent);
//			sceneMetadata.setMeta(meta);
			// 更新pm中流程图
			updPmProcess(sceneMetadata, sceneMetadata.getReference().getProcessDefinitionId());
			// 回写场景文件内容
			FileUtil.writeString(sceneMetadata, path);
			// 处理子集flowData，业务活动图中节点与对象的关联数据
			updSubObjectData(projectName, source.getFlowData());

			// 物质编码更改后,同步更新oml文件和其关联文件
//			updRelevance(projectName, code, newCode, reference.getBelong());
			// 从基础资源库加载场景
			// Map<String, ObjectDataMetadata> flowDataMetadataMap =
			// flowSource(source.getBizFlow(), projectName, newCode);
			// 复写该场景业务活动图中的节点数据，从基础资源库拖拽的场景或场景单元需要
			// updBizFlow(sceneMetadata, projectName, newCode);
			// 检查业务活动图里面的子集是否修改了名字
			bizFlowChildRename(projectName, code, source.getFlow());
			// 加载从基础资源库下载的对象数据
			// addSceneObject(projectName, flowDataMetadataMap, newCode);
			// 通知其他应用
			// notificationService(projectName, newCode, code, flowDataMetadataMap, source);
			// 重载oml
			OmlMetadata.Reference omlReference = OmlUtil.buildOml(applicationContext, new File(path));
			if (omlReference != null) {
				OmlUtil.add(frontWork, frontName, omlReference.getCode(), omlReference);
                // 加修改通知
                ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                        .projectName(projectName).parentCode(omlReference.getBelong())
                        .resourceCode(code).resourceName(sceneMetadata.getMeta().getName())
                        .operate(ResourceOperateEnums.UPDATE).build();
                applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
            }
//			OmlUtil.buildOml(applicationContext, rootPath, projectName);

			return Restful.builder().msg("场景保存成功").data(null).build();
		} catch (RuntimeException e) {
			// 如果出现报错,直接将未修改前的数据重新写入
			FileUtil.writeUtf8String(text, path);
			e.printStackTrace();
			throw new SceneException(e.getMessage(), e.fillInStackTrace());
		}
	}

	@Override
	public Restful<File> zipHpk(String filename, List<String> codes) {
		String projectName = filename.substring(0, filename.indexOf("."));
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

		String path = Paths.get(workPath, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER).toString();
		Path tmpObjectDir = Paths.get(workPath, frontName, ProjectConstants.TMP_DIR, frontName);
		// 查询所有子场景
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		Set<String> sceneCodes = new HashSet<>();
		for (String code : codes) {
			List<String> subScene = OmlUtil.findSubScene(referenceMap, code);
			sceneCodes.addAll(subScene);
		}
		sceneCodes.addAll(codes);
        try {
            Set<String> codeSet = new HashSet<>();
            for (String code : sceneCodes) {
                File scene = Paths.get(path, code, code + Constants.SUFFIX_SCEN_INFO).toFile();
                String text = FileUtil.readString(scene, CharsetUtil.CHARSET_UTF_8);
                SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
                // 处理对象信息
                SceneMetadata.Source source = sceneMetadata.getSource();
                TmpUtil.copyObjectToTmp(workPath, frontName, source.getObjectData());
                Path path1 = Paths.get(path, code);
                FileUtil.copy(path1.toFile(), tmpObjectDir.toFile(), true);
                // copy场景单元
                for (String unitCode : OmlUtil.findChildren(omlMetadata.getReference(), code)) {
                    if (!unitCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                        continue;
                    }
                    File temp = Paths.get(workPath, frontName, ProjectConstants.TMP_DIR, frontName, code, unitCode).toFile();
                    FileUtil.mkdir(temp);
                    ProjectUtil.copyUnitToTarget(rootPath, projectName, unitCode, temp, pmApi, "", codeSet);
                    // copy页面逻辑流中引用的页面和逻辑流
                    ProjectUtil.copyPageFlowPageRef(rootPath, projectName, unitCode, tmpObjectDir.toFile(),
                            codeSet, sceneMetadata.getReference().getMainBizDomain(), sceneMetadata.getReference().getMainBizDomainType());
                    ProjectUtil.copyPageFlowRef(rootPath, projectName, unitCode, tmpObjectDir.toFile(),
                            codeSet, sceneMetadata.getReference().getMainBizDomain(), sceneMetadata.getReference().getMainBizDomainType());
                }
            }

            File zipFile = ZipUtil.zip(tmpObjectDir.toFile());
            return Restful.<File>builder().msg("打包成功").data(zipFile).build();
        }finally {
            FileUtil.del(tmpObjectDir.toFile());
        }
	}

	@Override
	public Restful<?> saveToBaseSource(String projectName, String code) {
		if (!code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			return Restful.builder().msg("[" + code + "]此场景不存在").data(code).build();
		}
		File zipFile = zipHpk(projectName + ".hpk", List.of(code)).getData();
		ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
		resourceUploadDto.setType("scene");
		resourceUploadDto.setFile(zipFile);
		resourceUploadDto.setName(projectName);
		ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
		Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
		if (baseSourceResponse != null && baseSourceResponse.getCode() == Restful.CODE_OK) {
            // 增加工程引用该页面的记录
            ProjectUtil.projectReferenceRecord(baseSourceApi, projectName, code, code);
			return Restful.builder().msg("上传成功").build();
		} else {
			throw new UploadException("上传失败,基础资源库错误;返回值信息[" + (Objects.isNull(baseSourceResponse)?"":baseSourceResponse.getMsg()) + "]");
		}
	}

    @Override
    public Restful<?> importHpk(MultipartFile file, String projectName, String parentCode) {
        try {
            importScene(file.getInputStream(), projectName, parentCode);
            return Restful.ok("导入成功");
        }catch (IOException e) {
            log.error("读取文件内容失败");
            return Restful.error("读取文件内容失败");
        }
    }

    @Override
    public Restful<?> downloadFromBase(String projectName, String sceneId, String parentCode) {
        Restful<BaseSourceDto> restful = baseSourceApi.findResourceSummary(sceneId);
        if (!restful.isSuccess()) {
            return Restful.error(restful.getMsg());
        }
        BaseSourceDto data = restful.getData();
        if (!"scene".equals(data.getBucket())) {
            return Restful.error("资源[" + sceneId + "]不是场景");
        }
        // 下载场景
        Resource resource = baseSourceApi.downloadFile(sceneId);
        if (Objects.isNull(resource) || !resource.exists()) {
            return Restful.error("基础资源[" + sceneId + "]不存在", null);
        }
        try {
            List<SceneMetadata> sceneList = importScene(resource.getInputStream(), projectName, parentCode);
            List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
            for (SceneMetadata metadata : sceneList) {
                // 设置引用关系
                ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
                        .refCode(metadata.getMeta().getCode())
                        .resourceCode(data.getCode())
                        .resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
                refItems.add(refItem);
            }
            try{
                baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
            }catch (Exception e) {
                log.error("增加工程引用[{}]场景的记录失败", sceneId, e);
            }
        } catch (IOException e) {
            log.error("读取资源库返回文件内容失败");
            return Restful.error("读取资源库返回文件内容失败");
        }
        return Restful.ok("下载成功");
    }

    /**
     * 导入场景
     * @param in
     * @param projectName
     * @param parentCode
     */
    private List<SceneMetadata> importScene(InputStream in, String projectName, String parentCode) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, StrUtil.getPrimaryKey());
        try {
            List<SceneMetadata> sceneList = new ArrayList<>();
            File unzip = ZipUtil.unzip(in, new File(tmpPath), StandardCharsets.UTF_8);
            // 复制model中的文件
            String projectModelPaht = PathFactory.getProjectModelPaht(rootPath, projectName);
            File model = Paths.get(unzip.getAbsolutePath(), "model").toFile();
            if (model.exists()) {
                FileUtil.copy(Paths.get(unzip.getAbsolutePath(), "model").toFile(), new File(projectModelPaht), true);
            }
            Map<String, String> oldNewCodeMap = new HashMap<>();
            // 复制场景
            for (File scene : FileUtil.ls(unzip)) {
                if (!scene.getName().startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
                    continue;
                }
                OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
                File scenePath = Paths.get(scene.getPath(), scene.getName() + Constants.SUFFIX_SCEN_INFO).toFile();
                SceneMetadata metadata = FileUtil.readJsonToBean(scenePath, SceneMetadata.class);
                String oldCode = metadata.getMeta().getCode();
                metadata.getReference().setBelong(parentCode);
                String mainBizObject = metadata.getReference().getMainBizObject();
                mainBizObject = StrUtil.isNotEmpty(mainBizObject) ? mainBizObject.substring(3) : "0.0000";

                String sceneNewCode = sceneCodeStrategy.getCode("", "");
                oldNewCodeMap.put(oldCode, sceneNewCode);
                metadata.getMeta().setCode(sceneNewCode);
                OmlMetadata.Reference omlReference = OmlUtil.buildOml(applicationContext, scenePath);
                // 断言omlReference不为空
                Assert.notNull(omlReference, "omlReference is null");
                omlReference.setCode(sceneNewCode);
                omlReference.setBelong(parentCode);
                omlMetadata.getReference().put(sceneNewCode, omlReference);
                OmlUtil.writeOml(omlMetadata, frontWork, frontName);

                String infoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneNewCode);
                FileUtil.writeString(metadata, infoPath);
                sceneList.add(metadata);
                // 处理其下的场景单元
                for (File unit : FileUtil.ls(scene)) {
                    if (!unit.getName().startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                        continue;
                    }
                    File unitPath = Paths.get(unit.getPath(), unit.getName() + Constants.SUFFIX_UNIT_INFO).toFile();
                    String unitContent = FileUtil.readString(unitPath);
                    SceneUnitMetadata unitMetadata = JSON.parseObject(unitContent, SceneUnitMetadata.class);
                    unitMetadata.getReference().setBelong(sceneNewCode);
                    importUnit(projectName, sceneNewCode, unit, unitMetadata, oldNewCodeMap);
                }

            }
            // 扫描本次下载的资源替换其中旧的code
            ProjectUtil.replaceResourceCode(rootPath, projectName, oldNewCodeMap);
            return sceneList;
        }catch (Exception e) {
            log.error("导入错误", e);
            throw new RuntimeException(e.getMessage());
        }finally {
            FileUtil.del(tmpPath);
        }
    }

    private void importUnit(String projectName, String scene, File unitDir, SceneUnitMetadata unitMetadata, Map<String, String> oldNewCodeMap) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        // 保存到oml
        File unitPath = Paths.get(unitDir.getPath(), unitDir.getName() + Constants.SUFFIX_UNIT_INFO).toFile();
        OmlMetadata.Reference omlReference = OmlUtil.buildOml(applicationContext, unitPath);
        Assert.notNull(omlReference, "omlReference is null");
        String oldCode = unitMetadata.getMeta().getCode();
        String newUnitCode = sceneUnitCodeStrategy.getCode(scene, unitMetadata.getReference().getMainBizObject());
        oldNewCodeMap.put(oldCode, newUnitCode);

        omlReference.setCode(newUnitCode);
        omlReference.setBelong(scene);
        omlMetadata.getReference().put(newUnitCode, omlReference);
        OmlUtil.writeOml(omlMetadata, frontWork, frontName);
        // 保存info
        unitMetadata.getMeta().setCode(newUnitCode);
        unitMetadata.getReference().setBelong(scene);
        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, newUnitCode);
        FileUtil.writeString(unitMetadata, unitInfoPath);
        // 处理解压场景单元中的数据模型
        ProjectUtil.copyTmpToSceneUnitDataModel(projectName, newUnitCode, rootPath, unitMetadata,
                Path.of(unitDir.getPath(), "model").toFile().getAbsolutePath(), oldNewCodeMap);
        // 处理解压场景单元中的服务装配
        ProjectUtil.copyTmpToSceneUnitAssemble(projectName, newUnitCode, rootPath,
                Path.of(unitDir.getPath(), "sa").toFile().getAbsolutePath(), oldNewCodeMap);
        // 处理解压场景单元中的作业流
        ProjectUtil.copyTmpToSceneUnitTask(pmApi, projectName, newUnitCode, rootPath, unitMetadata,
                Path.of(unitDir.getPath(), "pm").toFile().getAbsolutePath());
        // 处理解压场景单元中的页面
        ProjectUtil.copyTmpToSceneUnitPage(projectName, newUnitCode, rootPath, unitMetadata,
                Path.of(unitDir.getPath(), "page").toFile().getAbsolutePath(), oldNewCodeMap);
        // 页面中修改了场景单元的结构图需要重新读取
        unitMetadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
    }

    /**
	 * 检查业务活动图里面的子集是否修改了名字
	 */
	private void bizFlowChildRename(String projectName, String sceneCode, SceneFlowMetadata sceneFlowMetadata) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		Optional.ofNullable(sceneFlowMetadata.getNodes()).ifPresent(stringNodeMap -> {
			stringNodeMap.entrySet().forEach(entry -> {
				String key = entry.getValue().getData().getCode();
				String name = entry.getValue().getData().getName();
				OmlMetadata.Reference reference = OmlUtil.readOmlReferenceByCode(omlMetadata, key);
				if (ObjectUtil.isEmpty(reference)) {
					return;
				}
				if (!name.equals(reference.getName())) {
					if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
						String path = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, key);
                        ProjectUtil.rename(frontWork, frontName, key, Paths.get(path), name);
					}
				}
			});
		});
	}

	/**
	 * 加载从基础资源库下载的对象数据 注意:执行这里之前,需要将场景的数据进行保存
	 *
	 * @param projectName
	 * @param flowDataMetadataMap
	 * @param newCode
	 */
	private void addSceneObject(String projectName, Map<String, ObjectDataMetadata> flowDataMetadataMap,
			String newCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 加载从基础资源库下载的对象数据 注意:执行这里之前,需要将场景的数据进行保存
		List<ObjectDataMetadata.Service> notificationService = new ArrayList<>();
		for (String str : flowDataMetadataMap.keySet()) {
			// 将数据对象加入父级场景
			ObjectDataUtil.addSceneObject(frontWork, frontName, flowDataMetadataMap.get(str).getData(), null, newCode,
					str);
			ObjectDataUtil.addSceneObject(frontWork, frontName, flowDataMetadataMap.get(str).getRole(), null, newCode,
					str);
			List<ObjectDataMetadata.Service> services = flowDataMetadataMap.get(str).getService();
			for (ObjectDataMetadata.Service service : services) {
				ObjectDataUtil.addSceneObject(frontWork, frontName, CollUtil.newArrayList(service.getCode()),
						service.getType(), newCode, str);
			}
			notificationService.addAll(services);
		}
	}


	/**
	 * 复写节点数据
	 * 
	 * @param projectName
	 * @param sceneCode
	 */
	private void updBizFlow(SceneMetadata sceneMetadata, String projectName, String sceneCode) {
//		SceneFlowMetadata sceneFlowMetadata = sceneMetadata.getSource().getBizFlow();
//		Map<String, SceneFlowMetadata.Node> nodeMap = sceneFlowMetadata.getNodes();
//		Map<String, SceneFlowMetadata.Line> lineMap = sceneFlowMetadata.getLines();
//		Map<String, String> replaceMap = new HashMap<>();
//		for (Map.Entry<String, SceneFlowMetadata.Node> entry : nodeMap.entrySet()) {
//			String key = entry.getKey();
//			SceneFlowMetadata.Node node = entry.getValue();
//			String original = node.getOriginal();
//			if (!OriginalEnums.base_source.name().equals(original)) {
//				continue;
//			}
//			SceneFlowMetadata.Parameter parameter = node.getParameter();
//			String parameterCode = parameter.getCode();
//			if (key.equals(parameterCode)) {
//				continue;
//			}
//			node.setKey(parameterCode);
//			node.setOpenId(parameterCode);
//			replaceMap.put(key, parameterCode);
//		}
//		for (Map.Entry<String, String> entry : replaceMap.entrySet()) {
//			String oldCode = entry.getKey();
//			String newCode = entry.getValue();
//			nodeMap.put(newCode, nodeMap.remove(oldCode));
//			CompileStrategy<?> compileStrategy = getBeanByCode(oldCode);
//			compileStrategy.delete(projectName, sceneCode, oldCode);
//			compileStrategy.addPermission(projectName, sceneCode, newCode);
//		}
//		// 替换Line中的值
//		for (Map.Entry<String, SceneFlowMetadata.Line> entry : lineMap.entrySet()) {
//			SceneFlowMetadata.Line line = entry.getValue();
//			line.setFrom(getLinePoint(replaceMap, line.getFrom()));
//			line.setTo(getLinePoint(replaceMap, line.getTo()));
//		}
//		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
//		String frontName = StringFactory.getProjectFrontName(projectName);
//		// 回写数据
//		String path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
//				sceneCode + Constants.SUFFIX_SCEN_INFO).toString();
//		FileUtil.writeString(sceneMetadata, path);
	}

	/**
	 * @param replaceMap
	 * @param from
	 * @return
	 */
	private String getLinePoint(Map<String, String> replaceMap, String from) {
		return replaceMap.getOrDefault(from, from).toString();
	}

	/**
	 * 从基础资源库下载资源
	 */
	private Map<String, ObjectDataMetadata> flowSource(SceneFlowMetadata sceneFlowMetadata, String projectName,
			String newCode) {
		Map<String, SceneFlowMetadata.Node> nodeMap = sceneFlowMetadata.getNodes();
		// 解析为下载对象
		List<BaseSourceDownload> baseSourceDownloads = parseFlowNode(nodeMap, projectName, newCode);
		if (CollUtil.isEmpty(baseSourceDownloads)) {
			return new HashMap<>();
		}
		Map<String, ObjectDataMetadata> result = new HashMap<>();
		for (BaseSourceDownload b : baseSourceDownloads) {
			String code = b.getSourceCode();
			ObjectDataMetadata fdm = new ObjectDataMetadata();
			CompileStrategy<?> compileStrategy = getBeanByCode(code);
			if (null == compileStrategy) {
				continue;
			}
			BaseSourceDownload baseSourceDownload = compileStrategy.downBaseSource(b);
			compileStrategy.loadScene(baseSourceDownload, projectName, newCode);
			if (!compileStrategy.infoFileExist(projectName, newCode, code)) {
				continue;
			}
			compileStrategy.buildMeta(List.of(baseSourceDownload), projectName, newCode);
			ObjectDataMetadata flowDataMetadata = compileStrategy.getObjectDataMetadata(projectName, newCode, code);
			// 导入的场景或场景单元,需要将其本身的数据对象同步至上级
			if (null != flowDataMetadata) {
				CollUtil.addAllIfNotContains(fdm.getRole(), flowDataMetadata.getRole());
				CollUtil.addAllIfNotContains(fdm.getService(), flowDataMetadata.getService());
				CollUtil.addAllIfNotContains(fdm.getData(), flowDataMetadata.getData());
			}

			result.put(code, fdm);
		}
		return result;
	}

	private CompileStrategy<?> getBeanByCode(String code) {
		if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			return applicationContext.getBean(Constants.SUFFIX_SCEN_INFO, CompileStrategy.class);
		}
		if (code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			return applicationContext.getBean(Constants.SUFFIX_UNIT_INFO, CompileStrategy.class);
		}
		return null;
	}

	/**
	 * 解析编辑器中节点数据
	 */
	private List<BaseSourceDownload> parseFlowNode(Map<String, SceneFlowMetadata.Node> nodeMap, String projectName,
			String sceneCode) {
		List<BaseSourceDownload> baseSourceDownloads = new ArrayList<>();
//		for (Map.Entry<String, SceneFlowMetadata.Node> entry : nodeMap.entrySet()) {
//			SceneFlowMetadata.Node node = entry.getValue();
//			String original = node.getOriginal();
//			if (!OriginalEnums.base_source.name().equals(original)) {
//				continue;
//			}
//			// 组装基础资源库下载数据
//			SceneFlowMetadata.Parameter parameter = node.getParameter();
//			String parameterCode = parameter.getCode();
//			String code = entry.getKey();
//			// 代表资源已下载，处理完成
//			if (parameterCode.equals(code)) {
//				continue;
//			}
//			BaseSourceDownload baseSourceDownload = new BaseSourceDownload();
//			baseSourceDownload.setId(parameter.getId());
//			baseSourceDownload.setSourceCode(parameterCode);
//			baseSourceDownload.setSourceVersion(parameter.getVersion());
//			baseSourceDownload.setSourceType(parameter.getType());
//
//			baseSourceDownloads.add(baseSourceDownload);
//		}
		return baseSourceDownloads;
	}

	private void updSubObjectData(String projectName, Map<String, ObjectDataMetadata> flowDataMetadataMap) {
		if (CollUtil.isEmpty(flowDataMetadataMap)) {
			return;
		}
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		String sceneBasePath = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER).toString();
		String unitBasePath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT).toString();

		for (String key : flowDataMetadataMap.keySet()) {
			ObjectDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
			if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				// 更改场景
				Path subScene = Paths.get(sceneBasePath, key, key + Constants.SUFFIX_SCEN_INFO);
				SceneMetadata subSceneMetadata = FileUtil.readJsonToBean(subScene, SceneMetadata.class);
				subSceneMetadata.getSource().setObjectData(flowDataMetadata);
				subSceneMetadata.getReference().setObjectData(flowDataMetadata);
				FileUtil.writeString(subSceneMetadata, subScene);
			} else if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				// 更改场景单元
				Path unit = Paths.get(unitBasePath, key, key + Constants.SUFFIX_UNIT_INFO);
				SceneUnitMetadata unitMetadata = FileUtil.readJsonToBean(unit, SceneUnitMetadata.class);
				SceneUnitMetadata.Reference reference = unitMetadata.getReference();
				reference.setObjectData(flowDataMetadata);
				FileUtil.writeString(unitMetadata, unit);
			}
		}
	}

	private void updPmProcess(SceneMetadata sceneMetadata, String id) {
		SceneFlowMetadata flow = sceneMetadata.getSource().getFlow();
		if (flow == null) {
			return;
		}
		// 不存在，添加
		if (StrUtil.isEmpty(id)) {
			addPmDefinition(sceneMetadata);
			return;
		}
		PmResponse pmResp = pmApi.getDefinitionById(id).getBody();
		// 不存在，添加
		if (!pmResp.isSuccess()) {
			addPmDefinition(sceneMetadata);
			return;
		}
		// 修改
		updatePmDefinition(sceneMetadata, id);
	}

	/**
	 * @param sceneMetadata
	 */
	private void updatePmDefinition(SceneMetadata sceneMetadata, String id) {
		DefinitionDto definitionDto = TransformUtil.transform(sceneMetadata);
		definitionDto.setId(id);
		ResponseEntity<PmResponse> responseEntity = pmApi.updateDefinition(definitionDto);
		PmResponse pmResponse = responseEntity.getBody();
		if (!pmResponse.isSuccess()) {
			throw new RuntimeException("修改作业流异常");
		}

	}

	private void addPmDefinition(SceneMetadata sceneMetadata) {
		DefinitionDto definitionDto = TransformUtil.transform(sceneMetadata);
		ResponseEntity<PmResponse> responseEntity = pmApi.createDefinition(definitionDto);
		PmResponse pmResponse = responseEntity.getBody();
		if (pmResponse.isSuccess()) {
			sceneMetadata.getReference().setProcessDefinitionId(pmResponse.getData().toString());
		} else {
			throw new RuntimeException("创建作业流异常");
		}
	}

	private void addDasService(String projectName, List<ObjectDataMetadata.Service> services) {
		String gatewayUrl = globalProperties.getGateway().getUrl();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		services.forEach(service -> {
			String code = service.getCode();
			Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR,
					code + Constants.SUFFIX_SERVICE_INFO);
			ServiceMetadata serviceMetadata = FileUtil.readJsonToBean(path, ServiceMetadata.class);
			String httpAddr = gatewayUrl + "/" + projectName + "/" + DYNAMIC + "/" + code;
			Map<String, String> params = new HashMap<>();
			params.put(DESCIP, serviceMetadata.getMeta().getName());
			HttpUtil.post(httpAddr, JSON.toJSONString(params));
		});
	}


	/**
	 * 物质编码更改后,同步更新oml文件和其关联文件
	 */
	public void updRelevance(String projectName, String oldCode, String newCode, String belong) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		if (!newCode.equals(oldCode)) {
			File file;
			if (oldCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, oldCode,
						oldCode + Constants.SUFFIX_SCEN_INFO).toFile();
				FileUtil.rename(file, newCode + Constants.SUFFIX_SCEN_INFO, false);
			} else if (oldCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, oldCode,
						oldCode + Constants.SUFFIX_UNIT_INFO).toFile();
				FileUtil.rename(file, newCode + Constants.SUFFIX_UNIT_INFO, false);
			} else {
				return;
			}
			FileUtil.rename(file.getParentFile(), newCode, false);
			List<String> children = OmlUtil.updCode(frontWork, frontName, oldCode, newCode, belong);
			// 物质编码更改后,修改父级source里面的flow和flowData的里面的物质编码引用关系
			updParentSceneFlowAndFlowData(projectName, oldCode, newCode);
			// 物质编码修改后，修改以其为前置场景的其他场景
			updAfterScene(projectName, oldCode, newCode);
			// 修改子集的引用关系
			updChildrenReference(children, projectName, newCode);
		}
	}

	/**
	 * 更新以其为前置场景的其他场景
	 * 
	 * @param projectName
	 * @param oldCode
	 * @param newCode
	 */
	private void updAfterScene(String projectName, String oldCode, String newCode) {
		if (!newCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			return;
		}
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		OmlMetadata.Reference newReference = OmlUtil.readOmlReferenceByCode(omlMetadata, newCode);
		Map<String, OmlMetadata.Reference> omlReference = omlMetadata.getReference();
		// 获取到以该场景为前置场景的其他场景
		for (Map.Entry<String, OmlMetadata.Reference> entry : omlReference.entrySet()) {
			OmlMetadata.Reference reference = entry.getValue();
			if (!oldCode.equals(reference.getPre())) {
				continue;
			}
			String sceneCode = entry.getKey();
			File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
					sceneCode + Constants.SUFFIX_SCEN_INFO).toFile();
			SceneMetadata sceneMetadata = FileUtil.readJsonToBean(file, SceneMetadata.class);
			// 修改场景Source中的preScence
			Map<String, Object> preScene = sceneMetadata.getSource().getPreScene();
			preScene.put("code", newCode);
			preScene.put("name", newCode);
			preScene.put("belong", newReference.getBelong());
			// 修改场景Refrence中的preScene
			sceneMetadata.getReference().setPreScene(newCode);
			FileUtil.writeString(sceneMetadata, file.getAbsolutePath());
		}

	}

	/**
	 * 更新oml文件和其关联文件
	 *
	 * @return
	 */
	private void updChildrenReference(List<String> codes, String projectName, String belong) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String biz = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
		for (String code : codes) {
			if (code.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				Path f1 = Paths.get(biz, code, code + Constants.SUFFIX_SCEN_INFO);
				SceneMetadata sm = FileUtil.readJsonToBean(f1, SceneMetadata.class);
				String mainBizObject = sm.getReference().getMainBizObject();
				if (StrUtil.isNotEmpty(mainBizObject)) {
					mainBizObject = mainBizObject.substring(3);
				} else {
					mainBizObject = "0.0000";
				}
				// 场景编码更新
				String sceneNewCode = sceneCodeStrategy.update(code, belong, mainBizObject);
				sm.getReference().setBelong(belong);
				sm.getMeta().setCode(sceneNewCode);
				FileUtil.writeString(sm, f1);
				// 修改场景的文件名字和文件夹名字
				fileRename(projectName, code, sceneNewCode);
				List<String> children = OmlUtil.updCode(frontWork, frontName, code, sceneNewCode, belong);
				updChildrenReference(children, projectName, sceneNewCode);
				// 修改父级别的flow和flowData里面的数据
				updParentSceneFlowAndFlowData(projectName, code, sceneNewCode);
			} else if (code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				String sceneCode = OmlUtil.findBelong(frontWork, frontName, code);
				Path f1 = Paths.get(biz, sceneCode, code, code + Constants.SUFFIX_UNIT_INFO);
				SceneUnitMetadata sum = FileUtil.readJsonToBean(f1, SceneUnitMetadata.class);
				// 场景单元更新
				String newSceneUnitCode = sceneUnitCodeStrategy.update(code, sceneCode);
				sum.getReference().setBelong(sceneCode);
				sum.getMeta().setCode(newSceneUnitCode);
				FileUtil.writeString(sum, f1);
				// 场景单元更新
				// 修改场景的文件名字和文件夹名字
				fileRename(projectName, code, newSceneUnitCode);
				OmlUtil.updCode(frontWork, frontName, code, newSceneUnitCode, sceneCode);
				// 修改父级别的flow和flowData里面的数据
				updParentSceneFlowAndFlowData(projectName, code, newSceneUnitCode);
			}
		}
	}

	private void fileRename(String projectName, String oldCode, String newCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		if (oldCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ) && newCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			// 修改场景的文件名字和文件夹名字
			File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, oldCode,
					oldCode + Constants.SUFFIX_SCEN_INFO).toFile();
			FileUtil.rename(file, newCode + Constants.SUFFIX_SCEN_INFO, false);
			FileUtil.rename(file.getParentFile(), newCode, false);
		} else if (oldCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)
				&& newCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
			String sceneCode = OmlUtil.findBelong(frontWork, frontName, oldCode);
			// 修改场景的文件名字和文件夹名字
			File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, oldCode,
					oldCode + Constants.SUFFIX_UNIT_INFO).toFile();
			FileUtil.rename(file, newCode + Constants.SUFFIX_UNIT_INFO, false);
			FileUtil.rename(file.getParentFile(), newCode, false);
		}
	}

	/**
	 * 物质编码更改后,修改父级source里面的flow和flowData的里面的物质编码引用关系
	 */
	private void updParentSceneFlowAndFlowData(String projectName, String oldCode, String newCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String belong = OmlUtil.findBelong(frontWork, frontName, newCode);
		if (belong.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			File parentScene = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, belong,
					belong + Constants.SUFFIX_SCEN_INFO).toFile();
			String text = FileUtil.readString(parentScene, CharsetUtil.CHARSET_UTF_8);
			text = text.replace(oldCode, newCode);
			FileUtil.writeString(text, parentScene, CharsetUtil.CHARSET_UTF_8);
		}
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 删除父级的引用
		ProjectUtil.removeSceneBelongReference(frontWork, frontName, code);

		// 删除.oml文件内容
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        List<String> child = OmlUtil.findChild(omlMetadata.getReference(), code);
        // 删除引用的页面逻辑流
        List<String> pageFlowCodes = child.stream().filter(item -> item.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)).toList();
        omlMetadata.getReference().forEach((key, value) -> {
            if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL) && Objects.nonNull(value.getPageFlow())) {
                value.getPageFlow().removeAll(pageFlowCodes);
            }
        });
        child.add(code);
        for (String key : child) {
			if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				File file = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, key,
						key + Constants.SUFFIX_SCEN_INFO).toFile();
				SceneMetadata sceneMetadata = FileUtil.readJsonToBean(file, SceneMetadata.class);
				String pmDefinitionId = sceneMetadata.getReference().getProcessDefinitionId();
				if (StrUtil.isNotEmpty(pmDefinitionId)) {
					pmApi.delDefinitionById(pmDefinitionId);
				}

				// 删文件
				FileUtil.del(file.getParent());
				// 如果删除的场景中的引用版本不为空代表该场景是下载基础资源库中的，需要删除引用关系
				if (StrUtil.isNotBlank(sceneMetadata.getReference().getBaseResourceVersion())) {
					baseSourceApi.deleteProjectReferenceRecord(projectName, child);
				}
			}
			if (key.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                OmlMetadata.Reference reference = OmlUtil.findReference(omlMetadata.getReference(), key);
                dataModelService.deleteRef(projectName, reference.getModel(), code);

				File unitFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, key).toFile();
                FileUtil.del(unitFile);
			}
		}
        List<String> keys = OmlUtil.delete(omlMetadata.getReference(), code);
        OmlUtil.writeOml(omlMetadata, frontWork, frontName);
		// IamUtil.deleteIamPermission(globalProperties, iamApi, projectName, code);
        // 加删除通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).resourceCode(code)
                .operate(ResourceOperateEnums.DELETE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));

		return Restful.builder().msg("场景[" + code + "]删除成功").build();
	}

	/**
	 * 加载source数据
	 *
	 * @return
	 */
	private SceneMetadata.Source loadSource(String projectName, String code, String parentCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		SceneMetadata.Source source = new SceneMetadata.Source();
		if (StrUtil.isNotEmpty(parentCode) && parentCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			// 如果新建的是子场景,则将选中的节点数据信息带入子场景
			Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, parentCode,
					parentCode + Constants.SUFFIX_SCEN_INFO);
			SceneMetadata smd = FileUtil.readJsonToBean(path, SceneMetadata.class);
			ObjectDataMetadata flowDataMetadata = Optional.ofNullable(smd.getSource().getFlowData())
					.map(stringFlowDataMetadataMap -> {
						return stringFlowDataMetadataMap.getOrDefault(code, new ObjectDataMetadata());
					}).orElse(new ObjectDataMetadata());
			source.setObjectData(flowDataMetadata);
			source.setMainBizDomain(smd.getSource().getMainBizDomain());
		}
		source.setOriginal(OriginalEnums.create.name());
		return source;
	}

	private void updIamPermission(String projectName, String code, String newCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		URI iamUri = ProjectUtil.findIamUri(globalProperties, frontWork, frontName);
		PermissionsDto permissionsDto = systemPermissionService.findPermissionByCode(code, projectName).getData();
		permissionsDto.setCode(newCode);
        systemPermissionService.updPermission(permissionsDto);
	}

	private void addIamPermissionGroup(String projectName, String sceneCode, String sceneName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		URI iamUri = ProjectUtil.findIamUri(globalProperties, frontWork, frontName);
		IamTypeDto iamTypeDto = permissionTypeService.findTypeByCode(projectName).getData();
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setParent(null);
		permissionsDto.setType(iamTypeDto);
		permissionsDto.setCode(sceneCode);
		permissionsDto.setName(sceneName);
		permissionsDto.setHref(sceneCode);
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

	private SceneMetadata.Source setSceneSource(SceneMetadata.Source source, SceneDto.SceneContent sceneContent) {
		source.setArguments(sceneContent.getArguments());
//		source.setBizFlow(sceneContent.getBizFlow());
		source.setFlow(sceneContent.getFlow());
		source.setFlowData(ObjectDataUtil.transformFlowDataDtoToMetadata(sceneContent.getFlowData()));
		source.setPreScene(sceneContent.getPreScene());
		source.setAssociateDomain(sceneContent.getAssociateDomain());
		source.setMainBizDomain(sceneContent.getMainBizDomain());
		source.setMainBizObject(sceneContent.getMainBizObject());
		return source;
	}

	private SceneMetadata.Reference setSceneReference(String projectName, SceneMetadata.Reference reference,
			SceneMetadata.Source source) {
		reference.setPreScene(source.getPreScene().getOrDefault("code", "").toString());
		String mainBizDomain = source.getMainBizDomain().getOrDefault("code", "").toString();
		String belong = reference.getBelong();
		// 顶级场景需要根据主业务域更新belong,子场景不需要
		if (StrUtil.isEmpty(belong)) {
			reference.setBelong(mainBizDomain);
		} else {
			reference.setBelong(belong);
//			if (!belong.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
//				reference.setBelong(mainBizDomain);
//			}
		}
		reference.setBelongDomain(mainBizDomain);
		reference.setBelongSubDomain(mainBizDomain);

//		reference.setBelongDomain(domainService.findBelongDomain(projectName, mainBizDomain).getData());
//		reference.setBelongSubDomain(domainService.findBelongSubDomain(projectName, mainBizDomain).getData());
		reference.setMainBizDomain(mainBizDomain);
		List<String> associateDomain = source.getAssociateDomain().stream().map(map -> map.get("code"))
				.filter(Objects::nonNull).map(Object::toString).collect(Collectors.toList());
		reference.setAssociateDomain(associateDomain);
		// 主业务对象
		String mainBizObject = source.getMainBizObject().getOrDefault("code", "").toString();
		reference.setMainBizObject(mainBizObject);
		return reference;
	}

	private BaseMetadata.Meta setSceneMeta(String code, BaseMetadata.Meta meta, SceneDto.SceneContent sceneContent) {
		meta.setCode(code);
		if (StrUtil.isNotEmpty(sceneContent.getName())) {
			meta.setName(sceneContent.getName());
		}
		meta.setDescribe(sceneContent.getDescribe());
		return meta;
	}
}
