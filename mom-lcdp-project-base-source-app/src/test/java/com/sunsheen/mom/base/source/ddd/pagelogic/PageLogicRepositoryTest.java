package com.sunsheen.mom.base.source.ddd.pagelogic;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@SpringBootTest
@Transactional
public class PageLogicRepositoryTest {

    @Autowired
    private PageLogicRepository repository;

    @DisplayName("nextId生成不重复")
    @Test
    void test1() {
        PageLogicId id1 = repository.nextId();
        PageLogicId id2 = repository.nextId();
        Assertions.assertNotEquals(id1, id2);
    }

    @DisplayName("save新增页面逻辑流")
    @Test
    @Rollback
    void test_insert() {
        PageLogicId id = repository.nextId();
        PageLogic item = new PageLogic(id, "", "测试页面逻辑流", "描述", "", "", "UNKNOWN", "0.0.0.0");
        repository.save(item);
        Optional<PageLogic> optional = repository.findById(id);
        Assertions.assertTrue(optional.isPresent());
        Assertions.assertEquals(item, optional.get());
    }
}
