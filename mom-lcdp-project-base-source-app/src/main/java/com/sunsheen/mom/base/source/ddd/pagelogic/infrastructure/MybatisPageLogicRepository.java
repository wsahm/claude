package com.sunsheen.mom.base.source.ddd.pagelogic.infrastructure;

import cn.hutool.core.lang.Snowflake;
import com.sunsheen.mom.base.source.dao.v1.PageLogicAggregateMapper;
import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogic;
import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogicId;
import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MybatisPageLogicRepository implements PageLogicRepository {
    private final PageLogicAggregateMapper mapper;
    private final Snowflake snowflake = new Snowflake();

    @Override
    public PageLogicId nextId() {
        return new PageLogicId(snowflake.nextId());
    }

    @Override
    public PageLogic save(PageLogic page) {
        mapper.save(page);
        return page;
    }

    @Override
    public Optional<PageLogic> findById(PageLogicId id) {
        return mapper.findById(id);
    }

    @Override
    public List<PageLogic> findAllByCode(String code) {
        return mapper.findAllByCode(code);
    }
}
