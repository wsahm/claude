package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ERDiagramService {

    @Autowired
    private ERDiagramRepository erDiagramRepository;

    public ERDiagram saveOrUpdateERDiagram(ERDiagram erDiagram) {
        // 1. 按name查询是否存在记录
        String diagramName = erDiagram.getName();
        return erDiagramRepository.findByName(diagramName)
                .map(existingDiagram -> {
                    // 2. 存在则更新content
                    existingDiagram.setContent(erDiagram.getContent());
                    System.out.println("更新记录：name=" + diagramName + "，id=" + existingDiagram.getId());
                    return erDiagramRepository.save(existingDiagram);
                })
                .orElseGet(() -> {
                    // 3. 不存在则新增记录（id自动生成）
                    System.out.println("新增记录：name=" + diagramName);
                    return erDiagramRepository.save(erDiagram);
                });
    }
}