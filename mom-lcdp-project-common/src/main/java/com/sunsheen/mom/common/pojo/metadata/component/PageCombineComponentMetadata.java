package com.sunsheen.mom.common.pojo.metadata.component;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

@Data
public class PageCombineComponentMetadata extends BaseCompMetadata<PageCombineComponentMetadata.Reference, PageCombineComponentMetadata.Source> {

    @Data
    public static class Source extends BaseMetadata.Source {
        private PageComponentsTreeMetadata pageComponentsMetadata;
    }
}
