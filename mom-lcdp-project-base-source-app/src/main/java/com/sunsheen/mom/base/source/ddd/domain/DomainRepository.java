package com.sunsheen.mom.base.source.ddd.domain;

import java.util.List;
import java.util.Optional;

/**
 * 业务域 资源库
 *
 * @author wangning 2024/05/17
 */
public interface DomainRepository {
    DomainId nextId();

    Domain save(Domain domain);

    Optional<Domain> findById(DomainId id);

    List<Domain> findByCode(String code);
}
