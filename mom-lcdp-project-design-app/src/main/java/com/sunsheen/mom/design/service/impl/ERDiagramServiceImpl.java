package com.sunsheen.mom.design.service.impl;

import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.pojo.dto.ErDiagram.*;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;

import java.util.*;
import java.util.stream.Collectors;

import com.sunsheen.mom.design.service.ERDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ERDiagramServiceImpl implements ERDiagramService {
    @Autowired
    DrawioParser drawioParser;
    @Autowired
    private ERDiagramRepository erDiagramRepository;
    @Autowired
    private BusinessObjectRepository businessObjectRepository;
    @Autowired
    private BusinessObjectDataItemRepository businessObjectDataItemRepository;
    @Autowired
    private SceneRepository sceneRepository;
    @Autowired
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    @Autowired
    private FactoryRepository factoryRepository;
    @Autowired
    private MajorRepository majorRepository;
    @Autowired
    private OperationControlViewRepository operationControlViewRepository;
    @Autowired
    private SystemConfirmUseCaseEnterpriseRepository systemConfirmUseCaseEnterpriseRepository;
    @Autowired
    private SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository;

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
        /// 查询工厂的所有场景
        List<Scene> sceneList = sceneRepository.findByFactoryId(factoryId.toString());
        /// 查询所有场景的DFD1图
        List<String> dataStoreEntities = new ArrayList<>();
        for (Scene scene : sceneList) {
            DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(scene.getId());
            if (dataFlowDiagram != null) {
                String dfd1Content = dataFlowDiagram.getDfd1DrawioContent();
                List<String> dataStoreList = drawioParser.getObjectsOfDataFlowDiagram(dfd1Content);
                if (dataStoreList != null && !dataStoreList.isEmpty()) {
                    dataStoreEntities.addAll(dataStoreList);
                }
            }
        }
        dataStoreEntities = dataStoreEntities.stream().distinct().collect(Collectors.toList()); // 去重
        /// 通过工厂id查找专业，通过专业查找工程
        String projectId = getProjectIdByFactoryId(factoryId.toString());
        /// 获取业务对象
        // 1. 根据工厂ID查询所有业务对象（表结构定义）
        List<BusinessObject> businessObjects = businessObjectRepository.findByProjectId(projectId);
        // 使用StringBuilder高效构建SQL字符串
        StringBuilder sqlBuilder = new StringBuilder();
        for (String dataStoreEntity : dataStoreEntities) { // 遍历数据流图设计的实体
            BusinessObject businessObject = null;
            for(BusinessObject bo : businessObjects) { // 在工程的所有业务对象中查找
                if (bo.getName().equals(dataStoreEntity)) {
                    businessObject = bo;
                    break;
                }
            }
            // 表名处理：转换为小写下划线格式（可根据实际需求调整）
            String tableName = dataStoreEntity.toLowerCase().replaceAll("\\s+", "_");
            if (businessObject != null) {
                // 获取当前业务对象的所有数据项（字段定义）
                List<BusinessObjectDataItem> dataItems = businessObjectDataItemRepository.findByBusinessObjectId(businessObject.getId());
                // 开始构建CREATE TABLE语句
                sqlBuilder.append("CREATE TABLE `").append(tableName).append("` (\n");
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
            else {
                sqlBuilder.append("CREATE TABLE `").append(tableName).append("` (\n");
                sqlBuilder.append(");");
            }
        }
        // 返回完整的SQL脚本
        return sqlBuilder.toString();
    }

    private String getProjectIdByFactoryId(String factoryId) {
        Optional<Factory> factory = factoryRepository.findById(factoryId);
        if (factory.isPresent()) {
            Optional<Major> major = majorRepository.findById(factory.get().getMajorId());
            if (major.isPresent()) {
                return major.get().getProjectId();
            }
        }
        return null;
    }

    private String getProjectIdBySceneId(String sceneId) {
        Optional<Scene> scene = sceneRepository.findById(sceneId);
        return scene.map(value -> getProjectIdByFactoryId(value.getFactoryId())).orElse(null);
    }

    @Override
    public String generateInitErDiagram(String sceneId) {
        // 使用StringBuilder高效构建SQL字符串
        StringBuilder sqlBuilder = new StringBuilder();
        // 获取数据流图中的所有数据实体
        DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(sceneId);
        if (dataFlowDiagram != null) {
            String dfd1Content = dataFlowDiagram.getDfd1DrawioContent();
            List<String> dataStoreList = drawioParser.getObjectsOfDataFlowDiagram(dfd1Content);
            if (dataStoreList != null && !dataStoreList.isEmpty()) {
                dataStoreList = dataStoreList.stream().distinct().toList();
                // 查询工程实体的字段
                String projectId = getProjectIdBySceneId(sceneId);
                // 1. 根据工厂ID查询所有业务对象（表结构定义）
                List<BusinessObject> businessObjects = businessObjectRepository.findByProjectId(projectId);
                for (String dataStoreEntity : dataStoreList) { // 遍历数据流图设计的实体
                    BusinessObject businessObject = null;
                    for(BusinessObject bo : businessObjects) { // 在工程的所有业务对象中查找
                        if (bo.getName().equals(dataStoreEntity)) {
                            businessObject = bo;
                            break;
                        }
                    }
                    // 表名处理：转换为小写下划线格式（可根据实际需求调整）
                    if (businessObject != null) {
                        // 获取当前业务对象的所有数据项（字段定义）
                        List<BusinessObjectDataItem> dataItems = businessObjectDataItemRepository.findByBusinessObjectId(businessObject.getId());
                        // 开始构建CREATE TABLE语句
                        sqlBuilder.append("CREATE TABLE `").append(dataStoreEntity).append("` (\n");
                        // 遍历字段生成列定义
                        for (int i = 0; i < dataItems.size(); i++) {
                            BusinessObjectDataItem item = dataItems.get(i);
                            // 字段名处理：转换为小写下划线格式
                            String columnName = item.getName().toLowerCase().replaceAll("\\s+", "_");
                            columnName = columnName.replaceAll("'", "");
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
                    else {
                        sqlBuilder.append("CREATE TABLE `").append(dataStoreEntity).append("` (\n");
                        sqlBuilder.append(");");
                    }
                }
            }
        }
        return sqlBuilder.toString();
    }
    // 数据库类型映射方法（示例）
    private String mapDataType(String sourceType) {
        return switch (sourceType) {
            case "VARCHAR", "文字" -> "VARCHAR(255)";
            case "INTEGER" -> "INT";
            case "TEXT" -> "TEXT";
            case "DATE" -> "DATE";
            case "DATETIME", "日期" -> "DATETIME";
            case "BOOLEAN" -> "BOOLEAN";
            case "数字" -> "BIGINT";
            case "附件" -> "BLOB";
            default -> "VARCHAR";
        };
    }

    @Override
    public String generateInitViewAreaErDiagram(String viewSceneId) {
        // 使用StringBuilder高效构建SQL字符串
        StringBuilder sqlBuilder = new StringBuilder();
        // 获取交互图中的所有数据实体
        List<String> dataStoreList = new ArrayList<>();
        // 获取所有时序交互图
        List<SystemConfirmUseCaseEnterprise> systemConfirmUseCaseEnterpriseList = systemConfirmUseCaseEnterpriseRepository.findByOperationControlViewId(Integer.parseInt(viewSceneId));
        for (SystemConfirmUseCaseEnterprise systemConfirmUseCaseEnterprise : systemConfirmUseCaseEnterpriseList) {
            SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = systemInteractiveTimeDiagramRepository.findBySystemUseCaseId(systemConfirmUseCaseEnterprise.getId());
            if (systemInteractiveTimeDiagram != null) {
                List<String> objects = drawioParser.getObjectsOfSitDiagram(systemInteractiveTimeDiagram.getContent());
                for (String object : objects) {
                    if (!dataStoreList.contains(object)) {
                        dataStoreList.add(object);
                    }
                }
            }
        }
        // 获取相应的业务实体及其数据项信息
        Optional<OperationControlView> operationControlViewOptional = operationControlViewRepository.findById(viewSceneId);
        if (operationControlViewOptional.isPresent()) {
            OperationControlView operationControlView = operationControlViewOptional.get();
            String projectId = operationControlView.getProjectId();
            // 1. 根据工厂ID查询所有业务对象（表结构定义）
            List<BusinessObject> businessObjects = businessObjectRepository.findByProjectId(projectId);
            for (String dataStoreEntity : dataStoreList) { // 遍历数据流图设计的实体
                BusinessObject businessObject = null;
                for(BusinessObject bo : businessObjects) { // 在工程的所有业务对象中查找
                    if (bo.getName().equals(dataStoreEntity)) {
                        businessObject = bo;
                        break;
                    }
                }
                // 表名处理：转换为小写下划线格式（可根据实际需求调整）
                if (businessObject != null) {
                    // 获取当前业务对象的所有数据项（字段定义）
                    List<BusinessObjectDataItem> dataItems = businessObjectDataItemRepository.findByBusinessObjectId(businessObject.getId());
                    // 开始构建CREATE TABLE语句
                    sqlBuilder.append("CREATE TABLE `").append(dataStoreEntity).append("` (\n");
                    // 遍历字段生成列定义
                    for (int i = 0; i < dataItems.size(); i++) {
                        BusinessObjectDataItem item = dataItems.get(i);
                        // 字段名处理：转换为小写下划线格式
                        String columnName = item.getName().toLowerCase().replaceAll("\\s+", "_");
                        columnName = columnName.replaceAll("'", "");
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
                else {
                    sqlBuilder.append("CREATE TABLE `").append(dataStoreEntity).append("` (\n");
                    sqlBuilder.append(");");
                }
            }
        }
        return sqlBuilder.toString();
    }

    @Override
    public List<String> getERDiagramTablesName(Long Id) {
        ERDiagram erDiagram = erDiagramRepository.findById(Id).orElse(null);
        if (erDiagram != null){
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = null;
            try {
                rootNode = mapper.readTree(erDiagram.getContent());
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

            JsonNode tablesNode = rootNode.get("tables");
            if (tablesNode == null || !tablesNode.isArray()) {
                return new ArrayList<>(); // 没有 tables 字段或不是数组，返回空列表
            }

            List<String> tableNames = new ArrayList<>();
            Iterator<JsonNode> elements = tablesNode.elements();
            while (elements.hasNext()) {
                JsonNode table = elements.next();
                JsonNode nameNode = table.get("name");
                if (nameNode != null && nameNode.isTextual()) {
                    tableNames.add(nameNode.asText());
                }
            }

            return tableNames;
        }
        return List.of();
    }

}