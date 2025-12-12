package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.FactoryRepository;
import com.sunsheen.mom.design.repository.MajorRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.service.BusinessObjectDataItemService;
import com.sunsheen.mom.design.service.BusinessObjectRelationService;
import com.sunsheen.mom.design.service.BusinessObjectService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class GenerateConceptEntityPackage {
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private MajorRepository majorRepository;
    @Autowired
    private BusinessObjectService businessObjectService;
    @Autowired
    private BusinessObjectDataItemService businessObjectDataItemService;
    @Autowired
    private BusinessObjectRelationService businessObjectRelationService;
    // 实体数据结构
    public static class Entity {
        private int id;
        private String name;        // 实体名
        private String umlEntityId; // UML 实体的xmi:id（预生成）
        private List<EntityDataItem> dataItems = new ArrayList<>();
        private String profileId; // 实体Profile定义的ID（预生成）
        private List<String> profileDataItemIds = new ArrayList<>(); // 实体属性Profile ID列表（预生成）

        public Entity(int id, String name) {
            this.id = id;
            this.name = name;
            this.umlEntityId = "_Entity_" + id; // 预生成UML实体ID
            // 初始化Profile ID：统一格式，确保唯一性
            this.profileId = "_EntityProfile_" + id;
            // 初始化数据项Profile ID列表（避免空指针）
            this.profileDataItemIds = new ArrayList<>();
        }

        // 补全所有Getter（关键：供外部方法获取Profile相关ID）
        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getUmlEntityId() {
            return umlEntityId;
        }

        public List<EntityDataItem> getDataItems() {
            return dataItems;
        }

        public String getProfileId() {
            return profileId;
        } // 获取实体Profile ID

        public List<String> getProfileDataItemIds() {
            return profileDataItemIds;
        } // 获取数据项Profile ID列表

        // 补全Setter
        public void setDataItems(List<EntityDataItem> dataItems) {
            this.dataItems = dataItems;
        }

        // 添加数据项Profile ID到列表（供initDB调用）
        public void addProfileDataItemId(String profileDataItemId) {
            this.profileDataItemIds.add(profileDataItemId);
        }
    }
    // 实体数据关系结构
    private static class EntityRelation {
        private String id;
        private Entity entity1;
        private Entity entity2;
        private String entity1Relation;
        private String entity2Relation;
        private String entity1Id;
        private String entity2Id;

        // 构造函数：初始化实体关系基本信息
        public EntityRelation(Entity entity1, Entity entity2) {
            this.entity1 = entity1;
            this.entity2 = entity2;
            this.entity1Id = entity1.getUmlEntityId();
            this.entity2Id = entity2.getUmlEntityId();
            this.id = generateRelationId(entity1, entity2);
        }

        // 生成关系的唯一ID
        private String generateRelationId(Entity entity1, Entity entity2) {
            // 确保ID生成的一致性，无论实体顺序如何
            int id1 = entity1.getId();
            int id2 = entity2.getId();
            if (id1 < id2) {
                return "_Relation_" + id1 + "_" + id2;
            } else {
                return "_Relation_" + id2 + "_" + id1;
            }
        }

        // 依据关系类型，生成实体关系
        // 比如relationType为“1：N”，entity1Relation为“1”，entity2Relation为“*”
        // 比如relationType为“N：M”，entity1Relation为“*”，entity2Relation为“*”
        public void handleRelation(String relationType) {
            if (relationType == null || relationType.trim().isEmpty()) {
                // 默认设置为一对一关系
                this.entity1Relation = "1";
                this.entity2Relation = "1";
                return;
            }

            // 标准化关系类型，去除空格
            relationType = relationType.replaceAll("\\s+", "");

            switch (relationType) {
                case "1:1":
                case "1:0..1":
                    this.entity1Relation = "1";
                    this.entity2Relation = "1";
                    break;
                case "1:N":
                case "1:0..*":
                    this.entity1Relation = "1";
                    this.entity2Relation = "*";
                    break;
                case "N:1":
                case "0..*:1":
                    this.entity1Relation = "*";
                    this.entity2Relation = "1";
                    break;
                case "N:M":
                case "*:*":
                    this.entity1Relation = "*";
                    this.entity2Relation = "*";
                    break;
                default:
                    // 处理自定义关系或无法识别的关系类型
                    parseCustomRelation(relationType);
            }
        }

        // 解析自定义关系类型
        private void parseCustomRelation(String relationType) {
            String[] parts = relationType.split(":");
            if (parts.length == 2) {
                this.entity1Relation = convertRelationSymbol(parts[0]);
                this.entity2Relation = convertRelationSymbol(parts[1]);
            } else {
                // 无法解析的关系类型，默认设为多对多
                this.entity1Relation = "*";
                this.entity2Relation = "*";
            }
        }

        // 转换关系符号（如将"n"、"N"转换为"*"）
        private String convertRelationSymbol(String symbol) {
            if (symbol == null || symbol.isEmpty()) {
                return "*";
            }

            symbol = symbol.trim();
            if (symbol.equalsIgnoreCase("n") || symbol.equalsIgnoreCase("m") ||
                    symbol.equals("*") || symbol.equals("0..*")) {
                return "*";
            } else if (symbol.equals("1") || symbol.equals("0..1") || symbol.equals("1..1")) {
                return "1";
            }

            return symbol;
        }

        public String getId() {
            return id;
        }

        public Entity getEntity1() {
            return entity1;
        }

        public Entity getEntity2() {
            return entity2;
        }

        public String getEntity1Id() {
            return entity1Id;
        }

        public String getEntity2Id() {
            return entity2Id;
        }

        public String getEntity1Relation() {
            return entity1Relation;
        }

        public String getEntity2Relation() {
            return entity2Relation;
        }

        public String getMemberEnd() {
            return entity1Id + " " + entity2Id;
        }
    }
    // 缓存实体信息
    private List<Entity> entities = new ArrayList<>();
    // 实体ID映射
    private Map<Integer, List<EntityDataItem>> entityDataItemMap = new HashMap<>();
    // 实体关系
    private List<EntityRelation> entityRelations = new ArrayList<>();
    // 实体关系映射，用于快速查找特定实体的关联关系
    private Map<Integer, List<EntityRelation>> entityRelationMap = new HashMap<>();

    // 实体的数据项数据结构
    private static class EntityDataItem {
        private int id;                // 数据项原始ID
        private String name;           // 数据项名称
        private String type;           // 数据项类型
        private String body;           // 业务规则
        private String umlId;          // 预生成的UML数据项ID（供全局使用）
        private String umlCommentId;   // 预生成的UML注释ID（供全局使用）
        private String textLength;     // 从数据项类型中提取的文本长度，例如VARCHAR(50)中的50

        // umlId和umlCommentId参数
        public EntityDataItem(int id, String name, String type, String body,
                              String umlId, String umlCommentId) {
            this.id = id;
            this.name = name;
            this.type = convertType(type);
            this.body = body;
            this.umlId = umlId;         // 赋值预生成的UML ID
            this.umlCommentId = umlCommentId; // 赋值预生成的注释ID
            this.textLength = extractTextLength(type);
        }

        //将数据库类型转换为目标类型（Text/Annex/Date/Boolean/Number）
        private String convertType(String type) {
            // 1. 统一预处理：去除首尾空格，转为小写（避免大小写和空格导致的匹配问题）
            String rawDbType = (type == null) ? "" : type.trim().toLowerCase();

            // 2. 空值/空字符串处理：默认返回Text并提示
            if (rawDbType.isEmpty()) {
                System.out.println("警告：数据项ID=" + id + "的类型为空，默认转换为Text");
                return "Text";
            }

            // 3. 类型匹配（按优先级排序，更具体的规则放前面）
            // 布尔类型（精确匹配tinyint(1)或bit(1)）
            if (rawDbType.matches("tinyint\\s*\\(1\\)|bit\\s*\\(1\\)")) {
                return "Boolean";
            }
            // 日期时间类型（包含date/time相关关键字）
            else if (rawDbType.contains("date") || rawDbType.contains("time")) {
                return "Date";
            }
            // 大文本类型（长文本/二进制大对象）
            else if (rawDbType.contains("text") || rawDbType.contains("clob") || rawDbType.contains("blob")) {
                return "Annex";
            }
            // 字符串类型（varchar/char）
            else if (rawDbType.contains("varchar") || rawDbType.contains("char")) {
                return "Text";
            }
            // 数字类型（整数/浮点数/decimal）
            else if (rawDbType.matches(".*(int|bigint|float|double|decimal|numeric|real).*")) {
                return "Number";
            }
            // 4. 未匹配类型：默认Text并记录警告（便于后续优化类型映射）
            else {
                System.out.println("警告：未识别的数据库类型 '" + type + "'（数据项ID=" + id + "），默认转换为Text");
                return "Text";
            }
        }

        // 从类型字符串中提取文本长度
        private String extractTextLength(String type) {
            if (type == null || type.trim().isEmpty()) {
                return null; // 类型为空时返回null
            }

            // 正则表达式：匹配类似VARCHAR(50)、CHAR(100)格式中的数字
            // 分组1匹配括号内的数字，忽略前后空格
            String regex = "\\s*\\(\\s*(\\d+)\\s*\\)\\s*";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
            java.util.regex.Matcher matcher = pattern.matcher(type);

            // 提取括号中的数字
            if (matcher.find()) {
                return matcher.group(1); // 返回捕获到的数字部分
            }

            // 不匹配时返回null（如INT、DATE等无长度类型）
            return null;
        }

        // Getter方法：供所有模块获取预生成的ID
        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getType() {
            return type;
        }

        public String getBody() {
            return body;
        }

        public String getUmlId() {
            return umlId;
        }          // 暴露UML数据项ID接口

        public String getUmlCommentId() {
            return umlCommentId;
        } // 暴露UML注释ID接口

        public String getTextLength() {
            return textLength;
        }
    }

    // 初始化实体数据
    private void initDB_Entity(String sceneId) {
        try {
            // 获取指定工程下的业务对象
            // 通过场景id获取工厂id
            Optional<Scene> sceneOptional = sceneRepository.findById(sceneId);

            Scene scene = sceneOptional.get();
            // 通过工厂id获取专业id
            Factory factory = factoryRepository.findById(scene.getFactoryId()).get();
            // 通过专业id获取工程id
            Major major = majorRepository.findById(factory.getMajorId()).get();
            String projectId = major.getProjectId();
            entities.clear();
            entityDataItemMap.clear();
            List<BusinessObject> objects = businessObjectService.findByProjectId(projectId);
            entities = objects.stream().map(entity -> new Entity(entity.getId(), entity.getName())).collect(Collectors.toList());

            if (entities != null && !entities.isEmpty()) {
                for ( Entity entity : entities) {
                    int entityId = entity.getId();
                    List<BusinessObjectDataItem> dbDataItems = businessObjectDataItemService.findByBusinessObjectId(entityId);
                    List< EntityDataItem> entityDataItems = new ArrayList<>();

                    if (dbDataItems != null && !dbDataItems.isEmpty()) {
                        for (BusinessObjectDataItem dbItem : dbDataItems) {
                            // 基础字段转换（无修改）
                            int itemId = dbItem.getId() != null ? dbItem.getId() : 0;
                            String itemName = dbItem.getName() != null ? dbItem.getName() : "未命名数据项";
                            String itemType = dbItem.getType() != null ? dbItem.getType() : "uml:String";
                            String itemBody = dbItem.getBusinessRules() != null ? dbItem.getBusinessRules() : "无业务规则";

                            // 预生成UML ID（无修改）
                            String umlDataItemId = "_Entity_" + entityId + "_DataItem_" + itemId;
                            String umlCommentId = "_Entity_" + entityId + "_Comment_" + itemId;

                            // 核心新增：生成数据项的Profile ID（统一格式）
                            String dataItemProfileId = "_EntityDataItemProfile_" + entityId + "_" + itemId;

                            // 创建EntityDataItem（无修改）
                            entityDataItems.add(new  EntityDataItem(
                                    itemId, itemName, itemType, itemBody,
                                    umlDataItemId, umlCommentId
                            ));

                            // 核心新增：将数据项Profile ID添加到Entity的profileDataItemIds列表
                            entity.addProfileDataItemId(dataItemProfileId);
                        }
                    }

                    // 存入Map（无修改）
                    entityDataItemMap.put(entityId, entityDataItems);
                    entity.setDataItems(entityDataItems);
                }
            }
        } catch (Exception e) {
            System.out.println("初始化实体信息失败:" + e.getMessage());
        }
    }

    // 初始化实体关系
    private void initEntityRelations() {
        try {
            // 清空缓存，避免重复数据
            entityRelations.clear();
            entityRelationMap.clear();

            // 1. 从数据库查询所有实体关系数据（依赖注入的Service）
            List<BusinessObjectRelation> dbRelations = businessObjectRelationService.findAll();
            if (dbRelations == null || dbRelations.isEmpty()) {
                System.out.println("未从数据库查询到实体关系数据");
                return;
            }


            // 2. 遍历数据库关系，逐个转换为EntityRelation
            for (BusinessObjectRelation dbRelation : dbRelations) {
                // 2.1 提取数据库关系的核心字段（字段名严格匹配实体类）
                Integer sourceBoId = dbRelation.getSourceBusinessObjectId(); // 源业务对象ID
                Integer targetBoId = dbRelation.getTargetBusinessObjectId(); // 目标业务对象ID
                String relationType = dbRelation.getRelationType(); // 关系类型（1:1/1:N/N:M）

                //System.out.println(dbRelation);

                // 2.2 空值校验：跳过无效数据（避免空指针）
                if (sourceBoId == null || targetBoId == null || relationType == null) {
                    System.out.println("跳过无效实体关系（存在空值）：" + dbRelation.getId());
                    continue;
                }

                // 2.3 根据业务对象ID，从缓存中找到对应的Entity对象
                 Entity entity1 = findEntityById(sourceBoId); // 源Entity
                 Entity entity2 = findEntityById(targetBoId); // 目标Entity

                // 2.4 校验Entity是否存在（避免关联不存在的实体）
                if (entity1 == null) {
                    System.out.println("未找到源实体（ID：" + sourceBoId + "），跳过关系：" + dbRelation.getId());
                    continue;
                }
                if (entity2 == null) {
                    System.out.println("未找到目标实体（ID：" + targetBoId + "），跳过关系：" + dbRelation.getId());
                    continue;
                }

                // 2.5 核心转换：创建EntityRelation并设置关系类型
                 EntityRelation entityRelation = new  EntityRelation(entity1, entity2);
                entityRelation.handleRelation(relationType); // 解析1:1/1:N等关系

                // 2.6 加入缓存（供后续生成UML使用）
                entityRelations.add(entityRelation);
                // 更新关系映射：方便按实体ID快速查询关联关系
                entityRelationMap.computeIfAbsent(sourceBoId, k -> new ArrayList<>()).add(entityRelation);
                entityRelationMap.computeIfAbsent(targetBoId, k -> new ArrayList<>()).add(entityRelation);

                //System.out.println("成功转换实体关系：" + entity1.getName() + "(" + relationType + ")" + entity2.getName());
            }
        } catch (Exception e) {
            System.out.println("初始化实体关系失败:" + e.getMessage());
            e.printStackTrace(); // 打印异常栈，便于排查问题
        }
    }


    /**
     * 生成概念实体定义Package（修复Map遍历、UML ID生成、空值校验问题）
     *
     * @param sceneId 场景ID（用于后续扩展场景级数据过滤，当前保留）
     * @return 概念实体Package的XML字符串
     */
    public String generateConceptEntityPackage(String sceneId) {
        initDB_Entity(sceneId);
        initEntityRelations();
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("      <!-- 概念实体定义Package：包含实体及关联数据项 -->\n");
        xmlBuilder.append("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_ConceptEntity\" name=\"ConceptEntity\">\n");

        if (entities.isEmpty()) {
            xmlBuilder.append("        <!-- 无可用概念实体数据 -->\n");
        } else {
            for (Entity entity : entities) {
                xmlBuilder.append("        <!-- 概念实体：").append(escapeXml(entity.getName())).append(" -->\n");
                xmlBuilder.append("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"")
                        .append(escapeXml(entity.getUmlEntityId()))
                        .append("\" name=\"")
                        .append(escapeXml(entity.getName()))
                        .append("\">\n");

                int entityId = entity.getId();
                List< EntityDataItem> dataItemList = entityDataItemMap.getOrDefault(entityId, new ArrayList<>());

                if (dataItemList.isEmpty()) {
                    xmlBuilder.append("          <!-- 该实体无关联数据项 -->\n");
                } else {
                    xmlBuilder.append("          <!-- 实体数据项（UML Property） -->\n");
                    for ( EntityDataItem dataItem : dataItemList) {
                        // 核心优化：直接调用接口获取预生成的ID，不再动态生成
                        String umlDataItemId = dataItem.getUmlId();         // 获取预生成的数据项ID
                        String umlCommentId = dataItem.getUmlCommentId();   // 获取预生成的注释ID

                        // 数据项属性标签：直接使用预生成的ID
                        xmlBuilder.append("          <ownedAttribute xmi:type=\"uml:Property\" xmi:id=\"")
                                .append(escapeXml(umlDataItemId))  // 不再动态生成，直接引用
                                .append("\" name=\"")
                                .append(escapeXml(dataItem.getName()))
                                .append("\" type=\"")
                                .append(escapeXml(dataItem.getType() != null ? dataItem.getType() : "uml:String"))
                                .append("\">\n");

                        // 数据项注释标签：直接使用预生成的注释ID
                        String businessRule = dataItem.getBody() != null ? dataItem.getBody() : "无业务规则";
                        xmlBuilder.append("            <ownedComment xmi:type=\"uml:Comment\" xmi:id=\"")
                                .append(escapeXml(umlCommentId))  // 不再动态生成，直接引用
                                .append("\" body=\"")
                                .append(escapeXml(businessRule))
                                .append("\"/>\n");

                        xmlBuilder.append("          </ownedAttribute>\n");
                    }
                }
                xmlBuilder.append("        </packagedElement>\n");
                // 生成实体关系数据
                List< EntityRelation> relationList = entityRelationMap.getOrDefault(entityId, new ArrayList<>());
                if (relationList.isEmpty()) {
                    xmlBuilder.append("          <!-- 该实体无关联关系 -->\n");
                } else {
                    xmlBuilder.append("        <!-- 实体关系定义 --> -->\n");
                    for ( EntityRelation relation : relationList) {
                        // 避免重复生成同一关系
                        if (entity.getId() != relation.getEntity1().getId()) {
                            continue;
                        }

                        xmlBuilder.append("        <packagedElement xmi:type=\"uml:Association\" xmi:id=\"")
                                .append(escapeXml(relation.getId()))
                                .append("\" memberEnd=\"")
                                .append(escapeXml(relation.getMemberEnd()))
                                .append("\">\n");

                        // 实体数据1
                        xmlBuilder.append("          <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"")
                                .append(escapeXml(relation.getEntity1Id()))
                                .append("\" name=\"")
                                .append(relation.getEntity1().getName())
                                .append("\" type=\"")
                                .append(relation.getEntity1().getUmlEntityId())
                                .append("\" association=\"")
                                .append(relation.getId())
                                .append("\" upper=\"")
                                .append(relation.getEntity1Relation())
                                .append("\"/>\n");

                        // 实体数据2
                        xmlBuilder.append("          <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"")
                                .append(escapeXml(relation.getEntity2Id()))
                                .append("\" name=\"")
                                .append(relation.getEntity2().getName())
                                .append("\" type=\"")
                                .append(relation.getEntity2().getUmlEntityId()) // 实体的UML ID
                                .append("\" association=\"")
                                .append(relation.getId()) // 实体关系的ID
                                .append("\" upper=\"")
                                .append(relation.getEntity2Relation())   // 1对1，多对多，1对多的关系
                                .append("\"/>\n");

                        xmlBuilder.append("        </packagedElement>\n");
                    }
                }
            }
        }

        xmlBuilder.append("      </packagedElement>\n");
        return xmlBuilder.toString();
    }

    // 实体缓存：存储实体名称和Entity:Entity标签xmi:id的映射关系
    public static Map<String, String> entityCache = new HashMap<>();
    /**
     * 生成完整的实体相关Profile定义
     * 包含：实体Profile、实体属性Profile、实体关系Profile（按1:1/1:N/N:M动态匹配UML标签）
     *
     * @return 实体相关Profile的XML字符串
     */
    public String generateEntityProfileDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();
        // 统一添加XML注释，明确Profile用途
        xmlBuilder.append("  <!-- 实体相关Profile总定义：包含实体、实体属性、实体关系 -->\n");

        // ======================== 1. 生成实体Profile定义 ========================
        xmlBuilder.append("  <!-- 1. 实体Profile：描述实体的整体信息 -->\n");
        if (entities.isEmpty()) {
            xmlBuilder.append("  <!-- 无可用的实体数据，不生成实体Profile -->\n");
        } else {
            for (Entity entity : entities) {
                // 获取实体关联的数据项Profile ID列表（用于properties属性）
                List<String> dataItemProfileIds = entity.getProfileDataItemIds();
                // 用String.join避免末尾多余空格，兼容XML属性格式
                String strDataItemProfiles = String.join(" ", dataItemProfileIds);

                // 拼接实体Profile标签：所有属性均做转义，避免XML非法字符
                xmlBuilder.append("  <Entity:Entity xmi:id=\"")
                        .append(escapeXml(entity.getProfileId())) // 实体Profile唯一ID（预生成）
                        .append("\" properties=\"")
                        .append(escapeXml(strDataItemProfiles)) // 关联的实体属性Profile ID列表
                        .append("\" name=\"")
                        .append(escapeXml(entity.getName())) // 实体名称（转义特殊字符）
                        .append("\" base_Class=\"")
                        .append(escapeXml(entity.getUmlEntityId())) // 关联UML Class的xmi:id
                        .append("\"/>\n");
                entityCache.put(escapeXml(entity.getName()),escapeXml(entity.getProfileId()));
            }
        }

        // ======================== 2. 生成实体属性Profile定义 ========================
        xmlBuilder.append("\n  <!-- 2. 实体属性Profile：描述实体下每个数据项的详细信息 -->\n");
        if (entities.isEmpty()) {
            xmlBuilder.append("  <!-- 无可用的实体数据，不生成实体属性Profile -->\n");
        } else {
            for (Entity entity : entities) {
                List<String> dataItemProfileIds = entity.getProfileDataItemIds();
                List<EntityDataItem> dataItems = entity.getDataItems();

                // 遍历数据项：确保Profile ID列表与数据项列表长度一致（避免数组越界）
                int maxLoop = Math.min(dataItems.size(), dataItemProfileIds.size());
                for (int i = 0; i < maxLoop; i++) {
                    EntityDataItem dataItem = dataItems.get(i);
                    String dataItemProfileId = dataItemProfileIds.get(i);

                    // 拼接实体属性Profile标签：处理所有可能的null值，避免空字符串
                    xmlBuilder.append("  <Entity:EntityProperty xmi:id=\"")
                            .append(escapeXml(dataItemProfileId)) // 数据项Profile唯一ID
                            .append("\" base_Property=\"")
                            .append(escapeXml(dataItem.getUmlId())) // 关联UML Property的xmi:id
                            .append("\" name=\"")
                            .append(escapeXml(dataItem.getName())) // 数据项名称
                            .append("\" isAllowedEmpty=\"false\"") // 固定配置：不允许为空（可按需调整）
                            .append(" type=\"")
                            .append(escapeXml(dataItem.getType() != null ? dataItem.getType() : "Text")) // 数据项类型（默认Text）
                            .append("\" textLength=\"")
                            .append(escapeXml(dataItem.getTextLength() != null ? dataItem.getTextLength() : "")) // 文本长度（无则空）
                            .append("\" businessRule=\"")
                            .append(escapeXml(dataItem.getBody() != null ? dataItem.getBody() : "无业务规则")) // 业务规则
                            .append("\" isPrimary=\"") // 预留：主键标识（可按需填充true/false）
                            .append("\" false\"")
                            .append(" dataExample=\"\"/>\n"); // 预留：数据示例（可按需填充）
                }
            }
        }

        // ======================== 3. 生成实体关系Profile定义（核心动态逻辑） ========================
        xmlBuilder.append("\n  <!-- 3. 实体关系Profile：按1:1/1:N/N:M动态匹配UML标签 -->\n");
        if (entityRelations.isEmpty()) {
            xmlBuilder.append("  <!-- 无可用的实体关系数据，不生成实体关系Profile -->\n");
        } else {
            for (EntityRelation relation : entityRelations) {
                // 3.1 提取关系核心信息（避免重复调用getter）
                String relationBaseId = relation.getId(); // UML基础Association的xmi:id
                Entity srcEntity = relation.getEntity1(); // 源实体（对应src属性）
                Entity dstEntity = relation.getEntity2(); // 目标实体（对应dst属性）
                String srcRelSymbol = relation.getEntity1Relation(); // 源实体关系符号（1/*）
                String dstRelSymbol = relation.getEntity2Relation(); // 目标实体关系符号（1/*）

                // 使用实体的Profile ID（即<Entity:Entity>的xmi:id）作为src和dst属性值
                String srcProfileId = srcEntity.getProfileId(); // 源实体<Entity:Entity>的xmi:id
                String dstProfileId = dstEntity.getProfileId(); // 目标实体<Entity:Entity>的xmi:id

                // 3.2 动态判断关系类型，匹配对应的UML Profile标签
                String relationProfileTag; // 最终生成的Profile标签名
                if ("1".equals(srcRelSymbol) && "1".equals(dstRelSymbol)) {
                    // 一对一关系：匹配One2OneAssociation
                    relationProfileTag = "One2OneAssociation";
                } else if (("1".equals(srcRelSymbol) && "*".equals(dstRelSymbol))
                        || ("*".equals(srcRelSymbol) && "1".equals(dstRelSymbol))) {
                    // 一对多关系：匹配One2MultiAssociation（包含1:N和N:1）
                    relationProfileTag = "One2MultiAssociation";
                } else if ("*".equals(srcRelSymbol) && "*".equals(dstRelSymbol)) {
                    // 多对多关系：匹配Multi2MultiAssociation
                    relationProfileTag = "Multi2MultiAssociation";
                } else {
                    // 未识别的关系类型：默认按一对一处理，打印警告便于排查
                    relationProfileTag = "One2OneAssociation";
                    System.out.printf("警告：未识别的实体关系类型（源：%s，目标：%s），关系ID：%s，默认按One2OneAssociation处理%n",
                            srcRelSymbol, dstRelSymbol, relationBaseId);
                }

                // 3.3 生成关系Profile的唯一ID（格式：基础ID_标签名_profile，确保全局不重复）
                String relationProfileXmiId = relationBaseId + "_" + relationProfileTag.toLowerCase() + "_profile";
                // 生成关系名称（格式：源实体_关系类型_目标实体，增强可读性）
                String relationName = srcEntity.getName() + "_" + srcRelSymbol + ":" + dstRelSymbol + "_" + dstEntity.getName();

                // 3.4 拼接关系Profile标签（使用修正后的src和dst属性值）
                xmlBuilder.append("  <EntityRelationships:")
                        .append(relationProfileTag) // 动态插入匹配的标签名
                        .append(" xmi:id=\"").append(escapeXml(relationProfileXmiId)).append("\"")
                        .append(" base_Association=\"").append(escapeXml(relationBaseId)).append("\"") // 关联基础UML Association
                        .append(" src=\"").append(escapeXml(srcProfileId)).append("\"") // 源实体<Entity:Entity>的xmi:id
                        .append(" dst=\"").append(escapeXml(dstProfileId)).append("\"") // 目标实体<Entity:Entity>的xmi:id
                        .append(" name=\"").append(escapeXml(relationName)).append("\"") // 关系名称（可选，便于识别）
                        .append("/>\n");
            }
        }

        return xmlBuilder.toString();
    }

    /**
     * XML特殊字符转义（避免生成非法XML）
     * 处理：& < > " ' 五种特殊字符
     */
    private String escapeXml(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        return content.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    // 辅助方法：根据业务对象ID，从缓存的entities中找到对应的Entity
    private  Entity findEntityById(Integer businessObjectId) {
        if (businessObjectId == null || entities.isEmpty()) {
            return null;
        }
        // 遍历缓存的实体列表，匹配ID（业务对象ID=Entity的id）
        for ( Entity entity : entities) {
            if (entity.getId() == businessObjectId.intValue()) {
                return entity;
            }
        }
        return null; // 未找到返回null
    }
}
