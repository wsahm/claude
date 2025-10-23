package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UseCaseDiagramRepository extends JpaRepository<UseCaseDiagram,String>, JpaSpecificationExecutor<UseCaseDiagram> {
    List<UseCaseDiagram> findAllBySceneId(String sceneId);

    List<UseCaseDiagram> findBySceneId(String sceneId);

    List<UseCaseDiagram> getUseCaseDiagramById(String id);

    // 一组 sceneId 查询
    List<UseCaseDiagram> findBySceneIdIn(List<String> sceneIds);

    List<UseCaseDiagram> findByName(String name);

    List<UseCaseDiagram> findBySceneIdAndName(String sceneId, String name);

    List<UseCaseDiagram> findIdBySceneId(String sceneId);
}
