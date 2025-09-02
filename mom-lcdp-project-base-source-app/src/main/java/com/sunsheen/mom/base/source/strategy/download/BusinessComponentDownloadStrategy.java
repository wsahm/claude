package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;

import cn.hutool.core.util.ZipUtil;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@RequiredArgsConstructor
@Service("download" + BaseSourceConstants.BUSINESS_COMPONENT_BUCKET)
public class BusinessComponentDownloadStrategy implements DownloadStrategy {


	private final ResourceRepository resourceRepository;

	private final ReferenceRepository referenceRepository;

	private final BaseSourceProperties baseSourceProperties;

	public final StorageStrategy storageStrategy;

	@Override
	public DownloadVo download(String id) {
		Resource parent = resourceRepository.findById(id).get();
		List<Reference> references = findChildren(referenceRepository, parent);
		List<Resource> resources = new ArrayList<>(references.stream().map(Reference::getResource).toList());
		resources.add(parent);
		//创建临时目录
		File tmpFile = createTemp(baseSourceProperties.getTmpPath(), parent.getCode());
		for (Resource resource : resources) {
			File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
			File filePath = Paths.get(tmpFile.getPath(), resource.getFileName()).toFile();
			// 如果是服务装配放在sa目录下
			if (resource.getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())) {
				filePath = Paths.get(tmpFile.getPath(), "sa", resource.getCode(), resource.getFileName()).toFile();
			}
			// 如果是作业流则放在pm
			if (resource.getResourceType().getCode().equals(ResourceTypeEnums.pm.name())) {
				filePath = Paths.get(tmpFile.getPath(), "pm", resource.getFileName()).toFile();
			}
			// 如果是数据模型则放在model目录下
			if (resource.getResourceType().getCode().equals(ResourceTypeEnums.dataModel.name())) {
				filePath = Paths.get(tmpFile.getPath(), "model", resource.getCode(), resource.getFileName()).toFile();
			}
			// 如果是页面逻辑流则找到和父级页面放在同一个目录
			if (resource.getBucket().equals(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue()) && resource.getBelong().equals(parent.getCode())) {
				filePath = Paths.get(tmpFile.getPath(), "pf", resource.getFileName()).toFile();
			}
            if (resource.getBucket().equals(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue()) && !resource.getBelong().equals(parent.getCode())) {
                filePath = Paths.get(tmpFile.getPath(), "page", resource.getBelong(), resource.getFileName()).toFile();
            }
            if (resource.getResourceType().getCode().equals(ResourceTypeEnums.page.name())) {
                filePath = Paths.get(tmpFile.getPath(), "page", resource.getCode(), resource.getFileName()).toFile();
            }
			// 如果是数据模型json则找到和父级数据模型放在同一个目录
			if (resource.getResourceType().getCode().equals(ResourceTypeEnums.data.name())) {
				filePath = Paths.get(tmpFile.getPath(), "model", resource.getBelong(), resource.getFileName()).toFile();
			}
			copyFile(file, filePath, resource);
		}
		String zipFile = Paths.get(baseSourceProperties.getTmpPath(), parent.getCode() + ".hpk").toString();
		File file = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
		DownloadVo downloadVo = new DownloadVo();
		downloadVo.setFileName(file.getName());
		downloadVo.setFile(file);
		FileClearTask.path.push(baseSourceProperties.getTmpPath());
		return downloadVo;
	}

}
