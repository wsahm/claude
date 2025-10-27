package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.metadata.*;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BaseCompMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BusinessComponentMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.generate.pojo.dto.pm.*;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.BusinessComponentService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Slf4j
@Service
public class BusinessComponentServiceImpl implements BusinessComponentService {
	@Resource
	private BaseSourceApi baseSourceApi;
	@Resource(name = ProjectConstants.ROOT_PATH)
	private String rootPath;
	@Resource
	private PmApi pmApi;
    @Resource
    private GlobalProperties globalProperties;
    @Resource
    private ApplicationContext applicationContext;
	@Override
	public Restful find() {
		ResponseEntity<Restful<?>> response = baseSourceApi.findBusinessComponentAll();
		return response.getBody();
	}

	@Override
	public Restful upload(BusinessComponentDto dto) {
        if (StrUtil.isBlank(dto.getDomainCode())) {
            Restful.error("请选择业务域");
        }
		String projectName = dto.getProjectName();
		String code = dto.getCode();
		String name = dto.getName();

		File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
		try {
			// 压缩
			File zip = zipFile(temp, dto);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType("businessComponent");
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(name);
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() != Restful.CODE_OK) {
                // 增加工程引用该页面的记录
                ProjectUtil.projectReferenceRecord(baseSourceApi, projectName, code, dto.getPageCode());
				throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
			}
			return Restful.ok("上传成功");
		} catch (Exception e) {
			throw new UploadException("上传失败" + e.getMessage(), e);
		} finally {
			// 清空tmp目录
			FileUtil.clean(temp.getParentFile());
		}
	}

	private File zipFile(File temp, BusinessComponentDto dto) throws IOException {
		String code = dto.getCode();
		// 1.先创建业务构件本身的元数据文件
		Path component = Paths.get(temp.getAbsolutePath(), code + Constants.SUFFIX_BS_INFO);
		BusinessComponentMetadata metadata = transform(dto);
		// 将构件内容写入文件
		FileUtil.writeString(metadata, component);

		//2.复制页面逻辑流
		String frontWork = PathFactory.getProjectWorkPath(rootPath, dto.getProjectName());
		String frontName = StringFactory.getProjectFrontName(dto.getProjectName());
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        // 复制的资源code
        Set<String> codeSet = new HashSet<>();
		// 判断页面是否存在
		if (Objects.isNull(omlMetadata.getReference().get(dto.getPageCode()))) {
			throw new UploadException("页面[" + dto.getPageCode() + "]不存在");
		}
		String sceneUnitCode = omlMetadata.getReference().get(dto.getPageCode()).getBelong();
        List<String> pageFlows = OmlUtil.findChild(omlMetadata.getReference(), dto.getPageCode());
        String pageFlowTempPath = temp.getAbsolutePath() + File.separator + "pf";
        FileUtil.mkdir(pageFlowTempPath);
        pageFlows.addAll(ProjectUtil.getPageFlowRefs(pageFlows, omlMetadata));
        pageFlows.stream().distinct().forEach(pageFlow -> {
            ProjectUtil.copyPageFlowToTmp(omlMetadata, pageFlow, code, rootPath,
                    dto.getProjectName(), pageFlowTempPath, dto.getDomainCode(),
                    dto.getDomainType(), codeSet);
        });
        // copy页面逻辑流中引用的页面和逻辑流
        ProjectUtil.copyPageFlowPageRef(rootPath, dto.getProjectName(), sceneUnitCode, temp, codeSet, dto.getDomainCode(), dto.getDomainType());
        ProjectUtil.copyPageFlowRef(rootPath, dto.getProjectName(), sceneUnitCode, temp, codeSet, dto.getDomainCode(), dto.getDomainType());
		// 3. 复制数据模型
		List<String> dataModelList = dto.getRefComponents().stream().filter(item -> item.startsWith(Constants.DATA_MODEL_PREFIX_DM)).toList();
		String dataModelTempPath = temp.getAbsolutePath() + File.separator + "model";
		ProjectUtil.copyDataModelToTarget(dto.getProjectName(), code, dataModelList, dataModelTempPath, rootPath, omlMetadata,
                dto.getDomainCode(), dto.getDomainType(), codeSet);
		// 4. 复制服务装配
		List<String> servicceAssembleList = dto.getRefComponents().stream().filter(item -> item.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)).toList();
		String saTempPath = temp.getAbsolutePath() + File.separator + "sa";
		for (String serviceAssembleCode : servicceAssembleList) {
			String infoPath = PathFactory.getProjectSceneUnitAssembleInfoPath(rootPath, dto.getProjectName(), sceneUnitCode, serviceAssembleCode);
			ServiceAssembleMetadata assembleMetadata = FileUtil.readJsonToBean(new File(infoPath), ServiceAssembleMetadata.class);
			assembleMetadata.getReference().setBelong(code);
            assembleMetadata.getReference().setMainBizDomain(dto.getDomainCode());
            assembleMetadata.getReference().setMainBizDomainType(dto.getDomainType());
			FileUtil.writeString(assembleMetadata, saTempPath + File.separator + serviceAssembleCode + File.separator + serviceAssembleCode + Constants.SUFFIX_SA_INFO);
		}
		// 5. 复制作业流
		List<String> pmList = dto.getRefComponents().stream().filter(item -> {
			return !item.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA) && !item.startsWith(Constants.DATA_MODEL_PREFIX_DM);
		}).toList();
		String pmTempPath = temp.getAbsolutePath() + File.separator + "pm" + File.separator;
		FileUtil.mkdir(pmTempPath);
		for (String pmId : pmList) {
			PmResponse pmInfo = pmApi.getDefinitionById(pmId).getBody();
			if (!pmInfo.isSuccess()) {
				throw new DasException("流程[" + pmId + "]不存在");
			}
			ProcessDefinitionDto processDefinitionDto = BeanUtil.toBean(pmInfo.getData(), ProcessDefinitionDto.class);
			ProjectUtil.copyPmToTarget(pmApi, processDefinitionDto, code, pmTempPath, dto.getDomainCode(), dto.getDomainType(), codeSet);
		}
        // 处理实现上传的组件图片
        String storePath = globalProperties.getFileServer().getStorePath(ProjectConstants.ICON_UPLOAD);
        Path img = Paths.get(storePath, dto.getImg());
        if (img.toFile().exists()) {
            FileUtil.move(img, temp.toPath(), true);
        }
		return ZipUtil.zip(temp);
	}

	private BusinessComponentMetadata transform(BusinessComponentDto dto) {
		BusinessComponentMetadata metadata = new BusinessComponentMetadata();
		// 组装元数据
		BaseCompMetadata.Meta meta = new BaseCompMetadata.Meta();
		meta.setCode(dto.getCode());
		meta.setName(dto.getName());
		meta.setIcon(dto.getImg());
		long now = System.currentTimeMillis();
		meta.setCreateTime(now);
		meta.setUpdateTime(now);
		// 组装关系
		BaseMetadata.Reference reference = new BaseMetadata.Reference();
		reference.setBelong(dto.getDomainCode());
		// 组装资源
		BusinessComponentMetadata.Source source = new BusinessComponentMetadata.Source();
		source.setPageComponentsMetadata(dto.getComponent());
		source.setRefComponents(dto.getRefComponents());
        source.setDomainCode(dto.getDomainCode());
        source.setDomainType(dto.getDomainType());
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(source);
		return metadata;
	}

	@Override
	public Restful download(String projectName, String pageCode, String id, Map<String, Object> replaceParams) {
		// 下载场景单元
		org.springframework.core.io.Resource resource = baseSourceApi.downloadFile(id);
		if (Objects.isNull(resource) || !resource.exists()) {
			return Restful.error("基础资源[" + id + "]不存在", null);
		}
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = omlMetadata.getReference().get(pageCode).getBelong();
		String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, sceneUnitCode);
		SceneUnitMetadata unitMetadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
		// 临时存放路径
		String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, pageCode);
		// 记录引用关系
		List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
		try {
            File unzipFile = ZipUtil.unzip(resource.getInputStream(), new File(tmpPath), StandardCharsets.UTF_8);

            File file = Arrays.stream(FileUtil.ls(unzipFile)).filter(item -> {
				if (item.isDirectory()) {
					return false;
				}
				return item.getName().endsWith(Constants.SUFFIX_BS_INFO);
			}).findFirst().orElseThrow(() -> new DasException("未找到业务构件文件"));
			String infoJson = FileUtil.readString(file);
			BusinessComponentMetadata oldMetadata = JSON.parseObject(infoJson, BusinessComponentMetadata.class);
			// 设置引用关系
			ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
					.refCode(pageCode)
					.resourceCode(oldMetadata.getMeta().getCode())
					.resourceVersion(oldMetadata.getReference().getBaseResourceVersion()).build();
			refItems.add(refItem);
			// 记录新旧code的映射
			Map<String, String> oldNewCodeMap = new HashMap<>();
			for (String key : replaceParams.keySet()) {
				oldNewCodeMap.put("${" + key + "}", "'" + replaceParams.get(key).toString() + "'") ;
			}
			// 保存数据模型
			copyDataModelTmpToTarget(unitMetadata, unzipFile, oldNewCodeMap, projectName);
			// 保存工作流
			copyPmTmpToTarget(unitMetadata, unzipFile, oldNewCodeMap);
			// 保存服务装配
			copyAssembleTmpToTarget(sceneUnitCode, unzipFile, oldNewCodeMap, projectName);
            //保存其中的页面
            copyPageTmpToTarget(sceneUnitCode, unzipFile, oldNewCodeMap, projectName, unitMetadata);
			// 保存页面逻辑流
			copyPageFlowTmpToTarget(sceneUnitCode, unzipFile, oldNewCodeMap, projectName, oldMetadata, pageCode);
            // 扫描本次下载的资源替换其中旧的code
            ProjectUtil.replaceResourceCode(rootPath, projectName, oldNewCodeMap);
			// 修改业务构件中对应的旧code
			infoJson = ProjectUtil.replacementOldCode(infoJson, oldNewCodeMap);
			BusinessComponentMetadata metadata = JSON.parseObject(infoJson, BusinessComponentMetadata.class);
			// 增加工程引用该数据模型的记录
			try{
				baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
			}catch (Exception e) {
				log.error("增加工程引用[{}]页面的记录失败", id, e);
			}
			return Restful.ok("下载成功", metadata.getSource());
		}catch (Exception e) {
			e.printStackTrace();
			log.error("下载基础资源[{}]失败", id, e);
			return Restful.error("下载基础资源[" + id + "]失败", null);
		}finally {
			FileUtil.del(tmpPath);
		}
	}

	@Override
	public Restful getTree() {
		return baseSourceApi.getBusinessComponentTree();
	}

	private void copyPageTmpToTarget(String sceneUnitCode, File unzipFile, Map<String, String> oldNewCodeMap, String projectName, SceneUnitMetadata unitMetadata) {
        String tmpPath = unzipFile.getAbsolutePath() + File.separator + "page";
        if (!FileUtil.exist(tmpPath)) {
            return;
        }
        ProjectUtil.copyTmpToSceneUnitPage(projectName, sceneUnitCode, rootPath, unitMetadata, tmpPath, oldNewCodeMap);
//        String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, sceneUnitCode);
//        FileUtil.writeString(unitMetadata, unitInfoPath);
    }

    /**
	 * 拷贝页面逻辑流
	 * @param sceneUnitCode
	 * @param unzipFile
	 * @param oldNewCodeMap
	 * @param projectName
	 */
	private void copyPageFlowTmpToTarget(String sceneUnitCode, File unzipFile, Map<String, String> oldNewCodeMap,
										 String projectName, BusinessComponentMetadata metadata, String pageCode) {
		String tmpPath = unzipFile.getAbsolutePath() + File.separator + "pf";
		if (!FileUtil.exist(tmpPath)) {
			return;
		}
        List<PageMetadata.Script> scripts = new ArrayList<>();
        for (File file : FileUtil.ls(tmpPath)) {
            if (file.isFile() && file.getName().startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                String name = file.getName().replace(Constants.SUFFIX_PFLO_INFO, "");
                scripts.add(new PageMetadata.Script(name, name));
            }
        }
		ProjectUtil.copyTmpToPageFlow(scripts, rootPath, projectName, pageCode, sceneUnitCode, tmpPath, oldNewCodeMap);
	}

	/**
	 * 拷贝数据模型
	 * @param unitMetadata
	 * @param unzipFile
	 * @param oldNewCodeMap
	 * @param projectName
	 */
	private void copyDataModelTmpToTarget(SceneUnitMetadata unitMetadata, File unzipFile, Map<String, String> oldNewCodeMap, String projectName) {
		String tmpPath = unzipFile.getAbsolutePath() + File.separator + "model";
		if (!FileUtil.exist(tmpPath)) {
			return;
		}
		List<String> newDataModels = new ArrayList<>();
		for (File file : FileUtil.ls(tmpPath)) {
			// 不是目录跳过
			if (!file.isDirectory()) {
				continue;
			}
			String oldCode = file.getName();
			// 不是数据模型跳过
			if (!oldCode.startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
				continue;
			}
			ProjectUtil.copyTmpToDataModel(projectName, rootPath, oldCode, unitMetadata.getMeta().getCode(), file.getAbsolutePath(), oldNewCodeMap);
			newDataModels.add(oldNewCodeMap.get(oldCode));
		}
		// 将新增的dm添加到unitMetadata中
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 修改其oml文件的引用
		OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
		Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
		OmlMetadata.Reference reference = OmlUtil.findReference(referenceMap, unitMetadata.getMeta().getCode());
		// 修改场景单元中对数据模型的引用
		if (Objects.isNull(unitMetadata.getReference().getDataModels())) {
			unitMetadata.getReference().setDataModels(new ArrayList<>());
		}
		unitMetadata.getReference().getDataModels().addAll(newDataModels);
		if (Objects.isNull(reference.getModel())) {
			reference.setModel(new HashSet<>());
		}
		reference.getModel().addAll(newDataModels);
		referenceMap.put(unitMetadata.getMeta().getCode(), reference);
		OmlUtil.writeOml(omlMetadata, workPath, frontName);
		String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, unitMetadata.getMeta().getCode());
		// 保存场景单元
		FileUtil.writeString(unitMetadata, unitInfoPath);
	}

	/**
	 * 拷贝服务装配
	 * @param unitCode
	 * @param unzipFile
	 * @param oldNewCodeMap
	 * @param projectName
	 */
	private void copyAssembleTmpToTarget(String unitCode, File unzipFile, Map<String, String> oldNewCodeMap, String projectName) {
		String tmpPath = unzipFile.getAbsolutePath() + File.separator + "sa";
		if (!FileUtil.exist(tmpPath)) {
			return;
		}
		for (File file : FileUtil.ls(tmpPath)) {
			// 不是目录跳过
			if (!file.isDirectory()) {
				continue;
			}
			String oldAssembleCode = file.getName();
			// 不是服务装配跳过
			if (!oldAssembleCode.startsWith(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)) {
				continue;
			}
			ProjectUtil.copyTmpToAssemble(projectName, rootPath, oldAssembleCode, unitCode, file.getPath(), oldNewCodeMap);
		}
	}

	/**
	 * 拷贝工作流
	 * @param unitMetadata
	 * @param unzipFile
	 * @param oldNewCodeMap
	 */
	private void copyPmTmpToTarget(SceneUnitMetadata unitMetadata, File unzipFile, Map<String, String> oldNewCodeMap) {
		String pmDir = unzipFile.getAbsolutePath() + File.separator + "pm";
		if (!FileUtil.exist(pmDir)) {
			return;
		}
		for (File file : FileUtil.ls(pmDir)) {
			// 跳过非作业流文件
			if (!file.isFile() || !file.getName().endsWith(Constants.SUFFIX_PM_JSON)) {
				continue;
			}
			// 读取文件
			PmMetadata metadata = FileUtil.readJsonToBean(file, PmMetadata.class);
			DefinitionDto.DefinitionContentDto processModel = JSON.parseObject(metadata.getSource().getContent(), DefinitionDto.DefinitionContentDto.class);
			// 生成新的code
			processModel.setUniquekey("newProcess_" + System.currentTimeMillis());
			// 组装参数
			DefinitionDto definitionDto = new DefinitionDto();
			definitionDto.setContent(JSON.toJSONString(processModel));
			definitionDto.setType(unitMetadata.getMeta().getCode());
			definitionDto.setName(processModel.getName());
			definitionDto.setVersion(1);
			definitionDto.setState(1);
			definitionDto.setUniquekey(processModel.getUniquekey());
			// 创建作业流
			ResponseEntity<PmResponse> definition = pmApi.createDefinition(definitionDto);
			Object id = definition.getBody().getData();
			oldNewCodeMap.put(metadata.getMeta().getCode(), id.toString());
			// 修改类型
			ChangeProcessDefinitionTypeDto dto = new ChangeProcessDefinitionTypeDto();
			dto.setDefId(id.toString());
			dto.setTypeId(unitMetadata.getMeta().getCode());
			dto.setTypeName(unitMetadata.getMeta().getName());
			pmApi.changeType(dto);
		}
	}
}
