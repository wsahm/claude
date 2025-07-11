/**
 * 
 */
package com.sunsheen.mom.base.source.utils;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.jfids.system.bizass.core.ABaseComponent;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentItem;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import org.hibernate.type.ComponentType;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Date 2025年6月18日
 * @Author zhengfan
 */
public class TransformUtil {
	private static StorageStrategy storageStrategy;
	
	private static StorageStrategy getStorageStrategy() {
		if (storageStrategy != null) {
			return storageStrategy;
		}
		return SpringContextUtil.getBean(StorageStrategy.class);
	}
	
	public static List<PageComponentVo> transform(List<Resource> resources) {
		List<PageComponentVo> pageComponentVos = new ArrayList<>(resources.size());
		for (Resource resource : resources) {
			PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
			pageComponentVo.setResourceType(resource.getResourceType().getCode());
			if (!ResourceTypeEnums.pageBaseComponent.name().equals(resource.getResourceType().getCode())) {
				String icon = resource.getIcon();
				String fileName = resource.getFileName();
				File file = getStorageStrategy().getFile(BucketEnums.ICON.toString(), icon);
				if (file.exists()) {
					byte[] fileBytes = FileUtil.readBytes(file);
					pageComponentVo.setIcon(Base64.encode(fileBytes));
					File pageComponentFile = getStorageStrategy().getFile(BucketEnums.PAGE_COMPONENT_BUCKET.toString(), resource.getCode(), resource.getVersion(), fileName);
					if (pageComponentFile.exists()) {
						// 采用hutool代码将会无法读取
						PageCombineComponentMetadata pageCombineComponentMetadata = JSONObject.parseObject(FileUtil.readString(pageComponentFile), PageCombineComponentMetadata.class);
						
//						PageCombineComponentMetadata pageCombineComponentMetadata = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
						PageComponentsMetadata pageComponentsTreeMetadata = pageCombineComponentMetadata.getSource().getPageComponentsMetadata();
//						pageComponentVo.setProjectName(pageComponentsTreeMetadata.getProjectName());
						pageComponentVo.setContent(JSON.toJSONString(pageComponentsTreeMetadata));
					}
				}
			}
			pageComponentVos.add(pageComponentVo);
		}
		return pageComponentVos;
	}

	public static BusinessComponentItem transformToHearkenComponentItem(Map<String, Object> map) {
        return BeanUtil.copyProperties(map, BusinessComponentItem.class);
	}
}
