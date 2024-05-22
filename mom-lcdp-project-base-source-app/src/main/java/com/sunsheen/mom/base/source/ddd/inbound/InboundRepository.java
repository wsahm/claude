package com.sunsheen.mom.base.source.ddd.inbound;

import java.util.List;
import java.util.Optional;

/**
 * 入库申请 资源库
 *
 * @author wangning 2024/05/17
 */
public interface InboundRepository {

    InboundId nextId();

    Inbound save(Inbound inbound);

    Optional<Inbound> findById(InboundId id);

    List<Inbound> findAllByCode(String code);
}
