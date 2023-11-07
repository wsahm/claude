package com.sunsheen.mom.generate.strategy.impl.compile;


import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

/**
 * 场景编译成oml的解析类
 */
@Service(ProjectConstants.SUFFIX_SCEN_INFO)
public class SceneCompileStrategy implements CompileStrategy<SceneMetadata> {


    @Override
    public OmlMetadata.Reference compile(String path) {
        SceneMetadata sceneMetadata = getMetadata(path, SceneMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(sceneMetadata.getMeta().getCode());
        reference.setName(sceneMetadata.getMeta().getName());
        reference.setBelong(sceneMetadata.getReference().getBelong());
        reference.setPre(sceneMetadata.getReference().getPreScene());
        return reference;
    }
}
