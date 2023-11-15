package com.sunsheen.mom.generate.strategy.impl.view;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TileViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service(ProjectConstants.PLAN_VIEW)
public class PlanViewStrategy implements ViewStrategy<TileViewDto> {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public PlanViewStrategy(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public TileViewDto view(String projectName, String nodeCode, String nodeType) {
        OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();
        TileViewDto tileViewDto = new TileViewDto();


        return null;
    }
}
