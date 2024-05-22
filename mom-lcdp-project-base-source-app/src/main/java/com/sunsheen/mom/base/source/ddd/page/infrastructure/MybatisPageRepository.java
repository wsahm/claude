package com.sunsheen.mom.base.source.ddd.page.infrastructure;

import cn.hutool.core.lang.Snowflake;
import com.sunsheen.mom.base.source.dao.v1.PageAggregateMapper;
import com.sunsheen.mom.base.source.ddd.page.Page;
import com.sunsheen.mom.base.source.ddd.page.PageId;
import com.sunsheen.mom.base.source.ddd.page.PageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class MybatisPageRepository implements PageRepository {
    private final PageAggregateMapper mapper;
    private final Snowflake snowflake = new Snowflake();

    @Override
    public PageId nextId() {
        return new PageId(snowflake.nextId());
    }

    @Override
    public Page save(Page page) {
        mapper.save(page);
        return page;
    }

    @Override
    public Optional<Page> findById(PageId id) {
        return mapper.findById(id);
    }

    @Override
    public List<Page> findAllByCode(String code) {
        return mapper.findAllByCode(code);
    }
}
