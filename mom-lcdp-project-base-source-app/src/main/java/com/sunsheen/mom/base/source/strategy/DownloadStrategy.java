package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface DownloadStrategy {
	Logger logger = LoggerFactory.getLogger(DownloadStrategy.class);

	DownloadVo download(String id);


    /**
     * 写场景单元
     */
    default File writeSceneUnit(String tmpPath, List<Resource> resources, Resource parent, StorageStrategy storageStrategy) {
        File tmpFile = createTemp(tmpPath, parent.getCode());
        for (Resource resource : resources) {
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            File filePath = Paths.get(tmpFile.getPath(), resource.getFileName()).toFile();
            // 如果是页面则放在page目录下
            if (resource.getResourceType().getCode().equals(ResourceTypeEnums.page.name())) {
                filePath = Paths.get(tmpFile.getPath(), "page", resource.getCode(), resource.getFileName()).toFile();
            }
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
            if (resource.getBucket().equals(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue())) {
                filePath = Paths.get(tmpFile.getPath(), "page", resource.getBelong(), resource.getFileName()).toFile();
            }
            // 如果是数据模型json则找到和父级数据模型放在同一个目录
            if (resource.getResourceType().getCode().equals(ResourceTypeEnums.data.name())) {
                filePath = Paths.get(tmpFile.getPath(), "model", resource.getBelong(), resource.getFileName()).toFile();
            }
            copyFile(file, filePath, resource);
        }
        return tmpFile;
    }

    default List<Reference> findChildren(ReferenceRepository referenceRepository, Resource parent, Map<String, Integer> idMap) {
        List<Reference> references = referenceRepository.findByParent(parent);
        references = references.stream().filter(item -> !idMap.containsKey(item.getResource().getId())).toList();
        List<Reference> result = new ArrayList<>(references);
        for (Reference reference : references) {
            idMap.put(reference.getResource().getId(), 1);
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
        // 如果有引用的
        List<Resource> refs =  references.stream().map(Reference::getResource).collect(Collectors.toList());
        refs.add(parent);
        List<String> refIds = refs.stream().flatMap(item -> {
            List<String> ids = new ArrayList<>();
            Object refPages = item.getAttachment("refPages");
            if (Objects.nonNull(refPages)) {
                List<String> pageCode = JSON.parseArray(refPages.toString(), String.class);
                ids.addAll(pageCode);
            }
            Object pageFlows = item.getAttachment("pageFlows");
            if (Objects.nonNull(pageFlows)) {
                List<String> refFlows = JSON.parseArray(pageFlows.toString(), String.class);
                ids.addAll(refFlows);
            }
            return ids.stream();
        }).toList();
        if (!refIds.isEmpty()) {
            List<Reference> ref = referenceRepository.findByResource_idIn(refIds);
            ref = ref.stream().filter(item -> !idMap.containsKey(item.getResource().getId())).toList();
            result.addAll(ref);
            for (Reference reference : ref) {
                idMap.put(reference.getResource().getId(), 1);
                Resource resource = reference.getResource();
                resource.setBelong(parent.getBelong());
                result.addAll(findChildren(referenceRepository, resource));
            }
        }
        return result;
    }
	default List<Reference> findChildren(ReferenceRepository referenceRepository, Resource parent) {
		return findChildren(referenceRepository, parent, new HashMap<>());
	}

    default List<Resource> findChildren(List<Reference> references, Resource parent) {
        List<Resource> result = new ArrayList<>();
        for (Reference reference : references) {
            if (Objects.isNull(reference.getParent()) || !reference.getParent().getId().equals(parent.getId())) {
                continue;
            }
            Resource resource = reference.getResource();
            resource.setBelong(parent.getCode());
            result.add(reference.getResource());
            if (ResourceTypeEnums.scene.name().equals(resource.getResourceType().getCode())
                    || ResourceTypeEnums.page.name().equals(resource.getResourceType().getCode())
                    || BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue().equals(resource.getBucket())
                    || ResourceTypeEnums.dataModel.name().equals(resource.getResourceType().getCode())
                    || ResourceTypeEnums.sceneUnit.name().equals(resource.getResourceType().getCode())
                    || ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())
                    || ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
                result.addAll(findChildren(references, resource));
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
