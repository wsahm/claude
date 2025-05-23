/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.compile;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.utils.DataModelUtil;

/**
 * @author zhengfan
 * @date 2025年5月19日
 */
@Service(Constants.SUFFIX_DM_INFO)
public class DataModelCompileStrategy implements CompileStrategy<DataModelMetadata> {

	@Override
	public Reference compile(String path) {
		try {
			DataModelMetadata metadata = getMetadata(path, DataModelMetadata.class);
			OmlMetadata.Reference reference = new OmlMetadata.Reference();
			reference.setCode(metadata.getMeta().getCode());
			reference.setName(metadata.getMeta().getName());
			reference.setBelong(metadata.getReference().getBelong());
			reference.setOriginal(
					Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
			OmlMetadata.Reference.DataModelMeta dataModelMeta = reference.getDataModelMeta();
			dataModelMeta.setFileName(metadata.getMeta().getFileName());
			dataModelMeta.setPath(metadata.getMeta().getPath());
			String xml = metadata.getSource().getContent();
			if (StrUtil.isEmpty(xml)) {
				return reference;
			}
			dataModelMeta.setDataIds(DataModelUtil.findAllDistinctDataId(xml));
			dataModelMeta.setNamespace(DataModelUtil.findNamespace(xml));
			reference.setDataModelMeta(dataModelMeta);
			dataModelRef.put(reference.getCode(), metadata.getReference().getUnit());
			return reference;
		} catch (Exception e) {
			throw new RuntimeException(path + "解析出现问题" + e.getMessage(),e);
		}
		
	}

}
