package com.sunsheen.mom.design.service.impl;

import com.alibaba.fastjson2.JSON;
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
    private UseCaseDiagramRepository useCaseDiagramRepository;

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
        Factory factory = factoryRepository.findById(factoryId.toString()).get();
        Major major = majorRepository.findById(factory.getMajorId()).get();
        /// 获取业务对象
        // 1. 根据工厂ID查询所有业务对象（表结构定义）
        List<BusinessObject> businessObjects = businessObjectRepository.findByProjectId(major.getProjectId());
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

    @Override
    public String generateErDiagramJson(String sceneId) {
        // 查询所有的用例名称-设计平台创建的用例
        List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
        // 获取数据流设计中的功能模块连接的实体
        Map<String, List<String>> funcModuleWithEntities = new HashMap<>();
        for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
            DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(sceneId);
            if (dataFlowDiagram != null) {
                String dfd1Content = dataFlowDiagram.getDfd1DrawioContent();
                List<String> dataStoreList = drawioParser.getObjectsOfDataFlowDiagramByModuleName(dfd1Content, useCaseDiagram.getName());
                if (dataStoreList != null && !dataStoreList.isEmpty()) {
                    dataStoreList = dataStoreList.stream().distinct().collect(Collectors.toList());
                    funcModuleWithEntities.put(useCaseDiagram.getName(), dataStoreList);
                }
            }
        }
        // 查询工程实体的字段
        Scene scene = sceneRepository.findById(sceneId).get();
        Factory factory = factoryRepository.findById(scene.getFactoryId()).get();
        Major major = majorRepository.findById(factory.getMajorId()).get();
        // 1. 根据工厂ID查询所有业务对象（表结构定义）
        List<BusinessObject> businessObjects = businessObjectRepository.findByProjectId(major.getProjectId());
        // 计算简要布局 功能模块名=子域（实体=数据表（数据项=字段））
        String defaultColor = "#175e7a";
        String defaultDatabase = "mysql";
        Diagram diagram = new Diagram();
        diagram.setDatabase(defaultDatabase);
        diagram.setTitle("ERDiagram");
        int tableId = 0, subAreaId = 0;
        int areaWidth = 260, areaHeight = 200;
        double areaX = 0, areaY = 0;
        List<Table> tableList = new ArrayList<>();
        List<SubjectArea> subAreaList = new ArrayList<>();
        for (String subAreaName : funcModuleWithEntities.keySet()) {
            List<String> dataStoreList = funcModuleWithEntities.get(subAreaName);
            double tableX = areaX, tableY = areaY; int maxTableHeight = 60;
            for (String dataStore : dataStoreList) {
                BusinessObject businessObject = null;
                for (BusinessObject bo : businessObjects) { // 在工程的所有业务对象中查找
                    if (bo.getName().equals(dataStore)) {
                        businessObject = bo;
                        break;
                    }
                }
                // 表名处理：转换为小写下划线格式（可根据实际需求调整）
                String tableName = dataStore.toLowerCase().replaceAll("\\s+", "_");
                List<Field> fields = new ArrayList<>();
                if (businessObject != null) {
                    // 获取当前业务对象的所有数据项（字段定义）
                    int fieldId = 0;
                    List<BusinessObjectDataItem> dataItems = businessObjectDataItemRepository.findByBusinessObjectId(businessObject.getId());
                    for (BusinessObjectDataItem item : dataItems) {
                        // 字段名处理：转换为小写下划线格式
                        String columnName = item.getName().toLowerCase().replaceAll("\\s+", "_");
                        // 数据类型映射（需根据实际数据库类型扩展）
                        String dataType = mapDataType(item.getType());
                        Field field = buildFieldStructure(fieldId++, columnName, dataType);
                        fields.add(field);
                    }
                    maxTableHeight = Math.max(maxTableHeight, fields.size() * 60);
                }
                tableX += 20; tableY += 40;
                Table table = buildTableStructure(tableId++, tableName, defaultColor, tableX, tableY);
                table.setFields(fields);
                tableList.add(table);
                areaWidth += 20;
            }
            areaHeight += maxTableHeight;
            SubjectArea subjectArea = buildSubjectAreaStructure(subAreaId++, subAreaName, defaultColor, areaWidth, areaHeight, areaX, areaY);
            subAreaList.add(subjectArea);
            areaX += areaWidth + 20; areaY = 0;
            areaWidth = 260; areaHeight = 200;
        }
        diagram.setTables(tableList);
        diagram.setSubjectAreas(subAreaList);
        diagram.setNotes(new ArrayList<>());
        diagram.setRelationships(new ArrayList<>());
        return JSON.toJSONString(diagram);
    }

    /**
     * 构建主题域信息结构
     * @param subAreaId id
     * @param areaName 域名称
     * @param color 背景色
     * @param width 宽
     * @param height 高
     * @param x 位置x
     * @param y 位置y
     * @return 域对象
     */
    private SubjectArea buildSubjectAreaStructure(Integer subAreaId, String areaName, String color, Integer width, Integer height, Double x, Double y) {
        SubjectArea subjectArea = new SubjectArea();
        subjectArea.setId(subAreaId);
        subjectArea.setName(areaName);
        subjectArea.setColor(color);
        subjectArea.setWidth(width);
        subjectArea.setHeight(height);
        subjectArea.setX(x);
        subjectArea.setY(y);
        return subjectArea;
    }

    /**
     * 构建数据表信息结构
     * @param id id
     * @param tableName 表名
     * @param color 背景色
     * @param x x位置
     * @param y y位置
     * @return 表对象
     */
    private Table buildTableStructure(Integer id, String tableName, String color, Double x, Double y) {
        Table table = new Table();
        table.setId(id);
        table.setName(tableName);
        table.setColor(color);
        table.setX(x);
        table.setY(y);
        table.setComment("");
        table.setIndices(new ArrayList<>());
        return table;
    }

    /**
     * 构建数据表字段信息结构
     * @param id id
     * @param fieldName 字段名
     * @param fieldType 字段类型
     * @return 字段对象
     */
    private Field buildFieldStructure(Integer id, String fieldName, String fieldType) {
        Field field = new Field();
        field.setId(id);
        field.setName(fieldName);
        if (fieldType.equals("VARCHAR(255)")) {
            field.setType("varchar");
            field.setSize("255");
        }
        else {
            field.setType(fieldType);
        }
        field.setSize(""); field.setComment(""); field.setCheck(""); field.setDefaultValue("");
        field.setValues(new ArrayList<>());
        field.setUnique(false); field.setNotNull(false); field.setPrimary(false); field.setIncrement(false);
        return field;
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

}