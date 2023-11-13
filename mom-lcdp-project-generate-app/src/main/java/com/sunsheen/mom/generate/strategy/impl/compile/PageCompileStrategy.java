package com.sunsheen.mom.generate.strategy.impl.compile;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 页面编译成oml的解析类
 */
@Service(ProjectConstants.SUFFIX_PAGE_INFO)
public class PageCompileStrategy implements CompileStrategy<PageMetadata> {

    @Override
    public OmlMetadata.Reference compile(String path) {
        PageMetadata pageMetadata = getMetadata(path, PageMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(pageMetadata.getMeta().getCode());
        reference.setName(pageMetadata.getMeta().getName());
        reference.setBelong(pageMetadata.getReference().getBelong());
        List<PageCompMetadata> pageComp = Optional.ofNullable(pageMetadata.getComponent()).orElse(new ArrayList<>());
        for (PageCompMetadata p : pageComp) {
            List<String> pf = p.getReference().getPageFlow();
            if (pf != null) {
                reference.addPageFlow(pf);
            }
            List<String> sv = p.getReference().getService();
            if (sv != null) {
                reference.addService(sv);
            }
        }
        return reference;
    }
}
