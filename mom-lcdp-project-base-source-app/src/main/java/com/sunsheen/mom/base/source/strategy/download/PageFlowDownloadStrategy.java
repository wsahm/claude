package com.sunsheen.mom.base.source.strategy.download;


import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;

import cn.hutool.core.util.ZipUtil;
import lombok.RequiredArgsConstructor;

@Service("download" + BaseSourceConstants.PAGE_FLOW_COMPONENT_BUCKET)
@RequiredArgsConstructor
public class PageFlowDownloadStrategy implements DownloadStrategy {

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
            if (resource.getResourceType().getCode().equals(ResourceTypeEnums.page.name()) && !resource.getCode().equals(parent.getCode())) {
                filePath = Paths.get(tmpFile.getPath(), resource.getCode(), resource.getFileName()).toFile();
            }
            if (resource.getBucket().equals(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue())
                    && !parent.getCode().equals(resource.getBelong()) && StrUtil.isNotBlank(resource.getBelong())) {
                filePath = Paths.get(tmpFile.getPath(), resource.getBelong(), resource.getFileName()).toFile();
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
