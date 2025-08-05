package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DownloadException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BaseCompMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.UpdCodeVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.PageComponentService;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;

@Slf4j
@Service
public class PageComponentServiceImpl implements PageComponentService {

	private final BaseSourceApi baseSourceApi;
	private final GlobalProperties globalProperties;
	private final String rootPath;
	private final MaterialCodeStrategy materialCodeStrategy;

	public PageComponentServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath, BaseSourceApi baseSourceApi,
			GlobalProperties globalProperties,
			@Qualifier(ProjectConstants.PAGE_FLOW) MaterialCodeStrategy materialCodeStrategy) {
		this.globalProperties = globalProperties;
		this.baseSourceApi = baseSourceApi;
		this.rootPath = rootPath;
		this.materialCodeStrategy = materialCodeStrategy;

	}

	@Override
	public Restful upload(PageComponentDto pageComponentDto) {
		String projectName = pageComponentDto.getProjectName();
		String code = pageComponentDto.getCode();
		String name = pageComponentDto.getName();

		File temp = FileUtil.mkdir(Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, code).toFile());
		try {
			// 压缩
			File zip = zipFile(temp, pageComponentDto);
			ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
			resourceUploadDto.setType(pageComponentDto.getType());
			resourceUploadDto.setFile(zip);
			resourceUploadDto.setName(name);
			ResponseEntity<Restful<?>> baseSourceResponseResponse = baseSourceApi.uploadNoApprove(resourceUploadDto);
			Restful<?> baseSourceResponse = baseSourceResponseResponse.getBody();
			if (baseSourceResponse.getCode() == Restful.CODE_OK) {
				return Restful.builder().msg("上传成功").build();
			} else {
				throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSONUtil.toJsonStr(baseSourceResponse) + "]");
			}
		} catch (Exception e) {
			throw new UploadException("上传失败" + e.getMessage(), e);
		} finally {
			// 清空tmp目录
			FileUtil.clean(temp.getParentFile());
		}

	}

	private File zipFile(File temp, PageComponentDto pageComponentDto) {
		String projectName = pageComponentDto.getProjectName();
		String pageCode = pageComponentDto.getPageCode();
		String code = pageComponentDto.getCode();
		List<PageComponentsMetadata.Script> pageFlows = pageComponentDto.getComponent().getScripts();
		
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		// 判断页面是否存在
		if (Objects.isNull(metadata.getReference().get(pageCode))) {
			throw new UploadException("页面[" + pageCode + "]不存在");
		}
		String sceneUnitCode = metadata.getReference().get(pageCode).getBelong();

		String sceneUnitPath = PathFactory.getProjectSceneUnitPath(rootPath, projectName, sceneUnitCode);
		Path component = Paths.get(temp.getAbsolutePath(), code + Constants.SUFFIX_PCOM_INFO);
		PageCombineComponentMetadata pageCombineComponentMetadata = transform(pageComponentDto);
		
		// 将构件内容写入文件
		FileUtil.writeString(pageCombineComponentMetadata, component);
		// 复制页面逻辑流文件
		for (PageComponentsMetadata.Script script : pageFlows) {
			String pageFlow = script.getPath();
			File file = Paths.get(sceneUnitPath, pageCode, pageFlow + Constants.SUFFIX_PFLO_INFO).toFile();
			if (file.exists()) {
				FileUtil.copy(file.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
				Path copyFile = Paths.get(temp.getAbsolutePath(), pageFlow + Constants.SUFFIX_PFLO_INFO);
				PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(copyFile, PageFlowMetadata.class);
				pageFlowMetadata.getReference().setBelong(code);
				FileUtil.writeString(pageFlowMetadata, copyFile);
			}
		}
		// 处理实现上传的组件图片
		String storePath = globalProperties.getFileServer().getStorePath(ProjectConstants.ICON_UPLOAD);
		Path img = Paths.get(storePath, pageComponentDto.getImg());
		FileUtil.move(img, temp.toPath(), true);
		// 压缩
		File zip = ZipUtil.zip(temp);
		return zip;
	}

	/**
	 * @return
	 */
	private PageCombineComponentMetadata transform(PageComponentDto pageComponentDto) {
		PageCombineComponentMetadata pageCombineComponentMetadata = new PageCombineComponentMetadata();
		// 组装元数据
		BaseCompMetadata.Meta meta = new BaseCompMetadata.Meta();
		meta.setCode(pageComponentDto.getCode());
		meta.setName(pageComponentDto.getName());
		meta.setIcon(pageComponentDto.getImg());
		long now = System.currentTimeMillis();
		meta.setCreateTime(now);
		meta.setUpdateTime(now);
		// 组装关系
		BaseMetadata.Reference reference = new BaseMetadata.Reference();
		reference.setBelong("");
		// 组装资源
		PageCombineComponentMetadata.Source source = new PageCombineComponentMetadata.Source();
		source.setPageComponentsMetadata(pageComponentDto.getComponent());
		pageCombineComponentMetadata.setMeta(meta);
		pageCombineComponentMetadata.setReference(reference);
		pageCombineComponentMetadata.setSource(source);
		return pageCombineComponentMetadata;
	}

	@Override
	public Restful find() {
		ResponseEntity<Restful<List<PageComponentVo>>> response = baseSourceApi.findPageComponent();
		Restful<List<PageComponentVo>> componentDto = response.getBody();
		return componentDto;
	}

	@Override
	public Restful download(String projectName, String pageCode, String id, Map<String, Object> replaceParams) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(pageCode).getBelong();
		File tmpZip = null;
		try {
			Resource resource = baseSourceApi.downloadFile(id);
			if (resource != null && resource.exists()) {
				try (InputStream inputStream = resource.getInputStream()) {
					String fileName = resource.getFilename();
					tmpZip = Paths.get(frontWork, frontName, ProjectConstants.TMP_DIR, fileName).toFile();
					FileUtil.writeFromStream(inputStream, tmpZip);
				} catch (IOException e) {
					throw new DownloadException("从基础资源库下载业务组件失败", e);
				}
			} else {
				throw new DownloadException("从基础资源库下载业务组件失败,下载内容为null");
			}
			File unzipFile = ZipUtil.unzip(tmpZip);
			String pageComponentTemp = unzipFile.getAbsolutePath();
			File[] files = FileUtil.ls(pageComponentTemp);
			List<UpdCodeVo> pageFlows = new ArrayList<>();
			// 记录引用关系
			List<ProjectReferenceRecordDto.RefItem> refItems = new ArrayList<>();
			for (File file : files) {
				String fileName = file.getName();
				if (fileName.endsWith(Constants.SUFFIX_PFLO_INFO)) {
					// 获取文件内的物质编码
					PageFlowMetadata pageFlowMetadata = updateInfo(file, sceneUnitCode, replaceParams);
					String flCode = pageFlowMetadata.getMeta().getCode();
					String flName = pageFlowMetadata.getMeta().getName();
					// 将逻辑流加入OML
					OmlUtil.add(frontWork, frontName, flCode, flName, pageCode);
					Path flFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,
							pageCode, flCode + Constants.SUFFIX_PFLO_INFO);
					FileUtil.writeString(pageFlowMetadata, flFile);
					UpdCodeVo updCodeVo = new UpdCodeVo();
					updCodeVo.setNewCode(flCode);
					updCodeVo.setOldCode(fileName.replace(Constants.SUFFIX_PFLO_INFO, ""));
					pageFlows.add(updCodeVo);
				}
			}
			Path page = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode, pageCode,
					pageCode + Constants.SUFFIX_PAGE_INFO);
			// 组装页面文件中的构建信息
			List<String> newFlowCode = pageFlows.stream().map(UpdCodeVo::getNewCode).toList();
			buildPageComponent(page, pageComponentTemp, unzipFile.getName(), newFlowCode, refItems, pageCode);

			// 增加工程引用该页面组合组件的记录
			try{
				baseSourceApi.insertProjectReferenceRecord(new ProjectReferenceRecordDto(projectName, refItems));
			}catch (Exception e) {
				log.error("增加工程引用[{}]组合组件的记录失败", id, e);
			}
			return Restful.builder().msg("下载成功").data(pageFlows).build();
		} catch (Exception e) {
			throw new DownloadException("导入页面构件中的页面逻辑流失败", e);
		} finally {
			// 清空tmp目录
			FileUtil.clean(tmpZip.getParentFile());
		}
	}

	private PageFlowMetadata updateInfo(File file, String sceneUnitCode, Map<String, Object> replaceParams) {
		// 获取新的物质编码
		String newCode = materialCodeStrategy.getCode();
		String funName = newCode.replace(".", "_");
		String content = FileUtil.readString(file);
		PageFlowMetadata oldPageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
		content = content.replace(oldPageFlowMetadata.getMeta().getCode(), newCode);
		String oldFunName = oldPageFlowMetadata.getMeta().getCode().replace(".", "_");
		content = content.replace(oldFunName, funName);;
		for (String key : replaceParams.keySet()) {
			content = content.replace("${" + key + "}", replaceParams.get(key).toString());
		}

		PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
		pageFlowMetadata.getMeta().setCode(newCode);
		// 修改业务逻辑流的belong
		pageFlowMetadata.getReference().setBelong(sceneUnitCode);
		return pageFlowMetadata;
	}

	/**
	 * 组装页面文件中的构建信息
	 */
	private void buildPageComponent(Path pagePath, String pageComponentTemp, String pageComponentCode,
									List<String> pageFlows, List<ProjectReferenceRecordDto.RefItem> refItems, String pageCode) {
        Path pageComponentFile = Paths.get(pageComponentTemp, pageComponentCode + Constants.SUFFIX_PCOM_INFO);
        PageCombineComponentMetadata component = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
        //将下载的页面逻辑流加入到页面的引用关系里
        PageMetadata pageMetadata = FileUtil.readJsonToBean(pagePath, PageMetadata.class);
		for (String pageFlow : pageFlows) {
			PageMetadata.Script script = new PageMetadata.Script();
			script.setPath(pageFlow);
			script.setFunctionName(pageFlow.replace(".", "_"));
			if (pageMetadata.getSource().getScripts() == null) {
				pageMetadata.getSource().setScripts(new ArrayList<>());
			}
			pageMetadata.getSource().getScripts().add(script);
		}
		// 页面相关的内容由前端写
		/*// 设置页面的内容
		if (pageMetadata.getSource().getPage() == null) {
			pageMetadata.getSource().setPage(new ArrayList<>());
		}
		pageMetadata.getSource().getPage().addAll(component.getSource().getPageComponentsMetadata().getPage());
		// 设置types
		if (pageMetadata.getSource().getTypes() == null) {
			pageMetadata.getSource().setTypes(new ArrayList<>());
		}
		component.getSource().getPageComponentsMetadata().getPage().forEach(page -> {
			String componentType = page.getOrDefault("componentType", "").toString();
			PageMetadata.Type pageType = pageMetadata.getSource().getTypes().stream().filter(type -> type.getType().equals(componentType)).findFirst().orElseGet(() -> {
				PageMetadata.Type type = new PageMetadata.Type(componentType, new ArrayList<>());
				pageMetadata.getSource().getTypes().add(type);
				return type;
			});
			Object props = page.get("props");
			if (Objects.nonNull(props) && props instanceof Map) {
				String id = ((Map<?, ?>)props).get("id").toString();
				pageType.getKeys().add(id);
			}
		});*/
        //回写页面文件内容
        FileUtil.writeString(pageMetadata, pagePath);
		// 这里记录的是页面使用了该构件
		ProjectReferenceRecordDto.RefItem refItem = ProjectReferenceRecordDto.RefItem.builder()
				.refCode(pageCode)
				.resourceCode(component.getMeta().getCode())
				.resourceVersion(component.getReference().getBaseResourceVersion()).build();
		refItems.add(refItem);
	}

	private String getDomainCode(PageComponentDto pageComponentDto, String sceneCode) {
		String domainCode = pageComponentDto.getDomainCode();
		if (StrUtil.isEmpty(domainCode)) {
			String frontWork = PathFactory.getProjectWorkPath(rootPath, pageComponentDto.getProjectName());
			String frontName = StringFactory.getProjectFrontName(pageComponentDto.getProjectName());
			domainCode = OmlUtil.getDomain(frontWork, frontName, sceneCode);
		}
		return domainCode;
	}

}
