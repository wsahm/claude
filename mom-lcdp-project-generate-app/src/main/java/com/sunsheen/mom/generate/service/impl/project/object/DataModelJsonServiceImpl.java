/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.ObjectUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataModelMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.service.DataModelJsonService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author wensong
 * @date 2025年4月22日
 */
@Slf4j
@Service
public class DataModelJsonServiceImpl implements DataModelJsonService {
	private final String rootPath;

	private final String backendPath;

	private final MaterialCodeStrategy materialCodeStrategy;

	private final RepositoryCodeService repositoryCodeService;

	public DataModelJsonServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
                                    @Qualifier(ProjectConstants.BACKEND_PATH) String backendPath,
                                    @Qualifier(ProjectConstants.DATA_MODEL_JSON) MaterialCodeStrategy materialCodeStrategy,
                                    RepositoryCodeService repositoryCodeService) {
		this.rootPath = rootPath;
		this.backendPath = backendPath;
		this.materialCodeStrategy = materialCodeStrategy;
		this.repositoryCodeService = repositoryCodeService;
	}

	@Override
	public Restful<?> find(String projectName) {
		OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
		List<String> dmCodes = OmlUtil.findChildren(omlMetadata.getReference(), Constants.MODEL_CODE).stream()
				.filter(item -> item.startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)).toList();
		List<ViewDto> data = dmCodes.stream().map(item -> {
			String name = OmlUtil.readOmlReferenceByCode(omlMetadata, item).getName();
			return new ViewDto(item, name);
		}).toList();
		return Restful.builder().data(data).count(data.size()).build();
	}

	@Override
	public Restful<?> get(String projectName, String code) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
				.toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此JSON不存在").data(code).build();
		}
		DataModelMetadata dataModelMetadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
		DataModelMetadata.Source source = dataModelMetadata.getSource();
		source.setOriginal(Optional.ofNullable(source.getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.builder().msg("JSON[" + code + "]读取成功").data(source).build();
	}

	@Override
	public Restful<?> upload(String projectName, String parentCode, MultipartFile file) {
		// 获取项目信息
		OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
		if (Objects.isNull(omlMetadata)) {
			return Restful.error("项目[" + projectName + "]不存在", null);
		}
		String code = materialCodeStrategy.getCode();
		// 获取上传文件的内容
		try {
			String content = new String(file.getBytes());
			// 构建一个json.info
			DataModelDto dataModelDto = new DataModelDto();
			dataModelDto.setCode(code);
			dataModelDto.setProjectName(projectName);
			dataModelDto.setName(file.getOriginalFilename());
			DataModelMetadata.Source source = new DataModelMetadata.Source();
			source.setOriginal(OriginalEnums.create.name());
			source.setContent(content);
			dataModelDto.setSource(source);
			// 保存到json.info
			DataModelMetadata dataModelMetadata = buildDataModelMetadata(dataModelDto, parentCode);
			dataModelMetadata.getSource().setContent(content);
			File saveFile = FileUtil.touch(
					Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
							.toFile());
			// 向.oml中写入该文件
			Reference ref = new Reference();
			ref.setName(dataModelDto.getName());
			ref.setCode(code);
			ref.setBelong(parentCode);
			ref.setOriginal(OriginalEnums.create.name());
			Reference.DataModelMeta meta = new Reference.DataModelMeta("src.main.resources", ObjectUtil.defaultIfBlank(dataModelDto.getFileName(), dataModelDto.getName()));
			ref.setDataModelMeta(meta);
			OmlUtil.add(rootPath, projectName, code, ref);
			// 保存到json.info文件
			FileUtil.writeString(dataModelMetadata, saveFile);
		}catch (Exception e) {
			return Restful.error("获取文件内容失败", null);
		}

		return Restful.ok("上传数据模型成功", code);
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
		BaseMetadata.Reference reference = new BaseMetadata.Reference();
		reference.setBelong(parentCode);
		DataModelMetadata.Source source = new DataModelMetadata.Source();
		source.setOriginal(OriginalEnums.create.name());
		DataModelMetadata dataModelMetadata = new DataModelMetadata();
		dataModelMetadata.setMeta(meta);
		dataModelMetadata.setSource(source);
		dataModelMetadata.setReference(reference);
		return dataModelMetadata;
	}

	@Override
	public Restful<?> update(DataModelDto dataModelDto) {
		String projectName = dataModelDto.getProjectName();
		String code = dataModelDto.getCode();
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
				.toFile();
		if (!file.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + code + "]此JSON不存在").data(code).build();
		}
		DataModelMetadata dataModelMetadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
		String newName = dataModelDto.getName();
		String oldName = dataModelMetadata.getMeta().getName();
		if (StrUtil.isNotEmpty(newName)) {
			dataModelMetadata.getMeta().setName(newName);
		}
		dataModelMetadata.getMeta().setUpdateTime(System.currentTimeMillis());
		dataModelMetadata.setSource(dataModelDto.getSource());
		FileUtil.writeString(dataModelMetadata, file);
		OmlUtil.rename(rootPath, projectName, code, oldName, newName);
		return Restful.builder().build();
	}

	@Override
	public Restful<?> delete(String projectName, String code) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
				.toFile();
		if (!file.exists()) {
			OmlUtil.delete(rootPath, projectName, code);
			return Restful.builder().msg("JSON[" + code + "]不存在").build();
		}
		FileUtil.del(file);
		OmlUtil.delete(rootPath, projectName, code);
		return Restful.builder().msg("JSON[" + code + "]删除成功").build();
	}

	@Override
	public Restful<?> deleteByParentCode(String projectName, String parentCode) {
		List<String> references = OmlUtil.findChildren(rootPath, projectName, parentCode);
		// 只处理是json的
		references = references.stream().filter(item -> item.startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)).toList();
		for (String reference : references) {
			// 删除对应的info
			FileUtil.del(Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_MODEL, reference + Constants.SUFFIX_DM_JSON_INFO).toFile());
			// 在oml中删除
			OmlUtil.delete(rootPath, projectName, reference);
		}
		return Restful.builder().msg("JSON[" + parentCode + "]删除成功").build();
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
			fileName = dataModelMetadata.getMeta().getCode() + ".json";
		}

		return Paths.get(backendPath, actualProjectName, path, fileName).toFile();
	}

}
