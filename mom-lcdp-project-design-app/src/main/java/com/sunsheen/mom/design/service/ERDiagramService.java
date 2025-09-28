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


    // 按照 id 更新，如果没有就新增
    public ERDiagram saveOrUpdateById(ERDiagram newDiagram) {
        Long id = newDiagram.getId();

        return erDiagramRepository.findById(id)
                .map(existingDiagram -> {
                    // 更新已有记录
                    existingDiagram.setName(newDiagram.getName());
                    existingDiagram.setContent(newDiagram.getContent());
                    existingDiagram.setPicture_base64(newDiagram.getPicture_base64());
                    System.out.println("更新记录：id=" + id + "，name=" + existingDiagram.getName());
                    return erDiagramRepository.save(existingDiagram);
                })
                .orElseGet(() -> {
                    // 新增记录
                    System.out.println("新增记录：id=" + id + "，name=" + newDiagram.getName());
                    return erDiagramRepository.save(newDiagram);
                });
    }

    // 依据ID获取ER图的图片资源
    public String getPictureBase64ById(Long id) {

        return erDiagramRepository.findById(id)
                .map(existingDiagram -> {
                    return existingDiagram.getPicture_base64();
                }
                ).orElse(null);                
    }

}