/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.ObjectUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataModelJsonMetadata;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.vo.RepeatBaseResourceVo;
import com.sunsheen.mom.generate.service.DataModelJsonService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.*;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;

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

	private final BaseSourceApi baseSourceApi;

	public DataModelJsonServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
                                    @Qualifier(ProjectConstants.BACKEND_PATH) String backendPath,
                                    @Qualifier(ProjectConstants.DATA_MODEL_JSON) MaterialCodeStrategy materialCodeStrategy,
                                    RepositoryCodeService repositoryCodeService, BaseSourceApi baseSourceApi) {
		this.rootPath = rootPath;
		this.backendPath = backendPath;
		this.materialCodeStrategy = materialCodeStrategy;
		this.repositoryCodeService = repositoryCodeService;
        this.baseSourceApi = baseSourceApi;
    }

	@Override
	public Restful<?> find(String projectName) {
		OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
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
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
						StringFactory.getProjectFrontName(projectName), ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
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
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 获取项目信息
		OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
		if (Objects.isNull(omlMetadata)) {
			return Restful.error("项目[" + projectName + "]不存在", null);
		}
		String code = materialCodeStrategy.getCode();
		// 判断parentCode下该json文件是否存在
		Reference findReference = OmlUtil.findReferenceByParentCodeAndFileName(omlMetadata.getReference(), parentCode, file.getOriginalFilename());
		// 存在则code改为之前的
		if (Objects.nonNull(findReference)) {
			code = findReference.getCode();
		}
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
			DataModelJsonMetadata dataModelMetadata = buildDataModelMetadata(dataModelDto, parentCode);
			dataModelMetadata.getSource().setContent(content);
			File saveFile = FileUtil.touch(
					Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
							.toFile());
			// 保存到json.info文件
			FileUtil.writeString(dataModelMetadata, saveFile);
			// 如果存在则直接结束
			if (Objects.nonNull(findReference)) {
				return Restful.ok("上传数据模型成功", code);
			}
			// 不存在则向.oml中写入该文件
			Reference ref = new Reference();
			ref.setName(dataModelDto.getName());
			ref.setCode(code);
			ref.setBelong(parentCode);
			ref.setOriginal(OriginalEnums.create.name());
			Reference.DataModelMeta meta = new Reference.DataModelMeta("src.main.resources", ObjectUtil.defaultIfBlank(dataModelDto.getFileName(), dataModelDto.getName()));
			ref.setDataModelMeta(meta);
			OmlUtil.add(frontWork, frontName, code, ref);

		}catch (Exception e) {
			return Restful.error("获取文件内容失败", null);
		}

		return Restful.ok("上传数据模型成功", code);
	}

	@Override
	public Restful<?> search(String projectName, String keyword) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		Map<String, Reference> referenceMap = OmlUtil.readOml(frontWork, frontName).getReference();
		List<Reference> list = referenceMap.values().stream().filter(item -> {
			if (!item.getCode().startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)) {
				return false;
			}
			return item.getName().contains(keyword) || item.getCode().contains(keyword);
		}).toList();
		return Restful.okWithData(list);
	}

	@Override
	public Restful<?> getByDmCode(String projectName, String dmCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		Map<String, Reference> referenceMap = OmlUtil.readOml(frontWork, frontName).getReference();
		List<Reference> list = referenceMap.values().stream().filter(item -> {
			if (!item.getCode().startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)) {
				return false;
			}
			return item.getBelong().equals(dmCode);
		}).toList();
		return Restful.okWithData(list);
	}

	@Override
	public Restful uploadToResource(String projectName, String code) {
		// 校验数据模型结构是否存在
		String infoPath = PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, code);
		if (!FileUtil.exist(infoPath)) {
			return Restful.error("数据模型结构[" + code + "]不存在");
		}
		DataModelJsonMetadata metadata = FileUtil.readJsonToBean(new File(infoPath), DataModelJsonMetadata.class);
		metadata.getReference().setBelong("");
		// 组装模型信息
		File tmpFile = FileUtil.mkdir(PathFactory.getProjectTmpPath(rootPath, projectName, code));
		try {
			FileUtil.writeString(metadata, tmpFile.getAbsolutePath() + File.separator + code + Constants.SUFFIX_DM_JSON_INFO);
			File zip = ZipUtil.zip(tmpFile);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType("data");
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(metadata.getMeta().getName());
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() == Restful.CODE_OK) {
				return Restful.ok("上传成功");
			}
			throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
		} finally {
			// 清空tmp目录
			FileUtil.clean(tmpFile.getAbsolutePath());
		}
	}

	@Override
	public Restful<?> listBaseSource() {
		Restful<?> body = baseSourceApi.findAllData().getBody();
		if (!body.isSuccess()) {
			return Restful.error(body.getMsg());
		}
		return Restful.okWithData(body.getData());
	}

	@Override
	public Restful<?> downloadBaseSource(String projectName, String dataModelJsonId, String parentCode) {
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		// 下载数据模型
		Resource resource = baseSourceApi.downloadFile(dataModelJsonId);
		if (Objects.isNull(resource) || !resource.exists()) {
			return Restful.error("基础资源[" + dataModelJsonId + "]不存在", null);
		}
		// 生成新的模型代码
		String code = materialCodeStrategy.getCode();
		// 临时存放路径
		String tmpPath = PathFactory.getProjectTmpPath(rootPath, projectName, code);
		File tmpFile = FileUtil.mkdir(tmpPath);
		// 记录引用关系
		List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
		RepeatBaseResourceVo resourceVo = new RepeatBaseResourceVo();
		try {
			// 解压到临时路径中
			ZipUtil.unzip(resource.getInputStream(), tmpFile, StandardCharsets.UTF_8);

			for (File file : FileUtil.ls(tmpFile)) {
				if (file.isDirectory() || !file.getName().startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)) {
					continue;
				}
				DataModelJsonMetadata metadata = FileUtil.readJsonToBean(file, DataModelJsonMetadata.class);
				// 设置引用关系
				ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
						.refCode(code)
						.resourceCode(metadata.getMeta().getCode())
						.resourceVersion(metadata.getReference().getBaseResourceVersion()).build();
				refItems.add(refItem);
				// 复制
				metadata.getMeta().setCode(code);
				OmlUtil.add(workPath, frontName, code, metadata.getMeta().getName(), parentCode);
				FileUtil.writeString(metadata, PathFactory.getProjectDataModelJsonInfoPath(rootPath, projectName, code));
			}
		}catch (Exception e) {
			log.error("下载基础资源[{}]失败", dataModelJsonId, e);
			return Restful.error("下载基础资源[" + dataModelJsonId + "]失败", null);
		} finally {
			FileUtil.del(tmpFile.getParent());
		}

		// 增加工程引用该数据模型的记录
		try{
			baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
		}catch (Exception e) {
			log.error("增加工程引用[{}]页面的记录失败", dataModelJsonId, e);
		}
		return Restful.ok("下载成功", resourceVo);
	}

	/**
	 * @param dataModelDto
	 * @param parentCode
	 * @return
	 */
	private DataModelJsonMetadata buildDataModelMetadata(DataModelDto dataModelDto, String parentCode) {
		DataModelJsonMetadata.Meta meta = BeanUtil.copyProperties(dataModelDto, DataModelJsonMetadata.Meta.class);
		long dateTime = System.currentTimeMillis();
		meta.setVersion("1.0");
		String frontWork = PathFactory.getProjectWorkPath(rootPath, dataModelDto.getProjectName());
		String frontName = StringFactory.getProjectFrontName(dataModelDto.getProjectName());
		if (!OmlUtil.exist(frontWork, frontName, dataModelDto.getCode())) {
			meta.setCreateTime(dateTime);
		}
		meta.setUpdateTime(dateTime);
		DataModelJsonMetadata.Reference reference = new DataModelJsonMetadata.Reference();
		reference.setBelong(parentCode);
		DataModelJsonMetadata.Source source = new DataModelJsonMetadata.Source();
		source.setOriginal(OriginalEnums.create.name());
		DataModelJsonMetadata dataModelMetadata = new DataModelJsonMetadata();
		dataModelMetadata.setMeta(meta);
		dataModelMetadata.setSource(source);
		dataModelMetadata.setReference(reference);
		return dataModelMetadata;
	}

	@Override
	public Restful<?> update(DataModelDto dataModelDto) {
		String projectName = dataModelDto.getProjectName();
		String code = dataModelDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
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
		OmlUtil.rename(frontWork, frontName, code, oldName, newName);
		return Restful.builder().build();
	}

	@Override
	public Restful<?> delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, code + Constants.SUFFIX_DM_JSON_INFO)
				.toFile();
		if (!file.exists()) {
			OmlUtil.delete(frontWork, frontName, code);
			return Restful.builder().msg("JSON[" + code + "]不存在").build();
		}
		DataModelJsonMetadata metadata = FileUtil.readJsonToBean(file, DataModelJsonMetadata.class);
		FileUtil.del(file);
		List<String> codes = OmlUtil.delete(frontWork, frontName, code);
		// 如果删除的数据模型结构中的引用版本不为空代表该数据模型结构是下载基础资源库中的，需要删除引用关系
		if (StrUtil.isNotBlank(metadata.getReference().getBaseResourceVersion())) {
			baseSourceApi.deleteProjectReferenceRecord(projectName, codes);
		}
		return Restful.builder().msg("JSON[" + code + "]删除成功").build();
	}

	@Override
	public Restful<?> deleteByParentCode(String projectName, String parentCode) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		List<String> references = OmlUtil.findChildren(frontWork, frontName, parentCode);
		// 只处理是json的
		references = references.stream().filter(item -> item.startsWith(Constants.DATA_MODEL_JSON_PREFIX_DM)).toList();
		for (String reference : references) {
			// 删除对应的info
			FileUtil.del(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_MODEL, reference + Constants.SUFFIX_DM_JSON_INFO).toFile());
			// 在oml中删除
			OmlUtil.delete(frontWork, frontName, reference);
		}
		return Restful.builder().msg("JSON[" + parentCode + "]删除成功").build();
	}

}
