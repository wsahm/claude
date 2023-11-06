package com.sunsheen.mom.generate.strategy.impl;


import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.OmlMetadata;
import com.sunsheen.mom.generate.pojo.SceneMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.SUFFIX_SCEN_INFO)
public class SceneCompileStrategy implements CompileStrategy<SceneMetadata> {


    @Override
    public OmlMetadata.Reference compile(String path) {
        SceneMetadata sceneMetadata = getMetadata(path, SceneMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(sceneMetadata.getMeta().getCode());
        reference.setBelong(sceneMetadata.getReference().belong);
        //todo 还没写完
        return reference;
    }
}
