package com.sunsheen.mom.generate.strategy.impl.compile;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.Optional;

/**
 * 场景单元编译成oml的解析类
 */
@Service(ProjectConstants.SUFFIX_UNIT_INFO)
public class SceneUnitCompileStrategy implements CompileStrategy<SceneUnitMetadata> {

    @Override
    public OmlMetadata.Reference compile(String path) {
        SceneUnitMetadata sceneUnitMetadata = getMetadata(path, SceneUnitMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(sceneUnitMetadata.getMeta().getCode());
        reference.setName(sceneUnitMetadata.getMeta().getName());
        reference.setOriginal(Optional.ofNullable(sceneUnitMetadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
        String belong = sceneUnitMetadata.getReference().getBelong();
        if (StrUtil.isEmpty(belong)) {
            belong = Paths.get(path).getParent().getParent().getFileName().toString();
        }
        reference.setBelong(belong);
        return reference;
    }
}
