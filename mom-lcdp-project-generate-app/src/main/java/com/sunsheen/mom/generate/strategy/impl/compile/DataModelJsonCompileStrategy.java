/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.compile;

import java.util.Optional;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.object.DataModelJsonMetadata;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.strategy.CompileStrategy;

/**
 * @author zhengfan
 * @date 2025年5月19日
 */
@Slf4j
@Service(Constants.SUFFIX_DM_JSON_INFO)
public class DataModelJsonCompileStrategy implements CompileStrategy<DataModelJsonMetadata> {

	@Override
	public Reference compile(String path) {
		try {
			DataModelJsonMetadata metadata = getMetadata(path, DataModelJsonMetadata.class);
            if (metadata == null) {
                log.error("{}为空", path);
                return null;
            }
			OmlMetadata.Reference reference = new OmlMetadata.Reference();
			reference.setCode(metadata.getMeta().getCode());
			reference.setName(metadata.getMeta().getName());
			reference.setBelong(metadata.getReference().getBelong());
			reference.setCreateTime(metadata.getMeta().getCreateTime());
			reference.setOriginal(
					Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
			return reference;
		} catch (Exception e) {
			throw new RuntimeException(path + "解析出现问题" + e.getMessage(), e);
		}

	}

}
