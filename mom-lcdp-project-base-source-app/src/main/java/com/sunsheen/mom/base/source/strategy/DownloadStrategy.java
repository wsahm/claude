package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;

public interface DownloadStrategy {

	DownloadVo download(String id);

	default List<Reference> findChildren(ReferenceRepository referenceRepository, Resource parent) {
		List<Reference> references = referenceRepository.findByParent(parent);
		List<Reference> result = new ArrayList<>(references);
		for (Reference reference : references) {
			Resource resource = reference.getResource();
			resource.setBelong(parent.getCode());
			if (ResourceTypeEnums.scene.name().equals(resource.getResourceType().getCode())
					|| ResourceTypeEnums.page.name().equals(resource.getResourceType().getCode())
					|| ResourceTypeEnums.dataModel.name().equals(resource.getResourceType().getCode())
					|| ResourceTypeEnums.sceneUnit.name().equals(resource.getResourceType().getCode())
					|| ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())
					|| ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
				result.addAll(findChildren(referenceRepository, resource));
			}
		}
		return result;
	}

	default File createTemp(String tempPath, String code) {
		File tmpFile = Paths.get(tempPath, code).toFile();
		if (!tmpFile.exists()) {
			tmpFile.mkdirs();
		}
		return tmpFile;
	}

	default void cleanTmp(String tempPath) {
		File tmp = Paths.get(tempPath).toFile();
		try (ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor()) {
			scheduledExecutorService.schedule((() -> {
				FileUtil.clean(tmp);
			}), 60, TimeUnit.SECONDS);
		}
	}


}
