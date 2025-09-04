/**
 *
 */
package com.sunsheen.mom.base.source.listener;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.repository.IndustryRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.common.utils.StreamUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ReferenceService;
import com.sunsheen.mom.base.source.service.ResourceTypeService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import lombok.RequiredArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年2月29日
 */
@Configuration
@RequiredArgsConstructor
public class PostStartupListener implements ApplicationListener<ApplicationReadyEvent> {

	private final BaseSourceProperties baseSourceProperties;

	private final ResourceTypeService resourceTypeService;

	private final ResourceRepository resourceRepository;

	private final ReferenceService referenceService;

	private final StorageStrategy storageStrategy;

	private final IndustryRepository industryRepository;

//	private final ComponentGroupRepository componentGroupRepository;

	@Override
	public void onApplicationEvent(ApplicationReadyEvent event) {
		// 初始化存储目录
		mkBucket();
		// 初始化行业信息
		initIndustry();
		// 初始化资源类型
		loadResourceType();
		// 同步域信息
		loadDomain();
		// 上传默认icon
		uploadIcon();
		initComponentGroup();
	}

	private void initIndustry() {
        for (Industry industry : BaseSourceConstants.DEFAULT_INDUSTRY) {
            boolean b = industryRepository.existsById(industry.getId());
            if (!b) {
                industryRepository.save(industry);
            }
        }
	}

	private void initComponentGroup() {
//		List<ComponentGroup> groups = new ArrayList<>();
//		ComponentGroup componentGroup = new ComponentGroup();
//		componentGroup.setPid("-1");
//		componentGroup.setId("1000");
//		componentGroup.setName("页面组合构件");
//		componentGroup.setType("page");
//		groups.add(new ComponentGroup(componentGroup));
//		componentGroup.setId("2000");
//		componentGroup.setName("页面基础构件");
//		groups.add(new ComponentGroup(componentGroup));
//		componentGroup.setId("3000");
//		componentGroup.setName("页面逻辑流基础构件");
//		componentGroup.setType("pageflow");
//		groups.add(new ComponentGroup(componentGroup));
//		componentGroup.setId("4000");
//		componentGroup.setName("页面逻辑流系统构件");
//		groups.add(new ComponentGroup(componentGroup));
//		componentGroup.setId("5000");
//		componentGroup.setName("业务基础构件");
//		componentGroup.setType("businessComponent");
//		groups.add(new ComponentGroup(componentGroup));
//		componentGroupRepository.saveAll(groups);
	}

	private void uploadIcon() {
		storageStrategy.uploadFile(ResourceUtil.getStream("classpath:icon/" + BaseSourceConstants.DEFAULT_ICON_NAME),
				BucketEnums.ICON.toString(), BaseSourceConstants.DEFAULT_ICON_NAME);
	}

	/**
	 * 初始化资源类型,一级类型
	 */
	private void loadResourceType() {
		recursiveResourceType("");
	}

	/**
	 * @param resourceTypeEnums
	 */
	private void recursiveResourceType(String belong) {

		List<ResourceTypeEnums> parenTypeEnums = ResourceTypeEnums.findAllByPid(belong);
		if (CollUtil.isEmpty(parenTypeEnums)) {
			return;
		}
		for (ResourceTypeEnums resourceTypeEnums : parenTypeEnums) {
			resourceTypeService.findByCodeAndNameOrAdd(resourceTypeEnums.name(), resourceTypeEnums.getValue(),
					resourceTypeEnums.getBelong());
			recursiveResourceType(resourceTypeEnums.name());
		}

	}

	/**
	 * 初始化创建文件桶
	 */
	private void mkBucket() {
		for (BucketEnums bucketEnums : BucketEnums.values()) {
			File file = Paths.get(baseSourceProperties.getStoragePath(), bucketEnums.toString()).toFile();
			if (!file.exists() || !file.isDirectory()) {
				FileUtil.mkdir(file);
			}
		}
	}

	/**
	 * 加载域信息
	 */
	private void loadDomain() {
		String domainInfo = ResourceUtil.readUtf8Str("data/" + Constants.DOMAIN_FILENAME);
		List<DomainMetadata> domainMetadataList = JSON.parseArray(domainInfo, DomainMetadata.class);
		List<String> types = new ArrayList<>();
		types.add(ResourceTypeEnums.domain.name());
		types.add(ResourceTypeEnums.subDomain.name());
		List<ResourceType> resourceTypes = resourceTypeService.findByCodeIn(types);
		Map<String, ResourceType> resourceTypeMap = new HashMap<>();
		for (ResourceType resourceType : resourceTypes) {
			resourceTypeMap.put(resourceType.getCode(), resourceType);
		}
		List<Resource> domainList = resourceRepository.findAllByResourceTypeIn(resourceTypes);

		List<Resource> notStorage = new ArrayList<>();
		for (DomainMetadata domainMetadata : domainMetadataList) {
			boolean flag = true;
			for (Resource resource : domainList) {
				if (domainMetadata.getMeta().getCode().equals(resource.getCode())
						&& domainMetadata.getMeta().getVersion().equals(resource.getVersion())) {
					flag = false;
					break;
				}
			}
			if (flag) {
				Resource resource = new Resource();
				String resourceCode = domainMetadata.getMeta().getCode();
				resource.setId(StrUtil.getPrimaryKey());
				resource.setCode(resourceCode);
				resource.setName(domainMetadata.getMeta().getName());
				resource.setDescription(domainMetadata.getMeta().getDescribe());
				resource.setVersion(domainMetadata.getMeta().getVersion());
				resource.setFileName(resourceCode + Constants.SUFFIX_DOMAIN_INFO);
				if (resourceCode.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
					resource.setResourceType(resourceTypeMap.get(ResourceTypeEnums.domain.name()));
				} else if (resourceCode.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
					resource.setResourceType(resourceTypeMap.get(ResourceTypeEnums.subDomain.name()));
				}
				long now = System.currentTimeMillis();
				resource.setCreateTime(now);
				resource.setUpdateTime(now);
//				resource.setIndustry(DEFAULT_INDUSTRY);
				resource.setBucket(BucketEnums.DOMAIN_BUCKET.toString());
				resource.setBelong(Optional.ofNullable(domainMetadata.getReference())
						.orElse(new DomainMetadata.Reference()).getBelong());
				notStorage.add(resource);
				// 将数据写入文件系统
				storageStrategy.uploadFile(StreamUtil.getStreamFromString(JSON.toJSONString(domainMetadata)),
						BucketEnums.DOMAIN_BUCKET.toString(), resourceCode, resource.getVersion(),
						resource.getFileName());
			}
		}
		if (CollUtil.isEmpty(notStorage)) {
			return;
		}
		// 存储元数据
		resourceRepository.saveAll(notStorage);
		List<Reference> references = new ArrayList<>();
		List<Resource> allDomainResource = resourceRepository.findAllByResourceTypeIn(resourceTypes);
		for (Resource resource : notStorage) {
			Reference reference = new Reference();
			reference.setId(StrUtil.getPrimaryKey());
			reference.setResource(resource);
			String belong = resource.getBelong();
			if (StrUtil.isNotEmpty(belong)) {
				for (Resource domain : allDomainResource) {
					if (belong.equals(domain.getCode())) {
						reference.setParent(domain);
						break;
					}
				}
			}
			references.add(reference);
		}
		// 存储关系数据
		referenceService.save(references);
	}
}
