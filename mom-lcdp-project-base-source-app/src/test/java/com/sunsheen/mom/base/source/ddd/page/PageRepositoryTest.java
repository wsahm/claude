package com.sunsheen.mom.base.source.ddd.page;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
@SpringBootTest
public class PageRepositoryTest {
    @Autowired
    private PageRepository repository;

    @DisplayName("nextId生成不重复")
    @Test
    void test1() {
        PageId id1 = repository.nextId();
        PageId id2 = repository.nextId();
        Assertions.assertNotEquals(id1, id2);
    }

    @DisplayName("save新增页面")
    @Test
    @Rollback
    void test_insert() {
        PageId pageId = repository.nextId();
        Page page = new Page(pageId, "", "测试页面", "描述", "", "", "UNKNOWN", "0.0.0.0");
        repository.save(page);
        Optional<Page> optional = repository.findById(pageId);
        Assertions.assertTrue(optional.isPresent());
        Assertions.assertEquals(page, optional.get());
    }
}
