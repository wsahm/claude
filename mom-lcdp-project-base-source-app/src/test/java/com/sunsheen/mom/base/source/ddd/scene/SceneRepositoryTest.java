package com.sunsheen.mom.base.source.ddd.scene;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;

import java.util.Optional;

@SpringBootTest
public class SceneRepositoryTest {
    @Autowired
    private SceneRepository repository;

    @DisplayName("nextId 每次生成的Id都不同")
    @Test
    void test_nextId() {
        SceneId id1 = repository.nextId();
        SceneId id2 = repository.nextId();
        Assertions.assertNotEquals(id1, id2);
    }

    @DisplayName("save新增")
    @Test
    @Rollback
    void test_insert() {
        SceneId sceneId = repository.nextId();
        Scene scene = new Scene(sceneId, "Test.Code", "测试名称", "测试", "", "", "UNKNOWN", "0.0.0.0");
        repository.save(scene);
        Optional<Scene> optional = repository.findById(sceneId);
        Assertions.assertTrue(optional.isPresent());
        Assertions.assertEquals(scene, optional.get());
    }
}
