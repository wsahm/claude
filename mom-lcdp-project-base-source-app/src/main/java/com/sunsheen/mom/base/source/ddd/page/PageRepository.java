package com.sunsheen.mom.base.source.ddd.page;

import java.util.List;
import java.util.Optional;

/**
 * 页面 资源库
 */
public interface PageRepository {
    PageId nextId();

    Page save(Page page);

    Optional<Page> findById(PageId id);

    List<Page> findAllByCode(String code);
}
