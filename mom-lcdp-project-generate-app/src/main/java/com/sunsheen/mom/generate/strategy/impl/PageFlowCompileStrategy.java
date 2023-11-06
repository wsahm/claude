package com.sunsheen.mom.generate.strategy.impl;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.OmlMetadata;
import com.sunsheen.mom.generate.pojo.PageFlowMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.SUFFIX_PFLO_INFO)
public class PageFlowCompileStrategy implements CompileStrategy<PageFlowMetadata> {

    @Override
    public OmlMetadata.Reference compile(String path) {
        PageFlowMetadata pageFlowMetadata = getMetadata(path, PageFlowMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();

        return reference;
    }
}
