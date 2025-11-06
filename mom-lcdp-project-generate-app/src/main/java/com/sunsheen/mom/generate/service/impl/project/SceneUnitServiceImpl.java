package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.sunsheen.mom.generate.pojo.dto.pm.DeleteProcessDefinitionTypeParams;
import com.sunsheen.mom.generate.pojo.dto.project.*;
import com.sunsheen.mom.generate.strategy.impl.copy.CopyUnitStrategy;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.exception.SceneUnitException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.enums.PageModeEnums;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionTypeDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDataDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.ReferenceVo;
import com.sunsheen.mom.generate.pojo.vo.RepeatBaseResourceVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DataModelService;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.SceneUnitService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.DomainUtil;
import com.sunsheen.mom.generate.utils.ObjectDataUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.generate.utils.TmpUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SceneUnitServiceImpl implements SceneUnitService {

	private final static String DESCIP = "descip";

	private final static String DYNAMIC = "dynamic";

	private final GlobalProperties globalProperties;

	private final String rootPath;

	private final BaseSourceApi baseSourceApi;

	private final SceneService sceneService;

	private final DataModelService dataModelService;

	private final PmApi pmApi;

	private final MaterialCodeStrategy materialCodeStrategy;
    private final MaterialCodeStrategy pageFlowCodeStrategy;
    private final MaterialCodeStrategy pageCodeStrategy;

    private final ApplicationContext applicationContext;

	public SceneUnitServiceImpl(GlobalProperties globalProperties, 
                                BaseSourceApi baseSourceApi, SceneService sceneService, PmApi pmApi, DataModelService dataModelService,
                                @Qualifier("scene-unit") MaterialCodeStrategy materialCodeStrategy,
                                @Qualifier(ProjectConstants.PAGE) MaterialCodeStrategy pageFlowCodeStrategy,
                                @Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy pageCodeStrategy, ApplicationContext applicationContext) {
		this.globalProperties = globalProperties;
		this.rootPath = globalProperties.getProject().getRootPath();
		this.baseSourceApi = baseSourceApi;
		this.sceneService = sceneService;
		this.dataModelService = dataModelService;
		this.pmApi = pmApi;
        this.materialCodeStrategy = materialCodeStrategy;
        this.pageFlowCodeStrategy = pageFlowCodeStrategy;
        this.pageCodeStrategy = pageCodeStrategy;
        this.applicationContext = applicationContext;
    }

	@Override
	public Restful list(String projectName) {
		List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(
				PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName),
				Constants.SCENE_UNIT_CODE_PREFIX_DY);
		List<ViewDto> data = references.stream().map(item -> new ViewDto(item.getCode(), item.getName())).toList();
		return Restful.builder().data(data).build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String name = addDto.getName();
		String code = addDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 新建场景单元的文件和文件夹
		File file = FileUtil.touch(Paths
				.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, code, code + Constants.SUFFIX_UNIT_INFO)
				.toFile());
		// 将信息写入场景单元文件
		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		SceneUnitMetadata.Reference reference = new SceneUnitMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
        // 初始化场景单元域和域分类为场景的
        String sceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, addDto.getParentCode());
        SceneMetadata metadata = FileUtil.readJsonToBean(new File(sceneInfoPath), SceneMetadata.class);
        reference.setMainBizDomain(metadata.getReference().getMainBizDomain());
        reference.setMainBizDomainType(metadata.getReference().getMainBizDomainType());
        SceneUnitMetadata sn = new SceneUnitMetadata();
		sn.setMeta(meta);
		sn.setReference(reference);
		sn.setSource(new SceneUnitMetadata.Source());
		sn.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(sn), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode());

		// 新建一个流程类型
		ProcessDefinitionTypeDto typeDto = new ProcessDefinitionTypeDto();
		typeDto.setId(code);
		typeDto.setText(name);
		typeDto.setSequence(0);
		typeDto.setGrade(0);
        typeDto.setBelongto(projectName);
        pmApi.addDefinitionType(typeDto);

        //处理场景状态图中的数据
        ProjectUtil.addSceneNode(rootPath, projectName, addDto.getParentCode(), code, name);

        // 加权限
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).parentCode(addDto.getParentCode())
                .resourceCode(code).resourceName(addDto.getName())
                .operate(ResourceOperateEnums.INSERT).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));

		return Restful.builder().msg("场景单元[" + name + "]新建成功").data(addDto).build();
	}

	@Override
	public Restful findCodeByType(String projectName, String code, String type) {
		String unitCode = ProjectUtil.getUnitCodeByType(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), type, code);
		return Restful.builder().data(unitCode).build();
	}

	@Override
	public Restful<?> listBaseSource() {
		return baseSourceApi.sceneUnitList().getBody();
	}

	@Override
	public Restful<RepeatBaseResourceVo> downloadBaseSourceUnit(DownloadUnitDto dto) {
        String projectName = dto.getProjectName();
        String unitId = dto.getUnitId();
        String parentCode = dto.getParentCode();
		// 生成新的场景单元物质编码
		String code = materialCodeStrategy.getCode(parentCode, "");
		// 下载场景单元
		Resource resource = baseSourceApi.downloadFile(unitId);
		if (Objects.isNull(resource) || !resource.exists()) {
			return Restful.error("基础资源[" + unitId + "]不存在", null);
		}
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 临时存放路径
		String tmpPath = PathFactory.getProjectSceneUnitTmpPath(rootPath, projectName, code);
		RepeatBaseResourceVo resourceVo = new RepeatBaseResourceVo();
		resourceVo.setCode(code);
		// 记录引用关系
		List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
		try {
			// 解压到临时路径中
			ZipUtil.unzip(resource.getInputStream(), new File(tmpPath), StandardCharsets.UTF_8);
			// 处理场景单元的info
			File file = Arrays.stream(FileUtil.ls(tmpPath)).filter(item -> {
				if (item.isDirectory()) {
					return false;
				}
				return item.getName().startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY);
			}).findFirst().orElseThrow(() -> new DasException("未找到场景单元文件"));
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(file, SceneUnitMetadata.class);
			// 设置引用关系
			ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
					.refCode(code)
					.resourceCode(metadata.getMeta().getCode())
					.resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
			refItems.add(refItem);
			metadata.getMeta().setCode(code);
            metadata.getReference().setBelong(parentCode);
            // 如果前端传了名称、描述那就替换掉
            if (StrUtil.isNotBlank(dto.getName())) {
                metadata.getMeta().setName(dto.getName());
            }
            if (StrUtil.isNotBlank(dto.getDescribe())) {
                metadata.getMeta().setDescribe(dto.getDescribe());
            }
			// 保存到oml
			OmlUtil.add(workPath, frontName, code, metadata.getMeta().getName(), parentCode);
			// 保存info
			String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
			FileUtil.writeString(JSON.toJSONString(metadata), unitInfoPath);
            Map<String, String> oldNewCodeMap = new HashMap<>();
            // 处理解压场景单元中的服务装配
            ProjectUtil.copyTmpToSceneUnitAssemble(projectName, code, rootPath, oldNewCodeMap);
            // 处理解压场景单元中的数据模型
            ProjectUtil.copyTmpToSceneUnitDataModel(projectName, code, rootPath, metadata, oldNewCodeMap);
            // 处理解压场景单元中的作业流
            ProjectUtil.copyTmpToSceneUnitTask(pmApi, projectName, code, rootPath, metadata);
			// 处理解压场景单元中的页面
			ProjectUtil.copyTmpToSceneUnitPage(projectName, code, rootPath, metadata, oldNewCodeMap);
            // 扫描本次下载的资源替换其中旧的code
            ProjectUtil.replaceResourceCode(rootPath, projectName, oldNewCodeMap);
			// 页面中修改了场景单元的结构图需要重新读取
			metadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
			// 重新写入
			FileUtil.writeString(JSON.toJSONString(metadata), unitInfoPath);
		}catch (Exception e) {
			FileUtil.del(new File(tmpPath).getParent());
			log.error("下载基础资源[" + unitId + "]失败", e);
			return Restful.error("下载基础资源[" + unitId + "]失败", null);
		}finally {
			FileUtil.del(new File(tmpPath));
		}
		// 增加工程引用该场景单元的记录
		try{
			baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
		}catch (Exception e) {
			log.error("增加工程引用[{}]场景单元的记录失败", unitId, e);
		}

		return Restful.ok("下载成功", resourceVo);
	}

	@Override
	public Restful<?> listAutoFormPageUnit(String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		List<OmlMetadata.Reference> references = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.SCENE_UNIT_CODE_PREFIX_DY);
		List<OmlMetadata.Reference> list = references.stream().filter(unit -> {
			List<String> child = OmlUtil.findChild(omlMetadata.getReference(), unit.getCode());
			List<String> pageList = child.stream().filter(item -> item.startsWith(Constants.PAGE_CODE_PREFIX_PG)).toList();
			for (String page : pageList) {
				String pageInfoPath = PathFactory.getWebProjectPageInfoPath(rootPath, projectName, unit.getCode(), page);
				if (!FileUtil.exist(pageInfoPath)) {
					continue;
				}
				PageMetadata pageMetadata = FileUtil.readJsonToBean(new File(pageInfoPath), PageMetadata.class);
				if (pageMetadata.getSource().getMode().equals(PageModeEnums.GENERATE_DB)) {
					return true;
				}
			}
			return false;
		}).toList();
		return Restful.okWithData(list);
	}



    @Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata.Reference ref = OmlUtil.findReference(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, code).toFile();
		String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
		SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
		// 删文件
		FileUtil.del(file);

		// 删除.oml文件内容，code的子孙
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        // 删除引用的页面逻辑流
        List<String> child = OmlUtil.findChild(omlMetadata.getReference(), code);
        List<String> pageFlowCodes = child.stream().filter(item -> item.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)).toList();
        omlMetadata.getReference().forEach((key, value) -> {
            if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL) && Objects.nonNull(value.getPageFlow())) {
                value.getPageFlow().removeAll(pageFlowCodes);
            }
        });
		List<String> codeList = OmlUtil.delete(omlMetadata.getReference(), code);

		// 删除数据模型引用
		Set<String> dataModelCodes = ref.getModel();
		dataModelService.deleteRef(projectName, dataModelCodes, code);
		// TODO 删除服务装配
        //删除pm类型
        try {
            pmApi.deleteDefinitionType(new DeleteProcessDefinitionTypeParams(code));
        }catch (Exception e) {
            log.error("删除pm类型[{}]失败", code, e);
        }
		// 删除场景状态图中的单元节点
		ProjectUtil.delSceneNode(rootPath, projectName, ref.getBelong(), code);
		// 如果删除的场景单元中的引用版本不为空代表该场景单元是下载基础资源库中的，需要删除引用关系
		if (StrUtil.isNotBlank(metadata.getReference().getBaseResourceVersion())) {
			baseSourceApi.deleteProjectReferenceRecord(projectName, codeList);
		}
        OmlUtil.writeOml(omlMetadata, frontWork, frontName);

        // 加删除通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).resourceCode(code)
                .operate(ResourceOperateEnums.DELETE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));

		return Restful.builder().msg("场景单元[" + code + "]删除成功").build();
	}

	@Override
	public Restful save(SceneUnitDto sceneUnitDto) {
		String projectName = sceneUnitDto.getProjectName();
		String code = sceneUnitDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		SceneUnitDto.SceneUnitContent sceneUnit = sceneUnitDto.getSceneUnit();
		String path = Paths
				.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, code, code + Constants.SUFFIX_UNIT_INFO)
				.toString();
		String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
		try {
			SceneUnitMetadata unit = JSON.parseObject(text, SceneUnitMetadata.class);
			// 组装source
			SceneUnitMetadata.Source source = unit.getSource();
			source.setFlow(sceneUnit.getFlow());
			source.setFlowData(ObjectDataUtil.transformFlowDataDtoToMetadata(sceneUnit.getFlowData()));
			source.setMainBizObject(sceneUnit.getMainBizObject());
			// 修改子集数据
			updSubObjectData(projectName, source.getFlowData());
			// 从source中读取出来解析完放入ref
			SceneUnitMetadata.Reference reference = unit.getReference();
			if (source.getMainBizObject() != null) {
				reference.setMainBizObject(source.getMainBizObject().getOrDefault("code", "").toString());
			}
            reference.setMainBizDomain(sceneUnitDto.getSceneUnit().getMainDomain());
			// 修改元数据
			BaseMetadata.Meta meta = unit.getMeta();
			meta.setName(sceneUnit.getName());
			meta.setDescribe(sceneUnit.getDescribe());
			meta.setUpdateTime(System.currentTimeMillis());
			FileUtil.writeString(JSON.toJSONString(unit), path, CharsetUtil.CHARSET_UTF_8);
            // 加修改通知
            ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                    .projectName(projectName).resourceCode(code).resourceName(unit.getMeta().getName())
                    .operate(ResourceOperateEnums.UPDATE).build();
            applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
		
//			notificationService(projectName, unit.getSource());
			return Restful.builder().msg("场景单元保存成功").build();
		} catch (RuntimeException e) {
			// 直接将未修改前的数据重新写入文件
			FileUtil.writeString(text, path, CharsetUtil.CHARSET_UTF_8);
			e.printStackTrace();
			throw new SceneUnitException(e.getMessage(), e.fillInStackTrace());
		}
	}

	@Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths
				.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, code, code + Constants.SUFFIX_UNIT_INFO)
				.toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此场景单元不存在").data(code).build();
		}
		SceneUnitMetadata unitMetadata = FileUtil.readJsonToBean(file, SceneUnitMetadata.class);
		SceneUnitDto.SceneUnitContent unitDto = BeanUtil.copyProperties(unitMetadata.getMeta(),
				SceneUnitDto.SceneUnitContent.class);
		SceneUnitMetadata.Source source = unitMetadata.getSource();
		unitDto.setFlow(source.getFlow());

		unitDto.setMainBizObject(source.getMainBizObject());
		unitDto.setOriginal(Optional.ofNullable(source.getOriginal()).orElse(OriginalEnums.create.name()));
		unitDto.setFlowData(ObjectDataUtil.transformFlowDataMetadataToDto(frontWork, frontName, source.getFlowData()));
		// 组装场景单元本身对象（人机料法环）
		String belong = unitMetadata.getReference().getBelong();
		unitDto.setObjectData(findObjectData(frontWork, frontName, belong, code));
        unitDto.setMainDomain(unitMetadata.getReference().getMainBizDomain());

		return Restful.builder().msg("读取场景单元内容成功").data(unitDto).build();
	}

	/**
	 * @param frontWork
	 * @param frontName
	 * @param belong
	 * @return
	 */
	private ObjectDataDto findObjectData(String frontWork, String frontName, String belong, String unitCode) {
		if (StrUtil.isEmpty(belong)) {
			return new ObjectDataDto();
		}
		if (belong.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
			Path scene = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, belong,
					belong + Constants.SUFFIX_SCEN_INFO);
			SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
			ObjectDataMetadata flowDataMetadata = Optional
					.ofNullable(sceneMetadata.getSource().getFlowData().get(unitCode)).orElse(new ObjectDataMetadata());
			return ObjectDataUtil.transformObjectDataMetadataToDto(frontWork, frontName, flowDataMetadata);

		}
		return new ObjectDataDto();
	}

	@Override
	public Restful getRef(String projectName, String code) {
		ReferenceVo referenceVo = new ReferenceVo();
		OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		List<String> unitChildren = OmlUtil.findChildren(referenceMap, code).stream()
				.filter(item -> item.startsWith(Constants.PAGE_CODE_PREFIX_PG)
						|| item.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL))
				.toList();
		if (CollUtil.isEmpty(unitChildren)) {
			return Restful.builder().msg("获取关系数据成功").data(referenceVo).build();
		}
		for (String key : unitChildren) {
			OmlMetadata.Reference reference = referenceMap.get(key);
			if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				ReferenceVo.View view = new ReferenceVo.View(reference.getCode(), reference.getName(),
						reference.getOriginal());
				view.setPageFlow(reference.getPageFlow());
				referenceVo.getPage().add(view);
			} else if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
				ReferenceVo.View view = new ReferenceVo.View(reference.getCode(), reference.getName(),
						reference.getOriginal());
				view.setPageFlow(reference.getPageFlow());
				referenceVo.getPageFlow().add(view);
			}

		}
		return Restful.builder().msg("获取关系数据成功").data(referenceVo).build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String belong = OmlUtil.findBelong(frontWork, frontName, code);
		String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, Paths.get(unitInfoPath), name);
		// 修改父级:场景内的bizFlow数据
		ProjectUtil.updSceneBizFlow(frontWork, frontName, belong, code, name);
		// 修改场景的状态图中的节点名称
		ProjectUtil.renameSceneNode(rootPath, projectName, belong, code, name);
        // 加修改通知
        ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                .projectName(projectName).resourceCode(code).resourceName(name)
                .operate(ResourceOperateEnums.UPDATE).build();
        applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, code));
		return Restful.builder().msg("场景单元重命名成功[" + code + "]").build();
	}

	@Override
	public Restful<File> zipHpk(String filename, List<String> codes) {
		String projectName = filename.substring(0, filename.indexOf("."));
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
		Path tmpDir = Paths.get(frontWork, frontName, ProjectConstants.TMP_DIR, frontName);
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		Map<String, DomainMetadata> domainResult = new HashMap<>();
		for (String code : codes) {
			String sceneCode = OmlUtil.readOmlReferenceByCode(omlMetadata, code).getBelong();
			String domainCode = OmlUtil.readOmlReferenceByCode(omlMetadata, sceneCode).getBelong();
			// 处理域信息
			Map<String, DomainMetadata> domainMetadataMap = DomainUtil.findDomain(frontWork, frontName, domainCode,
					null, null);
			domainResult.putAll(domainMetadataMap);
			// 处理对象信息
			Path scene = Paths.get(path, sceneCode, sceneCode + Constants.SUFFIX_SCEN_INFO);
			SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
			SceneMetadata.Source source = sceneMetadata.getSource();
			TmpUtil.copyObjectToTmp(frontWork, frontName, source.getFlowData().get(code));
			Path path1 = Paths.get(path, sceneCode, code);
			FileUtil.copy(path1, tmpDir);
		}
		File f1 = Paths.get(tmpDir.toString(), Constants.DOMAIN_FILENAME).toFile();
		FileUtil.writeString(JSON.toJSONString(domainResult), f1, CharsetUtil.CHARSET_UTF_8);
		File zipFile = ZipUtil.zip(tmpDir.toFile());
		// 清空tmp目录
		TmpUtil.cleanTmp(frontWork, frontName);
		return Restful.<File>builder().msg("场景单元打包成功").data(zipFile).build();
	}

	@Override
	public Restful<?> saveToBaseSource(String projectName, String code, String mainBizDomain) {
		upload(projectName, code, mainBizDomain, "sceneUnit");
        return Restful.ok("场景单元上传成功");
	}

    private void upload(String projectName, String code, String mainBizDomain, String type) {
        if (!code.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            throw new UploadException("[" + code + "]此场景单元不存在");
        }
        File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
        // 获取场景单元信息
        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
        if (!FileUtil.exist(unitInfoPath)) {
            throw new UploadException("[" + code + "]此场景单元不存在");
        }
        SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
        try {
            // 压缩场景单元文件
            File zip = ProjectUtil.sceneUnitZipFile(temp, projectName, code, rootPath, pmApi, mainBizDomain, type);
            // 组装资源上传信息
            ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
            resourceUploadDto.setType(type);
            resourceUploadDto.setFile(zip);
            resourceUploadDto.setName(metadata.getMeta().getName());
            // 上传
            ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
            Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
            if (baseSourceResponse.getCode() != Restful.CODE_OK) {
                throw new UploadException("场景单元上传失败;错误信息[" + baseSourceResponse.getData() + "]");
            }
        } finally {
            // 清空tmp目录
            FileUtil.clean(temp.getParentFile());
        }
    }

    @Override
    public Restful<?> splitToBaseSource(String projectName, String code) {
        // 先把这个场景单元复制到临时存储目录下
        File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
        // 拆分场景单元

        
        return null;
    }

    @Override
    public Restful<?> copy(CopyResourceDto copyDto) {
        CopyUnitStrategy strategy = SpringContextUtils.getBean(CopyUnitStrategy.class);
        strategy.copy(copyDto);
        return Restful.ok("复制成功");
    }

    @Override
    public Restful<?> uploadReconTemplate(String projectName, String code, String mainBizDomain) {
        upload(projectName, code, mainBizDomain, "reconstitutionTemplate");
        return Restful.ok("重构候选模板上传成功");
    }

    @Override
    public Restful<?> setParent(String projectName, String code, String parentCode) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        if (!omlMetadata.getReference().containsKey(parentCode)) {
            return Restful.error("父级不存在");
        }
        if (!omlMetadata.getReference().containsKey(code)) {
            return Restful.error("场景单元不存在");
        }
        // 设置元数据
        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, code);
        if (!FileUtil.exist(unitInfoPath)) {
            return Restful.error("选择的资源不是场景单元");
        }
        SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
        metadata.getReference().setBelong(parentCode);
        // 设置oml
        OmlUtil.updBelong(workPath, frontName, code, parentCode);
        return Restful.ok("设置成功");
    }

    private void updSubObjectData(String projectName, Map<String, ObjectDataMetadata> flowDataMetadataMap) {
		if (CollUtil.isEmpty(flowDataMetadataMap)) {
			return;
		}
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		String unitBasePath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT).toString();

		for (String key : flowDataMetadataMap.keySet()) {
			ObjectDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
			// 更改页面
			if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				String unit = OmlUtil.findBelong(frontWork, frontName, key);
				File page = Paths.get(unitBasePath, unit, key, key + Constants.SUFFIX_PAGE_INFO).toFile();
				String text = FileUtil.readString(page, CharsetUtil.CHARSET_UTF_8);
				PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
				PageMetadata.Reference reference = pageMetadata.getReference();
				reference.setObjectData(flowDataMetadata);
				FileUtil.writeString(JSON.toJSONString(pageMetadata), page, CharsetUtil.CHARSET_UTF_8);
			}
		}
	}

	private void addDasService(String projectName, SceneUnitMetadata.Source source) {
		String gatewayUrl = globalProperties.getGateway().getUrl();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		Optional.ofNullable(source.getFlowData()).get().forEach((s, flowDataMetadata) -> {
			flowDataMetadata.getService().forEach(service -> {
				String code = service.getCode();
				Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR,
						code + Constants.SUFFIX_SERVICE_INFO);
				ServiceMetadata serviceMetadata = FileUtil.readJsonToBean(path, ServiceMetadata.class);
				String httpAddr = gatewayUrl + "/" + projectName + "/" + DYNAMIC + "/" + code;
				Map<String, String> params = new HashMap<>();
				params.put(DESCIP, serviceMetadata.getMeta().getName());
				HttpUtil.post(httpAddr, JSON.toJSONString(params));
			});
		});
	}


}
