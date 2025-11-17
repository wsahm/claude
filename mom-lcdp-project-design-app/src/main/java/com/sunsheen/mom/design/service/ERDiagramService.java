package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ERDiagramService {

    ERDiagram saveOrUpdateERDiagram(ERDiagram erDiagram) ;

    // 按照 id 更新，如果没有就新增
    ERDiagram saveOrUpdateById(ERDiagram newDiagram) ;

    // 依据ID获取ER图的图片资源
    String getPictureBase64ById(Long id);

    // 依据数据库中的实体数据生成sql语句
    String generateSql(Long factoryId);

    String generateInitErDiagram(String sceneId);

    String generateInitViewAreaErDiagram(String viewSceneId);

    List<String> getERDiagramTablesName(Long Id);
}