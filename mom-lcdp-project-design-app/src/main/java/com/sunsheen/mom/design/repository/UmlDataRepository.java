package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;
import com.sunsheen.mom.design.pojo.entity.UmlData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UmlDataRepository extends JpaRepository<UmlData, String> {
    // // 依据场景id获取指定的uml数据    
    // List<UmlData> findBySceneId(String sceneId);
    // 依据id获取数据
    Optional<UmlData> findById(String id);

    UmlData findFirstByProjectId(String projectId);

    UmlData findFirstBySceneId(String sceneId);
    UmlData findBySceneId(String sceneId);

    UmlData findByProjectIdAndSceneId(String projectId, String sceneId);
}