package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface DownloadStrategy {
	Logger logger = LoggerFactory.getLogger(DownloadStrategy.class);

	DownloadVo download(String id);

	default List<Reference> findChildren(ReferenceRepository referenceRepository, Resource parent) {
		List<Reference> references = referenceRepository.findByParent(parent);
		List<Reference> result = new ArrayList<>(references);
		for (Reference reference : references) {
			Resource resource = reference.getResource();
			resource.setBelong(parent.getCode());
			if (ResourceTypeEnums.scene.name().equals(resource.getResourceType().getCode())
					|| ResourceTypeEnums.page.name().equals(resource.getResourceType().getCode())
					|| BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue().equals(resource.getBucket())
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

	/**
	 * 复制文件
	 * @param src
	 * @param target
	 * @param resource
	 */
	default void copyFile(String src, String target, Resource resource) {
		copyFile(new File(src), new File(target), resource);
	}
	default void copyFile(String src, File target, Resource resource) {
		copyFile(new File(src), target, resource);
	}
	default void copyFile(File src, String target, Resource resource) {
		copyFile(src, new File(target), resource);
	}
	default void copyFile(File src, File target, Resource resource) {
		String content = FileUtil.readString(src);
		if (StrUtil.isEmpty(content)) {
            logger.error("{} 文件内容为空", src.getAbsolutePath());
			return;
		}
		JSONObject jsonObject = JSON.parseObject(content);
		// 修改版本
		jsonObject.getJSONObject("reference").put("baseResourceVersion", resource.getVersion());
		FileUtil.writeString(jsonObject, target);
	}


}
