package com.sunsheen.mom.generate.strategy.impl.compile;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.enterprise.EnterpriseViewMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryViewMetadata;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component(Constants.SUFFIX_PRO_FAC_VIEW_INFO)
public class FactoryViewStrategy implements CompileStrategy<FactoryViewMetadata> {
    @Override
    public OmlMetadata.Reference compile(String path) {
        FactoryViewMetadata metadata = getMetadata(path, FactoryViewMetadata.class);
        if (metadata == null) {
            log.error("{}为空", path);
            return null;
        }
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(metadata.getMeta().getCode());
        reference.setName(metadata.getMeta().getName());
        reference.setBelong(metadata.getReference().getBelong());
        reference.setCreateTime(metadata.getMeta().getCreateTime());
        reference.setOriginal(Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
        return reference;
    }
}
