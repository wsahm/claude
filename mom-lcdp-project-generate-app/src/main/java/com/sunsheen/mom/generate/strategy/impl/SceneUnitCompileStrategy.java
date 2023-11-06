package com.sunsheen.mom.generate.strategy.impl;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.OmlMetadata;
import com.sunsheen.mom.generate.pojo.SceneUnitMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.SUFFIX_UNIT_INFO)
public class SceneUnitCompileStrategy implements CompileStrategy<SceneUnitMetadata> {

    @Override
    public OmlMetadata.Reference compile(String path) {
        SceneUnitMetadata sceneUnitMetadata = getMetadata(path, SceneUnitMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(sceneUnitMetadata.getMeta().getCode());
        reference.setBelong(sceneUnitMetadata.getReference().belong);
        //todo 还没写完

        return reference;
    }
}
