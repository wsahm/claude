package com.sunsheen.mom.generate.strategy.impl;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.OmlMetadata;
import com.sunsheen.mom.generate.pojo.PageMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.SUFFIX_PAGE_INFO)
public class PageCompileStrategy implements CompileStrategy<PageMetadata> {

    @Override
    public OmlMetadata.Reference compile(String path) {
        PageMetadata pageMetadata = getMetadata(path, PageMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();

        return reference;
    }
}
