/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDataIdTreeDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.ObjectUtil;
import com.sunsheen.jfids.das.spring.common.utils.ResourceUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.CheckException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.enums.DataModelUpdateEnums;
import com.sunsheen.mom.generate.pojo.enums.DeployEnums;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference.DataObject;
import com.sunsheen.mom.generate.pojo.vo.RepeatBaseResourceVo;
import com.sunsheen.mom.generate.pojo.vo.reference.DataModelReferVo;
import com.sunsheen.mom.generate.service.DataModelService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.DataModelUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.generate.utils.TransformUtil;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @date 2025年4月15日
 */
@Slf4j
@Service
public class DataModelServiceImpl implements DataModelService {
	private final String rootPath;

	private final MaterialCodeStrategy materialCodeStrategy;

	private final RepositoryCodeService repositoryCodeService;

	private final VcsCodeService vcsCodeService;

	private final CompileStrategy<?> compileStrategy;

	private final BaseSourceApi baseSourceApi;

	public DataModelServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
			@Qualifier(Constants.SUFFIX_DM_INFO) CompileStrategy<?> compileStrategy,
			@Qualifier(ProjectConstants.DATA_MODEL) MaterialCodeStrategy materialCodeStrategy,
			RepositoryCodeService repositoryCodeService, VcsCodeService vcsCodeService, BaseSourceApi baseSourceApi) {
		this.rootPath = rootPath;
		this.materialCodeStrategy = materialCodeStrategy;
		this.repositoryCodeService = repositoryCodeService;
		this.compileStrategy = compileStrategy;
		this.vcsCodeService = vcsCodeService;
		this.baseSourceApi = baseSourceApi;
	}

	@Override
	public Restful<?> find(String projectName, String unitCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		if (StrUtil.isNotEmpty(unitCode)) {
			OmlMetadata.Reference reference = OmlUtil.readOmlReferenceByCode(omlMetadata, unitCode);
			List<ViewDto> data = Optional.ofNullable(reference.getModel()).orElse(new HashSet<>()).stream()
					.map(item -> {
						OmlMetadata.Reference itemReference = OmlUtil.readOmlReferenceByCode(omlMetadata, item);
						return new ViewDto(item, itemReference.getName());
					}).toList();
			return Restful.builder().data(data).count(data.size()).build();
		}
		List<String> dmCodes = OmlUtil.findChildren(omlMetadata.getReference(), Constants.MODEL_CODE).stream()
				.filter(item -> item.startsWith(Constants.DATA_MODEL_PREFIX_DM)).toList();
		List<ViewDto> data = dmCodes.stream().map(item -> {
			String name = OmlUtil.readOmlReferenceByCode(omlMetadata, item).getName();
			return new ViewDto(item, name);
		}).toList();
		return Restful.builder().data(data).count(data.size()).build();
	}

	@Override
	public Restful<?> findDataObject(String projectName, String unitCode) {
		OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
		if (StrUtil.isNotEmpty(unitCode)) {
			OmlMetadata.Reference reference = OmlUtil.readOmlReferenceByCode(omlMetadata, unitCode);
			if (reference == null) {
				return Restful.error("该场景单元不存在");
			}
			List<DataObject> data = Optional.ofNullable(reference.getModel()).orElse(new HashSet<>()).stream()
					.map(item -> {
						OmlMetadata.Reference itemReference = OmlUtil.readOmlReferenceByCode(omlMetadata, item);
						if (itemReference == null) {
							log.error(item + "不存在");
							return new HashSet<DataObject>();
						}
						return itemReference.getDataModelMeta().getDataIds();
					}).flatMap(Set::stream).toList();
			return Restful.builder().data(data).count(data.size()).build();
		}
		List<String> dmCodes = OmlUtil.findChildren(omlMetadata.getReference(), Constants.MODEL_CODE).stream()
				.filter(item -> item.startsWith(Constants.DATA_MODEL_PREFIX_DM)).toList();
		List<DataObject> data = dmCodes.stream().map(item -> {
			OmlMetadata.Reference itemReference = OmlUtil.readOmlReferenceByCode(omlMetadata, item);
			return itemReference.getDataModelMeta().getDataIds();
		}).flatMap(Set::stream).toList();
		return Restful.builder().data(data).count(data.size()).build();
	}

	@Override
	public Restful<?> get(String projectName, String code) {
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.BIZ_PARENT_MODEL,
				code + Constants.SUFFIX_DM_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此数据模型不存在").data(code).build();
		}
		DataModelMetadata dataModelMetadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
		DataModelMetadata.Source source = dataModelMetadata.getSource();
		source.setOriginal(Optional.ofNullable(source.getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.builder().msg("数据模型[" + code + "]读取成功").data(source).build();
	}

	@Override
	public Restful findReference(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		List<DataModelReferVo> referVos = DataModelUtil.findReference(frontWork, frontName, code);
		return Restful.builder().msg("检索引用关系成功").data(referVos).build();
	}

	@Override
	public Restful<?> addRef(String projectName, String code, String unitCode) {
		checkCode(projectName, code);

		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		DataModelUtil.addSceneUnitModel(workPath, frontName, unitCode, code);
		return Restful.ok("添加引用成功");
	}

	@Override
	public Restful rename(String projectName, String code, String name, String fileName) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		String infoPath = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code);
		File file = new File(infoPath);
		DataModelMetadata metadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);

		if (StrUtil.isNotBlank(fileName) && !fileName.equals(metadata.getMeta().getFileName())) {
			String newModelPath = PathFactory.getProjectBackendDataModelPath(rootPath, projectName,
					metadata.getMeta().getPath(), fileName);
			// 校验名称是否重复
			if (FileUtil.exist(newModelPath)) {
				return Restful.error("名称重复请修改");
			}
			// 修改dm文件在后端的名称
			String modelPath = PathFactory.getProjectBackendDataModelPath(rootPath, projectName,
					metadata.getMeta().getPath(), metadata.getMeta().getName());
			// 如果不存在则直接创建一个
			if (!FileUtil.exist(modelPath)) {
				FileUtil.writeString(metadata.getSource().getContent(), newModelPath);
			} else {
				// 存在则修改文件名称
				FileUtil.rename(modelPath, newModelPath, true);
			}
		}
		// 更改名字
		ProjectUtil.rename(workPath, frontName, code, file.toPath(), name);

		commitAndPushProject(projectName, "DM文件重命名推送");
		return Restful.builder().msg("数据模型重命名成功[" + code + "]").build();
	}

	@Override
	public Restful uploadToResource(String projectName, String code) {
		// 校验模型是否存在
		String infoPath = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code);
		if (!FileUtil.exist(infoPath)) {
			return Restful.error("数据模型[" + code + "]不存在");
		}
		DataModelMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), DataModelMetadata.class);
		metadata.getReference().setBelong("");
		// 组装模型信息
		File tmpFile = FileUtil.mkdir(PathFactory.getProjectTmpPath(rootPath, projectName, code));
		try {
			File zip = zipFile(tmpFile, projectName, code);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType("dataModel");
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(metadata.getMeta().getName());
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() == Restful.CODE_OK) {
                // 增加工程引用该页面的记录
                ProjectUtil.projectReferenceRecord(baseSourceApi, projectName, code, code);
				return Restful.ok("上传成功");
			}
			throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
		} finally {
			// 清空tmp目录
			FileUtil.clean(tmpFile.getPath());
		}
	}

	@Override
	public Restful<?> listBaseSource() {
		return baseSourceApi.dataModelList().getBody();
	}

	@Override
	public Restful<?> downloadBaseSourceDataModel(String projectName, String dataModelId, String parentCode) {
		// 下载数据模型
		Resource resource = baseSourceApi.downloadFile(dataModelId);
		if (Objects.isNull(resource) || !resource.exists()) {
			return Restful.error("基础资源[" + dataModelId + "]不存在", null);
		}
		// 生成新的模型代码
		String code = materialCodeStrategy.getCode();
		// 临时存放路径
		String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, code);
		// 记录引用关系
		List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
		RepeatBaseResourceVo resourceVo = new RepeatBaseResourceVo();
		try {
			// 解压到临时路径中
			ZipUtil.unzip(resource.getInputStream(), new File(tmpPath), StandardCharsets.UTF_8);
			Map<String, String> oldNewCodeMap = new HashMap<>();
			for (File file : FileUtil.ls(tmpPath)) {
				if (file.isDirectory() || !file.getName().startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
					continue;
				}
				DataModelMetadata metadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
				// 设置引用关系
				ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder().refCode(code)
						.resourceCode(metadata.getMeta().getCode())
						.resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
				refItems.add(refItem);
				// 复制
				ProjectUtil.copyTmpToDataModel(projectName, rootPath, metadata.getMeta().getCode(), parentCode, tmpPath,
						oldNewCodeMap);
			}
			// 修改数据模型引用关系
			String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
			String frontName = StringFactory.getProjectFrontName(projectName);
			// 修改其oml文件的引用
			OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
			Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
			OmlMetadata.Reference reference = OmlUtil.findReference(referenceMap, parentCode);
			Set<String> modelSet = Optional.ofNullable(reference.getModel()).orElse(new LinkedHashSet<>());
			// 修改场景单元中对数据模型的引用
			String unitInfoPath = PathFactory.getProjectSceneUnitInfoPath(rootPath, projectName, parentCode);
			SceneUnitMetadata metadata = FileUtil.readJsonToBean(new File(unitInfoPath), SceneUnitMetadata.class);
			List<String> dataModels = Optional.ofNullable(metadata.getReference().getDataModels())
					.orElse(new ArrayList<>());
			oldNewCodeMap.forEach((k, v) -> {
				modelSet.add(v);
				dataModels.add(v);
			});
			reference.setModel(modelSet);
			referenceMap.put(parentCode, reference);
			OmlUtil.writeOml(omlMetadata, workPath, frontName);
			// 保存场景单元
			metadata.getReference().setDataModels(dataModels);
			FileUtil.writeString(metadata, unitInfoPath);
		} catch (Exception e) {
			log.error("下载基础资源[{}]失败", dataModelId, e);
			return Restful.error("下载基础资源[" + dataModelId + "]失败", null);
		} finally {
			FileUtil.del(tmpPath);
		}

		// 增加工程引用该数据模型的记录
		try {
			baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
		} catch (Exception e) {
			log.error("增加工程引用[{}]页面的记录失败", dataModelId, e);
		}
		return Restful.ok("下载成功", resourceVo);
	}

    @Override
    public Restful<List<DataModelDataIdTreeDto>> getAllDataId(String projectName) {
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        // 获取所有数据模型
        List<Reference> list = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(), Constants.DATA_MODEL_PREFIX_DM);
        List<DataModelDataIdTreeDto> result = list.stream().collect(Collectors.groupingBy(Reference::getBelong))
                .entrySet().stream().map(entry -> {
                    Reference reference = omlMetadata.getReference().get(entry.getKey());
                    if (reference == null) {
                        return null;
                    }
                    List<DataModelDataIdTreeDto> children = entry.getValue().stream().map(item -> {
                        // 获取数据模型信息
                        String modelInfoPath = PathFactory.getProjectDataModelInfoPath(rootPath, projectName, item.getCode());
                        if (!FileUtil.exist(modelInfoPath)) {
                            return null;
                        }
                        DataModelMetadata modelMetadata = FileUtil.readJsonToBean(new File(modelInfoPath), DataModelMetadata.class);
                        if (Objects.isNull(modelMetadata.getSource()) || StrUtil.isBlank(modelMetadata.getSource().getContent())) {
                            return null;
                        }
                        try {
                            List<DataObject> allDataId = DataModelUtil.findAllDataId(modelMetadata.getSource().getContent());
                            List<DataModelDataIdTreeDto> dataIds = allDataId.stream().map(dataObject -> {
                                DataModelDataIdTreeDto dto = new DataModelDataIdTreeDto();
                                dto.setChildren(new ArrayList<>());
                                dto.setCode(dataObject.getCode());
                                dto.setName(dataObject.getName());
                                return dto;
                            }).toList();
                            DataModelDataIdTreeDto dto = new DataModelDataIdTreeDto();
                            dto.setChildren(dataIds);
                            dto.setCode(item.getCode());
                            dto.setName(item.getName());
                            return dto;
                        }catch (Exception e) {
                            return null;
                        }
                    }).filter(Objects::nonNull).toList();
                    DataModelDataIdTreeDto dto = new DataModelDataIdTreeDto();
                    dto.setChildren(children);
                    dto.setCode(reference.getCode());
                    dto.setName(reference.getName());
                    return dto;
                }).filter(Objects::nonNull).toList();
        return Restful.okWithData(result);
    }

    /**
	 * 压缩模型文件的全部内容
	 * 
	 * @param tmpFile
	 * @param projectName
	 * @param code
	 * @return
	 */
	private File zipFile(File tmpFile, String projectName, String code) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
        String unitCode = OmlUtil.findBelong(omlMetadata.getReference(), code);
        String sceneCode = OmlUtil.findBelong(omlMetadata.getReference(), unitCode);
        String sceneInfoPath = PathFactory.getProjectSceneInfoPath(rootPath, projectName, sceneCode);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(new File(sceneInfoPath), SceneMetadata.class);
        DataModelMetadata modelMetadata = FileUtil.readJsonToBean(
				new File(PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code)),
				DataModelMetadata.class);
		modelMetadata.getReference().setBelong("");
        modelMetadata.getReference().setMainBizDomain(sceneMetadata.getReference().getMainBizDomain());
        modelMetadata.getReference().setMainBizDomainType(sceneMetadata.getReference().getMainBizDomainType());
		// copy数据模型到临时目录下
		FileUtil.writeString(modelMetadata, tmpFile + File.separator + code + Constants.SUFFIX_DM_INFO);
		// 找到该模型下的json
		List<String> child = OmlUtil.findChild(workPath, frontName, code);
		for (String json : child) {
			// copy到临时目录下
			FileUtil.copy(new File(PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, json)), tmpFile,
					true);
		}
		return ZipUtil.zip(tmpFile);
	}

	private void checkCode(String projectName, String code) {
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.BIZ_PARENT_MODEL,
				code + Constants.SUFFIX_DM_INFO).toFile();
		if (!file.exists()) {
			throw new CheckException("数据模型[" + code + "]不存在");
		}
	}

	@Override
	public Restful<?> upload(String projectName, MultipartFile file, String unitCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 获取项目信息
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		if (Objects.isNull(omlMetadata)) {
			return Restful.error("项目[" + projectName + "]不存在", null);
		}
		String content = "";
		try {
			content = new String(file.getBytes());
		} catch (Exception e) {
			return Restful.error("获取文件内容失败", null);
		}

		String code = materialCodeStrategy.getCode();
		// 通过文件名去找，如果有相同的文件则认为是同一个dm，需要替换
		List<Reference> references = OmlUtil.findReferencesStartsWith(omlMetadata.getReference(),
				Constants.DATA_MODEL_PREFIX_DM);
		Optional<Reference> optional = references.stream().filter(item -> {
			return Objects.equals(file.getOriginalFilename(), item.getDataModelMeta().getFileName())
					&& "src.main.resources".equals(item.getDataModelMeta().getPath());
		}).findFirst();
		if (optional.isPresent()) {
			code = optional.get().getCode();
		}
		// 先pull代码，如果存在冲突则本地强制覆盖远程
		Restful<?> restful = repositoryCodeService.pull(PathFactory.getProjectBackendWork(rootPath, projectName),
				StringFactory.getProjectBackendName(projectName));
		if (Restful.CODE_OK != restful.getCode()) {
			return restful;
		}

		String valid = DataModelUtil.isValid(frontWork, frontName, code, content);
		if (!valid.isEmpty()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + code + "]此数据模型数据无效，" + valid).data(code)
					.build();
		}
		// 构建一个dm.info
		DataModelDto dataModelDto = builDataModelDto(projectName, unitCode, code, content, file.getOriginalFilename());
		// 保存到dm.info
		DataModelMetadata dataModelMetadata = buildDataModelMetadata(dataModelDto, Constants.MODEL_CODE);
		if (StrUtil.isNotBlank(unitCode)) {
			DataModelUtil.addSceneUnitModel(frontWork, frontName, unitCode, code);
		}
		// 将文件写到后端工程
		updBackendProject(projectName, dataModelMetadata);
		// 后端工程推送
		commitAndPushProject(projectName, "dm文件新增或修改推送");
		// 向.oml中写入该文件
		add(Collections.singletonList(dataModelMetadata), projectName);
		code = dataModelMetadata.getMeta().getCode();
		OmlUtil.addReferenceValueByModel(frontWork, frontName, unitCode, code);

		return Restful.ok("上传数据模型成功", code);
	}

	private DataModelDto builDataModelDto(String projectName, String unitCode, String code, String content,
			String fileName) {
		DataModelDto dataModelDto = new DataModelDto();
		dataModelDto.setCode(code);
		dataModelDto.setProjectName(projectName);
		dataModelDto.setName(fileName);
		dataModelDto.setUnit(unitCode);
		DataModelMetadata.Source source = new DataModelMetadata.Source();
		source.setOriginal(OriginalEnums.create.name());
		source.setContent(content);
		dataModelDto.setSource(source);
		return dataModelDto;
	}

	@Override
	public Restful<?> search(String projectName, String keyword) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		Map<String, Reference> referenceMap = OmlUtil.readOml(frontWork, frontName).getReference();
		List<Reference> list = referenceMap.values().stream().filter(item -> {
			if (!item.getCode().startsWith(Constants.DATA_MODEL_PREFIX_DM)) {
				return false;
			}
			return item.getName().contains(keyword) || item.getCode().contains(keyword);
		}).toList();
		return Restful.okWithData(list);
	}

	@Override
	public Restful<?> create(DataModelDto dataModelDto) {
		String projectName = dataModelDto.getProjectName();
		String code = dataModelDto.getCode();
		String name = dataModelDto.getName();
		if (!name.endsWith(".dm")) {
			name = name + ".dm";
		}
		String parentCode = Constants.MODEL_CODE;
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = FileUtil.touch(
				Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_INFO)
						.toFile());
		DataModelMetadata dataModelMetadata = buildDataModelMetadata(dataModelDto, parentCode);
		// 为创建的DM设置模版内容
		dataModelMetadata.getSource().setContent(findTemplateDm(code, dataModelDto.getDescribe()));
		
		FileUtil.writeString(dataModelMetadata, file);
		OmlMetadata.Reference ref = new OmlMetadata.Reference();
		ref.setName(name);
		ref.setCode(code);
		ref.setBelong(parentCode);
		ref.setCreateTime(dataModelMetadata.getMeta().getCreateTime());
		ref.setOriginal(OriginalEnums.create.name());
		ref.setDataModelMeta(new Reference.DataModelMeta("src.main.resources",
				ObjectUtil.defaultIfBlank(dataModelDto.getFileName(), name)));
		OmlUtil.add(frontWork, frontName, code, ref);
		String unitCode = dataModelDto.getUnit();
		//
		DataModelUtil.addSceneUnitModel(frontWork, frontName, unitCode, code);
