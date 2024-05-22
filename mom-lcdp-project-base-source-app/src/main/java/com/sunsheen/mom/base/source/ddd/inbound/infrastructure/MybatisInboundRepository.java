package com.sunsheen.mom.base.source.ddd.inbound.infrastructure;

import com.sunsheen.mom.base.source.ddd.inbound.Inbound;
import com.sunsheen.mom.base.source.ddd.inbound.InboundId;
import com.sunsheen.mom.base.source.ddd.inbound.InboundRepository;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 入库资源库，MyBatis实现
 *
 * @author wangning 2024/05/17
 */
@Component
public class MybatisInboundRepository implements InboundRepository {
    @Override
    public InboundId nextId() {
        return null;
    }

    @Override
    public Inbound save(Inbound inbound) {
        return null;
    }

    @Override
    public Optional<Inbound> findById(InboundId id) {
        return Optional.empty();
    }

    @Override
    public List<Inbound> findAllByCode(String code) {
        return Collections.emptyList();
    }
}
