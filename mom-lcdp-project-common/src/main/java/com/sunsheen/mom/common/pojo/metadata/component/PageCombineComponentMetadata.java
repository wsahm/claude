package com.sunsheen.mom.common.pojo.metadata.component;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class PageCombineComponentMetadata extends BaseCompMetadata<PageCombineComponentMetadata.Reference, PageCombineComponentMetadata.Source> {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Source extends BaseMetadata.Source {
        private PageComponentsMetadata pageComponentsMetadata;
    }
}