//		OmlUtil.addReferenceValueByModel(frontWork, frontName, unitCode, code);

		return Restful.builder().msg("数据模型新建[" + name + "]成功").build();
	}

	/**
	 * @param code
	 * @param describe
	 * @return
	 */
	private String findTemplateDm(String code, String describe) {
		String templateContent = ResourceUtil.readUtf8Str("template/model/templateDm.xml");
		String res = templateContent.replace("${code}", code.replace(".", "_")).replace("${desribe}", describe);
		return res;
	}

	/**
	 * @param dataModelDto
	 * @param parentCode
	 * @return
	 */
	private DataModelMetadata buildDataModelMetadata(DataModelDto dataModelDto, String parentCode) {
		DataModelMetadata.Meta meta = BeanUtil.copyProperties(dataModelDto, DataModelMetadata.Meta.class);
		long dateTime = System.currentTimeMillis();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		meta.setFileName(ObjectUtil.defaultIfBlank(dataModelDto.getFileName(), dataModelDto.getName()));
		meta.setPath("src.main.resources");

		DataModelMetadata.Reference reference = new DataModelMetadata.Reference();
		reference.setBelong(parentCode);

		DataModelMetadata.Source source = new DataModelMetadata.Source();
		source.setOriginal(OriginalEnums.create.name());
		if (Optional.ofNullable(dataModelDto.getSource()).isPresent()
				&& StrUtil.isNotEmpty(dataModelDto.getSource().getContent())) {
			source.setContent(dataModelDto.getSource().getContent());
		}
		DataModelMetadata dataModelMetadata = new DataModelMetadata();
		dataModelMetadata.setMeta(meta);
		dataModelMetadata.setSource(source);
		dataModelMetadata.setReference(reference);

		return dataModelMetadata;
	}

	@Override
	public Restful<?> save(DataModelDto dataModelDto) {
		DataModelMetadata dataModelMetadata = checkValue(dataModelDto);
		String projectName = dataModelDto.getProjectName();
		String code = dataModelDto.getCode();
		if (StrUtil.isNotBlank(dataModelDto.getName()) && !dataModelDto.getName().endsWith(".dm")) {
			dataModelDto.setName(dataModelDto.getName() + ".dm");
		}
		if (StrUtil.isNotBlank(dataModelDto.getFileName()) && !dataModelDto.getFileName().endsWith(".dm")) {
			dataModelDto.setFileName(dataModelDto.getFileName() + ".dm");
		}

		if (DataModelUpdateEnums.COVER.getCode().equals(dataModelDto.getUpdMode())
				|| StrUtil.isEmpty(dataModelDto.getUpdMode())) {
			dataModelMetadata = coverDataModel(dataModelMetadata, dataModelDto, projectName, code);
		}
		if (DataModelUpdateEnums.ADD.getCode().equals(dataModelDto.getUpdMode())) {
			dataModelMetadata = addDataModel(dataModelMetadata, dataModelDto, projectName);

		}
		// 修改后端工程并提交
		updBackendProject(projectName, dataModelMetadata);
		// 提交并推送
		commitAndPushProject(dataModelDto.getProjectName(), "dm文件修改推送");
		return Restful.builder().build();
	}

	@Override
	public Restful<?> saveAndPush(DataModelDto dataModelDto) {
		save(dataModelDto);
		return Restful.builder().build();
	}

	/**
	 * @return
	 */
	private DataModelMetadata addDataModel(DataModelMetadata dataModelMetadata, DataModelDto dataModelDto,
			String projectName) {
		String oldCode = dataModelDto.getCode();
		String newCode = materialCodeStrategy.getCode();
		dataModelMetadata.getMeta().setCreateTime(System.currentTimeMillis());
		dataModelMetadata.setSource(dataModelDto.getSource());
		String originFileName = dataModelMetadata.getMeta().getFileName();
		String fileName = StrUtil.getContent(originFileName) + "-" + newCode + StrUtil.getSuffix(originFileName);
		dataModelMetadata.getMeta().setCode(newCode);
		dataModelMetadata.getMeta().setName(fileName);
		dataModelMetadata.getMeta().setFileName(fileName);
		dataModelMetadata.getReference().setUnit(new ArrayList<>());
		String xml = DataModelUtil.changeNamespace(dataModelDto.getSource().getContent(), newCode);
		dataModelMetadata.getSource().setContent(xml);

		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String path = Paths
				.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, newCode + Constants.SUFFIX_DM_INFO)
				.toString();
		FileUtil.writeString(dataModelMetadata, path);

		String unitCode = dataModelDto.getUnit();
		OmlUtil.add(frontWork, frontName, newCode, fileName, Constants.MODEL_CODE);
		DataModelUtil.replaceSceneUnitModel(frontWork, frontName, unitCode, oldCode, newCode);

		return dataModelMetadata;
	}

	/**
	 * @return
	 */
	private DataModelMetadata coverDataModel(DataModelMetadata dataModelMetadata, DataModelDto dataModelDto,
			String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(PathFactory.getProjectDataModelInfoPath(rootPath, projectName, code)).toFile();
		// 组装新数据
		String newName = dataModelDto.getName();
		String oldName = dataModelMetadata.getMeta().getName();
		if (StrUtil.isNotEmpty(newName)) {
			dataModelMetadata.getMeta().setName(newName);
		}
		// 重命名
		if (StrUtil.isNotBlank(newName) && !newName.equals(oldName)) {
			Restful restful = rename(projectName, code, newName, dataModelDto.getFileName());
			if (!restful.isSuccess()) {
				return null;
			}
		}
		dataModelMetadata.getMeta().setUpdateTime(System.currentTimeMillis());
		dataModelMetadata.setSource(dataModelDto.getSource());
		FileUtil.writeString(dataModelMetadata, file);
		OmlUtil.rename(frontWork, frontName, code, oldName, newName);
		String xml = dataModelDto.getSource().getContent();
		OmlUtil.updReferenceByDataIdsAndNamespace(frontWork, frontName, code, DataModelUtil.findAllDistinctDataId(xml),
				DataModelUtil.findNamespace(xml));
		return dataModelMetadata;
	}

	/**
	 * @param dataModelDto
	 */
	private DataModelMetadata checkValue(DataModelDto dataModelDto) {
		String projectName = dataModelDto.getProjectName();
		String code = dataModelDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_INFO)
				.toFile();
		if (!file.exists()) {
			throw new CheckException("[" + code + "]此数据模型不存在");
		}
		DataModelMetadata dataModelMetadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
		String xml = dataModelDto.getSource().getContent();
		String valid = DataModelUtil.isValid(frontWork, frontName, code, xml);
		if (!valid.isEmpty()) {
			throw new CheckException("[" + code + "]此数据模型数据无效，" + valid);
		}
		// 没有其他引用或引用为自身
		if (StrUtil.isEmpty(dataModelDto.getUnit())) {
			return dataModelMetadata;
		}
		List<String> units = Optional.ofNullable(dataModelMetadata.getReference().getUnit()).orElse(new ArrayList<>());
		if (CollUtil.isEmpty(units) || units.size() == 1 && units.getFirst().equals(dataModelDto.getUnit())) {
			return dataModelMetadata;
		}
		if (!DataModelUpdateEnums.exist(dataModelDto.getUpdMode())) {
			throw new CheckException("[" + code + "]此数据模型已被其他模块引用，未选择修改方式（直接修改还是复制新文件修改）");
		}
		return dataModelMetadata;

	}

	@Override
	public Restful<?> delete(String projectName, String code, List<String> reference) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_INFO)
				.toFile();
		if (!file.exists()) {
			OmlUtil.delete(frontWork, frontName, code);
			return Restful.builder().msg("数据模型[" + code + "]不存在").code(Restful.CODE_ERROR).build();
		}
		DataModelMetadata metadata = delDataModel(projectName, code);
		// 删除场景单元中对数据模型的引用
		DataModelUtil.delModelByReference(frontWork, frontName, code, reference);
		// 修改后端工程并提交
		delBackendProjectDm(projectName, metadata);

		commitAndPushProject(projectName, "dm文件删除推送");

		return Restful.builder().msg("数据模型[" + code + "]删除成功").build();
	}

	@Override
	public Restful<?> deleteRef(String projectName, String code, String unitCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		// 移除oml中unit的引用
		OmlUtil.removeReferenceValueByModel(frontWork, frontName, CollUtil.toList(unitCode), code);
		// TODO 删除dm中对unit引用， 兼容历史，之后删除
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_INFO)
				.toFile();
		if (!file.exists()) {
			return Restful.builder().msg("数据模型[" + code + "]不存在").code(Restful.CODE_ERROR).build();
		}
		DataModelMetadata metadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
		List<String> units = metadata.getReference().getUnit();
		if (CollUtil.isNotEmpty(units)) {
			units.remove(unitCode);
		}
		metadata.getReference().setUnit(units);
		FileUtil.writeString(metadata, file);
		return Restful.builder().msg("数据模型[" + code + "]引用删除成功").build();
	}

	@Override
	public Restful<?> deleteRef(String projectName, Collection<String> codes, String unitCode) {
		if (CollUtil.isEmpty(codes)) {
			return Restful.builder().msg("数据模型列表为空").build();
		}
		for (String code : codes) {
			deleteRef(projectName, code, unitCode);
		}
		return Restful.builder().msg("数据模型引用删除成功").build();
	}

	@Override
	public Restful<?> init(String projectName) {
		// 从后端工程获取dm初始化到项目工程
		String backendWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String backendName = StringFactory.getProjectBackendName(projectName);

		String projectPath = Paths.get(backendWork, backendName).toString();
		Path path = Paths.get(projectPath, "src", "main", "resources").toAbsolutePath();
		try {
			List<Path> paths = findDmFiles(path);
			List<DataModelMetadata> metadatas = paths.stream().map(item -> {
				DataModelMetadata metadata = TransformUtil.transform(item);
				String metaPath = findMetaPath(item.toString(), projectPath, metadata.getMeta().getFileName());
				metadata.getMeta().setPath(metaPath);
				metadata.getMeta().setCode(materialCodeStrategy.getCode());
				return metadata;
			}).toList();
			add(metadatas, projectName);
		} catch (IOException e) {
			log.error("获取已有数据失败", e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("获取数据失败，请查看日志").build();
		}

		return Restful.builder().build();
	}

	private DataModelMetadata delDataModel(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_INFO)
				.toFile();
		DataModelMetadata metadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
		FileUtil.del(file);
		List<String> dataObjectCodes = OmlUtil.delete(frontWork, frontName, code);
		if (CollUtil.isNotEmpty(dataObjectCodes)) {
			for (String dataObjectCode : dataObjectCodes) {
				FileUtil.del(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL,
						dataObjectCode + Constants.SUFFIX_DM_JSON_INFO).toFile());
			}
		}
		// 如果删除的数据模型中的引用版本不为空代表该数据模型是下载基础资源库中的，需要删除引用关系
		if (StrUtil.isNotBlank(metadata.getReference().getBaseResourceVersion())) {
			baseSourceApi.deleteProjectReferenceRecord(projectName, dataObjectCodes);
		}

		return metadata;
	}

	private String findMetaPath(String absolutePath, String projectPath, String fileName) {
		String metaPath = absolutePath.replace(projectPath, "").replace(fileName, "").replace(File.separator, ".");
		if (metaPath.startsWith(".")) {
			metaPath = metaPath.substring(1);
		}
		if (metaPath.endsWith(".")) {
			metaPath = metaPath.substring(0, metaPath.length() - 1);
		}
		return metaPath;
	}

	private void updBackendProject(String projectName, DataModelMetadata dataModelMetadata) {
		File file = findDataModelFile(projectName, dataModelMetadata);
		FileUtil.writeString(dataModelMetadata.getSource().getContent(), file);
	}

	private void delBackendProjectDm(String projectName, DataModelMetadata dataModelMetadata) {
		File file = findDataModelFile(projectName, dataModelMetadata);
		FileUtil.del(file);
	}

	private void commitAndPushProject(String projectName, String msg) {
		vcsCodeService.commitAndPush(projectName, msg, DeployEnums.BACKEND.getCode());
	}

	/**
	 * @param actualProjectName
	 * @param dataModelMetadata
	 * @return
	 */
	private File findDataModelFile(String actualProjectName, DataModelMetadata dataModelMetadata) {
		String path = dataModelMetadata.getMeta().getPath().replace(".", File.separator);
		String fileName = dataModelMetadata.getMeta().getFileName();
		if (StrUtil.isEmpty(fileName)) {
			fileName = dataModelMetadata.getMeta().getCode() + ".dm";
		}

		String backendWork = PathFactory.getProjectWorkPath(rootPath, actualProjectName);
		String backendName = StringFactory.getProjectBackendName(actualProjectName);
		return Paths.get(backendWork, backendName, path, fileName).toFile();
	}

	private void add(List<DataModelMetadata> dataModelMetadatas, String projectName) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String basePath = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL).toString();
		List<OmlMetadata.Reference> references = OmlUtil.findChildren(frontWork, frontName, Constants.MODEL_CODE)
				.stream().filter(item -> item.startsWith(Constants.DATA_MODEL_PREFIX_DM))
				.map(item -> OmlUtil.findReference(frontWork, frontName, item)).toList();
		dataModelMetadatas.forEach(metadata -> {
			DataModelMetadata.Meta meta = metadata.getMeta();
			String path = meta.getPath();
			String fileName = meta.getFileName();
			String xml = metadata.getSource().getContent();
			Set<DataObject> dataObjects = DataModelUtil.findAllDistinctDataId(xml);
			String namespace = DataModelUtil.findNamespace(xml);
			// 新物质编码
			String code = meta.getCode();
			boolean isExist = false;
			for (OmlMetadata.Reference reference : references) {
				String existPath = reference.getDataModelMeta().getPath();
				String existFileName = reference.getDataModelMeta().getFileName();
				String existCode = reference.getCode();
				if (path.equals(existPath) && fileName.equals(existFileName)) {
					// 覆盖新编码与创建时间
					metadata.getMeta().setCode(existCode);
					metadata.getMeta().setCreateTime(reference.getCreateTime());
					FileUtil.writeString(metadata, Paths.get(basePath, existCode + Constants.SUFFIX_DM_INFO));
					OmlUtil.rename(frontWork, frontName, existCode, metadata.getMeta().getName());
					OmlUtil.updReferenceByDataIdsAndNamespace(frontWork, frontName, existCode,
							DataModelUtil.findAllDistinctDataId(xml), namespace);
					isExist = true;
					break;
				}
			}

			if (!isExist) {
				FileUtil.writeString(metadata, Paths.get(basePath, code + Constants.SUFFIX_DM_INFO));
				OmlMetadata.Reference reference = new OmlMetadata.Reference();
				reference.setCode(code);
				reference.setName(meta.getName());
				reference.setBelong(Constants.MODEL_CODE);
				reference.setOriginal(OriginalEnums.create.name());
				reference.setCreateTime(metadata.getMeta().getCreateTime());
				OmlMetadata.Reference.DataModelMeta dataModelMeta = reference.getDataModelMeta();
				dataModelMeta.setPath(path);
				dataModelMeta.setFileName(fileName);
				dataModelMeta.setNamespace(namespace);
				dataModelMeta.setDataIds(dataObjects);
				OmlUtil.add(frontWork, frontName, code, reference);
			}
		});
	}

	private static List<Path> findDmFiles(Path directoryPath) throws IOException {
		try (Stream<Path> paths = Files.walk(directoryPath)) {
			return paths.filter(Files::isRegularFile).filter(path -> path.toString().toLowerCase().endsWith(".dm"))
					.collect(Collectors.toList());
		}
	}

}
