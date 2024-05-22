package com.sunsheen.mom.base.source.ddd.pagelogic;

import java.util.List;
import java.util.Optional;

/**
 * 页面逻辑流 资源库
 *
 * @author wangning 2024/05/17
 */
public interface PageLogicRepository {

    PageLogicId nextId();

    PageLogic save(PageLogic page);

    /**
     * 根据Id查找页面逻辑流
     *
     * @param id 要查询的Id
     * @return 页面逻辑流存在，则返回；不存在就返回{@link Optional#empty()}
     */
    Optional<PageLogic> findById(PageLogicId id);

    List<PageLogic> findAllByCode(String code);
}
