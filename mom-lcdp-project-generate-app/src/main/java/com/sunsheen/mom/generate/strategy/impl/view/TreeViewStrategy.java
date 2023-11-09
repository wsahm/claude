package com.sunsheen.mom.generate.strategy.impl.view;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.TileViewDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service(ProjectConstants.TREE_VIEW)
public class TreeViewStrategy implements ViewStrategy<TreeViewDto> {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public TreeViewStrategy(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public TreeViewDto view(String projectName) {
        OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> ref = oml.getReference();

        return null;
    }
}
