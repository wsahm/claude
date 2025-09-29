package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;
import com.sunsheen.mom.design.pojo.entity.BusinessObjectDataItem;
import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import com.sunsheen.mom.design.repository.BusinessObjectRepository;
import com.sunsheen.mom.design.repository.BusinessObjectDataItemRepository;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ERDiagramService {

    @Autowired
    private ERDiagramRepository erDiagramRepository;
    @Autowired
    private BusinessObjectRepository businessObjectRepository;
    @Autowired
    private BusinessObjectDataItemRepository businessObjectDataItemRepository;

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

    // 依据数据库中的实体数据生成sql语句
    public String generateSql(Long factoryId) {
        // 1. 根据工厂ID查询所有业务对象（表结构定义）
        List<BusinessObject> businessObjects = businessObjectRepository.findByProjectId(factoryId.toString());
        //System.out.println("ID:"+ factoryId.toString());
        // 使用StringBuilder高效构建SQL字符串
        StringBuilder sqlBuilder = new StringBuilder();

        System.out.println("businessObjects:"+ businessObjects.size());
        // 遍历每个业务对象生成对应表结构
        for (BusinessObject bo : businessObjects) {
            // 表名处理：转换为小写下划线格式（可根据实际需求调整）
            String tableName = bo.getName().toLowerCase().replaceAll("\\s+", "_");
            
            // 获取当前业务对象的所有数据项（字段定义）
            List<BusinessObjectDataItem> dataItems = businessObjectDataItemRepository.findByBusinessObjectId(bo.getId());

            // 开始构建CREATE TABLE语句
            sqlBuilder.append("CREATE TABLE \'").append(tableName).append("\' (\n");
            
            // 遍历字段生成列定义
            for (int i = 0; i < dataItems.size(); i++) {
                BusinessObjectDataItem item = dataItems.get(i);
                
                // 字段名处理：转换为小写下划线格式
                String columnName = item.getName().toLowerCase().replaceAll("\\s+", "_");
                
                // 数据类型映射（需根据实际数据库类型扩展）
                String dataType = mapDataType(item.getType());
                
                // 构建字段定义
                sqlBuilder.append("    ")
                        .append(columnName)
                        .append(" ")
                        .append(dataType);
                
                // 添加非空约束（可根据需求调整）
                // if ("NOT_NULL".equalsIgnoreCase(item.getIsRequired())) {
                //     sqlBuilder.append(" NOT NULL");
                // }
                
                // 添加主键标识（假设第一个字段为主键）
                if (i == 0) {
                    sqlBuilder.append(" PRIMARY KEY");
                }
                
                // 处理最后一个字段不加逗号
                if (i < dataItems.size() - 1) {
                    sqlBuilder.append(",\n");
                } else {
                    sqlBuilder.append("\n");
                }
            }
            
            // 完成表结构定义
            sqlBuilder.append(");");
        }

        // 返回完整的SQL脚本
        return sqlBuilder.toString();
    }

    // 数据库类型映射方法（示例）
    private String mapDataType(String sourceType) {
        switch (sourceType) {
            case "VARCHAR":
                return "VARCHAR(255)";
            case "INTEGER":
                return "INT";
            case "TEXT":
                return "TEXT";
            case "DATE":
                return "DATE";
            case "DATETIME":
                return "DATETIME";
            case "BOOLEAN":
                return "BOOLEAN";
            default:
                return "VARCHAR(255)";
        }
    }

}