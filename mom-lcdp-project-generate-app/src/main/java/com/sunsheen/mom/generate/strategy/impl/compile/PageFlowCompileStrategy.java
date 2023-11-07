package com.sunsheen.mom.generate.strategy.impl.compile;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 页面逻辑流编译成oml的解析类
 */
@Service(ProjectConstants.SUFFIX_PFLO_INFO)
public class PageFlowCompileStrategy implements CompileStrategy<PageFlowMetadata> {

    @Override
    public OmlMetadata.Reference compile(String path) {
        PageFlowMetadata pageFlowMetadata = getMetadata(path, PageFlowMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(pageFlowMetadata.getMeta().getCode());
        reference.setName(pageFlowMetadata.getMeta().getName());
        reference.setBelong(pageFlowMetadata.getReference().getBelong());
        List<PageFlowCompMetadata> pageFlowComp = pageFlowMetadata.getComponent();
        for (PageFlowCompMetadata pl : pageFlowComp) {
            List<String> sv = pl.getReference().getService();
            if (sv != null) {
                reference.addService(sv);
            }
        }
        return reference;
    }
}
