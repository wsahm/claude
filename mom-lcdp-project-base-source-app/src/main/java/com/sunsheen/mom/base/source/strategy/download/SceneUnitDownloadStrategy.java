package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import lombok.RequiredArgsConstructor;

/**
 * @author wanfulin
 * @date 2024.7.30
 */
@Service("download" + BaseSourceConstants.SCENE_UNIT_BUCKET)
@RequiredArgsConstructor
public class SceneUnitDownloadStrategy implements DownloadStrategy {

	private final ResourceRepository resourceRepository;

	private final ReferenceRepository referenceRepository;

	private final BaseSourceProperties baseSourceProperties;

	public final StorageStrategy storageStrategy;

	@Override
	public DownloadVo download(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return null;
		}
		Resource sceneUnit = optional.get();
		String sceneUnitCode = sceneUnit.getCode();
		List<Resource> data = new ArrayList<>(findChildren(referenceRepository, sceneUnit).stream().map(Reference::getResource).toList());

		// 创建临时目录
		File tmpFile = createTemp(baseSourceProperties.getTmpPath(), sceneUnitCode);
		writeSelf(tmpFile.getAbsolutePath(), sceneUnit);
		writeDomain(tmpFile.getAbsolutePath(), sceneUnit);

		for (Resource resource : data) {
			String resourceCode = resource.getResourceType().getCode();
			if (ResourceTypeEnums.page.name().equals(resourceCode) || ResourceTypeEnums.pageFlow.name().equals(resourceCode)) {
				File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
				File filePath = Paths.get(tmpFile.getPath(), sceneUnitCode, resource.getFileName()).toFile();
				FileUtil.writeFromStream(FileUtil.getInputStream(file), filePath);
			} else if (ObjectTypeEnums.data.name().equals(resourceCode) || ObjectTypeEnums.service.name().equals(resourceCode) || ObjectTypeEnums.role.name().equals(resourceCode)) {
				File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
				File filePath = Paths.get(tmpFile.getPath(), Constants.MODEL_DIR, resource.getFileName()).toFile();
				FileUtil.writeFromStream(FileUtil.getInputStream(file), filePath);
			}
		}

		File zipFile = ZipUtil.zip(tmpFile.getAbsolutePath(), Paths.get(baseSourceProperties.getTmpPath(), sceneUnitCode + ".hpk").toString());
		FileClearTask.path.push(baseSourceProperties.getTmpPath());
		return new DownloadVo(zipFile.getName(), zipFile);
	}

	private void writeSelf(String tmpPath, Resource resource) {
		File sceneInfo = Paths.get(tmpPath, resource.getCode(), resource.getFileName()).toFile();
		File sceneFile = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
		FileUtil.writeFromStream(FileUtil.getInputStream(sceneFile), sceneInfo);
	}

	private void writeDomain(String tmpPath, Resource resource) {
		//处理场景的父级(域和子域)
		List<Reference> reference = referenceRepository.findByResource(resource);
		if (CollUtil.isNotEmpty(reference)) {
			Resource domain = reference.getFirst().getParent();
			Path domainInfo = Paths.get(tmpPath, Constants.DOMAIN_FILENAME);
			File domainFile = storageStrategy.getFile(domain.getBucket(), domain.getCode(), domain.getVersion(), domain.getFileName());
			String domainStr = IoUtil.read(FileUtil.getInputStream(domainFile), CharsetUtil.CHARSET_UTF_8);
			DomainMetadata domainMetadata = JSON.parseObject(domainStr, DomainMetadata.class);
			Map<String, DomainMetadata> map = new HashMap<>();
			map.put(domain.getCode(), domainMetadata);
			FileUtil.writeString(map, domainInfo);
		}
	}


}
