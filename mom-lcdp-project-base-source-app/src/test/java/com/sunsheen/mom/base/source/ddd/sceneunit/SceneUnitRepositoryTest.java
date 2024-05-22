package com.sunsheen.mom.base.source.ddd.sceneunit;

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
public class SceneUnitRepositoryTest {
    @Autowired
    private SceneUnitRepository repository;

    @DisplayName("nextId 每次生成的Id都不同")
    @Test
    void test_nextId() {
        SceneUnitId id1 = repository.nextId();
        SceneUnitId id2 = repository.nextId();
        Assertions.assertNotEquals(id1, id2);
    }

    @DisplayName("save新增")
    @Test
    @Rollback
    void test_insert() {
        SceneUnitId sceneId = repository.nextId();
        SceneUnit scene = new SceneUnit(sceneId, "Test.Code", "测试名称", "测试", "", "", "UNKNOWN", "0.0.0.0");
        repository.save(scene);
        Optional<SceneUnit> optional = repository.findById(sceneId);
        Assertions.assertTrue(optional.isPresent());
        Assertions.assertEquals(scene, optional.get());
    }
}
