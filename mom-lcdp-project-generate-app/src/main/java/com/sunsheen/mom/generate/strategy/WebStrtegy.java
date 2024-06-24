/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebDataDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.enums.web.DisplayEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.utils.OmlUtil;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2024年4月10日
 */
public interface WebStrtegy {
	Restful<WebDataDto> getWebData(String rootPath, String projectName);

	default List<ViewDto> getDisPlayData() {
		return DisplayEnums.all();
	}

	default List<ViewDto> getAllPage(String rootPath, String projectName) {
		OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> ref = oml.getReference();
		List<ViewDto> result = new ArrayList<>();
		for (String key : ref.keySet()) {
			ViewDto view = new ViewDto();
			OmlMetadata.Reference omlRef = ref.get(key);
			view.setCode(omlRef.getCode());
			view.setName(omlRef.getName());
			if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				result.add(view);
			}
		}
		// 增加system
		// 不存在添加
		File systemFile = FileUtil.touch(Paths
				.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, ProjectConstants.SYSTEM_JSON)
				.toFile());
		List<BaseMetadata.Meta> systemList = com.sunsheen.mom.common.utils.FileUtil.readJsonToList(systemFile,
				BaseMetadata.Meta.class);
		for (BaseMetadata.Meta meta : systemList) {
			ViewDto viewDto = new ViewDto();
			viewDto.setCode(meta.getCode());
			viewDto.setName(meta.getName());
			result.add(viewDto);
		}
		return result;
	}

}
