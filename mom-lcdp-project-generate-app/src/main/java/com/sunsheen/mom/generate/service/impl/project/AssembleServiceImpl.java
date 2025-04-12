package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.assemble.AssembleDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.AssembleService;

@Service
public class AssembleServiceImpl implements AssembleService {

	private final GlobalProperties globalProperties;

	private final String rootPath;
	private final BaseSourceApi baseSourceApi;

	public AssembleServiceImpl(GlobalProperties globalProperties,BaseSourceApi baseSourceApi) {
		this.globalProperties = globalProperties;
		this.baseSourceApi = baseSourceApi;
		this.rootPath = this.globalProperties.getProject().getRootPath();
	}

	@Override
	public Restful<?> upload(AssembleDto assembleDto) {
		String projectName = assembleDto.getProjectName();
		MultipartFile file = assembleDto.getFile();
		String fileName = file.getOriginalFilename();
		File projectFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_ASSEMBLE).toFile();
		if (!projectFile.exists()) {
			projectFile.mkdirs();
		}
		File pmlFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
		String str = FileUtil.readString(pmlFile, StandardCharsets.UTF_8);
		List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
		list = list.stream().filter(v -> v.getName().equals(fileName)).toList();
		String code = StrUtil.getPrimaryKey();
		if (list.isEmpty()) {
			List<ViewDto> tList = JSON.parseObject(str, new TypeReference<>() {});
			tList.add(new ViewDto(code, fileName));
			FileUtil.writeString(tList, pmlFile.getPath());
		} else {
			code = list.getFirst().getCode();
		}
		File tmpFile = FileUtil.touch(Paths.get(projectFile.getAbsolutePath(), code).toFile());
		try {
			file.transferTo(tmpFile);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return Restful.builder().msg("保存成功").build();
	}

	@Override
	public Restful<List<String>> listFileName(String projectName) {
		File pmlFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
		String str = FileUtil.readString(pmlFile, StandardCharsets.UTF_8);
		List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
		List<String> data = list.stream().map(ViewDto::getName).toList();
		return Restful.<List<String>>builder().data(data).build();
	}

	@Override
	public Restful<String> find(String projectName, String fileName) {
		File pmlFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
		String str = FileUtil.readString(pmlFile, StandardCharsets.UTF_8);
		List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
		list = list.stream().filter(v -> v.getName().equals(fileName)).toList();
		if (list.isEmpty()) {
			return Restful.error("该文件不存在", null);
		}
		String code = list.getFirst().getCode();
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_ASSEMBLE, code).toFile();
		if (file.exists() && file.isFile()) {
			String data = FileUtil.readString(file, StandardCharsets.UTF_8);
			return Restful.<String>builder().data(data).build();
		}
		return Restful.error("该文件不存在", null);
	}

	@Override
	public Restful<?> delete(String projectName, String fileName) {
		File pmlFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
		String str = FileUtil.readString(pmlFile, StandardCharsets.UTF_8);
		List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
		list = list.stream().filter(v -> v.getName().equals(fileName)).toList();
		if (list.isEmpty()) {
			return Restful.error("该文件不存在", null);
		}
		String code = list.getFirst().getCode();

		File projectFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_ASSEMBLE).toFile();
		File file = Paths.get(projectFile.getAbsolutePath(), code).toFile();
		if (file.exists()) {
			FileUtil.del(file);
		}
		list = JSON.parseObject(str, new TypeReference<>() {});
		list = list.stream().filter(v -> !v.getName().equals(fileName)).toList();
		FileUtil.writeString(list, pmlFile.getPath());
		return Restful.ok("删除成功");
	}

	@Override
	public Restful<?> add(String projectName, String name) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
		if (!file.exists()) {
			FileUtil.touch(file);
			List<ViewDto> list = new ArrayList<>();
			String jsonString = JSON.toJSONString(list);
			FileUtil.writeString(jsonString, file.getPath());
		}
		Boolean flag = add(projectName, file, name);
		return flag? Restful.ok("添加成功") : Restful.error("已有相同文件名", null);
	}

	@Override
	public Restful<?> saveToBaseSource(String filename, String code,String projectName) {
		File pmlFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PML_RELATIVE_PATH).toFile();
		String str = FileUtil.readString(pmlFile, StandardCharsets.UTF_8);
		List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
		list = list.stream().filter(v -> v.getName().equals(filename)).toList();
		if (list.isEmpty()) {
			return Restful.error("该文件不存在", null);
		}
		String filecode = list.getFirst().getCode();
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_ASSEMBLE, filecode).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + filename + "]此服务装配不存在").data(code).build();
		}
		ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
		resourceUploadDto.setType("ServiceFont");
		resourceUploadDto.setFile(file);
		resourceUploadDto.setName(filename);
		ResponseEntity<Restful> baseSourceResponseResponse = baseSourceApi.uploadResource(resourceUploadDto);
		Restful baseSourceResponse = baseSourceResponseResponse.getBody();
		if (baseSourceResponse != null && baseSourceResponse.getCode() == Restful.CODE_OK) {
			return Restful.builder().msg("上传成功").build();
		} else {
			throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSON.toJSONString(baseSourceResponse) + "]");
		}
	}

	private Boolean add(String projectName, File file, String name) {
		String str = FileUtil.readString(file, StandardCharsets.UTF_8);
		List<ViewDto> list = JSON.parseObject(str, new TypeReference<>() {});
		if (list.stream().anyMatch(v -> name.equals(v.getName()))) {return false;}
		String code = StrUtil.getPrimaryKey();
		list.add(new ViewDto(code, name));
		FileUtil.writeString(list, file.getPath());
		FileUtil.touch(Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_ASSEMBLE, code).toFile());
		return true;
	}
}
