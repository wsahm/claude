package com.sunsheen.mom.base.source.domain;

import com.sunsheen.mom.base.source.domain.id.PageId;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Page extends Asset {
    private PageId id;
}
