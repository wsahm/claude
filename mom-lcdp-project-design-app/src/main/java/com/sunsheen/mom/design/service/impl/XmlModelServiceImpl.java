package com.sunsheen.mom.design.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.*;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import javax.xml.namespace.NamespaceContext;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.hutool.core.text.CharSequenceUtil.removeSuffix;

/**
 * XML 模型服务实现类
 * 提供生成 XML 模型和 UML 模型的功能
 */
@Service
public class XmlModelServiceImpl implements XmlModelService{
    @Resource
    FlowDiagramRepository flowDiagramRepository;
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private MajorRepository majorRepository;
    @Autowired
    private UseCaseDiagramService useCaseDiagramService; // 注入接口而非实现类
    @Autowired
    private SystemRoleModuleRelationService systemRoleModuleRelationService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private BusinessObjectService businessObjectService;
    @Autowired
    private BusinessObjectDataItemService businessObjectDataItemService;
    @Autowired
    private BusinessObjectRelationService businessObjectRelationService;
    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;  // 用于生成功能模块
    @Autowired
    private DrawioParser drawioParser;
    @Autowired
    private SystemInteractiveTimeService systemInteractiveTimeService;
    @Autowired
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    @Autowired
    private FlowDiagramTotalRepository flowDiagramTotalRepository;
    @Autowired
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    @Autowired
    private UmlDataRepository umlDataRepository;
    @Autowired
    private SceneUnitRepository sceneUnitRepository;
    @Autowired
    private BusinessUseCaseRepository businessUseCaseRepository;


    // 辅助类用于传递XML片段和参与者列表
    private static class ModelDefinitionResult {
        String xmlContent;
        List<ActorEntity> actorList;
        List<UseCaseEntity> useCaseList; // 收集所有业务用例

        ModelDefinitionResult(String xmlContent, List<ActorEntity> actorList, List<UseCaseEntity> useCaseList) {
            this.xmlContent = xmlContent;
            this.actorList = actorList;
            this.useCaseList = useCaseList;
        }
    }

    private static class UseCasePackageResult {
        String xmlContent;
        List<ActorEntity> actorList;
        List<UseCaseEntity> useCaseList; // 当前Package中的业务用例

        UseCasePackageResult(String xmlContent, List<ActorEntity> actorList, List<UseCaseEntity> useCaseList) {
            this.xmlContent = xmlContent;
            this.actorList = actorList;
            this.useCaseList = useCaseList;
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

    // 实体数据结构
    private static class Entity {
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

    ;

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

    // 缓存系统用户信息
    private List<SystemUser> systemUsers = new ArrayList<>();
    // 系统用户ID映射（加速查询）
    private Map<Integer, SystemUser> systemUserMap = new HashMap<>();

    // 系统用户数据结构
    private static class SystemUser {
        private int roleId;         // 角色ID
        private String roleName;    // 角色名称
        private String umlActorId;  // UML Actor的xmi:id（预生成）

        public SystemUser(int roleId, String roleName) {
            this.roleId = roleId;
            this.roleName = roleName;
            // 预生成UML Actor的ID（固定格式）
            this.umlActorId = "_SystemUser_" + roleId;
        }

        // Getter方法
        public int getRoleId() {
            return roleId;
        }

        public String getRoleName() {
            return roleName;
        }

        public String getUmlActorId() {
            return umlActorId;
        }
    }


    // 缓存功能模块信息
    private List<FunctionModule> functionModules = new ArrayList<>();

    // 功能点结构
    private static class FunctionPoint {
        private String id;
        private String name;

        public FunctionPoint(String id, String name) {
            this.id = id;
            this.name = name;
        }

        // Getter方法
        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

    }

    // 功能模块结构，一个模块包含多个功能点
    private static class FunctionModule {
        private String id;                        // 模块ID（关联用例图ID，确保唯一）
        private String name;                   // 模块名称（关联用例图名称）
        private List<FunctionPoint> functionPoints = new ArrayList<>(); // 功能点列表
        private String umlPackageId;           // 预生成UML模块ID（全局唯一）

        // 构造函数：初始化UML唯一ID（格式统一：_Module_+模块ID）
        public FunctionModule(String id, String name) {
            this.id = id;
            this.name = name;
            this.umlPackageId = "_Module_" + id; // 预生成UML ID，避免重复
        }

        // 补全Setter：允许设置功能点列表
        public void setFunctionPoints(List<FunctionPoint> functionPoints) {
            this.functionPoints = functionPoints;
        }

        // Getter方法（新增umlPackageId获取）
        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public List<FunctionPoint> getFunctionPoints() {
            return functionPoints;
        }

        public String getUmlPackageId() {
            return umlPackageId;
        } // 对外提供UML ID
    }

    // 系统交互数据结构
    //辅助类：存储Lifeline信息
    private static class LifelineInfo {
        String id;
        String name;
        String type; // user, entity, middleService, backendService, uiPage
        List<String> coveredBy = new ArrayList<>();

        LifelineInfo(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
        }
    }


    // 缓存数据流图信息
    private List<DataFlowDiagramInfo> dataFlowDiagramInfos = new ArrayList<>();

    // xml的node结构
    private static class XmlNode {
        String id;
        String name;
        String type; // 新增类型字段：处理过程/数据存储/数据源
        String umlId; // 预生成的UML ID
        String proId;   // profile对应的ID
        String description; // 节点描述信息
        private List<String> incomings;  // 输入节点proId列表
        private List<String> outgoings;  // 输出节点proId列表
        
        public XmlNode(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.umlId = generateUmlId(type, id);
            this.description = "";
            this.incomings = new ArrayList<>();
            this.outgoings = new ArrayList<>();
        }
        
        private String generateUmlId(String type, String id) {
            String prefix = switch (type) {
                case "opaqueAction" -> "_DataProcess_";
                case "dataStore" -> "_DataStore_";
                case "inputPin" -> "_DataSource_";
                default -> "_DataNode_";
            };
            String generateId = prefix + id.replaceAll("[^a-zA-Z0-9]", "_");
            this.proId = "Pro_" + generateId;   
            return generateId;
        }
        
        // Getter方法
        public String getId() { return id; }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getUmlId() { return umlId; }
        public String getProId() { return proId; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public List<String> getIncomings() {return incomings; }
        public void setIncomings(List<String> incomings) {this.incomings = incomings;}        
        public List<String> getOutgoings() {return outgoings;}
        public void setOutgoings(List<String> outgoings) {this.outgoings = outgoings;}
    }
    
    // xml的流结构
    private static class XmlFlow {
        String id;
        String source;
        String target;
        String type; // 数据流/控制流
        String name; // 流名称
        String umlId; // 预生成的UML ID
        String proId;   // profile对应的ID
        String sourceUmlId; // 源节点UML ID
        String targetUmlId; // 目标节点UML ID
        String dataId;      // 数据流专属：按规则赋值的dataId
        String sourceProId; // 源节点proId（从节点获取，避免拼接错误）
        String targetProId; // 目标节点proId（从节点获取，避免拼接错误）
    
        public XmlFlow(String id, String source, String target, String type) {
            this.id = id;
            this.source = source;
            this.target = target;
            this.type = type;
            this.name = "";
            this.umlId = generateUmlId(type, id);
            // 初始化默认值，避免空指针
            this.sourceProId = "";
            this.targetProId = "";
            this.dataId = "";
        }
    
        // 生成UML ID和proId（原有逻辑优化：确保唯一性）
        private String generateUmlId(String type, String id) {
            String prefix = type.equals("objectFlow") ? "_DataFlow_" : "_ControlFlow_";
            // 替换特殊字符，确保ID符合XML规范
            String generateId = prefix + id.replaceAll("[^a-zA-Z0-9]", "_");
            this.proId = "Pro_" + generateId;  // proId统一格式：Pro_+UML ID
            return generateId;
        }
    
        // Getter和Setter方法（优化：补充必要的Setter，修正ProId获取逻辑）
        public String getId() { return id; }
        public String getSource() { return source; }
        public String getTarget() { return target; }
        public String getType() { return type; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getUmlId() { return umlId; }
        public String getProId() { return proId; } // 直接返回预生成的proId，避免重复拼接
    
        // 源节点UML ID相关
        public String getSourceUmlId() { return sourceUmlId; }
        public void setSourceUmlId(String sourceUmlId) { this.sourceUmlId = sourceUmlId; }
    
        // 目标节点UML ID相关
        public String getTargetUmlId() { return targetUmlId; }
        public void setTargetUmlId(String targetUmlId) { this.targetUmlId = targetUmlId; }
    
        // 源节点ProId相关（新增Setter，由calculateDataFlowProperties方法赋值）
        public String getSourceProId() { return sourceProId; }
        public void setSourceProId(String sourceProId) { this.sourceProId = sourceProId; }
    
        // 目标节点ProId相关（新增Setter，由calculateDataFlowProperties方法赋值）
        public String getTargetProId() { return targetProId; }
        public void setTargetProId(String targetProId) { this.targetProId = targetProId; }
    
        // DataId相关（新增Setter，由calculateDataFlowProperties方法赋值）
        public String getDataId() { return dataId; }
        public void setDataId(String dataId) { this.dataId = dataId; }
    }
    
    // 存储数据流图结构信息
    private static class DataFlowDiagramInfo {
        String id;
        String name;
        String umlPackageId; // 数据流图对应的UML包ID
        String proId;       // profile对应的ID
        List<XmlNode> opaqueActions = new ArrayList<>();// 处理过程节点
        List<XmlNode> dataStoreNodes = new ArrayList<>();// 数据存储节点
        List<XmlNode> inputPins = new ArrayList<>();   // 数据源节点
        List<XmlFlow> objectFlows = new ArrayList<>();  // 数据流
        List<XmlFlow> controlFlows = new ArrayList<>();  // 控制流
        
        public DataFlowDiagramInfo(String id, String name) {
            this.id = id;
            this.name = name;
            this.umlPackageId = "_DataFlowPackage_" + id.replaceAll("[^a-zA-Z0-9]", "_");
            this.proId = "Pro_" + umlPackageId;
        }
        
        // Getter方法
        public String getId() { return id; }
        public String getName() { return name; }
        public String getUmlPackageId() { return umlPackageId; }
        public String getProId() { return proId; }
        public List<XmlNode> getOpaqueActions() { return opaqueActions; }
        public List<XmlNode> getDataStoreNodes() { return dataStoreNodes; }
        public List<XmlNode> getInputPins() { return inputPins; }
        public List<XmlFlow> getObjectFlows() { return objectFlows; }
        public List<XmlFlow> getControlFlows() { return controlFlows; }
    }

    // 需求UML存储缓存
    private Map<String, String> tagIdCache = new HashMap<>();
    /**
     * 生成一个简单的 XML 模型文件
     *
     * @return 返回生成的 XML 字符串
     */
    //@Override
    public String generateXmlModel() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<model>\n");
        xmlBuilder.append("    <name>1111111111111111111Sample Model</name>\n");
        xmlBuilder.append("    <version>1.0</version>\n");
        xmlBuilder.append("</model>");
        return xmlBuilder.toString();
    }

    /**
     * 生成完整的 UML 模型文件
     *
     * @return 返回生成的 UML 模型 XML 字符串
     */
    //@Override
    public String generateUmlModel(String sceneId) {
        // 获取指定工程下的业务对象
        // 通过场景id获取工厂id
        Optional<Scene> sceneOptional = sceneRepository.findById(sceneId);
        if (sceneOptional.isEmpty()) {
            return null;
        }
        Scene scene = sceneOptional.get();
        // 通过工厂id获取专业id
        Factory factory = factoryRepository.findById(scene.getFactoryId()).get();
        // 通过专业id获取工程id
        Major major = majorRepository.findById(factory.getMajorId()).get();
        String projectId = major.getProjectId();
        // 获取 scene 对象

        // 检查需求uml是否存在，需求uml固定id为1
        UmlData umlData = umlDataRepository.findByProjectId(projectId);
        if(umlData != null){
            String umlContent = umlData.getContent();
            // 初始化xml中的数据
            initRequirementUML(umlContent);
        }
        else{
            System.out.println("需求UML模型不存在,当前查询的场景id：" + sceneId);
        }

        // 初始化方法，每生成一次模型都会调用一次
        initDB(scene);
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append(generateUmlModelHeader());

        // 获取模型定义、参与者列表和业务用例列表
        ModelDefinitionResult modelResult = generateUmlModelDefinition(scene);
        xmlBuilder.append(modelResult.xmlContent);


        // 传入参与者和业务用例列表生成Profile
        xmlBuilder.append(generateUmlProfileTagDefinition(modelResult.actorList, modelResult.useCaseList, scene));

        xmlBuilder.append(generateUmlModelTail());

//        System.out.println(xmlBuilder);
        String string = xmlBuilder.toString();
        String s = reorganizeXmlStructure(string);
        //查询需求的xml
        UmlData umlData1 = umlDataRepository.findBySceneId(sceneId);
        if (umlData1 != null){
            String content = umlData1.getContent();
            String s1 = mergeDesignIntoRequirement(content, s);
            String s2 = mergeDesignElementsIntoRequirement(s1, s);
            return s2;
        }
        return string;
    }

    /**
     * 将设计XML合并到需求XML中
     * 合并规则：将设计XML中xmi:type="uml:Package"的packagedElement标签及其子标签
     * 放入需求XML中name="BusinessScenarioPackage"的packagedElement标签内，
     * 与该标签下的其他子元素保持同级
     *
     * @param requirementXml 需求XML内容
     * @param designXml 设计XML内容
     * @return 合并后的XML内容
     */
    public String mergeDesignIntoRequirement(String requirementXml, String designXml) {
        try {
            // 解析需求XML
            DocumentBuilderFactory reqFactory = DocumentBuilderFactory.newInstance();
            reqFactory.setNamespaceAware(true);
            DocumentBuilder reqBuilder = reqFactory.newDocumentBuilder();
            Document reqDoc = reqBuilder.parse(new InputSource(new StringReader(requirementXml)));

            // 解析设计XML
            DocumentBuilderFactory designFactory = DocumentBuilderFactory.newInstance();
            designFactory.setNamespaceAware(true);
            DocumentBuilder designBuilder = designFactory.newDocumentBuilder();
            Document designDoc = designBuilder.parse(new InputSource(new StringReader(designXml)));

            // 查找需求XML中name="BusinessScenarioPackage"的packagedElement
            XPath reqXPath = XPathFactory.newInstance().newXPath();
            // 使用local-name()函数忽略命名空间
            Node targetPackage = (Node) reqXPath.compile(
                            "//*[local-name()='packagedElement'][@name='BusinessScenarioPackage']")
                    .evaluate(reqDoc, XPathConstants.NODE);

            if (targetPackage == null) {
                System.out.println("未找到name='BusinessScenarioPackage'的packagedElement");
                return requirementXml;
            }

            // 查找设计XML中所有顶层的xmi:type="uml:Package"的packagedElement节点
            XPath designXPath = XPathFactory.newInstance().newXPath();

            // 使用local-name()忽略命名空间的XPath表达式
            NodeList packageElements = (NodeList) designXPath.compile(
                            "//*[local-name()='packagedElement'][contains(@*[local-name()='type'],'uml:Package') and not(ancestor::*[local-name()='packagedElement'])]")
                    .evaluate(designDoc, XPathConstants.NODESET);

            // 如果上面的方法仍然找不到，尝试另一种表达方式
            if (packageElements.getLength() == 0) {
                NodeList packageElements2 = (NodeList) designXPath.compile(
                                "//*[local-name()='packagedElement' and @xmi:type='uml:Package' and not(ancestor::*[local-name()='packagedElement'])]")
                        .evaluate(designDoc, XPathConstants.NODESET);
                packageElements = packageElements2;
            }

            // 将找到的packagedElement节点导入到需求XML中
            for (int i = 0; i < packageElements.getLength(); i++) {
                Node packageNode = packageElements.item(i);
                // 导入节点到需求文档
                Node importedNode = reqDoc.importNode(packageNode, true);
                // 添加到目标包的末尾
                targetPackage.appendChild(importedNode);
            }

            // 将合并后的文档转换为字符串
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(reqDoc), new StreamResult(writer));

            return writer.toString();
        } catch (Exception e) {
            System.out.println("合并XML时出错: " + e.getMessage());
            e.printStackTrace();
            return requirementXml;
        }
    }

    /**
     * 将设计XML中除uml:Package外的所有元素合并到需求XML的xmi:XMI根节点下
     *
     * @param requirementXml 需求XML内容
     * @param designXml      设计XML内容
     * @return 合并后的XML内容
     */
    public String mergeDesignElementsIntoRequirement(String requirementXml, String designXml) {
        try {
            // 解析需求XML
            DocumentBuilderFactory reqFactory = DocumentBuilderFactory.newInstance();
            reqFactory.setNamespaceAware(true);
            DocumentBuilder reqBuilder = reqFactory.newDocumentBuilder();
            Document reqDoc = reqBuilder.parse(new InputSource(new StringReader(requirementXml)));

            // 解析设计XML
            DocumentBuilderFactory designFactory = DocumentBuilderFactory.newInstance();
            designFactory.setNamespaceAware(true);
            DocumentBuilder designBuilder = designFactory.newDocumentBuilder();
            Document designDoc = designBuilder.parse(new InputSource(new StringReader(designXml)));

            // 查找需求XML中的xmi:XMI根节点
            NodeList xmiRootNodes = reqDoc.getElementsByTagNameNS("*", "XMI");
            Node xmiRootNode = null;

            if (xmiRootNodes.getLength() > 0) {
                xmiRootNode = xmiRootNodes.item(0);
            } else {
                // 如果没有找到带命名空间的XMI节点，则尝试不带命名空间的
                xmiRootNodes = reqDoc.getElementsByTagName("xmi:XMI");
                if (xmiRootNodes.getLength() > 0) {
                    xmiRootNode = xmiRootNodes.item(0);
                } else {
                    System.out.println("未找到xmi:XMI根节点");
                    return requirementXml;
                }
            }

            if (xmiRootNode == null) {
                System.out.println("未找到xmi:XMI根节点");
                return requirementXml;
            }

            // 查找设计XML中所有非uml:Package的顶层元素
            XPath designXPath = XPathFactory.newInstance().newXPath();

            // 查找所有直接位于根节点下的非uml:Package元素
            NodeList topLevelElements = (NodeList) designXPath.compile(
                            "/*/*[not(contains(@xmi:type, 'uml:Package')) and not(local-name()='packagedElement' and contains(@*[local-name()='type'], 'uml:Package'))]")
                    .evaluate(designDoc, XPathConstants.NODESET);

            // 如果上述方法找不到节点，尝试另一种表达方式
            if (topLevelElements.getLength() == 0) {
                NodeList alternativeElements = (NodeList) designXPath.compile(
                                "/*/*[not(@xmi:type='uml:Package') and not(local-name()='packagedElement')]")
                        .evaluate(designDoc, XPathConstants.NODESET);
                topLevelElements = alternativeElements;
            }

            // 将找到的元素导入到需求XML的xmi:XMI根节点下
            for (int i = 0; i < topLevelElements.getLength(); i++) {
                Node elementNode = topLevelElements.item(i);
                // 导入节点到需求文档
                Node importedNode = reqDoc.importNode(elementNode, true);
                // 添加到xmi:XMI根节点下
                xmiRootNode.appendChild(importedNode);
            }

            // 将合并后的文档转换为字符串
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(reqDoc), new StreamResult(writer));

            return writer.toString();
        } catch (Exception e) {
            System.out.println("合并XML元素时出错: " + e.getMessage());
            e.printStackTrace();
            return requirementXml;
        }
    }



    /**
     * 重新组织XML结构，确保所有packagedElement标签都在uml:Model标签内
     * 同时清理无效的XML字符和多余的空行
     * @param xmlContent 原始XML内容
     * @return 重新组织后的XML内容
     */
    private String reorganizeXmlStructure(String xmlContent) {
        try {
            // 清理无效的XML字符
            String cleanedXml = cleanInvalidXmlChars(xmlContent);

            // 解析XML文档
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(cleanedXml)));

            // 查找uml:Model元素
            NodeList modelNodes = document.getElementsByTagName("uml:Model");
            if (modelNodes.getLength() == 0) {
                // 如果没有找到uml:Model，查找Model元素（不带命名空间前缀）
                modelNodes = document.getElementsByTagName("Model");
                if (modelNodes.getLength() == 0) {
                    System.out.println("未找到uml:Model元素");
                    return cleanedXml; // 如果没有找到Model元素，返回清理后的内容
                }
            }

            Element modelElement = (Element) modelNodes.item(0);

            // 查找所有packagedElement元素（包括嵌套的）
            NodeList allPackagedElements = document.getElementsByTagName("packagedElement");
            List<Element> elementsToMove = new ArrayList<>();

            // 收集需要移动到uml:Model内的packagedElement元素
            // 只移动那些不是uml:Model直接子元素的packagedElement
            for (int i = 0; i < allPackagedElements.getLength(); i++) {
                Element element = (Element) allPackagedElements.item(i);
                // 检查该元素的父节点是否不是uml:Model
                if (!isDirectChildOf(modelElement, element)) {
                    elementsToMove.add(element);
                }
            }

            // 将所有需要移动的packagedElement元素移到uml:Model内
            for (Element element : elementsToMove) {
                // 导入节点到目标文档（如果需要）
                Node importedNode = document.importNode(element, true);
                // 添加到uml:Model元素中
                modelElement.appendChild(importedNode);

                // 从原来的位置移除元素（如果还在原位置）
                if (element.getParentNode() != null && element.getParentNode() != modelElement) {
                    element.getParentNode().removeChild(element);
                }
            }

            // 将修改后的文档转换回字符串
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "no"); // 不自动添加缩进
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(document), new StreamResult(writer));

            // 清理多余的空行
            String result = writer.toString();
            return removeExcessiveEmptyLines(result);
        } catch (Exception e) {
            System.out.println("重新组织XML结构时出错: " + e.getMessage());
            e.printStackTrace();
            // 出错时返回清理后的内容
            return cleanInvalidXmlChars(xmlContent);
        }
    }

    /**
     * 移除XML中过多的空行，最多保留两个连续的空行
     * @param xmlContent XML内容
     * @return 清理后的XML内容
     */
    private String removeExcessiveEmptyLines(String xmlContent) {
        if (xmlContent == null || xmlContent.isEmpty()) {
            return xmlContent;
        }

        // 使用正则表达式替换三个或更多连续的换行符为两个换行符
        String result = xmlContent.replaceAll("\n\\s*\n\\s*\n(\\s*\n)*", "\n\n");

        // 移除开头和结尾的多余空行
        result = result.trim();

        // 确保XML声明在最开始
        if (result.startsWith("\n")) {
            result = result.substring(1);
        }

        return result;
    }

    /**
     * 检查一个元素是否是另一个元素的直接子元素
     * @param parent 父元素
     * @param child 子元素
     * @return 如果child是parent的直接子元素则返回true，否则返回false
     */
    private boolean isDirectChildOf(Element parent, Element child) {
        Node parentNode = child.getParentNode();
        return parentNode != null && parentNode.equals(parent);
    }

    /**
     * 清理XML中的无效字符
     * 移除XML 1.0中不被支持的控制字符
     * @param input 包含可能无效字符的字符串
     * @return 清理后的字符串
     */
    private String cleanInvalidXmlChars(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 使用StringBuilder提高性能
        StringBuilder cleaned = new StringBuilder(input.length());

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            // 保留有效的XML字符
            // XML 1.0有效的字符范围:
            // #x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]
            if (c == 0x09 || c == 0x0A || c == 0x0D ||
                    (c >= 0x20 && c <= 0xD7FF) ||
                    (c >= 0xE000 && c <= 0xFFFD) ||
                    (c >= 0x10000 && c <= 0x10FFFF)) {
                cleaned.append(c);
            }
            // 移除无效字符，如Unicode 0x13等控制字符
        }

        return cleaned.toString();
    }

    // 初始化需求uml
    private void initRequirementUML(String data) {
        // 初始化
        tagIdCache.clear();
        // 规则1：提取BusinessRoleNode:BusinessRole节点的信息，信息结构包含节点名，id，name
        parseUml(data);

        // 查询示例
        String id = getIdByTagNameAndName("BusinessObjectNode:BusinessObject", "合格证");
        System.out.println("ID for BusinessObjectNode:BusinessObject:合格证: " + id);

    }

    // 初始化方法，每生成一次模型都会调用一次
    private void initDB(Scene scene) {
        System.out.println("开始初始化系统用户信息...");
        // 从数据库获取所有需要的角色ID
        try {
            // 清空原有缓存，避免多次调用时累积重复数据
            systemUsers.clear();
            systemUserMap.clear();
            List<Long> roleIdList = systemRoleModuleRelationService.getRoleIds();
//            if (roleIdList != null && !roleIdList.isEmpty()) {
//                for (Long roleId : roleIdList) {
//                    int id = roleId.intValue();
//                    // 判断该roleId是否已存在于缓存中，避免重复添加
//                    if (systemUserMap.containsKey(id)) {
//                        System.out.println("角色ID已存在，跳过重复数据：" + id);
//                        continue;
//                    }
//                    Role role = roleService.getRoleById(id);
//                    if (role != null) {
//                        // 构建系统用户对象并加入缓存
//                        SystemUser user = new SystemUser(id, role.getName());
//                        systemUsers.add(user);
//                        systemUserMap.put(id, user);
//                    } else {
//                        System.out.println("未找到对应的角色信息的角色ID：" + id);
//                    }
//                }
//            }

            // 通过场景id获取工厂id
            Optional<Scene> sceneOptional = sceneRepository.findById(scene.getId());
            if (sceneOptional.isEmpty()) {

            }
            Scene scene2 = sceneOptional.get();
            // 通过工厂id获取专业id
            Factory factory = factoryRepository.findById(scene2.getFactoryId()).get();
            // 通过专业id获取工程id
            Major major = majorRepository.findById(factory.getMajorId()).get();
            String projectId = major.getProjectId();

            List<Role> role = roleService.getRolesByProjectId(projectId);
            if (!role.isEmpty()){
                for (Role role1 : role) {
                    SystemUser user = new SystemUser(role1.getId(), role1.getName());
                    systemUsers.add(user);
                    systemUserMap.put(role1.getId(), user);
                }
            }
            //System.out.println("系统用户信息初始化完成，共加载数据条数："+systemUsers.size());
        } catch (Exception e) {
            System.out.println("初始化系统用户信息失败:" + e.getMessage());
        }
        // 实体及数据项初始化：核心优化点（预生成UML ID）
        initDB_Entity(scene.getId());
        // 初始化实体关系
        initEntityRelations();
        // 初始功能模块
        initDB_Module(scene.getId());
        // 初始化数据流数据
        initDB_DataFlow(scene);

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
                for (Entity entity : entities) {
                    int entityId = entity.getId();
                    List<BusinessObjectDataItem> dbDataItems = businessObjectDataItemService.findByBusinessObjectId(entityId);
                    List<EntityDataItem> entityDataItems = new ArrayList<>();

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
                            entityDataItems.add(new EntityDataItem(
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
                EntityRelation entityRelation = new EntityRelation(entity1, entity2);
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

    // 初始化功能模块数据
    private void initDB_Module(String sceneId) {
        try {
            functionModules.clear();
            // 获取用例图信息，用例图即为模块
            List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
            //System.out.println("用例图数量：" + useCaseDiagramList.size());
            for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
                String moduleId = useCaseDiagram.getName() + "_ModuleId";
                String moduleName = useCaseDiagram.getName();
                List<FunctionPoint> functionPointList = new ArrayList<>();
                List<org.jdom2.Element> derivativeSystemUseCaseList = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent());
                for (org.jdom2.Element derivativeSystemUseCase : derivativeSystemUseCaseList) {
                    if (derivativeSystemUseCase.isRootElement())
                        continue;
                    String useCaseId = derivativeSystemUseCase.getAttributeValue("value") + "_ID";
                    String useCaseName = derivativeSystemUseCase.getAttributeValue("value");
                    functionPointList.add(new FunctionPoint(useCaseId, useCaseName));
                }
                FunctionModule functionModule = new FunctionModule(moduleId, moduleName);
                functionModule.setFunctionPoints(functionPointList);
                functionModules.add(functionModule);
            }
        } catch (Exception e) {
            System.out.println("初始化功能模块信息失败:" + e.getMessage());
        }
    }

    // 初始化数据流数据
    private void initDB_DataFlow(Scene scene) {
        try {
            dataFlowDiagramInfos.clear();
            // 获取图形化的xml数据
            String sceneId = scene.getId();
            DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(sceneId);   
            //System.out.println("sceneId:"+sceneId);         
            String content = "";
            if (dataFlowDiagram != null && !dataFlowDiagram.getDfd1DrawioContent().isEmpty()) {
                content = dataFlowDiagram.getDfd1DrawioContent();
            }
            else {
                System.out.println("未找到数据流图形化数据");
                return;
            }
            
            // 清理XML内容，移除前言前的所有字符
            content = cleanXmlContent(content);
            //System.out.println(content);
    
            // 解析drawio格式的XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // 忽略XML声明前的注释和空白
            factory.setIgnoringComments(true);
            factory.setIgnoringElementContentWhitespace(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            try (InputStream is = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
                Document doc = builder.parse(is);
                doc.getDocumentElement().normalize();
                
                // 创建数据流图信息对象
                String diagramId = dataFlowDiagram.getId();
                String diagramName = scene.getName() != null ? scene.getName() : "数据流图";
                DataFlowDiagramInfo diagramInfo = new DataFlowDiagramInfo(diagramId, diagramName);
                
                // 使用XPath查询所有节点和连接线
                XPath xpath = XPathFactory.newInstance().newXPath();
                
                // 修改节点解析逻辑，提取type和value属性
                NodeList nodeList = (NodeList) xpath.evaluate(
                    "//mxCell[@vertex='1']", doc, XPathConstants.NODESET);
    
                for (int i = 0; i < nodeList.getLength(); i++) {
                    Node node = nodeList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {

                        Element element = (Element) node;
                        // 获取节点ID
                        String id = element.getAttribute("id");
                        // 获取节点类型（externalEntity/process/datastore）
                        String type = element.getAttribute("type");
                        // 获取节点名称（value属性）
                        String name = element.getAttribute("value");
                        //获取style
                        String style = element.getAttribute("style");
                        // 根据类型创建对应的XmlNode并添加到相应列表
                        XmlNode xmlNode = new XmlNode(id, name, type);
                        if ("html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.start".equals(style)){
                            diagramInfo.getOpaqueActions().add(xmlNode);
                        }

                        // 跳过无类型或无名称的无效节点
                        if (type == null || type.isEmpty() || name == null || name.isEmpty()) {
                            continue;
                        }
                        

                        switch (type) {
                            case "externalEntity":
                                diagramInfo.getInputPins().add(xmlNode); // 数据源节点
                                break;
                            case "process":
                                diagramInfo.getOpaqueActions().add(xmlNode); // 处理过程节点
                                break;
                            case "datastore":
                                diagramInfo.getDataStoreNodes().add(xmlNode); // 数据存储节点
                                break;
                            default:
                                System.out.println("未知节点类型: " + type + ", ID: " + id);
                        }
                    }
                }
    
                // 修改流解析逻辑，关联节点UML ID并提取流名称
                NodeList edgeList = (NodeList) xpath.evaluate(
                    "//mxCell[@edge='1']", doc, XPathConstants.NODESET);
    
                // 1. 创建节点ID到类型的映射表（用于判断节点类型）
                Map<String, String> nodeIdToTypeMap = new HashMap<>();
                diagramInfo.getInputPins().forEach(n -> nodeIdToTypeMap.put(n.getId(), n.getType()));
                diagramInfo.getOpaqueActions().forEach(n -> nodeIdToTypeMap.put(n.getId(), n.getType()));
                diagramInfo.getDataStoreNodes().forEach(n -> nodeIdToTypeMap.put(n.getId(), n.getType()));
    
                // 2. 先创建节点ID到UML ID的映射表
                Map<String, String> nodeIdToUmlIdMap = new HashMap<>();
                // 数据源节点
                diagramInfo.getInputPins().forEach(n -> nodeIdToUmlIdMap.put(n.getId(), n.getUmlId()));
                // 处理过程节点
                diagramInfo.getOpaqueActions().forEach(n -> nodeIdToUmlIdMap.put(n.getId(), n.getUmlId()));
                // 数据存储节点
                diagramInfo.getDataStoreNodes().forEach(n -> nodeIdToUmlIdMap.put(n.getId(), n.getUmlId()));
    
                for (int i = 0; i < edgeList.getLength(); i++) {
                    Node edgeNode = edgeList.item(i);
                    if (edgeNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element edgeElement = (Element) edgeNode;
                        String edgeId = edgeElement.getAttribute("id");
                        String source = edgeElement.getAttribute("source");
                        String target = edgeElement.getAttribute("target");
                        
                        // 3. 确定流类型：两个process节点之间的流为控制流，否则为数据流
                        String sourceType = nodeIdToTypeMap.getOrDefault(source, "");
                        String targetType = nodeIdToTypeMap.getOrDefault(target, "");
                        String flowType = ("process".equals(sourceType) && "process".equals(targetType)) 
                            ? "controlFlow" 
                            : "objectFlow";
                        
                        // 4. 查找流的文本节点获取名称（Text_Fxx节点）
                        String flowName = "";
                        NodeList childNodes = edgeElement.getChildNodes();
                        for (int j = 0; j < childNodes.getLength(); j++) {
                            Node child = childNodes.item(j);
                            if (child instanceof Element && "mxCell".equals(child.getNodeName())) {
                                Element textElement = (Element) child;
                                if ("1".equals(textElement.getAttribute("vertex"))) {
                                    flowName = textElement.getAttribute("value");
                                    break;
                                }
                            }
                        }
                        
                        // 创建流对象
                        XmlFlow xmlFlow = new XmlFlow(edgeId, source, target, flowType);
                        xmlFlow.setName(flowName);
                        
                        // 设置流的源和目标UML ID
                        xmlFlow.setSourceUmlId(nodeIdToUmlIdMap.get(source));
                        xmlFlow.setTargetUmlId(nodeIdToUmlIdMap.get(target));
                                
                        // 5. 根据流类型添加到相应列表
                        if ("controlFlow".equals(flowType)) {
                            diagramInfo.getControlFlows().add(xmlFlow);
                        } else {
                            diagramInfo.getObjectFlows().add(xmlFlow);
                        }
                    }
                }
    
                dataFlowDiagramInfos.add(diagramInfo);
                System.out.println("成功解析数据流图: " + diagramName + ", 节点数: " + 
                    (diagramInfo.getOpaqueActions().size() + diagramInfo.getDataStoreNodes().size() + 
                     diagramInfo.getInputPins().size()) + ", 流数: " +
                    (diagramInfo.getObjectFlows().size() + diagramInfo.getControlFlows().size()));
            }
            } catch (ParserConfigurationException | SAXException | IOException e) {
                System.out.println("解析数据流图XML失败: " + e.getMessage());
                e.printStackTrace();
            } 
        catch (Exception e) {
            System.out.println("初始化数据流信息失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 清理XML内容的方法
    private String cleanXmlContent(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        // 移除XML声明前的所有内容
        int xmlStartIndex = content.indexOf("<?xml");
        if (xmlStartIndex > 0) {
            content = content.substring(xmlStartIndex);
        }
        
        // 移除UTF-8 BOM头（如果存在）
        if (content.startsWith("\ufeff")) {
            content = content.substring(1);
        }
        
        // 修剪前后空白
        return content.trim();
    }

    // 从样式中判断节点类型
    private String getNodeTypeFromStyle(String style) {
        if (style == null || style.isEmpty()) {
            return "unknown";
        }
        
        // 根据drawio样式判断节点类型
        if (style.contains("shape=process")) {
            return "opaqueAction"; // 处理过程
        } else if (style.contains("shape=data")) {
            return "dataStore"; // 数据存储
        } else if (style.contains("shape=terminator") || style.contains("shape=start")) {
            return "inputPin"; // 数据源/终点
        }
        return "unknown";
    }
    
    // 解析节点名称
    private String parseNodeName(String value) {
        if (value == null || value.isEmpty()) {
            return "未命名节点";
        }
        
        // 简单解析HTML格式的名称 (drawio通常用HTML格式存储节点内容)
        Pattern pattern = Pattern.compile("<div[^>]*>(.*?)</div>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(value);
        if (matcher.find()) {
            return matcher.group(1).replaceAll("<[^>]+>", "").trim();
        }
        
        return value.trim();
    }
    
    // 解析节点描述
    private String parseNodeDescription(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        
        // 简单提取多行描述
        String plainText = value.replaceAll("<[^>]+>", "\n").trim();
        // 合并多行并去除空行
        return plainText.replaceAll("\n+", "\n").trim();
    }
    
    // 判断是否为控制流
    private boolean isControlFlow(String style) {
        if (style == null) {
            return false;
        }
        // 控制流通常用虚线表示
        return style.contains("dashed=1") || style.contains("edgeStyle=orthogonalEdgeStyle;rounded=1;dashed=1");
    }


    // 辅助方法：根据业务对象ID，从缓存的entities中找到对应的Entity
    private Entity findEntityById(Integer businessObjectId) {
        if (businessObjectId == null || entities.isEmpty()) {
            return null;
        }
        // 遍历缓存的实体列表，匹配ID（业务对象ID=Entity的id）
        for (Entity entity : entities) {
            if (entity.getId() == businessObjectId.intValue()) {
                return entity;
            }
        }
        return null; // 未找到返回null
    }

    /**
     * 生成 UML 模型头
     *
     * @return 返回 UML 模型头的 XML 字符串
     */
    private String generateUmlModelHeader() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<xmi:XMI xmi:version=\"20131001\" xmlns:xmi=\"http://www.omg.org/spec/XMI/20131001\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:BusinessBoundaryNode=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8\" xmlns:BusinessDataflowDiagram=\"http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9\" xmlns:BusinessFlowDiagram=\"http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9\" xmlns:BusinessObjectNode=\"http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0\" xmlns:BusinessRoleNode=\"http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0\" xmlns:BusinessScenarioNode=\"http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioRelationships=\"http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioUnitNode=\"http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2\" xmlns:BusinessStateMachineNode=\"http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0\" xmlns:BusinessStateMachineRefinement=\"http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessUseCaseNode=\"http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2\" xmlns:DataflowOneFlow=\"http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2\" xmlns:DataflowOneNode=\"http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2\" xmlns:EnterpriseNode=\"http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9\" xmlns:Entity=\"http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1\" xmlns:EntityObjectRefinement=\"http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1\" xmlns:EntityRelationships=\"http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1\" xmlns:ModuleAndUseCaseRefinement=\"http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9\" xmlns:ProcessNode=\"http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5\" xmlns:RoleAndUserRefinement=\"http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0\" xmlns:SystemAndBusinessUseCaseRefinement=\"http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3\" xmlns:SystemInteractObject=\"http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9\" xmlns:SystemInteractTransition=\"http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionControl=\"http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionDiagram=\"http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9\" xmlns:SystemModule=\"http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9\" xmlns:SystemModuleRelationships=\"http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9\" xmlns:SystemUseCaseNode=\"http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3\" xmlns:SystemUseCaseRelationships=\"http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3\" xmlns:SystemUserNode=\"http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0\" xmlns:ecore=\"http://www.eclipse.org/emf/2002/Ecore\" xmlns:uml=\"http://www.omg.org/spec/UML/20131001\" xsi:schemaLocation=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkZYbWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78b4bWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78VIbWEfCie9CaiW1dww http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3qs0Sy8EfCfD_nfswUzEA http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3rT5iy8EfCfD_nfswUzEA http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm4qYIcHEfCNePBS8L8VqA http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm54gIcHEfCNePBS8L8VqA http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkfobWEfCie9CaiW1dww http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXPC7LEfCqVsKRFCaAbg http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXVS7LEfCqVsKRFCaAbg http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2 /MOMRequirementProfile/BusinessUseCase.profile.uml#_iab3AHKgEfCiz768AhFuug http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1W3YbWEfCie9CaiW1dww http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1WtIbWEfCie9CaiW1dww http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Q0A00YbWEfCie9CaiW1dww http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRUXkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRcHkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVT4YHkREfCuaYjIgUJ1VA http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbLIcWEfCGfp6h1B-Tzw http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5 ../MOMRequirementProfile/ProcessAnalyze.profile.uml#_qNyMxIcTEfCGfp6h1B-Tzw http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvSS7UEfCRDeTnjAkHVQ http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQcnIcNEfCUvbg0rhJtzg http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTc8IcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdGIcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdNocqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdXocqEfCPMIyI_oAOag http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BaipIcWEfCGfp6h1B-Tzw http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbIYcWEfCGfp6h1B-Tzw http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVOAUIcNEfCUvbg0rhJtzg http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQckYcNEfCUvbg0rhJtzg http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvLC7UEfCRDeTnjAkHVQ\">\n");
        return xmlBuilder.toString();
    }

    /**
     * 生成 UML 模型尾
     *
     * @return 返回 UML 模型尾的 XML 字符串
     */
    private String generateUmlModelTail() {
        return "</xmi:XMI>\n";
    }
    List<String> opaqueAction_xml_list = new ArrayList<>();
    /**
     * 生成 UML 模型定义
     *
     * @return 返回 UML 模型定义的 XML 字符串
     */
    private ModelDefinitionResult generateUmlModelDefinition(Scene scene) {
        StringBuilder xmlBuilder = new StringBuilder();
        List<ActorEntity> allActorList = new ArrayList<>();
        List<UseCaseEntity> allUseCaseList = new ArrayList<>(); // 汇总所有业务用例
        if (scene != null) {
            xmlBuilder.append("  <uml:Model xmi:id=\"")
                    .append(scene.getId())
                    .append("\" name=\"")
                    .append(escapeXml(scene.getName()))
                    .append("\">\n");
            xmlBuilder.append("    <!-- 系统分析顶层Package -->\n");
            xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemAnalyzePackageID\" name=\"SystemAnalyze\">\n");

            // 生成概念实体定义Package
            xmlBuilder.append(generateConceptEntityPackage(scene.getId()));

            // 生成系统用户Package
            xmlBuilder.append(generateSystemUserPackage());

            // 获取当前场景的用例包和业务用例
            UseCasePackageResult packageResult = generateSystemUseCasePackage(scene.getId());
            xmlBuilder.append(packageResult.xmlContent);
            allActorList.addAll(packageResult.actorList);
            allUseCaseList.addAll(packageResult.useCaseList); // 收集业务用例

            // 生成功能模块Package
            xmlBuilder.append(generateFunctionModulePackage(scene.getId()));

            // 生成系统交互Package
            List<String> idList = systemInteractiveTimeService.getAllSITDiagramIds();
            //System.out.println("生成系统交互Package：" +idList);
            // for (String id : idList) {
            //     xmlBuilder.append(generateSystemInteractionPackage(id));
            // }
            // 使用测试数据
            System.out.println("使用测试数据-生成系统交互Package：818285ea993d6ec701993d7477e00002");
            xmlBuilder.append(generateSystemInteractionPackage("818285ea993d6ec701993d7477e00002"));

            // 流程分析 【ay】
            // 根据 scene_id 查询flow_diagram_total表里面数据
            String scene_id = scene.getId();
            String scene_name = scene.getName();
            FlowDiagramTotal flowDiagramTotal = flowDiagramTotalRepository.findBySceneId(scene_id);
            if (flowDiagramTotal != null) {
                String content = flowDiagramTotal.getContent();
                // 查找所有type=SwimmingLaneElement的节点
                List<Map<String, Object>> swimmingLaneElementDataList = parseLaneInnerCells(content);


                List<String> edge_xml_list = new ArrayList<>(); // 添加用于存储edge标签的列表
                // 生成node
                String node = "";
                for (int i = 0; i < swimmingLaneElementDataList.size(); i++) {
                    Map<String, Object> swimmingLaneElementDataMap = swimmingLaneElementDataList.get(i);
//                        String id = "_ProcNode_" + swimmingLaneElementDataMap.get("id").toString();
                    String id = swimmingLaneElementDataMap.get("id").toString();
                    if (i == swimmingLaneElementDataList.size() - 1) {
                        node += id;
                    } else {
                        node += id + " ";
                    }

                    // 判断上下节点
                    String incoming = ""; // 上节点
                    String outgoing = ""; // 下节点
                    String edgeId = ""; // 边的ID
                    if (i == 0) {
                        // 第一个节点
                        incoming = "_Node_Start";
                        if (swimmingLaneElementDataList.size() > 1) {
                            outgoing = swimmingLaneElementDataList.get(1).get("id").toString();
                            edgeId = "_Edge_Start_To_" + outgoing;
                            // 生成从开始节点到第一个节点的边
                            String edge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + edgeId + "\" " +
                                    "source=\"" + incoming + "\" target=\"" + outgoing + "\"/>";
                            edge_xml_list.add(edge_xml);
                        } else {
                            outgoing = "_Node_End";
                            edgeId = "_Edge_Start_To_End";
                            // 生成从开始节点到结束节点的边
                            String edge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + edgeId + "\" " +
                                    "source=\"" + incoming + "\" target=\"" + outgoing + "\"/>";
                            edge_xml_list.add(edge_xml);
                        }
                    } else if (i == swimmingLaneElementDataList.size() - 1) {
                        // 最后一个节点
                        incoming = swimmingLaneElementDataList.get((i - 1)).get("id").toString();
                        outgoing = "_Node_End";
                        edgeId = "_Edge_" + incoming + "_To_End";
                        // 生成从前一个节点到结束节点的边
                        String edge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + edgeId + "\" " +
                                "source=\"" + incoming + "\" target=\"" + outgoing + "\"/>";
                        edge_xml_list.add(edge_xml);
                        // 生成从前一个节点到当前节点的边（如果不是第一个节点）
                        if (i > 0) {
                            String prevNodeId = swimmingLaneElementDataList.get((i - 1)).get("id").toString();
                            String currentEdgeId = "_Edge_" + prevNodeId + "_To_" + id;
                            String currentEdge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + currentEdgeId + "\" " +
                                    "source=\"" + prevNodeId + "\" target=\"" + id + "\"/>";
                            edge_xml_list.add(currentEdge_xml);
                        }
                    } else {
                        // 中间节点
                        incoming = swimmingLaneElementDataList.get((i - 1)).get("id").toString();
                        outgoing = swimmingLaneElementDataList.get((i + 1)).get("id").toString();
                        // 生成从前一个节点到当前节点的边
                        String prevEdgeId = "_Edge_" + incoming + "_To_" + id;
                        String prevEdge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + prevEdgeId + "\" " +
                                "source=\"" + incoming + "\" target=\"" + id + "\"/>";
                        edge_xml_list.add(prevEdge_xml);

                        // 生成从当前节点到后一个节点的边
                        String nextEdgeId = "_Edge_" + id + "_To_" + outgoing;
                        String nextEdge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + nextEdgeId + "\" " +
                                "source=\"" + id + "\" target=\"" + outgoing + "\"/>";
                        edge_xml_list.add(nextEdge_xml);
                    }

                    String value = swimmingLaneElementDataMap.get("value").toString();
                    String opaqueAction_xml = "<node xmi:type=\"uml:OpaqueAction\" xmi:id=\"" + id + "\" " +
                            "name=\" " + value + " \" incoming=\"" + incoming + "\" outgoing=\"" + outgoing + "\"/>";
                    opaqueAction_xml_list.add(opaqueAction_xml);

                }
                //String packagedElement_xml_start = "<packagedElement xmi:type=\"uml:Activity\" xmi:id=\"" + "_ProcFlow_Activity_" + scene.getId()
                //        + "\" name=\"" + scene_name + "\" node=\"" + node + "\" >";
                String packagedElement_xml_start = "<packagedElement xmi:type=\"uml:Activity\" xmi:id=\"" + "_ProcFlow_Activity_" + scene.getId()
                        + "\" name=\"" + scene_name + "\" node=\"" + node + "\" group=\"" + getSwimlaneIds(content) + "\" >";
                String packagedElement_xml_end = "</packagedElement>";


                xmlBuilder.append("      ").append("<!-- 流程分析图-->").append("\n");
                xmlBuilder.append("      ").append(packagedElement_xml_start).append("\n");
                for (String opaqueAction_xml : opaqueAction_xml_list) {
                    xmlBuilder.append("        ").append(opaqueAction_xml).append("\n");
                }
                // 添加edge标签的输出
                for (String edge_xml : edge_xml_list) {
                    xmlBuilder.append("        ").append(edge_xml).append("\n");
                }
                xmlBuilder.append("      ").append(packagedElement_xml_end).append("\n");
            }


            // 数据流分析 【ay】
//             xmlBuilder.append("\n    <!-- 数据流分析 --> \n");
// //            xmlBuilder.append("    <uml:Model xmi:id=\"_model_root\" name=\"DFD1Model\"> \n");
//             xmlBuilder.append("     <packagedElement xmi:type=\"uml:Activity\" xmi:id=\"" + "DFD1Model_").append(scene_id).append("\" name=\"").append(scene.getName()).append("\"> \n");
//             DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(scene_id);
//             if (dataFlowDiagram != null && !dataFlowDiagram.getContent().isEmpty()) {
//                 String content = dataFlowDiagram.getContent();
//                 JSONObject contentJSONObject = JSON.parseObject(content);


//                 // 1.处理过程节点 2.数据存储节点 3.数据源节点 4.数据流节点 5.控制流节点 6.处理过程与数据存储之间的流
//                 String[] keyNameArr = {"processes", "data_stores", "external_entities", "data_flows", "控制流节点key待定", "处理过程与数据存储之间的流key待定"};
//                 String[] xmlKeyNameArr = {"OpaqueAction", "DataStoreNode", "InputPin", "ObjectFlow", "ControlFlow", "ObjectFlow"};
//                 String[] nameArr = {"处理过程节点", "数据存储节点", "数据源节点", "数据流节点", "控制流节点", "处理过程与数据存储之间的流"};
//                 for (int i = 0; i < keyNameArr.length; i++) {
//                     String key = keyNameArr[i];
//                     xmlBuilder.append("      <!-- ").append(nameArr[i]).append(" --> \n"); // 注释
//                     JSONArray jSONArray = contentJSONObject.getJSONArray(key);
//                     if (jSONArray != null && !jSONArray.isEmpty()) {
//                         for (int j = 0; j < jSONArray.size(); j++) {
//                             JSONObject jSONObject = jSONArray.getJSONObject(j);
//                             String id = jSONObject.getString("id");
//                             String name = jSONObject.getString("name");
//                             if (key.contains("processes") || key.contains("data_stores") || key.contains("external_entities")) {
//                                 xmlBuilder.append("      <node xmi:type=\"uml:").append(xmlKeyNameArr[i]).append("\" xmi:id=\"").append(id).append("\" name=\"").append(name).append("\"/> \n");
//                             } else if (key.contains("ObjectFlow") || key.contains("ControlFlow")) {
//                                 String source = jSONObject.getString("source");
//                                 String destination = jSONObject.getString("destination");
//                                 xmlBuilder.append("      <edge xmi:type=\"uml:ObjectFlow\" xmi:id=\""+id+"\" source=\""+source+"\" target=\""+destination+"\"/> \n");
//                             }
//                         }
//                     }
//                 }
//             }

            // 生成数据流Package
            xmlBuilder.append(generateDataFlowPackage(scene.getId()));

            xmlBuilder.append("    </packagedElement>\n"); // 系统分析顶层Package的关闭节点

            xmlBuilder.append("\n");
            xmlBuilder.append("  </uml:Model>\n");
        } else {
            xmlBuilder.append("  <uml:Model xmi:id=\"uml:id\" name=\"UML_Model\">\n");
            //xmlBuilder.append("  </uml:Model>\n");
        }

//        System.out.println(xmlBuilder);

        return new ModelDefinitionResult(xmlBuilder.toString(), allActorList, allUseCaseList);
    }


    /**
     * 解析数据流图XML中的连线结构
     *
     * @param diagramContent 数据流图XML内容
     * @return 连线信息列表
     */
    private List<DataFlowEdge> parseDataFlowEdges(String diagramContent) {
        List<DataFlowEdge> edges = new ArrayList<>();

        if (diagramContent == null || diagramContent.isEmpty()) {
            return edges;
        }

        try {
            // 创建DocumentBuilderFactory和DocumentBuilder
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // 解析XML内容
            Document document = builder.parse(new InputSource(new StringReader(diagramContent)));
            document.getDocumentElement().normalize();

            // 使用XPath查找所有edge="1"的mxCell元素
            XPath xpath = XPathFactory.newInstance().newXPath();
            NodeList edgeNodeList = (NodeList) xpath.evaluate(
                    "//mxCell[@edge='1']",
                    document,
                    XPathConstants.NODESET
            );

            // 遍历找到的连线节点
            for (int i = 0; i < edgeNodeList.getLength(); i++) {
                Element element = (Element) edgeNodeList.item(i);

                // 创建连线对象
                DataFlowEdge edge = new DataFlowEdge();

                // 获取基本属性
                edge.setId(element.getAttribute("id"));
                edge.setSource(element.getAttribute("source"));
                edge.setTarget(element.getAttribute("target"));

                // 获取样式信息
                edge.setStyle(element.getAttribute("style"));

                // 解析连接点信息（如果存在）
                parseEdgeGeometry(element, edge);

                edges.add(edge);
            }

        } catch (ParserConfigurationException | SAXException | IOException | javax.xml.xpath.XPathExpressionException e) {
            System.out.println("解析数据流图连线时出错: " + e.getMessage());
            e.printStackTrace();
        }

        return edges;
    }

    /**
     * 解析连线的几何信息
     */
    private void parseEdgeGeometry(Element edgeElement, DataFlowEdge edge) {
        try {
            NodeList geometryNodes = edgeElement.getElementsByTagName("mxGeometry");
            if (geometryNodes.getLength() > 0) {
                Element geometryElement = (Element) geometryNodes.item(0);
                // 可以进一步解析相对位置等信息
                String relative = geometryElement.getAttribute("relative");
                edge.setRelative("1".equals(relative));
            }
        } catch (Exception e) {
            // 忽略几何信息解析错误
        }
    }

    /**
     * 数据流图连线数据结构
     */
    private static class DataFlowEdge {
        private String id;
        private String source;
        private String target;
        private String style;
        private boolean relative;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }

        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }

        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }

        public boolean isRelative() { return relative; }
        public void setRelative(boolean relative) { this.relative = relative; }

        @Override
        public String toString() {
            return "DataFlowEdge{" +
                    "id='" + id + '\'' +
                    ", source='" + source + '\'' +
                    ", target='" + target + '\'' +
                    ", style='" + style + '\'' +
                    ", relative=" + relative +
                    '}';
        }
    }

    /**
     * 从XML内容中提取所有泳道ID
     *
     * @param content XML字符串内容
     * @return 泳道ID列表组成的字符串，用空格分隔
     */
    private String getSwimlaneIds(String content) {
        StringBuilder swimlaneIds = new StringBuilder();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            XPath xpath = XPathFactory.newInstance().newXPath();
            // 查找所有类型为Swimlane的元素
            NodeList swimlaneNodes = (NodeList) xpath.evaluate(
                    "//mxCell[@type='swimlane']", document, XPathConstants.NODESET);

            for (int i = 0; i < swimlaneNodes.getLength(); i++) {
                Element element = (Element) swimlaneNodes.item(i);
                String id = element.getAttribute("id");
                if (id != null && !id.isEmpty()) {
                    if (swimlaneIds.length() > 0) {
                        swimlaneIds.append(" ");
                    }
                    swimlaneIds.append(id);
                }
            }
        } catch (Exception e) {
            System.out.println("解析泳道信息失败: " + e.getMessage());
        }

        return swimlaneIds.toString();
    }



    /**
     * 在xml字符串中 找所有的 type="SwimmingLaneElement" 的节点
     *
     * @param content XML字符串
     * @return 节点ListMap
     */
    public static List<Map<String, Object>> parseLaneInnerCells(String content) {
        List<Map<String, Object>> result = new ArrayList<>();
        try (InputStream in = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            // 基础安全&兼容设置
            dbf.setNamespaceAware(false);
            dbf.setIgnoringComments(true);       // 不需要依赖注释了
            dbf.setCoalescing(true);
            dbf.setIgnoringElementContentWhitespace(true);

            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(in);

            XPathFactory xpf = XPathFactory.newInstance();
            XPath xp = xpf.newXPath();

            // 直接选取所有泳道内元素
            NodeList nodes = (NodeList) xp.evaluate("//mxCell[@type='SwimmingLaneElement']",
                    doc, XPathConstants.NODESET);

            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                Map<String, Object> map = new LinkedHashMap<>();

                // 收集 mxCell 的所有属性
                NamedNodeMap attrs = el.getAttributes();
                for (int j = 0; j < attrs.getLength(); j++) {
                    Node a = attrs.item(j);
                    map.put(a.getNodeName(), a.getNodeValue());
                }

                // 收集第一个 mxGeometry 的属性（若存在）
                NodeList geos = el.getElementsByTagName("mxGeometry");
                if (geos.getLength() > 0) {
                    Element geo = (Element) geos.item(0);
                    Map<String, String> geoMap = new LinkedHashMap<>();
                    NamedNodeMap gattrs = geo.getAttributes();
                    for (int k = 0; k < gattrs.getLength(); k++) {
                        Node ga = gattrs.item(k);
                        geoMap.put(ga.getNodeName(), ga.getNodeValue());
                    }
                    map.put("geometry", geoMap);
                }

                result.add(map);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


    /**
     * 生成UML Profile标签定义（整合参与者和业务用例）
     *
     * @param actorList   所有参与者列表
     * @param useCaseList 所有业务用例列表
     * @param scene       对象
     * @return 整合后的Profile XML
     */
    private String generateUmlProfileTagDefinition(List<ActorEntity> actorList, List<UseCaseEntity> useCaseList, Scene scene) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- UML Profile标签定义 -->\n");

        // 生成实体Profile，包含实体、实体属性、实体关系
        xmlBuilder.append(generateEntityProfileDefinition());

        // 生成系统用户Profile
        xmlBuilder.append(generateSystemUserProfileDefinition());

        // 构建“参与者ID→系统用户ID”的映射
        Map<String, String> actorToSystemUserMap = new HashMap<>();
        for (ActorEntity actor : actorList) {
            if (actor.getId() == null || actor.getId().trim().isEmpty()) {
                continue;
            }
            // 生成与SystemUser标签xmi:id一致的映射关系
            String systemUserId = "_SystemUser_" + actor.getId().replace("Actor_", "").trim();
            actorToSystemUserMap.put(actor.getId().trim(), systemUserId);
        }

        // 生成系统用例参与者Profile
        xmlBuilder.append(generateSystemUseCaseActorProfileDefinition(actorList, actorToSystemUserMap));

        // 生成系统用例（业务用例）Profile（传入业务用例列表）
        xmlBuilder.append(generateSystemUseCaseProfileDefinition(useCaseList,scene));

        // 生成系统模块相关Profile
        xmlBuilder.append(generateSystemModuleProfileDefinition());

        //生成SystemUseCaseDiagram
        // 生成唯一xmi:id（使用用例ID加前缀确保唯一性）
        String diagramId = "_SystemUseCaseDiagram_" + scene.getId();
        List<String> useCaseIds = useCaseList.stream()
                .map(uc -> "_SystemUseCaseProfile_" + uc.getId()) // 假设系统用例Profile ID格式
                .collect(Collectors.toList());
        List<String> actorIds = actorList.stream()
                .map(actor -> "_SystemUseCaseActorProfile_" + actor.getId()) // 假设参与者Profile ID格式
                .collect(Collectors.toList());

        // 从associationList中提取不同类型的关系ID
        List<String> associationIds = new ArrayList<>();
        List<String> includeIds = new ArrayList<>();
        List<String> extendIds = new ArrayList<>();
        List<String> generalizationIds = new ArrayList<>();

        String basePackageId = "_SystemUseCasePackageID"; // 使用系统用例包ID
        String diagramName = scene.getName() + "SystemUseCase";

        xmlBuilder.append(generateSystemUseCaseDiagramProfileDefinition(
                diagramId,
                useCaseIds,
                actorIds,
                associationIds,
                includeIds,
                extendIds,
                generalizationIds,
                basePackageId,
                diagramName
        ));


        // 生成系统交互Profile
        // List<String> idList = systemInteractiveTimeService.getAllSITDiagramIds();
        // for (String id : idList) {
        //     xmlBuilder.append(generateSystemInteractionProfileDefinition(id));
        // }
        // 使用测试数据
        System.out.println("使用测试数据-生成系统交互Package：818285ea993d6ec701993d7477e00002");
        //查询真实数据
        //查询system_use_case_confirm表的数据，先根据场景id查询场景单元，再用场景单元id查询business_use_case表，再用business_use_case的id去system_use_case_confirm查询最终数据
        List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(scene.getId());
        ArrayList<String> SceneUnitIdS = new ArrayList<>();
        if (!sceneUnits.isEmpty()){
            for (SceneUnit sceneUnit : sceneUnits) {
                String id = sceneUnit.getId();
                SceneUnitIdS.add(id);
            }
        }
        ArrayList<String> BusinessUseCaseIds = new ArrayList<>();
        List<BusinessUseCase> BusinessUseCaseList = businessUseCaseRepository.findBySceneUnitIdIn(SceneUnitIdS);
        if(!BusinessUseCaseList.isEmpty()){
            for (BusinessUseCase businessUseCase : BusinessUseCaseList) {
                String id = businessUseCase.getId();
                BusinessUseCaseIds.add(id);
            }
        }
        List<SystemUseCaseConfirm> byBusinessUseCaseIdIn = systemUseCaseConfirmRepository.findSystemUseCaseConfirmByBusinessUseCaseIdIn(BusinessUseCaseIds);
        if (!byBusinessUseCaseIdIn.isEmpty()){
            for (SystemUseCaseConfirm systemUseCaseConfirm : byBusinessUseCaseIdIn) {
                xmlBuilder.append(generateSystemInteractionProfileDefinition(systemUseCaseConfirm.getId()));
            }
        }


        //xmlBuilder.append(generateSystemInteractionProfileDefinition("818285ea993d6ec701993d7477e00002"));

        // diagramId为系统交互图packagedElement xmi:type="uml:Interaction"的name标签的值
        // 获取系统用例确认信息，用于生成SystemInteractionDiagram Profile
        SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid("818285ea993d6ec701993d7477e00002");
        String interactionId = "_SystemInteraction_" + generateId();
        String diagramName2 = confirmSystemUseCase != null ? confirmSystemUseCase.getName() + "交互图" : "";
        //systemInteractIds为packagedEblement xmi:type="uml:Interaction"标签对里面lifeline xmi:type="uml:Lifeline"标签对的xmi:id值
        ArrayList<String> objects = new ArrayList<>();
        String userLifelineId = "_Lifeline_User_" + generateId();
        String uiPageLifelineId = "_Lifeline_UIPage_" + generateId();
        String middleLifelineId = "_Lifeline_MiddleService_" + generateId();
        String backendLifelineId = "_Lifeline_BackendService_" + generateId();
        String entityLifelineId = "_Lifeline_Entity_" + generateId();
        objects.add(userLifelineId);
        objects.add(uiPageLifelineId);
        objects.add(middleLifelineId);
        objects.add(backendLifelineId);
        objects.add(entityLifelineId);
        //messageIds为SystemInteractTransition:SystemInteractionMessage的xmi:id
        ArrayList<String> messageIds = new ArrayList<>();
        String messageProfileId = "_Profile_Message_" + generateId();
        String ui2middleMsgProfileId = "_Profile_Message_" + generateId();
        String middle2backendMsgProfileId = "_Profile_Message_" + generateId();
        String backend2entityMsgProfileId = "_Profile_Message_" + generateId();
        String entity2backendMsgProfileId = "_Profile_Message_" + generateId();
        String backend2middleMsgProfileId = "_Profile_Message_" + generateId();
        String middle2uiMsgProfileId = "_Profile_Message_" + generateId();
        messageIds.add(messageProfileId);
        messageIds.add(ui2middleMsgProfileId);
        messageIds.add(middle2backendMsgProfileId);
        messageIds.add(backend2entityMsgProfileId);
        messageIds.add(entity2backendMsgProfileId);
        messageIds.add(backend2middleMsgProfileId);
        messageIds.add(middle2uiMsgProfileId);

        // 生成系统交互图Profile定义
        xmlBuilder.append(generateSystemInteractionDiagramProfileDefinition(
                diagramName2, // diagramId
                objects, // lifelineInfos 空列表
                messageIds, // messageIds 空列表
                new ArrayList<>(), // combinedFragmentIds 空列表
                new ArrayList<>(), // systemInteractIds 空列表
                interactionId,     // baseInteractionId
                moduleProfileId,                // relatedModuleId 空字符串
                "",                // belongedScenarioId 空字符串
                diagramName        // diagramName
        ));


        List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findAll();
        FlowDiagram flowDiagram = null;
        // 流程分析 【ay】
        // 根据 scene_id 查询flow_diagram_total表里面数据
        String scene_id = scene.getId();
        //FlowDiagramTotal flowDiagramTotal = flowDiagramTotalRepository.findBySceneId(scene_id);
        //flow_diagram，查这张表的
        //根据scene_id查询use_case_diagram_id
        List<UseCaseDiagram> useCaseDiagramId = useCaseDiagramRepository.findIdBySceneId(scene_id);
        if (!useCaseDiagramId.isEmpty()){
            for (UseCaseDiagram s : useCaseDiagramId) {
                //根据use_case_diagram_id查询flow_diagram表的content
                flowDiagram = flowDiagramRepository.findByUseCaseDiagramId(s.getId());
            }
        }
        if (flowDiagram != null) {
            String content = flowDiagram.getContent();
            // 查找所有type= SwimmingLaneElement 的节点
            List<Map<String, Object>> swimmingLaneElementDataList = parseLaneInnerCells(content);

            List<String> processNode_xml_list = new ArrayList<>();

            // 生成node
            String node = "";
            for (int i = 0; i < swimmingLaneElementDataList.size(); i++) {
                Map<String, Object> swimmingLaneElementDataMap = swimmingLaneElementDataList.get(i);
                String id = "_ProcProfile_Node_" + swimmingLaneElementDataMap.get("id").toString();
                String value = swimmingLaneElementDataMap.get("value").toString();
                if (i == swimmingLaneElementDataList.size() - 1) {
                    node += id;
                } else {
                    node += id + " ";
                }
                String relatedSystemUseCase = "";
                // 查找与流程节点名称匹配的系统用例
                for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
                    // 解析用例图内容，找到匹配的系统用例
                    List<org.jdom2.Element> systemUseCases = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent());
                    // 添加空值检查，防止NullPointerException
                    if (systemUseCases != null) {
                        for (org.jdom2.Element systemUseCase : systemUseCases) {
                            String systemUseCaseName = systemUseCase.getAttributeValue("value");
                            // 当系统用例名称与流程节点名称匹配时
                            if (value.equals(systemUseCaseName)) {
                                // 使用系统用例的ID作为relatedSystemUseCase的值
                                //relatedSystemUseCase = "systemUseCase_" + systemUseCase.getAttributeValue("id");
                                relatedSystemUseCase = "_SystemUseCase_" + systemUseCase.getAttributeValue("xmi:id");
                                break;
                            }
                        }
                    }
                    if (!relatedSystemUseCase.isEmpty()) {
                        break;
                    }
                }

//                String base_ActivityNode = swimmingLaneElementDataMap.get("id").toString();
//                //截取base_ActivityNode，比如SwimmingLaneElement_申请处理_0，只保留申请处理、SwimmingLaneElement_TEST_0，只保留TEST
//                String s = extractNameFromBaseActivityNode(base_ActivityNode);
//                String nodeIdByName = findNodeIdByName(s, opaqueAction_xml_list);
//                String processNode_xml = "<ProcessNode:ProcessNode xmi:id=\"" + id + "\" relatedSystemUseCase=\"" + nodeIdByName + "\" base_ActivityNode=\"" + base_ActivityNode + "\"/>";
//                processNode_xml_list.add(processNode_xml);

            }
            List<UseCaseDiagram> diagramContent2 = useCaseDiagramRepository.findBySceneId(scene.getId());
            if (!diagramContent2.isEmpty()){
                for (UseCaseDiagram useCaseDiagram : diagramContent2) {
                    String diagramContent1 = useCaseDiagram.getDiagramContent();
                    List<UseCaseEntity> useCases = extractDerivativeSystemUseCases(diagramContent1);
                    if (!useCases.isEmpty()){
                        for (UseCaseEntity aCase2 : useCases) {
                            String profileId = "_SystemUseCaseProfile_" + aCase2.getId();
                            String base_ActivityNode = aCase2.getId().toString();
                            //截取base_ActivityNode，比如SwimmingLaneElement_申请处理_0，只保留申请处理、SwimmingLaneElement_TEST_0，只保留TEST
                            String s = extractNameFromBaseActivityNode(base_ActivityNode);
                            String nodeIdByName = findNodeIdByName(s, opaqueAction_xml_list);
                            String processNode_xml = "<ProcessNode:ProcessNode xmi:id=\"" + aCase2.getId() + "\" relatedSystemUseCase=\"" + profileId + "\" base_ActivityNode=\"" + base_ActivityNode + "\"/>";
                            processNode_xml_list.add(processNode_xml);
                        }
                    }
                }
            }


            // 修改relatedBusinessScenario属性值为需求XML中<BusinessBoundaryNode:BusinessBoundary>标签的xmi:id
            String relatedBusinessScenarioId = getBusinessBoundaryIdFromRequirementUML(); // 获取BusinessBoundary的ID
            String processAnalyze_xml_start = "<ProcessNode:ProcessAnalyze xmi:id=\"_ProcProfile_Analyze_" + scene.getId() + "\" " +
                    "nodeList=\"" + node + "\" " +
                    "relatedBusinessScenario=\"" + relatedBusinessScenarioId + "\" base_Activity=\"_ProcFlow_Activity_" + scene.getId() + "\"/>";


            xmlBuilder.append("  ").append("<!-- 2. 流程分析图：UML Profile 定义（关联业务场景与节点） -->").append("\n");
            xmlBuilder.append("  ").append(processAnalyze_xml_start).append("\n");
            for (String processNode_xml : processNode_xml_list) {
                xmlBuilder.append("  ").append(processNode_xml).append("\n");
            }
//            xmlBuilder.append("    </packagedElement>\n"); // SystemAnalyzePackage
//            xmlBuilder.append("  </uml:Model>\n");
        }

        // 生成数据流模块相关Profile
        xmlBuilder.append(generateDataFlowProfileDefinition());

        // 生成实体对象映射Profile
        xmlBuilder.append(generateEntityObjectMappingProfile());

        // 生成角色与用户映射Profile
        xmlBuilder.append(generateRoleAndUserMappingProfile());

        // 生成系统用例与业务用例映射Profile
        xmlBuilder.append(generateUseCaseMappingProfile(useCaseList));




//        System.out.println(xmlBuilder);

        return xmlBuilder.toString();
    }

    /**
     * 从base_ActivityNode格式的ID中提取名称部分
     * 例如：SwimmingLaneElement_申请处理_0 -> 申请处理
     *      SwimmingLaneElement_TEST_0 -> TEST
     *
     * @param baseActivityNode 原始节点ID字符串
     * @return 提取的名称部分
     */
    private String extractNameFromBaseActivityNode(String baseActivityNode) {
        if (baseActivityNode == null || baseActivityNode.isEmpty()) {
            return "";
        }

        // 使用正则表达式匹配格式：xxx_xxx_xxx，并提取中间部分
        Pattern pattern = Pattern.compile("^[^_]+_(.+)_[^_]+$");
        Matcher matcher = pattern.matcher(baseActivityNode);

        if (matcher.matches()) {
            return matcher.group(1);
        }

        // 如果不匹配预期格式，返回原字符串
        return baseActivityNode;
    }

    /**
     * 根据节点名称查找对应的xmi:id
     *
     * @param name 要查找的节点名称
     * @param opaqueActionXmlList 包含node标签的XML字符串列表
     * @return 匹配节点的xmi:id值，如果未找到则返回null
     */
    private String findNodeIdByName(String name, List<String> opaqueActionXmlList) {
        if (name == null || opaqueActionXmlList == null || opaqueActionXmlList.isEmpty()) {
            return null;
        }

        // 遍历opaqueAction_xml_list数组
        for (String nodeXml : opaqueActionXmlList) {
            // 检查是否包含目标名称
            String nameAttrPattern = "name=\"[^\"]*" + Pattern.quote(name) + "[^\"]*\"";
            if (nodeXml.matches(".*<node[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*" + nameAttrPattern + ".*")) {
                // 使用正则表达式提取xmi:id的值
                Pattern idPattern = Pattern.compile("xmi:id=\"([^\"]+)\"");
                Matcher matcher = idPattern.matcher(nodeXml);
                if (matcher.find()) {
                    return matcher.group(1); // 返回匹配的xmi:id值
                }
            }
        }

        return null; // 未找到匹配项
    }


    /**
     * 生成系统用例与业务用例映射Profile定义（SystemAndBusinessUseCaseRefinement:UseCaseMapping）
     * 该标签用于关联系统用例与业务用例
     */
    private String generateUseCaseMappingProfile(List<UseCaseEntity> useCaseList) {
        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("\n  <!-- 系统用例与业务用例映射Profile：关联系统用例与业务用例 -->\n");

        // 遍历用例列表，为系统用例和业务用例生成映射关系
        Map<String, String> businessToSystemMap = new HashMap<>();

        // 构建业务用例到系统用例的映射关系
        for (UseCaseEntity useCase : useCaseList) {
            if ("system".equals(useCase.getType())) {
                // 这里需要根据实际业务逻辑建立业务用例和系统用例的对应关系
                // 暂时使用简单的名称匹配方式
                String businessCaseId = findRelatedBusinessCaseId(useCase.getName());
                if (businessCaseId != null && !businessCaseId.isEmpty()) {
                    businessToSystemMap.put(businessCaseId, useCase.getId());
                }
            }
        }

        // 为每对映射关系生成标签
        for (Map.Entry<String, String> entry : businessToSystemMap.entrySet()) {
            String businessCaseId = entry.getKey();
            String systemCaseId = entry.getValue();

            // 生成唯一的Profile ID
            String profileId = generateUniqueId();

            // 生成基础Class ID（这里使用系统用例ID作为关联的Class）
            String baseClassId = systemCaseId.replace("SystemUseCase_", "_"); // 根据实际需要调整

            // 生成映射标签
            xmlBuilder.append("  <SystemAndBusinessUseCaseRefinement:UseCaseMapping ")
                    .append("xmi:id=\"").append(escapeXml(profileId)).append("\" ")
                    .append("base_Class=\"").append(escapeXml(baseClassId)).append("\" ")
                    .append("businessUseCase=\"").append(escapeXml(businessCaseId)).append("\" ")
                    .append("systemUseCase=\"").append(escapeXml(systemCaseId)).append("\" ")
                    .append("/>\n");
        }

        return xmlBuilder.toString();
    }


    /**
     * 根据系统用例名称查找相关的业务用例ID
     * @param systemUseCaseName 系统用例名称
     * @return 业务用例的xmi:id，如果未找到则返回空字符串
     */
    private String findRelatedBusinessCaseId(String systemUseCaseName) {
        // 根据实际业务逻辑实现业务用例和系统用例的关联
        // 这里可以使用名称匹配或其他业务规则
        // 例如：系统用例"系统登录"对应业务用例"用户登录"

        // 从缓存中查找BusinessUseCaseNode:BusinessUseCase的ID
        String id = getIdByTagNameAndName("BusinessUseCaseNode:BusinessUseCase", systemUseCaseName);
        return id != null ? id : "";
    }


    /**
     * 从需求UML中获取BusinessRoleNode:BusinessRole标签的xmi:id
     * @param roleName 角色名称
     * @return BusinessRole的xmi:id，如果未找到则返回空字符串
     */
    private String getBusinessRoleIdFromRequirementUML(String roleName) {
        // 从缓存中查找BusinessRoleNode:BusinessRole的ID
        // 可以通过角色名称匹配查找对应的业务角色
        String id = getIdByTagNameAndName("BusinessRoleNode:BusinessRole", roleName);
        return id != null ? id : "";
    }

    /**
     * 生成角色与用户映射Profile定义（RoleAndUserRefinement:UserMapping）
     * 该标签用于关联业务角色与系统用户
     */
    private String generateRoleAndUserMappingProfile() {
        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("\n  <!-- 角色与用户映射Profile：关联业务角色与系统用户 -->\n");

        // 遍历系统用户，为每个用户生成映射关系
        for (SystemUser systemUser : systemUsers) {
            // 生成唯一的Profile ID
            String profileId = generateUniqueId();

            // 获取业务角色ID（从需求UML中获取）
            String businessRoleId = getBusinessRoleIdFromRequirementUML(systemUser.getRoleName());

            // 如果找不到对应的业务角色，则跳过
            if (businessRoleId == null || businessRoleId.isEmpty()) {
                continue;
            }

            // 生成基础Class ID（这里使用系统用户的UML Actor ID作为关联的Class）
            String baseClassId = systemUser.getUmlActorId();

            // 生成系统用户节点ID
            String systemUserId = "_SystemUser_" + systemUser.getRoleId();

            // 生成映射标签
            xmlBuilder.append("  <RoleAndUserRefinement:UserMapping ")
                    .append("xmi:id=\"").append(escapeXml(profileId)).append("\" ")
                    .append("base_Class=\"").append(escapeXml(baseClassId)).append("\" ")
                    .append("businessRole=\"").append(escapeXml(businessRoleId)).append("\" ")
                    .append("systemUser=\"").append(escapeXml(systemUserId)).append("\" ")
                    .append("/>\n");
        }

        return xmlBuilder.toString();
    }



    /**
     * 生成实体对象映射Profile定义（EntityObjectRefinement:EntityObjectMapping）
     * 该标签用于关联业务对象与实体
     */
    private String generateEntityObjectMappingProfile() {
        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("\n  <!-- 实体对象映射Profile：关联业务对象与实体 -->\n");

        // 遍历所有实体，为每个实体生成映射关系
        for (Entity entity : entities) {
            // 生成唯一的Profile ID
            String profileId = generateUniqueId();

            // 获取业务对象ID（从需求UML中获取）
            String businessObjectId = getBusinessObjectIdFromRequirementUML(entity.getName());

            // 如果找不到对应的业务对象，则跳过
            if (businessObjectId == null || businessObjectId.isEmpty()) {
                continue;
            }

            // 生成映射标签
            xmlBuilder.append("  <EntityObjectRefinement:EntityObjectMapping ")
                    .append("xmi:id=\"").append(escapeXml(profileId)).append("\" ")
                    .append("base_Class=\"").append(escapeXml(entity.getUmlEntityId())).append("\" ")
                    .append("businessObject=\"").append(escapeXml(businessObjectId)).append("\" ")
                    .append("entities=\"").append(escapeXml(entity.getProfileId())).append("\" ")
                    .append("/>\n");
        }

        return xmlBuilder.toString();
    }

    /**
     * 从需求UML中获取BusinessObjectNode:BusinessObject标签的xmi:id
     * @param entityName 实体名称
     * @return BusinessObject的xmi:id，如果未找到则返回空字符串
     */
    private String getBusinessObjectIdFromRequirementUML(String entityName) {
        // 从缓存中查找BusinessObjectNode:BusinessObject的ID
        // 可以通过实体名称匹配查找对应的业务对象
        String id = getIdByTagNameAndName("BusinessObjectNode:BusinessObject", entityName);
        return id != null ? id : "";
    }


    /**
     * 从需求UML中获取BusinessBoundaryNode:BusinessBoundary标签的xmi:id
     * @return BusinessBoundary的xmi:id，如果未找到则返回空字符串
     */
    private String getBusinessBoundaryIdFromRequirementUML() {
        String id = getIdByTagNameAndName("BusinessBoundaryNode:BusinessBoundary", "");
        return id != null ? id : "";
    }
    //relatedModuleId
    String moduleProfileId = null;
    /**
     * 生成概念实体定义Package（修复Map遍历、UML ID生成、空值校验问题）
     *
     * @param sceneId 场景ID（用于后续扩展场景级数据过滤，当前保留）
     * @return 概念实体Package的XML字符串
     */
    private String generateConceptEntityPackage(String sceneId) {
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
                List<EntityDataItem> dataItemList = entityDataItemMap.getOrDefault(entityId, new ArrayList<>());

                if (dataItemList.isEmpty()) {
                    xmlBuilder.append("          <!-- 该实体无关联数据项 -->\n");
                } else {
                    xmlBuilder.append("          <!-- 实体数据项（UML Property） -->\n");
                    for (EntityDataItem dataItem : dataItemList) {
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
                List<EntityRelation> relationList = entityRelationMap.getOrDefault(entityId, new ArrayList<>());
                if (relationList.isEmpty()) {
                    xmlBuilder.append("          <!-- 该实体无关联关系 -->\n");
                } else {
                    xmlBuilder.append("        <!-- 实体关系定义 --> -->\n");
                    for (EntityRelation relation : relationList) {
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

    // 生成系统用户Package（使用缓存的系统用户信息）
    private String generateSystemUserPackage() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("      <!-- 系统用户Package -->\n");
        xmlBuilder.append("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemUserPackageID\" name=\"SystemUser\">\n");
        xmlBuilder.append("        <!-- 系统用户 -->\n");

        // 直接使用初始化好的systemUsers列表，避免重复查询数据库
        if (systemUsers.isEmpty()) {
            xmlBuilder.append("        <!-- 无可用的系统用户数据 -->\n");
        } else {
            for (SystemUser user : systemUsers) {
                xmlBuilder.append("        <!-- UML Actor表示 -->\n");
                xmlBuilder.append("        <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                        .append(user.getUmlActorId()) // 使用预生成的ID
                        .append("\" name=\"")
                        .append(escapeXml(user.getRoleName())) // 使用缓存的名称
                        .append("\"/>\n");
            }
        }

        xmlBuilder.append("      </packagedElement>\n");
        //System.out.println(xmlBuilder.toString());

        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例Package，使用新服务获取完整数据
     *
     * @param sceneId 场景ID
     */
    private UseCasePackageResult generateSystemUseCasePackage(String sceneId) {
        StringBuilder xmlBuilder = new StringBuilder();
        List<ActorEntity> packageActorList = new ArrayList<>();
        List<UseCaseEntity> packageUseCaseList = new ArrayList<>(); // 当前Package的业务用例
        xmlBuilder.append("      <!-- 系统用例Package -->\n");
        xmlBuilder.append("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemUseCasePackageID\" name=\"SystemUseCase\">\n");

        try {
            List<UseCaseDiagram> completeDiagrams = useCaseDiagramService.getCompleteList(sceneId);
            if (completeDiagrams == null || completeDiagrams.isEmpty()) {
                xmlBuilder.append("        <!-- 该场景下无可用的用例图 -->\n");
                xmlBuilder.append("      </packagedElement>\n");
                return new UseCasePackageResult(xmlBuilder.toString(), packageActorList, packageUseCaseList);
            }

            for (UseCaseDiagram diagram : completeDiagrams) {
                if (diagram.getId() == null || diagram.getId().trim().isEmpty() ||
                        diagram.getDiagramContent() == null || diagram.getDiagramContent().trim().isEmpty()) {
                    continue;
                }

                UseCasePackageResult diagramResult = generateUseCaseDiagramPackage(diagram);
                xmlBuilder.append(diagramResult.xmlContent);
                packageActorList.addAll(diagramResult.actorList);
                packageUseCaseList.addAll(diagramResult.useCaseList); // 收集当前图的业务用例
            }

        } catch (Exception e) {
            xmlBuilder.append("        <!-- 获取用例图内容失败：").append(escapeXml(e.getMessage())).append(" -->\n");
        }

        xmlBuilder.append("      </packagedElement>\n");
        return new UseCasePackageResult(xmlBuilder.toString(), packageActorList, packageUseCaseList);
    }

    /**
     * 生成用例图 Package
     *
     * @param useCaseDiagram 用例图实体（含 draw.io XML 格式的 content 字段）
     * @return 返回用例图 Package 的 XML 字符串
     */
    private UseCasePackageResult generateUseCaseDiagramPackage(UseCaseDiagram useCaseDiagram) {
        StringBuilder xmlBuilder = new StringBuilder();
        List<ActorEntity> actorList = new ArrayList<>();
        List<UseCaseEntity> useCaseList = new ArrayList<>(); // 当前图解析出的业务用例
        xmlBuilder.append("        <!-- 用例图Package -->\n");
        String diagramName = useCaseDiagram.getName() != null ? useCaseDiagram.getName() : "UseCaseDiagram_" + useCaseDiagram.getId();
        xmlBuilder.append("        <packagedElement xmi:type=\"uml:Package\" xmi:id=\"")
                .append(escapeXml(useCaseDiagram.getId().toString()))
                .append("\" name=\"")
                .append(escapeXml(diagramName))
                .append("\">\n");

        String content = useCaseDiagram.getDiagramContent();
        if (content != null && !content.isEmpty()) {
            try {
                Document drawioDoc = parseDrawioXml(content);
                Element rootElement = drawioDoc.getDocumentElement();
                NodeList mxCellList = rootElement.getElementsByTagName("mxCell");

                List<AssociationEntity> associationList = new ArrayList<>();

                // 解析并填充参与者和业务用例
                for (int i = 0; i < mxCellList.getLength(); i++) {
                    Node node = mxCellList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element mxCell = (Element) node;
                        parseMxCellElement(mxCell, actorList, useCaseList, associationList); // 解析到useCaseList
                    }
                }

                generateParticipantPackage(actorList, xmlBuilder);
                generateUseCaseXml(useCaseList, associationList, xmlBuilder);
                generateAssociationXml(associationList, actorList, useCaseList, xmlBuilder);

            } catch (Exception e) {
                xmlBuilder.append("          <!-- 用例图XML解析失败：").append(escapeXml(e.getMessage())).append(" -->\n");
            }
        } else {
            xmlBuilder.append("          <!-- 用例图content为空 -->\n");
        }

        xmlBuilder.append("        </packagedElement>\n");
        return new UseCasePackageResult(xmlBuilder.toString(), actorList, useCaseList); // 返回当前图的业务用例
    }

    // 生成参与者 Package
    private void generateParticipantPackage(List<ActorEntity> actorList, StringBuilder xmlBuilder) {
        if (actorList.isEmpty()) return;

        xmlBuilder.append("        <!-- 参与者（UML Actor） -->\n");
        for (ActorEntity actor : actorList) {
            xmlBuilder.append("        <packagedElement xmi:type=\"uml:Actor\" ")
                    .append("xmi:id=\"").append(escapeXml(actor.getId())).append("\" ")
                    .append("name=\"").append(actor.getName()).append("\"/>\n");
        }
    }

    /**
     * 生成用例（UML UseCase）XML片段（区分业务/系统用例）
     */
    private void generateUseCaseXml(List<UseCaseEntity> useCaseList, List<AssociationEntity> associationList, StringBuilder xmlBuilder) {
        if (useCaseList.isEmpty()) {
            return;
        }

        // 生成系统用例的XML的list
        List<UseCaseEntity> systemUseCaseList = useCaseList.stream().filter(uc -> "system".equals(uc.getType())).collect(Collectors.toList());

        // 构建“业务用例→系统用例”的关联映射（依据连接线数据）
        Map<String, List<UseCaseEntity>> businessToSystemMap = new HashMap<>();
        // 筛选“业务用例→系统用例”的关联关系（source=业务用例ID，target=系统用例ID）
        for (AssociationEntity association : associationList) {
            String sourceId = association.getSourceId();
            String targetId = association.getTargetId();
            if (sourceId.startsWith("BusinessUseCases_") && targetId.startsWith("SystemUseCase_")) {
                // 从系统用例列表中匹配目标系统用例
                UseCaseEntity matchedSystem = systemUseCaseList.stream()
                        .filter(uc -> uc.getId().equals(targetId))
                        .findFirst()
                        .orElse(null);
                if (matchedSystem != null) {
                    businessToSystemMap.computeIfAbsent(sourceId, k -> new ArrayList<>()).add(matchedSystem);
                }
            }
        }

        // 生成业务用例XML，并嵌套include标签引用系统用例
        xmlBuilder.append("        <!-- 业务用例（UML UseCase）：包含系统用例 -->\n");
        List<UseCaseEntity> businessUseCaseList = useCaseList.stream()
                .filter(uc -> "business".equals(uc.getType()))
                .collect(Collectors.toList());
        for (UseCaseEntity businessUseCase : businessUseCaseList) {
            String businessId = businessUseCase.getId();
            String businessName = businessUseCase.getName();
            List<UseCaseEntity> relatedSystems = businessToSystemMap.getOrDefault(businessId, new ArrayList<>());

            // 业务用例基础定义（标注“业务用例”构造型）
            xmlBuilder.append("        <packagedElement xmi:type=\"uml:UseCase\" ")
                    .append("xmi:id=\"").append(escapeXml(businessId)).append("\" ")
                    .append("name=\"").append(businessName).append("\">\n");

            // 嵌套include标签（包含关联的系统用例）
            if (relatedSystems.isEmpty()) {
                xmlBuilder.append("          <!-- 该业务用例无关联的系统用例 -->\n");
            } else {
                xmlBuilder.append("          <!-- 包含的系统用例 -->\n");
                for (UseCaseEntity system : relatedSystems) {
                    xmlBuilder.append("        <include xmi:type=\"uml:Include\" ")
                            .append("xmi:id=\"").append(generateUniqueId()).append("\" ") // include关系的唯一ID
                            .append("addition=\"").append(escapeXml(system.getId())).append("\"/>\n");
                }
            }

            // 3.3 闭合业务用例标签
            xmlBuilder.append("        </packagedElement>\n");
        }
    }

    // 生成功能模块（UML Package）
    private String generateFunctionModulePackage(String sceneId) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("      <!-- 系统功能模块Package -->\n");
        // 1. 生成系统模块图的根Class（系统模块图表示）
        String systemModuleDiagramClassId = "_SystemModuleDiagram_Class";
        xmlBuilder.append(String.format("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"%s\" name=\"系统模块图\">\n",
                systemModuleDiagramClassId));

        // 2. 生成每个功能模块对应的UML Class（系统模块定义）
        for (FunctionModule module : functionModules) {
            xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"%s\" name=\"%s\"/>\n",
                    module.getUmlPackageId(), module.getName()));
        }

        xmlBuilder.append("        <!-- 模块间层级关系的Association -->\n");
        // 3. 生成模块间层级关系的Association（示例：简单层级，实际需根据业务关系调整）
        // 假设存在父模块与子模块的层级关系，这里简化处理为第一个模块是父模块，其余为子模块
        if (functionModules.size() > 1) {
            FunctionModule parentModule = functionModules.get(0);
            for (int i = 1; i < functionModules.size(); i++) {
                FunctionModule childModule = functionModules.get(i);
                String associationId = "_Association_" + parentModule.getId() + "_" + childModule.getId();
                String ownedEnd1Id = "_OwnedEnd_" + childModule.getId() + "_" + parentModule.getId();
                String ownedEnd2Id = "_OwnedEnd_" + parentModule.getId() + "_" + childModule.getId();

                xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Association\" xmi:id=\"%s\" memberEnd=\"%s %s\">\n",
                        associationId, ownedEnd1Id, ownedEnd2Id));
                xmlBuilder.append(String.format("            <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"%s\" name=\"%s\" type=\"%s\" association=\"%s\"/>\n",
                        ownedEnd1Id, childModule.getName(), childModule.getUmlPackageId(), associationId));
                xmlBuilder.append(String.format("            <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"%s\" name=\"%s\" type=\"%s\" association=\"%s\"/>\n",
                        ownedEnd2Id, parentModule.getName(), parentModule.getUmlPackageId(), associationId));
                xmlBuilder.append("        </packagedElement>\n");
            }
        }

        // 4. 生成模块与用例映射的UML Class
        xmlBuilder.append("        <!-- 模块与用例映射 -->\n");
        for (FunctionModule module : functionModules) {
            for (FunctionPoint point : module.getFunctionPoints()) {
                String id = point.getId();
                String s = cleanHtmlTags(id);
                String mappingClassId = "_ModuleUseCaseMapping_" + module.getId() + "_" + s;

                String name = point.getName();
                String s1 = cleanHtmlTags(name);


                xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"%s\" name=\"ModuleUseCaseMappingfor%s\"/>\n",
                        mappingClassId, s1));
            }
        }

        // 5. 生成模块与业务边界映射的UML Class（简化：每个模块对应一个边界映射）
        xmlBuilder.append("        <!-- 模块与业务边界映射 -->\n");
        for (FunctionModule module : functionModules) {
            String boundaryMappingClassId = "_ModuleBoundaryMapping_" + module.getId();
            xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"%s\" name=\"ModuleBoundaryMappingfor%s\"/>\n",
                    boundaryMappingClassId, module.getName()));
        }

        // 系统模块图关闭标签
        xmlBuilder.append("      </packagedElement>\n");

        return xmlBuilder.toString();
    }

    private String cleanHtmlTags(String htmlStr) {
        if (htmlStr == null || htmlStr.isEmpty()) {
            return htmlStr;
        }
        // 使用正则表达式移除所有HTML标签
        return htmlStr.replaceAll("<[^>]*>", "");
    }

    // 生成系统交互图（UML Package）
    private String generateSystemInteractionPackage(String confirmUseCaseId) {
        // 1. 获取系统用例确认信息
        SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid(confirmUseCaseId);
        if (confirmSystemUseCase == null) {
            throw new IllegalArgumentException("系统用例确认信息不存在: " + confirmUseCaseId);
        }

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("      <!-- 系统交互图Package -->\n");
        // 2. 系统交互根包
        xmlBuilder.append("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemInteractionPackage\" name=\"SystemInteraction\">\n");

        // 3. 系统交互图（Interaction）
        String interactionId = "_SystemInteraction_" + generateId();
        xmlBuilder.append("        <packagedElement xmi:type=\"uml:Interaction\" xmi:id=\"").append(interactionId)
                .append("\" name=\"").append(confirmSystemUseCase.getName()).append("交互图\">\n");

        // 4. 提取业务信息
        String role = confirmSystemUseCase.getRole();
        String systemUsecaseName = confirmSystemUseCase.getName();
        String tbObjectName = confirmSystemUseCase.getObject();
        List<String> opSteps = extractOperationSteps(confirmSystemUseCase.getMain(), role);

        // 5. 生成所有交互对象的Lifeline
        List<LifelineInfo> lifelineInfos = generateLifelines(xmlBuilder, role, systemUsecaseName, tbObjectName);
        
        // 收集所有lifeline的xmi:id值作为systemInteractIds
        List<String> systemInteractIds = new ArrayList<>();
        for (LifelineInfo lifelineInfo : lifelineInfos) {
            systemInteractIds.add(lifelineInfo.id);
        }

        // 6. 生成消息及事件片段（基于实际业务步骤）
        generateMessagesAndEvents(xmlBuilder, lifelineInfos, opSteps, systemUsecaseName, tbObjectName);

        // 7. 生成组合片段（根据业务流程可能的分支）
        //generateCombinedFragments(xmlBuilder, lifelineInfos);

        // 8. 生成执行规约（对应完整的系统交互流程）
        //generateExecutionSpecifications(xmlBuilder, lifelineInfos);

        xmlBuilder.append("        </packagedElement>\n");
        xmlBuilder.append("      </packagedElement>\n");

        return xmlBuilder.toString();
    }

    // 生成数据流图（UML Package）
    private String generateDataFlowPackage(String sceneId) {
        if (dataFlowDiagramInfos.isEmpty()) {
            return "";
        }
        
        StringBuilder packagesBuilder = new StringBuilder();
        packagesBuilder.append("      <!-- 数据流图定义 -->\n");
        
        for (DataFlowDiagramInfo diagramInfo : dataFlowDiagramInfos) {
            packagesBuilder.append(generateDataFlowPackage(diagramInfo,sceneId));
        }
        
        return packagesBuilder.toString();
    }

     /**
     * 生成单个数据流图的UML包定义
     * @param diagramInfo 数据流图信息
     * @return 单个数据流包的XML片段
     */
    private String generateDataFlowPackage(DataFlowDiagramInfo diagramInfo,String sceneId) {
        StringBuilder packageBuilder = new StringBuilder();
        
        // 创建数据流图对应的活动图包
        packageBuilder.append("      <packagedElement xmi:type=\"uml:Activity\" xmi:id=\"").append(diagramInfo.getUmlPackageId()).append("\" name=\"").append(escapeXml(diagramInfo.getName())).append("\">\n");        
        
        // 添加所有节点
        // 1. 处理过程节点
        packageBuilder.append("      <!-- 处理过程节点 -->\n");
        for (XmlNode node : diagramInfo.getOpaqueActions()) {
            //截取掉_DataNode_0
            String umlId = node.getUmlId();
            String result2 = removeDataNodeSuffix(umlId);
            packageBuilder.append("        <node xmi:type=\"uml:OpaqueAction\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
        }
        
        // 2. 数据存储节点
        packageBuilder.append("      <!-- 数据存储节点 -->\n");
        for (XmlNode node : diagramInfo.getDataStoreNodes()) {
            //截取掉_DataNode_0
            String umlId = node.getUmlId();
            String result2 = removeDataNodeSuffix(umlId);
            packageBuilder.append("        <node xmi:type=\"uml:DataStoreNode\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
        }
        
        // 3. 数据源节点
        packageBuilder.append("      <!-- 数据源节点 -->\n");
        for (XmlNode node : diagramInfo.getInputPins()) {
            //截取掉_DataNode_0
            String umlId = node.getUmlId();
            String result2 = removeSuffix(umlId, "_DataNode_0");
            packageBuilder.append("        <node xmi:type=\"uml:InputPin\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
        }
        
        packageBuilder.append("      <!-- 数据流节点 -->\n");
        // 添加所有流
        // 1. 数据流
        for (XmlFlow flow : diagramInfo.getObjectFlows()) {
            if (flow.getSourceUmlId() == null || flow.getTargetUmlId() == null) {
                continue; // 跳过无效的流
            }
            //截取掉_DataNode_0
            String umlId = flow.getUmlId();
            String result2 = removeDataNodeSuffixV2(umlId);

            String sourceUmlId = flow.getSourceUmlId();
            String s = removeDataNodeSuffix(sourceUmlId);

            String targetUmlId = flow.getTargetUmlId();
            String s1 = removeDataNodeSuffix(targetUmlId);
            packageBuilder.append("        <edge xmi:type=\"uml:ObjectFlow\" xmi:id=\"").append(result2).append("\" source=\"").append(s).append("\" target=\"").append(s1).append("\"/>\n");
        }
        // 2. 控制流
        DataFlowDiagram bySceneId = dataFlowDiagramRepository.findBySceneId(sceneId);
        String dfd1DrawioContent = bySceneId.getDfd1DrawioContent();
        List<DataFlowEdge> dataFlowEdges = parseDataFlowEdges(dfd1DrawioContent);
        packageBuilder.append("      <!-- 控制流节点 -->\n");
        if (!dataFlowEdges.isEmpty()){
            for (DataFlowEdge dataFlowEdge : dataFlowEdges) {
                // 添加空值检查和长度检查
                String id = dataFlowEdge.getId();
                String source = dataFlowEdge.getSource();
                String target = dataFlowEdge.getTarget();

                // 确保字符串不为空且长度大于1才执行 substring(1)
                String edgeId = (id != null && id.length() > 1) ? id.substring(1) : id;
                String edgeSource = (source != null && source.length() > 1) ? source.substring(1) : source;
                String edgeTarget = (target != null && target.length() > 1) ? target.substring(1) : target;

                packageBuilder.append("        <edge xmi:type=\"uml:ControlFlow\" xmi:id=\"")
                        .append(edgeId)
                        .append("\" source=\"")
                        .append(edgeSource)
                        .append("\" target=\"")
                        .append(edgeTarget)
                        .append("\"/>\n");
            }
        }

        // 2. 控制流
//        for (XmlFlow flow : diagramInfo.getControlFlows()) {
//            if (flow.getSourceUmlId() == null || flow.getTargetUmlId() == null) {
//                continue; // 跳过无效的流
//            }
//
//            packageBuilder.append("        <edge xmi:type=\"uml:ControlFlow\" xmi:id=\"").append(flow.getUmlId()).append("\" source=\"").append(flow.getSourceUmlId()).append("\" target=\"").append(flow.getTargetUmlId()).append("\"/>\n");
//        }
        
        packageBuilder.append("      </packagedElement>\n");
        
        return packageBuilder.toString();
    }
    /**
     * 从umlId中移除"_DataNode_"及其后缀部分
     *
     * @param umlId 原始的UML ID字符串
     * @return 处理后的UML ID字符串
     */
    private String removeDataNodeSuffix(String umlId) {
        if (umlId == null || umlId.isEmpty()) {
            return umlId;
        }

        // 使用正则表达式移除"_DataNode_"及其后面的数字部分
        return umlId.replaceAll("_DataNode_\\d+", "");
    }

    private String removeDataNodeSuffixV2(String umlId) {
        if (umlId == null || umlId.isEmpty()) {
            return umlId;
        }

        // 使用正则表达式移除"_DataFlow_"及其后面的数字部分
        return umlId.replaceAll("_DataFlow_\\d+", "");
    }


    /**
     * 生成完整的实体相关Profile定义
     * 包含：实体Profile、实体属性Profile、实体关系Profile（按1:1/1:N/N:M动态匹配UML标签）
     *
     * @return 实体相关Profile的XML字符串
     */
    private String generateEntityProfileDefinition() {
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
                            .append("\" isPrimary=\"\"") // 预留：主键标识（可按需填充true/false）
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

    // 生成系统用户Profile定义
    private String generateSystemUserProfileDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- 系统用户Profile定义 -->\n");

        // 直接使用初始化好的systemUsers列表，避免重复查询数据库
        if (systemUsers.isEmpty()) {
            xmlBuilder.append("      <!-- 无可用的系统用户数据 -->\n");
        } else {
            for (SystemUser user : systemUsers) {
                xmlBuilder.append("  <SystemUserNode:SystemUser xmi:id=\"_SystemUserProfileId_")
                        .append(user.getUmlActorId()) // 使用预生成的ID
                        .append("\" name=\"")
                        .append(escapeXml(user.getRoleName())) // 使用缓存的名称
                        .append("\" base_Actor=\"")
                        .append(user.getUmlActorId()) // 使用预生成的ID
                        .append("\"/>\n");
            }
        }

        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例参与者 Profile 定义
     * 说明：
     * - xmi:id：本标签的唯一ID（动态生成，确保不重复）
     * - base_Actor：来自参与者的真实ID（如 Actor_工长，关联UML Actor标签的xmi:id）
     * - name：参与者的真实名称（如 工长，与参与者名称保持一致）
     * - associatedSystemUser：关联的SystemUser标签（系统用户）的唯一ID（如 _SystemUser_工长）
     *
     * @param actorList            参与者列表（提供base_Actor和name的数据源）
     * @param actorToSystemUserMap 参与者ID→系统用户ID的映射（提供associatedSystemUser的数据源）
     * @return 返回所有系统用例参与者的Profile定义XML字符串（支持多参与者）
     */
    private String generateSystemUseCaseActorProfileDefinition(List<ActorEntity> actorList, Map<String, String> actorToSystemUserMap) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("\n  <!-- 系统用例参与者Profile定义：关联参与者与系统用户 -->\n");

        for (ActorEntity actor : actorList) {
            if (actor.getId() == null || actor.getId().trim().isEmpty()) {
                continue;
            }

            // 1. 生成 uml:Actor 元素（基础UML元素）
            String actorId = "_Actor_" + actor.getId(); // 如 _Actor_Actor_123
            String actorName = escapeXml(actor.getName());

            xmlBuilder.append("  <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                    .append(actorId)
                    .append("\" name=\"")
                    .append(actorName)
                    .append("\"/>\n");

            // 2. 获取系统用户ID（来自映射表）
            //String systemUserId = actorToSystemUserMap.get(actor.getId());
            //if (systemUserId == null || systemUserId.isEmpty()) {
            //    System.out.println("未找到参与者 " + actorName + " 对应的系统用户ID，跳过生成Profile");
            //    continue;
            //}
            // 使用以下代码替代:
            int roleId = -1;
            String systemUserId = "";

            // 从系统用户列表中查找匹配的角色
            for (SystemUser systemUser : systemUsers) {
                if (actorName.equals(systemUser.getRoleName())) {
                    roleId = systemUser.getRoleId();
                    systemUserId = "_SystemUserProfileId__SystemUser_" + roleId;
                    break;
                }
            }

            // 如果没有找到匹配的系统用户，可以使用默认处理或跳过
            if (roleId == -1) {
                System.out.println("未找到参与者 " + actorName + " 对应的系统用户，使用默认ID");
                systemUserId = "_SystemUserProfileId__SystemUser_Default"; // 或者可以选择跳过该参与者
            }

            // 3. 生成 SystemUseCaseNode:SystemUseCaseActor Profile 标签
            String profileId = "_SystemUseCaseActorProfile_" + actor.getId();
            xmlBuilder.append("  <SystemUseCaseNode:SystemUseCaseActor ")
                    .append("xmi:id=\"").append(profileId).append("\" ")
                    .append("name=\"").append(actorName).append("\" ")
                    .append("base_Actor=\"").append(actorId).append("\" ")
                    .append("associatedSystemUser=\"").append(systemUserId).append("\"/>\n");
        }
        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例 Profile 定义（实际是业务用例的数据）
     *
     * @param useCaseList 业务用例列表
     * @return 返回系统用例 Profile 定义的 XML 字符串
     */
    private String generateSystemUseCaseProfileDefinition(List<UseCaseEntity> useCaseList,Scene scene) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("\n  <!-- 系统用例Profile定义 -->\n");

//        for (UseCaseEntity useCase : useCaseList) {
//            if ("derivative_system_use_case".equals(useCase.getType())) continue; // 只处理确认系统用例
//
//            String useCaseId = useCase.getId(); // 如 "SystemUseCase_ff808081..."
//            String useCaseName = useCase.getName();
//
//            // 1. 生成 uml:UseCase 标签（基础UML元素）
//            String umlUseCaseId = "_UseCase_" + useCaseId;
//            xmlBuilder.append("  <packagedElement xmi:type=\"uml:UseCase\" xmi:id=\"")
//                    .append(escapeXml(umlUseCaseId))
//                    .append("\" name=\"")
//                    .append(escapeXml(useCaseName))
//                    .append("\"/>\n");
//
//            // 2. 生成 SystemUseCaseNode:SystemUseCase Profile 标签
//            String profileId = "_SystemUseCaseProfile_" + useCaseId;
//            xmlBuilder.append("  <SystemUseCaseNode:SystemUseCase ")
//                    .append("xmi:id=\"").append(escapeXml(profileId)).append("\" ")
//                    .append("name=\"").append(escapeXml(useCaseName)).append("\" ")
//                    .append("type=\"FunctionUseCase\" ")
//                    .append("base_UseCase=\"").append(escapeXml(umlUseCaseId)).append("\"/>\n");
//        }

        //查询确认系统用例
        //先用场景id查询diagram_content在use_case_diagram表中，
        List<UseCaseDiagram> diagramContent = useCaseDiagramRepository.findBySceneId(scene.getId());
        if (!diagramContent.isEmpty()){
            for (UseCaseDiagram useCaseDiagram : diagramContent) {
                String diagramContent1 = useCaseDiagram.getDiagramContent();
                List<UseCaseEntity> useCases = extractDerivativeSystemUseCases(diagramContent1);
                if (!useCases.isEmpty()){
                    for (UseCaseEntity aCase2 : useCases) {
                        String useCaseId = aCase2.getId();
                        String useCaseName = aCase2.getName();
                        // 1. 生成 uml:UseCase 标签（基础UML元素）
                        String umlUseCaseId = "_UseCase_" + useCaseId;
                        xmlBuilder.append("  <packagedElement xmi:type=\"uml:UseCase\" xmi:id=\"")
                                .append(escapeXml(umlUseCaseId))
                                .append("\" name=\"")
                                .append(escapeXml(useCaseName))
                                .append("\"/>\n");
                        System.out.println(useCaseName + "============");
                        String s = cleanHtmlTags(useCaseName);
                        // 2. 生成 SystemUseCaseNode:SystemUseCase Profile 标签
                        String profileId = "_SystemUseCaseProfile_" + aCase2.getId();
                        xmlBuilder.append("  <SystemUseCaseNode:SystemUseCase ")
                                .append("xmi:id=\"").append(escapeXml(profileId)).append("\" ")
                                .append("name=\"").append(escapeXml(s)).append("\" ")
                                .append("type=\"FunctionUseCase\" ")
                                .append("base_UseCase=\"").append(escapeXml(umlUseCaseId)).append("\"/>\n");
                    }
                }
            }
        }

        return xmlBuilder.toString();
    }

    /**
     * 从XML内容中提取type="derivative_system_use_case"的节点并转换为UseCaseEntity列表
     *
     * @param diagramContent XML内容字符串
     * @return UseCaseEntity列表
     */
    private List<UseCaseEntity> extractDerivativeSystemUseCases(String diagramContent) {
        List<UseCaseEntity> useCaseList = new ArrayList<>();

        if (diagramContent == null || diagramContent.isEmpty()) {
            return useCaseList;
        }

        try {
            // 创建DocumentBuilderFactory和DocumentBuilder
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // 解析XML内容
            Document document = builder.parse(new InputSource(new StringReader(diagramContent)));
            document.getDocumentElement().normalize();

            // 使用XPath查找所有type="derivative_system_use_case"的mxCell元素
            XPath xpath = XPathFactory.newInstance().newXPath();
            NodeList nodeList = (NodeList) xpath.evaluate(
                    "//mxCell[@type='derivative_system_use_case']",
                    document,
                    XPathConstants.NODESET
            );

            // 遍历找到的节点
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);

                // 获取节点属性
                String id = element.getAttribute("id");
                String value = element.getAttribute("value");

                // 创建UseCaseEntity对象
                UseCaseEntity useCaseEntity = new UseCaseEntity();
                useCaseEntity.setId(id);
                useCaseEntity.setName(value);
                useCaseEntity.setType("system"); // 根据需求设置类型为system

                useCaseList.add(useCaseEntity);
            }

        } catch (ParserConfigurationException | SAXException | IOException | javax.xml.xpath.XPathExpressionException e) {
            System.out.println("解析XML内容时出错: " + e.getMessage());
            e.printStackTrace();
        }

        return useCaseList;
    }


    // 生成系统模块相关的profile定义
    private String generateSystemModuleProfileDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("  <!-- 系统模块Profile定义 -->\n");
        // 1. 系统模块图Profile（SystemModuleDiagram）
        String systemModuleDiagramClassId = "_SystemAnalyzePackageID";
        String systemModuleDiagramId = "_SystemModuleDiagram_" + UUID.randomUUID().toString().replace("-", "");
        // 收集所有模块的SystemModule Profile id作为modules数组
        List<String> moduleProfileIds = new ArrayList<>();
        // 收集所有层级关系的hasSubModule id作为hierarchy数组
        List<String> hierarchyIds = new ArrayList<>();

        xmlBuilder.append(String.format("<SystemModule:SystemModuleDiagram xmi:id=\"%s\" base_Package=\"%s\" ",
                systemModuleDiagramId, systemModuleDiagramClassId));
        xmlBuilder.append("modules=\"\" hierarchy=\"\" businessScenario=\"默认业务场景\"/>\n");

        // 2. 系统模块Profile（SystemModule）
        Map<String, String> moduleToProfileIdMap = new HashMap<>(); // 模块ID到Profile ID的映射
        for (FunctionModule module : functionModules) {
            moduleProfileId = "_SystemModule_" + module.getId();
            moduleToProfileIdMap.put(module.getId(), moduleProfileId);
            moduleProfileIds.add(moduleProfileId);

            // 收集可执行角色的Profile id（假设系统用户的umlActorId对应角色Profile id）
            List<String> executerIds = systemUsers.stream()
                    .map(SystemUser::getUmlActorId)
                    .collect(Collectors.toList());
            String executers = String.join(" ", executerIds);

            // isfunction：功能点模块（如果包含功能点则为true）
            boolean isFunction = !module.getFunctionPoints().isEmpty();

            xmlBuilder.append(String.format("  <SystemModule:SystemModule xmi:id=\"%s\" base_Class=\"%s\" ",
                    moduleProfileId, module.getUmlPackageId()));
            xmlBuilder.append(String.format("name=\"%s\" ",module.getName()));
            // 暂时没有模块描述，先注释掉
            // xmlBuilder.append(String.format("description=\"%s\" ",module.getDescription()));
            xmlBuilder.append(String.format("executer=\"%s\" isfunction=\"%s\"/>\n",
                    executers, isFunction));
        }

        // 3. 模块层级关系Profile（hasSubModule）
        if (functionModules.size() > 1) {
            FunctionModule parentModule = functionModules.get(0);
            String parentProfileId = moduleToProfileIdMap.get(parentModule.getId());
            for (int i = 1; i < functionModules.size(); i++) {
                FunctionModule childModule = functionModules.get(i);
                String childProfileId = moduleToProfileIdMap.get(childModule.getId());
                String associationId = "_Association_" + parentModule.getId() + "_" + childModule.getId();
                String hasSubModuleId = "_hasSubModule_" + parentModule.getId() + "_" + childModule.getId();
                hierarchyIds.add(hasSubModuleId);

                xmlBuilder.append(String.format("  <SystemModuleRelationships:hasSubModule xmi:id=\"%s\" superModule=\"%s\" subModule=\"%s\" base_Association=\"%s\"/>\n",
                        hasSubModuleId, parentProfileId, childProfileId, associationId));
            }
        }

        // 4. 模块与用例映射Profile（ModuleUseCaseMapping）
        for (FunctionModule module : functionModules) {
            String moduleProfileId = moduleToProfileIdMap.get(module.getId());
            for (FunctionPoint point : module.getFunctionPoints()) {
                String mappingClassId = "_ModuleUseCaseMapping_" + module.getId() + "_" + point.getId();
                String mappingId = "_ModuleUseCaseMapping_" + UUID.randomUUID().toString().replace("-", "");
                // 假设用例的Profile id为功能点ID（实际需关联真实用例ID）
                String useCaseId = "_UseCase_" + point.getId();
                String s = cleanHtmlTags(useCaseId);
                String s1 = cleanHtmlTags(mappingClassId);
                xmlBuilder.append(String.format("  <ModuleAndUseCaseRefinement:ModuleUseCaseMapping xmi:id=\"%s\" usecase=\"%s\" module=\"%s\" base_Class=\"%s\"/>\n",
                        mappingId, s, moduleProfileId, s1));
            }
        }

        // 5. 模块与业务边界映射Profile（ModuleBoundaryMapping）
        for (FunctionModule module : functionModules) {
            String moduleProfileId = moduleToProfileIdMap.get(module.getId());
            String boundaryMappingClassId = "_ModuleBoundaryMapping_" + module.getId();
            String boundaryMappingId = "_ModuleBoundaryMapping_" + UUID.randomUUID().toString().replace("-", "");
            // 假设业务边界的Profile id为模块关联的边界ID（实际需关联真实边界ID）
            String boundaryId = "_Boundary_" + module.getId();
            String relatedBusinessScenarioId = getBusinessBoundaryIdFromRequirementUML(); // 获取BusinessBoundary的ID
            xmlBuilder.append(String.format("  <ModuleAndUseCaseRefinement:ModuleBoundaryMapping xmi:id=\"%s\" base_Class=\"%s\" module=\"%s\" boundary=\"%s\"/>\n",
                    boundaryMappingId, boundaryMappingClassId, moduleProfileId, relatedBusinessScenarioId));
        }
        String relatedBusinessScenarioId = getBusinessBoundaryIdFromRequirementUML(); // 获取BusinessBoundary的ID
        // 更新系统模块图的modules和hierarchy属性（需要重新构建该标签，因为依赖子元素）
        // 这里采用替换方式处理，实际可优化为一次性构建
        String modulesStr = String.join(" ", moduleProfileIds);
        String hierarchyStr = String.join(" ", hierarchyIds);
        //String updatedDiagramTag = String.format("  <SystemModule:SystemModuleDiagram xmi:id=\"%s\" base_Class=\"%s\" name=\"%s\" modules=\"%s\" hierarchy=\"%s\" businessScenario=\"默认业务场景\"/>\n",
        //        systemModuleDiagramId, systemModuleDiagramClassId,modulesStr, modulesStr, hierarchyStr);
        String updatedDiagramTag = String.format("  <SystemModule:SystemModuleDiagram xmi:id=\"%s\" base_Package=\"%s\" name=\"%s\" modules=\"%s\" hierarchy=\"%s\" businessScenario=\"%s\"/>\n",
                systemModuleDiagramId, systemModuleDiagramClassId,modulesStr, modulesStr, hierarchyStr,relatedBusinessScenarioId);
        return xmlBuilder.toString().replaceFirst("<SystemModule:SystemModuleDiagram.*?>", updatedDiagramTag);
    }

    // 生成系统交互Profile定义
    private String generateSystemInteractionProfileDefinition(String confirmUseCaseId) {
        // 1. 获取系统用例确认信息
        SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid(confirmUseCaseId);
        if (confirmSystemUseCase == null) {
            throw new IllegalArgumentException("系统用例确认信息不存在: " + confirmUseCaseId);
        }

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- 系统交互Profile定义 -->\n");
        String role = confirmSystemUseCase.getRole();
        String systemUsecaseName = confirmSystemUseCase.getName();
        String tbObjectName = confirmSystemUseCase.getObject();
        List<String> opSteps = extractOperationSteps(confirmSystemUseCase.getMain(), role);

        // 2. 生成用户对象Profile
        String userLifelineId = "_Lifeline_User_" + generateId();
        String userProfileId = "_Profile_User_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:User xmi:id=\"").append(userProfileId).append("\" ");
        xmlBuilder.append("name=\"").append(role).append("\" ");
        xmlBuilder.append("base_Lifeline=\"").append(userLifelineId).append("\" ");
        //xmlBuilder.append("associatedSystemUser=\"").append(getSystemUserIdByRole(role)).append("\"/>\n");
        if(role != null){
            for (SystemUser user : systemUsers) {
                if (role.equals(user.getRoleName())){
                    xmlBuilder.append("associatedSystemUser=\"").append("_SystemUserProfileId_"+user.getUmlActorId()).append("\"/>\n");
                }
            }
        }else {
            xmlBuilder.append("associatedSystemUser=\"").append("").append("\"/>\n");
        }

        // 3. 生成UI页面Profile
        String uiPageLifelineId = "_Lifeline_UIPage_" + generateId();
        String uiPageProfileId = "_Profile_UIPage_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:UIPage xmi:id=\"").append(uiPageProfileId).append("\" ");
        String s = cleanHtmlTags(systemUsecaseName);
        xmlBuilder.append("name=\"").append(s).append("页面\" ");
        xmlBuilder.append("base_Lifeline=\"").append(uiPageLifelineId).append("\" ");
        xmlBuilder.append("associatedPage=\"").append(getAssociatedPageId(systemUsecaseName)).append("\" ");
        xmlBuilder.append("associatedComponent=\"").append(getAssociatedComponentId(systemUsecaseName)).append("\"/>\n");

        // 4. 生成实体对象Profile
        String entityLifelineId = "_Lifeline_Entity_" + generateId();
        String entityProfileId = "_Profile_Entity_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:EntityObject xmi:id=\"").append(entityProfileId).append("\" ");
        xmlBuilder.append("name=\"").append(tbObjectName).append("\" ");
        xmlBuilder.append("base_Lifeline=\"").append(entityLifelineId).append("\" ");
        xmlBuilder.append("keywords=\"").append(extractKeywords(tbObjectName)).append("\" ");
        xmlBuilder.append("associatedEntity=\"").append(getAssociatedEntityId(tbObjectName)).append("\"/>\n");

        // 5. 生成中台服务Profile
        String middleServiceLifelineId = "_Lifeline_MiddleService_" + generateId();
        //String middleServiceProfileId = "_Profile_MiddleService_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:MiddlePlatformService xmi:id=\"").append(middleLifelineId).append("\" ");
        String s1 = cleanHtmlTags(systemUsecaseName);
        xmlBuilder.append("name=\"").append(s1).append("-中台服务\" base_Lifeline=\"").append(middleServiceLifelineId).append("\" ");
        xmlBuilder.append("displayName=\"").append(s1).append("中台服务\"/>\n");

        // 6. 生成后台服务Profile
        String backendServiceLifelineId = "_Lifeline_BackendService_" + generateId();
        String backendServiceProfileId = "_Profile_BackendService_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:BackendService xmi:id=\"").append(backendServiceProfileId).append("\" ");
        String s2 = cleanHtmlTags(systemUsecaseName);
        xmlBuilder.append("name=\"").append(s2).append("-后台服务\" base_Lifeline=\"").append(backendLifelineId).append("\" ");
        xmlBuilder.append("displayName=\"").append(s2).append("后台服务\"/>\n");

        // 7. 生成系统交互消息Profile（基于实际业务步骤）
        generateInteractionMessageProfiles(xmlBuilder, userProfileId, uiPageProfileId,
                middleLifelineId, backendServiceProfileId,
                entityProfileId, opSteps, systemUsecaseName, tbObjectName);

        // 8. 生成组合片段Profile
        //generateCombinedFragmentProfiles(xmlBuilder);

        return xmlBuilder.toString();

    }

    //生成SystemUseCaseDiagram 表示一个系统用例图
    private String generateSystemUseCaseDiagramProfileDefinition(
            String diagramId,
            List<String> useCaseIds,
            List<String> actorIds,
            List<String> associationIds,
            List<String> includeIds,
            List<String> extendIds,
            List<String> generalizationIds,
            String basePackageId,
            String diagramName) {

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- 系统用例图Profile定义 -->\n");
        xmlBuilder.append("  <SystemUseCaseNode:SystemUseCaseDiagram ")
                .append("xmi:id=\"").append(escapeXml(diagramId)).append("\" ")
                .append("useCases=\"").append(String.join(" ", useCaseIds)).append("\" ")
                .append("actors=\"").append(String.join(" ", actorIds)).append("\" ")
                .append("name=\"").append(escapeXml(diagramName)).append("\" ")
                .append("associations=\"").append(String.join(" ", associationIds)).append("\" ")
                .append("includes=\"").append(String.join(" ", includeIds)).append("\" ")
                .append("extends=\"").append(String.join(" ", extendIds)).append("\" ")
                .append("generalizations=\"").append(String.join(" ", generalizationIds)).append("\" ")
                .append("refinedUnit=\"\" ") // 可根据需要填充
                .append("base_Package=\"").append(escapeXml(basePackageId)).append("\"/>\n");

        return xmlBuilder.toString();
    }
    
    // 生成数据流Profile定义
    private String generateDataFlowProfileDefinition() {
        // 先处理所有节点的incomings和outgoings计算
        for (DataFlowDiagramInfo diagramInfo : dataFlowDiagramInfos) {
            // 1. 处理数据存储节点
            for (XmlNode dataStore : diagramInfo.getDataStoreNodes()) {
                calculateNodeInOut(diagramInfo, dataStore);
            }
            
            // 2. 处理过程节点
            for (XmlNode process : diagramInfo.getOpaqueActions()) {
                calculateNodeInOut(diagramInfo, process);
            }

            calculateDataFlowProperties(diagramInfo);
        }

        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("  <!-- 数据流Profile定义 -->\n");

        for (DataFlowDiagramInfo diagramInfo : dataFlowDiagramInfos) {
            xmlBuilder.append("  <!-- 数据源 Profile -->\n");
            for (XmlNode node : diagramInfo.getInputPins()) {
                xmlBuilder.append("  <DataflowOneNode：DataSource xmi:id=\"").append(node.getProId()).append("\" ");
                // 如果不存在业务对象的id值，则不生成relatedObject属性
                String relatedObjectId = getIdByTagNameAndName("BusinessObjectNode:BusinessObject",node.getName());
                if (relatedObjectId != null) {
                    xmlBuilder.append("relatedObject=\"").append(relatedObjectId).append("\" ");
                }
                // 如果不存在角色的id值，则不生成relatedRole属性
                String relatedRoleId = getIdByTagNameAndName("BusinessRoleNode:BusinessRole",node.getName());
                if (relatedRoleId != null) {
                    xmlBuilder.append("relatedRole=\"").append(relatedRoleId).append("\" ");
                }
                
                xmlBuilder.append("base_ObjectNode=\"").append(node.getUmlId()).append("\"/>\n");
            }

            xmlBuilder.append("  <!-- 数据存储 Profile -->\n");
            for (XmlNode node : diagramInfo.getDataStoreNodes()) {
                xmlBuilder.append("  <DataflowOneNode:DataStore xmi:id=\"");
                String proId = node.getProId();
                if (proId != null && proId.length() > 15) {
                    xmlBuilder.append(proId.substring(15));
                } else {
                    xmlBuilder.append(proId); // 或者使用默认值
                }
                xmlBuilder.append("\" ");

                String incomingsStr = node.getIncomings().stream().collect(Collectors.joining(" "));
                // 修改 incomings 处理逻辑
                xmlBuilder.append("incomings=\"");
                if (!incomingsStr.equals("")) {
                    // 查找匹配的 DataflowOneFlow:LevelOneDataflow 标签的 xmi:id
                    String incomingsValue = findMatchingFlowXmiId(incomingsStr, diagramInfo.getObjectFlows());
                    xmlBuilder.append(incomingsValue.substring(15));
                } else {
                    xmlBuilder.append(incomingsStr);
                }
                xmlBuilder.append("\" ");

                // 修改 outgoings 处理逻辑
                String outgoingsStr = node.getOutgoings().stream().collect(Collectors.joining(" "));
                xmlBuilder.append("outgoings=\"");
                if (!outgoingsStr.equals("")) {
                    // 查找匹配的 DataflowOneFlow:LevelOneDataflow 标签的 xmi:id
                    String outgoingsValue = findMatchingFlowXmiId(outgoingsStr, diagramInfo.getObjectFlows());
                    xmlBuilder.append(outgoingsValue.substring(15));
                } else {
                    xmlBuilder.append(outgoingsStr);
                }
                xmlBuilder.append("\" ");

                String umlId = node.getUmlId();
                xmlBuilder.append("base_DataStoreNode=\"");
                if (umlId != null && umlId.length() > 11) {
                    xmlBuilder.append(umlId.substring(11));
                } else {
                    xmlBuilder.append(umlId);
                }
                xmlBuilder.append("\"");

                // 如果没有子元素，添加自闭合标签，否则添加完整标签
                if (node.getDescription() != null && !node.getDescription().isEmpty()) {
                    xmlBuilder.append(">\n")
                            .append("    <description>").append(escapeXml(node.getDescription())).append("</description>\n")
                            .append("  </DataflowOneNode:DataStore>\n");
                } else {
                    xmlBuilder.append("/>\n");
                }
            }


            xmlBuilder.append("  <!-- 处理过程 Profile -->\n");
            for (XmlNode node : diagramInfo.getOpaqueActions()) {
                xmlBuilder.append("  <DataflowOneNode:Procedure xmi:id=\"").append(removeDataNodePrefix(node.getProId())).append("\" ");
                //xmlBuilder.append("incomings=\"").append(node.getIncomings().stream().collect(Collectors.joining(" ")).substring(15)).append("\" ");
                // 对 incomings 属性的处理
                String incomingsRaw = node.getIncomings().stream().collect(Collectors.joining(" "));
                String incomingsMatching = findMatchingFlowXmiId(incomingsRaw, diagramInfo.getObjectFlows());
                String incomingsValue = incomingsMatching.length() > 15 ? incomingsMatching.substring(15) : "";
                xmlBuilder.append("incomings=\"").append(incomingsValue).append("\" ");

// 对 outgoings 属性的处理
                String substring = node.getOutgoings().stream().collect(Collectors.joining(" "));
                String matchingFlowXmiId = findMatchingFlowXmiId(substring, diagramInfo.getObjectFlows());
                String s = removeDataNodePrefix(matchingFlowXmiId);
                String outgoingsValue = s.length() > 15 ? s.substring(15) : "";
                xmlBuilder.append("outgoings=\"").append(outgoingsValue).append("\" ");

                //xmlBuilder.append("base_OpaqueAction=\"").append(node.getUmlId().substring(11)).append("\"");
                xmlBuilder.append("base_OpaqueAction=\"").append(node.getUmlId()).append("\"");

                // 如果没有子元素，添加自闭合标签，否则添加完整标签
                if (node.getDescription() != null && !node.getDescription().isEmpty()) {
                    xmlBuilder.append(">\n")
                            .append("    <description>").append(escapeXml(node.getDescription())).append("</description>\n")
                            .append("  </DataflowOneNode:Procedure>\n");
                } else {
                    xmlBuilder.append("/>\n");
                }
            }


            xmlBuilder.append("  <!-- 数据流 Profile -->\n");
            for (XmlFlow flow : diagramInfo.getObjectFlows()) {
                // 避免空指针：补全默认值
                String srcProId = flow.getSourceProId() != null ? flow.getSourceProId() : "";
                String dstProId = flow.getTargetProId() != null ? flow.getTargetProId() : "";
                String dataId = flow.getDataId() != null ? flow.getDataId() : "";

                xmlBuilder.append("  <DataflowOneFlow:LevelOneDataflow xmi:id=\"").append(removeDataNodePrefix2(flow.getProId())).append("\" ");

                // 安全截取srcProId
                String escapedSrcProId = escapeXml(srcProId);
                if (escapedSrcProId.length() >= 15) {
                    xmlBuilder.append("src=\"").append(escapedSrcProId.substring(15)).append("\" ");
                } else {
                    xmlBuilder.append("src=\"").append(escapedSrcProId).append("\" ");
                }

                // 安全截取dstProId
                String escapedDstProId = escapeXml(dstProId);
                if (escapedDstProId.length() >= 15) {
                    xmlBuilder.append("dst=\"").append(escapedDstProId.substring(15)).append("\" ");
                } else {
                    xmlBuilder.append("dst=\"").append(escapedDstProId).append("\" ");
                }

                // 安全截取dataId
                String escapedDataId = escapeXml(dataId);
                if (escapedDataId.length() >= 15) {
                    xmlBuilder.append("data=\"").append(escapedDataId.substring(15)).append("\" ");
                } else {
                    xmlBuilder.append("data=\"").append(escapedDataId).append("\" ");
                }

                // 安全截取UmlId
                String umlId = flow.getUmlId();
                if (umlId.length() >= 11) {
                    xmlBuilder.append("base_ObjectFlow=\"").append(umlId.substring(11)).append("\"/>\n");
                } else {
                    xmlBuilder.append("base_ObjectFlow=\"").append(umlId).append("\"/>\n");
                }
            }


            xmlBuilder.append("  <!-- 控制流 Profile -->\n");
            for (XmlFlow flow : diagramInfo.getControlFlows()) {
                String srcProId = flow.getSourceProId() != null ? flow.getSourceProId() : "";
                String dstProId = flow.getTargetProId() != null ? flow.getTargetProId() : "";

                xmlBuilder.append("  <DataflowOneNode:LevelOneControlFlow xmi:id=\"").append(flow.getProId()).append("\" ");

                // 安全处理srcProId
                if (srcProId.length() > 0) {
                    xmlBuilder.append("src=\"").append(escapeXml(srcProId)).append("\" ");
                } else {
                    xmlBuilder.append("src=\"\" ");
                }

                // 安全处理dstProId
                if (dstProId.length() > 0) {
                    xmlBuilder.append("dst=\"").append(escapeXml(dstProId)).append("\" ");
                } else {
                    xmlBuilder.append("dst=\"\" ");
                }

                // 安全截取UmlId
                String umlId = flow.getUmlId();
                if (umlId.length() >= 11) {
                    xmlBuilder.append("base_ControlFlow=\"").append(umlId.substring(11)).append("\"/>\n");
                } else {
                    xmlBuilder.append("base_ControlFlow=\"").append(umlId).append("\"/>\n");
                }
            }


            // 收集所有节点的proId
            List<String> nodeProIds = new ArrayList<>();
            // 添加处理过程节点
            diagramInfo.getOpaqueActions().forEach(node -> nodeProIds.add(node.getUmlId()));
            // 添加数据存储节点
            diagramInfo.getDataStoreNodes().forEach(node -> nodeProIds.add(node.getUmlId()));
            // 添加数据源节点
            diagramInfo.getInputPins().forEach(node -> nodeProIds.add(node.getUmlId()));
            // 收集所有流的proId
            List<String> flowProIds = new ArrayList<>();
            // 添加数据流
            diagramInfo.getObjectFlows().forEach(flow -> flowProIds.add(flow.getUmlId()));
            // 添加控制流
            diagramInfo.getControlFlows().forEach(flow -> flowProIds.add(flow.getUmlId()));
            // 生成DataflowOneDiagram标签
            xmlBuilder.append("  <DataflowOneNode:DataflowOneDiagram xmi:id=\"").append(diagramInfo.getProId()).append("\" ")
                    .append("nodes=\"").append(String.join(" ", nodeProIds)).append("\" ")
                    .append("flows=\"").append(String.join(" ", flowProIds)).append("\" ")
                    .append("refinedDfd0Node=\"\" ") // 根据实际需求填入关联的DFD0节点ID
                    .append("base_Activity=\"").append(diagramInfo.getUmlPackageId()).append("\"/>\n");

        }

        return xmlBuilder.toString();
    }

    // 添加辅助方法用于查找匹配的 xmi:id
    /**
     * 查找匹配的流XMI ID
     * @param dataValue 包含一个或多个dataId的字符串，用空格分隔
     * @param objectFlows 对象流列表
     * @return 匹配的proId，用空格分隔
     */
    private String findMatchingFlowXmiId(String dataValue, List<XmlFlow> objectFlows) {
        if (dataValue == null || dataValue.isEmpty() || objectFlows == null || objectFlows.isEmpty()) {
            return dataValue;
        }

        // 按空格分割输入值
        String[] dataIds = dataValue.trim().split("\\s+");
        List<String> matchedProIds = new ArrayList<>();

        // 遍历所有数据ID
        for (String dataId : dataIds) {
            // 查找匹配的流
            for (XmlFlow flow : objectFlows) {
                if (dataId.equals(flow.getDataId())) {
                    matchedProIds.add(flow.getProId());
                    break; // 找到匹配项后跳出内层循环
                }
            }
        }

        // 如果没有找到任何匹配项，返回原始值
        if (matchedProIds.isEmpty()) {
            return dataValue;
        }

        // 将匹配的proId用空格连接起来返回
        return String.join(" ", matchedProIds);
    }


    // 创建一个辅助方法来移除所有出现的"Pro__DataNode_0"
    private String removeDataNodePrefix(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        // 使用String.replace方法移除所有出现的"Pro__DataNode_0"
        return str.replace("Pro__DataNode_0", "");
    }

    private String removeDataNodePrefix2(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        // 使用String.replace方法移除所有出现的"Pro__DataFlow_0"
        return str.replace("Pro__DataFlow_0", "");
    }

    // 计算数据流的关键属性（dataId、sourceProId、targetProId）
    private void calculateDataFlowProperties(DataFlowDiagramInfo diagramInfo) {
        // 1. 先构建「节点UML ID → 节点对象」的映射，加速查询
        Map<String, XmlNode> umlIdToNodeMap = new HashMap<>();
        // 数据存储节点
        diagramInfo.getDataStoreNodes().forEach(node -> umlIdToNodeMap.put(node.getUmlId(), node));
        // 处理过程节点
        diagramInfo.getOpaqueActions().forEach(node -> umlIdToNodeMap.put(node.getUmlId(), node));
        // 数据源节点
        diagramInfo.getInputPins().forEach(node -> umlIdToNodeMap.put(node.getUmlId(), node));

        // 2. 遍历所有数据流，计算属性
        for (XmlFlow flow : diagramInfo.getObjectFlows()) {
            // 2.1 补全sourceProId：基于源节点UML ID获取对应节点的proId
            XmlNode sourceNode = umlIdToNodeMap.get(flow.getSourceUmlId());
            if (sourceNode != null) {
                flow.setSourceProId(sourceNode.getProId()); // 直接复用节点已有的proId，避免重复拼接
            }

            // 2.2 补全targetProId：基于目标节点UML ID获取对应节点的proId
            XmlNode targetNode = umlIdToNodeMap.get(flow.getTargetUmlId());
            if (targetNode != null) {
                flow.setTargetProId(targetNode.getProId()); // 直接复用节点已有的proId
            }

            // 2.3 计算dataId：按规则「输入节点含DataStore则取输入proId，否则取输出proId」
            String dataId = "";
            // 判断输入节点是否为数据存储节点
            if (sourceNode != null && "datastore".equals(sourceNode.getType())) {
                dataId = sourceNode.getProId();
            } 
            // 输入节点非数据存储，取输出节点proId
            else if (targetNode != null) {
                dataId = targetNode.getProId();
            }
            // 设置计算后的dataId
            flow.setDataId(dataId);
        }
    }
    // 通用的节点输入输出计算方法
    private void calculateNodeInOut(DataFlowDiagramInfo diagramInfo, XmlNode node) {
        List<String> incomingProIds = new ArrayList<>();
        List<String> outgoingProIds = new ArrayList<>();
        
        // 检查所有数据流
        for (XmlFlow flow : diagramInfo.getObjectFlows()) {
            // 流入当前节点的流
            if (flow.getTargetUmlId() != null && flow.getTargetUmlId().equals(node.getUmlId())) {
                String sourceProId = getNodeProIdByUmlId(diagramInfo, flow.getSourceUmlId());
                if (sourceProId != null) {
                    incomingProIds.add(sourceProId);
                }
            }
            // 从当前节点流出的流
            if (flow.getSourceUmlId() != null && flow.getSourceUmlId().equals(node.getUmlId())) {
                String targetProId = getNodeProIdByUmlId(diagramInfo, flow.getTargetUmlId());
                if (targetProId != null) {
                    outgoingProIds.add(targetProId);
                }
            }
        }
        
        // 检查所有控制流（处理过程节点可能有控制流）
        for (XmlFlow flow : diagramInfo.getControlFlows()) {
            // 流入当前节点的控制流
            if (flow.getTargetUmlId() != null && flow.getTargetUmlId().equals(node.getUmlId())) {
                String sourceProId = getNodeProIdByUmlId(diagramInfo, flow.getSourceUmlId());
                if (sourceProId != null) {
                    incomingProIds.add(sourceProId);
                }
            }
            // 从当前节点流出的控制流
            if (flow.getSourceUmlId() != null && flow.getSourceUmlId().equals(node.getUmlId())) {
                String targetProId = getNodeProIdByUmlId(diagramInfo, flow.getTargetUmlId());
                if (targetProId != null) {
                    outgoingProIds.add(targetProId);
                }
            }
        }
        
        node.setIncomings(incomingProIds);
        node.setOutgoings(outgoingProIds);
    }

    // 根据节点UML ID查找对应的proId
    private String getNodeProIdByUmlId(DataFlowDiagramInfo diagramInfo, String umlId) {
        // 检查处理过程节点
        for (XmlNode node : diagramInfo.getOpaqueActions()) {
            if (node.getUmlId().equals(umlId)) {
                return node.getProId();
            }
        }
        // 检查数据存储节点
        for (XmlNode node : diagramInfo.getDataStoreNodes()) {
            if (node.getUmlId().equals(umlId)) {
                return node.getProId();
            }
        }
        // 检查数据源节点
        for (XmlNode node : diagramInfo.getInputPins()) {
            if (node.getUmlId().equals(umlId)) {
                return node.getProId();
            }
        }
        return null;
    }
    
    // ------------------------------ 内部工具方法 ------------------------------

    /**
     * 解析 draw.io XML 字符串为 DOM Document 对象
     */
    private Document parseDrawioXml(String content) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // 忽略 XML 命名空间（draw.io XML 无复杂命名空间，避免解析干扰）
        factory.setNamespaceAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();

        // 将字符串转为输入流解析
        try (InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
            return builder.parse(inputStream);
        }
    }

    /**
     * 解析单个 mxCell 元素，分类提取参与者、用例、关系
     */
    private void parseMxCellElement(Element mxCell, List<ActorEntity> actorList,
                                    List<UseCaseEntity> useCaseList, List<AssociationEntity> associationList) {
        String id = mxCell.getAttribute("id");
        String type = mxCell.getAttribute("type"); // 元素类型（actor/business_use_case/system_use_case）
        String value = mxCell.getAttribute("value"); // 元素名称（如"工长"、"工序提检申请"）
        String edge = mxCell.getAttribute("edge"); // 是否为连接线（1=是，空=否）
        String source = mxCell.getAttribute("source"); // 关系源节点ID
        String target = mxCell.getAttribute("target"); // 关系目标节点ID
        String style = mxCell.getAttribute("style"); // 样式（辅助判断参与者：含shape=umlActor）

        //System.out.println("xml：type=" + type + "，shape=" + style);
        // 1. 提取参与者（Actor）：type=actor + style含shape=umlActor + ID以Actor_开头
        if ("actor".equals(type) && style.contains("shape=umlActor")) {
            ActorEntity actor = new ActorEntity();
            actor.setId(id);
            actor.setName(escapeXml(value)); // 转义特殊字符（如&、<、>）
            actorList.add(actor);
        }
        // 2. 提取用例（UseCase）：vertex=1（顶点元素，非连接线）+ 类型匹配
        else if ("1".equals(mxCell.getAttribute("vertex"))) {
            if ("business_use_case".equals(type) && id.startsWith("BusinessUseCases_")) {
                //应该查业务用例名称，业务用例与系统用例的关系，确认系统用例的个数,,需要改查的表待定
                addUseCaseToCollection(id, value, "business", useCaseList);
            } else if ("system_use_case".equals(type) && id.startsWith("SystemUseCase_")) {
                addUseCaseToCollection(id, value, "system", useCaseList);
            }
        }
        // 3. 提取关系（Association）：edge=1（连接线）+ 有source和target
        else if ("1".equals(edge) && !source.isEmpty() && !target.isEmpty()) {
            AssociationEntity association = new AssociationEntity();
            association.setId(generateUniqueId()); // 生成关系唯一ID
            association.setSourceId(source);
            association.setTargetId(target);
            associationList.add(association);
        }
    }

    /**
     * 向用例列表添加用例实体（通用方法，避免重复代码）
     */
    private void addUseCaseToCollection(String id, String name, String useCaseType, List<UseCaseEntity> useCaseList) {
        UseCaseEntity useCase = new UseCaseEntity();
        useCase.setId(id);
        useCase.setName(escapeXml(name));
        useCase.setType(useCaseType); // "business"=业务用例，"system"=系统用例
        useCaseList.add(useCase);
    }

    /**
     * 生成关联关系XML：仅保留参与者与业务用例的关系，严格映射drawio原始ID
     *
     * @param associationList 连接线关联关系（含drawio原始ID）
     * @param actorList       参与者列表（用于验证参与者ID）
     * @param useCaseList     用例列表（用于验证业务用例ID）
     * @param xmlBuilder      XML构建器
     */
    private void generateAssociationXml(List<AssociationEntity> associationList,
                                        List<ActorEntity> actorList,
                                        List<UseCaseEntity> useCaseList,
                                        StringBuilder xmlBuilder) {
        if (associationList.isEmpty() || actorList.isEmpty() || useCaseList.isEmpty()) {
            return;
        }

        // 1. 构建参与者和业务用例的ID校验集合（快速判断ID是否存在）
        Set<String> actorIdSet = actorList.stream().map(ActorEntity::getId).collect(Collectors.toSet());
        Set<String> businessUseCaseIdSet = useCaseList.stream().filter(uc -> "business".equals(uc.getType())).map(UseCaseEntity::getId).collect(Collectors.toSet());

        xmlBuilder.append("        <!-- 关联关系（UML Association）-->\n");

        // 2. 遍历关联关系，筛选有效关系并生成XML
        for (AssociationEntity association : associationList) {
            String connectorId = association.getId(); // drawio连接线原始ID（作为关联主ID）
            String sourceId = association.getSourceId();
            String targetId = association.getTargetId();

            // 2.1 确定参与者ID和业务用例ID（处理正向和反向关联）
            String actorId = null;
            String businessUseCaseId = null;

            // 情况1：source是参与者，target是业务用例
            if (actorIdSet.contains(sourceId) && businessUseCaseIdSet.contains(targetId)) {
                actorId = sourceId;
                businessUseCaseId = targetId;
            }
            // 情况2：source是业务用例，target是参与者（反向关联）
            else if (businessUseCaseIdSet.contains(sourceId) && actorIdSet.contains(targetId)) {
                actorId = targetId;
                businessUseCaseId = sourceId;
            }

            // 跳过非“参与者-业务用例”的关联
            if (actorId == null || businessUseCaseId == null) {
                continue;
            }

            // 关键修复：创建final副本变量（lambda引用副本，而非原变量）
            final String finalActorId = actorId;       // actorId的最终副本
            final String finalBusinessUseCaseId = businessUseCaseId; // businessUseCaseId的最终副本

            // 3. 生成两个端点的唯一ID（ownedEnd.xmi:id）
            String actorEndId = generateUniqueId(); // 参与者端ID（独立唯一）
            String businessEndId = generateUniqueId(); // 业务用例端ID（独立唯一）

            // 4. 生成参与者名称和业务用例名称（用于ownedEnd.name）
            // lambda中引用final副本变量finalActorId，而非原actorId
            String actorName = actorList.stream()
                    .filter(actor -> actor.getId().equals(finalActorId)) // 引用final副本
                    .map(ActorEntity::getName)
                    .findFirst()
                    .orElse("未知参与者");

            // lambda中引用final副本变量finalBusinessUseCaseId，而非原businessUseCaseId
            String businessName = useCaseList.stream()
                    .filter(uc -> uc.getId().equals(finalBusinessUseCaseId) && "business".equals(uc.getType())) // 引用final副本
                    .map(UseCaseEntity::getName)
                    .findFirst()
                    .orElse("未知业务用例");

            // 5. 生成符合格式的XML
            // 外层关联标签：xmi:id使用drawio连接线ID，memberEnd拼接两个端点ID
            xmlBuilder.append("        <packagedElement xmi:type=\"uml:Association\" ")
                    .append("xmi:id=\"").append(escapeXml(connectorId)).append("\" ") // 核心：使用drawio连接线ID
                    .append("memberEnd=\"").append(escapeXml(actorEndId)).append(" ").append(escapeXml(businessEndId)).append("\">\n");

            // 参与者端ownedEnd：type引用参与者原始ID，association绑定连接线ID
            xmlBuilder.append("          <ownedEnd xmi:type=\"uml:Property\" ")
                    .append("xmi:id=\"").append(escapeXml(actorEndId)).append("\" ") // 端点唯一ID
                    .append("name=\"").append(escapeXml(actorName)).append("\" ") // 参与者名称
                    .append("type=\"").append(escapeXml(actorId)).append("\" ") // 引用参与者原始ID（如Actor_工长）
                    .append("association=\"").append(escapeXml(connectorId)).append("\"/>\n"); // 绑定连接线ID

            // 业务用例端ownedEnd：type引用业务用例原始ID，association绑定连接线ID
            xmlBuilder.append("          <ownedEnd xmi:type=\"uml:Property\" ")
                    .append("xmi:id=\"").append(escapeXml(businessEndId)).append("\" ") // 端点唯一ID
                    .append("name=\"").append(escapeXml(businessName)).append("\" ") // 业务用例名称
                    .append("type=\"").append(escapeXml(businessUseCaseId)).append("\" ") // 引用业务用例原始ID（如BusinessUseCases_1）
                    .append("association=\"").append(escapeXml(connectorId)).append("\"/>\n"); // 绑定连接线ID

            // 闭合关联标签
            xmlBuilder.append("        </packagedElement>\n");
        }
    }

    /**
     * 生成唯一ID（参考原Service的generateId逻辑，确保UML元素ID不重复）
     */
    private String generateUniqueId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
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

    // ------------------------------ 内部数据实体（存储解析结果） ------------------------------

    /**
     * 参与者（Actor）实体
     */
    private static class ActorEntity {
        private String id; // 对应draw.io的mxCell.id（如Actor_工长）
        private String name; // 参与者名称（如工长）

        // Getter & Setter
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    /**
     * 用例（UseCase）实体
     */
    private static class UseCaseEntity {
        private String id; // 对应draw.io的mxCell.id（如BusinessUseCases_1、SystemUseCase_1）
        private String name; // 用例名称（如工序提检申请、整理提检资料）
        private String type; // 用例类型：business=业务用例，system=系统用例
        private boolean isBusinessUseCase = false; // 新增：是否为业务用例
        // Getter & Setter
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public boolean getIsBusinessUseCase(){
            return isBusinessUseCase;
        }

        public void setIsBusinessUseCase(boolean isBusinessUseCase){
            this.isBusinessUseCase = isBusinessUseCase;
        }
    }

    /**
     * 关系（Association）实体
     */
    private static class AssociationEntity {
        private String id; // 关系唯一ID（自定义生成）
        private String sourceId; // 源节点ID（如Actor_工长、BusinessUseCases_1）
        private String targetId; // 目标节点ID（如BusinessUseCases_1、SystemUseCase_1）

        // Getter & Setter
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getSourceId() {
            return sourceId;
        }

        public void setSourceId(String sourceId) {
            this.sourceId = sourceId;
        }

        public String getTargetId() {
            return targetId;
        }

        public void setTargetId(String targetId) {
            this.targetId = targetId;
        }
    }

    // ------------------------------ 内部系统交互处理 ------------------------------

    /**
     * 提取操作步骤
     *
     * @param funcSteps 功能步骤字符串
     * @param role      角色名称
     * @return 提取后的操作步骤列表
     */
    private List<String> extractOperationSteps(String funcSteps, String role) {
        List<String> opSteps = new ArrayList<>();
        if (funcSteps == null || funcSteps.isEmpty()) {
            return opSteps;
        }

        // 使用正则表达式提取步骤（如：1.xx。 2.xx。）
//        String regex = "(?<=\\d+\\.).*?(?=。)";
        String regex = "\\d+\\.(.*?)。";  // 捕获组 (.*?) 表示非贪婪匹配
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(funcSteps);

        while (matcher.find()) {
            String step = matcher.group();
            // 移除步骤中的角色名称
            if (role != null && !role.isEmpty()) {
                step = step.replaceFirst(role, "").trim();
            }
            opSteps.add(step);
        }

        return opSteps;
    }
    String middleLifelineId = "_Lifeline_MiddleService_" + generateId();
    String backendLifelineId = "_Lifeline_BackendService_" + generateId();
    /**
     * 生成所有交互对象的Lifeline，基于实际业务角色和用例
     */
    private List<LifelineInfo> generateLifelines(StringBuilder xmlBuilder, String role,
                                                 String systemUsecaseName, String tbObjectName) {
        List<LifelineInfo> lifelines = new ArrayList<>();

        // 1. 用户Lifeline
        String userLifelineId = "_Lifeline_User_" + generateId();
        LifelineInfo userInfo = new LifelineInfo(userLifelineId, role, "user");
        lifelines.add(userInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(userLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(role).append("\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", userInfo.coveredBy)).append("\"/>\n");

        // 2. UI页面Lifeline
        String uiPageLifelineId = "_Lifeline_UIPage_" + generateId();
        LifelineInfo uiPageInfo = new LifelineInfo(uiPageLifelineId, systemUsecaseName + "页面", "uiPage");
        lifelines.add(uiPageInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(uiPageLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(systemUsecaseName).append("页面\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", uiPageInfo.coveredBy)).append("\"/>\n");

        // 3. 中台服务Lifeline

        LifelineInfo middleInfo = new LifelineInfo(middleLifelineId, systemUsecaseName + "-中台服务", "middleService");
        lifelines.add(middleInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(middleLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(systemUsecaseName).append("-中台服务\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", middleInfo.coveredBy)).append("\"/>\n");

        // 4. 后台服务Lifeline

        LifelineInfo backendInfo = new LifelineInfo(backendLifelineId, systemUsecaseName + "-后台服务", "backendService");
        lifelines.add(backendInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(backendLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(systemUsecaseName).append("-后台服务\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", backendInfo.coveredBy)).append("\"/>\n");

        // 5. 实体对象Lifeline
        String entityLifelineId = "_Lifeline_Entity_" + generateId();
        LifelineInfo entityInfo = new LifelineInfo(entityLifelineId, tbObjectName + "-实体", "entity");
        lifelines.add(entityInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(entityLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(tbObjectName).append("-实体\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", entityInfo.coveredBy)).append("\"/>\n");

        return lifelines;
    }
    String messageId = "_Message_" + generateId();
    /**
     * 生成消息及事件片段，基于实际业务流程步骤
     */
    private void generateMessagesAndEvents(StringBuilder xmlBuilder, List<LifelineInfo> lifelines,
                                           List<String> opSteps, String systemUsecaseName, String tbObjectName) {
        // 获取各参与者的Lifeline
        LifelineInfo userLifeline = lifelines.stream().filter(l -> "user".equals(l.type)).findFirst().orElse(null);
        LifelineInfo uiPageLifeline = lifelines.stream().filter(l -> "uiPage".equals(l.type)).findFirst().orElse(null);
        LifelineInfo middleLifeline = lifelines.stream().filter(l -> "middleService".equals(l.type)).findFirst().orElse(null);
        LifelineInfo backendLifeline = lifelines.stream().filter(l -> "backendService".equals(l.type)).findFirst().orElse(null);
        LifelineInfo entityLifeline = lifelines.stream().filter(l -> "entity".equals(l.type)).findFirst().orElse(null);

        if (userLifeline == null || uiPageLifeline == null || middleLifeline == null ||
                backendLifeline == null || entityLifeline == null) {
            throw new IllegalStateException("无法找到必要的Lifeline信息");
        }

        // 存储所有消息ID，用于后续生成执行规约
        List<String> messageIds = new ArrayList<>();

        // 1. 生成用户到UI页面的消息（基于操作步骤）
        int stepNumber = 1;
        for (String opStep : opSteps) {
            String sendEventId = "_SendEvent_" + generateId();
            String receiveEventId = "_ReceiveEvent_" + generateId();

            messageIds.add(messageId);

            // 发送事件片段
            xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(sendEventId).append("\" ");
            xmlBuilder.append("name=\"步骤").append(stepNumber).append("发送\" covered=\"").append(userLifeline.id).append("\" message=\"").append(messageId).append("\"/>\n");

            // 接收事件片段
            xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(receiveEventId).append("\" ");
            xmlBuilder.append("name=\"步骤").append(stepNumber).append("接收\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(messageId).append("\"/>\n");

            // 消息定义
            xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(messageId).append("\" ");
            xmlBuilder.append("name=\"").append(opStep).append("\" sendEvent=\"").append(sendEventId).append("\" receiveEvent=\"").append(receiveEventId).append("\"/>\n");

            // 更新coveredBy
            userLifeline.coveredBy.add(sendEventId);
            uiPageLifeline.coveredBy.add(receiveEventId);

            stepNumber++;
        }

        // 2. UI页面到中台服务的消息
        String ui2middleSendId = "_SendEvent_" + generateId();
        String ui2middleReceiveId = "_ReceiveEvent_" + generateId();
        String ui2middleMsgId = "_Message_" + generateId();
        messageIds.add(ui2middleMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(ui2middleSendId).append("\" ");
        xmlBuilder.append("name=\"调用页面逻辑发送\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(ui2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(ui2middleReceiveId).append("\" ");
        xmlBuilder.append("name=\"调用页面逻辑接收\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(ui2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(ui2middleMsgId).append("\" ");
        xmlBuilder.append("name=\"调用").append(systemUsecaseName).append("页面逻辑\" sendEvent=\"").append(ui2middleSendId).append("\" receiveEvent=\"").append(ui2middleReceiveId).append("\"/>\n");

        uiPageLifeline.coveredBy.add(ui2middleSendId);
        middleLifeline.coveredBy.add(ui2middleReceiveId);

        // 3. 中台服务到后台服务的消息
        String middle2backendSendId = "_SendEvent_" + generateId();
        String middle2backendReceiveId = "_ReceiveEvent_" + generateId();
        String middle2backendMsgId = "_Message_" + generateId();
        messageIds.add(middle2backendMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2backendSendId).append("\" ");
        xmlBuilder.append("name=\"调用业务逻辑发送\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(middle2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2backendReceiveId).append("\" ");
        xmlBuilder.append("name=\"调用业务逻辑接收\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(middle2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(middle2backendMsgId).append("\" ");
        xmlBuilder.append("name=\"调用").append(systemUsecaseName).append("业务逻辑\" sendEvent=\"").append(middle2backendSendId).append("\" receiveEvent=\"").append(middle2backendReceiveId).append("\"/>\n");

        middleLifeline.coveredBy.add(middle2backendSendId);
        backendLifeline.coveredBy.add(middle2backendReceiveId);

        // 4. 后台服务到实体的消息
        String backend2entitySendId = "_SendEvent_" + generateId();
        String backend2entityReceiveId = "_ReceiveEvent_" + generateId();
        String backend2entityMsgId = "_Message_" + generateId();
        messageIds.add(backend2entityMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2entitySendId).append("\" ");
        xmlBuilder.append("name=\"调用实体发送\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(backend2entityMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2entityReceiveId).append("\" ");
        xmlBuilder.append("name=\"调用实体接收\" covered=\"").append(entityLifeline.id).append("\" message=\"").append(backend2entityMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(backend2entityMsgId).append("\" ");
        xmlBuilder.append("name=\"调用").append(tbObjectName).append("\" sendEvent=\"").append(backend2entitySendId).append("\" receiveEvent=\"").append(backend2entityReceiveId).append("\"/>\n");

        backendLifeline.coveredBy.add(backend2entitySendId);
        entityLifeline.coveredBy.add(backend2entityReceiveId);

        // 5. 实体到后台服务的返回消息
        String entity2backendSendId = "_SendEvent_" + generateId();
        String entity2backendReceiveId = "_ReceiveEvent_" + generateId();
        String entity2backendMsgId = "_Message_" + generateId();
        messageIds.add(entity2backendMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(entity2backendSendId).append("\" ");
        xmlBuilder.append("name=\"返回实体数据发送\" covered=\"").append(entityLifeline.id).append("\" message=\"").append(entity2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(entity2backendReceiveId).append("\" ");
        xmlBuilder.append("name=\"返回实体数据接收\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(entity2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(entity2backendMsgId).append("\" ");
        xmlBuilder.append("name=\"返回").append(tbObjectName).append("数据\" sendEvent=\"").append(entity2backendSendId).append("\" receiveEvent=\"").append(entity2backendReceiveId).append("\"/>\n");

        entityLifeline.coveredBy.add(entity2backendSendId);
        backendLifeline.coveredBy.add(entity2backendReceiveId);

        // 6. 后台服务到中台服务的返回消息
        String backend2middleSendId = "_SendEvent_" + generateId();
        String backend2middleReceiveId = "_ReceiveEvent_" + generateId();
        String backend2middleMsgId = "_Message_" + generateId();
        messageIds.add(backend2middleMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2middleSendId).append("\" ");
        xmlBuilder.append("name=\"返回业务数据发送\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(backend2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2middleReceiveId).append("\" ");
        xmlBuilder.append("name=\"返回业务数据接收\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(backend2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(backend2middleMsgId).append("\" ");
        xmlBuilder.append("name=\"返回").append(tbObjectName).append("数据\" sendEvent=\"").append(backend2middleSendId).append("\" receiveEvent=\"").append(backend2middleReceiveId).append("\"/>\n");

        backendLifeline.coveredBy.add(backend2middleSendId);
        middleLifeline.coveredBy.add(backend2middleReceiveId);

        // 7. 中台服务到UI页面的返回消息
        String middle2uiSendId = "_SendEvent_" + generateId();
        String middle2uiReceiveId = "_ReceiveEvent_" + generateId();
        String middle2uiMsgId = "_Message_" + generateId();
        messageIds.add(middle2uiMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2uiSendId).append("\" ");
        xmlBuilder.append("name=\"返回页面数据发送\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(middle2uiMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2uiReceiveId).append("\" ");
        xmlBuilder.append("name=\"返回页面数据接收\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(middle2uiMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(middle2uiMsgId).append("\" ");
        xmlBuilder.append("name=\"返回").append(tbObjectName).append("数据\" sendEvent=\"").append(middle2uiSendId).append("\" receiveEvent=\"").append(middle2uiReceiveId).append("\"/>\n");

        middleLifeline.coveredBy.add(middle2uiSendId);
        uiPageLifeline.coveredBy.add(middle2uiReceiveId);

        // 8. UI页面显示数据
        String uiSelfSendId = "_SendEvent_" + generateId();
        String uiSelfReceiveId = "_ReceiveEvent_" + generateId();
        String uiSelfMsgId = "_Message_" + generateId();
        messageIds.add(uiSelfMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(uiSelfSendId).append("\" ");
        xmlBuilder.append("name=\"显示数据发送\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(uiSelfMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(uiSelfReceiveId).append("\" ");
        xmlBuilder.append("name=\"显示数据接收\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(uiSelfMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(uiSelfMsgId).append("\" ");
        xmlBuilder.append("name=\"显示").append(tbObjectName).append("信息\" sendEvent=\"").append(uiSelfSendId).append("\" receiveEvent=\"").append(uiSelfReceiveId).append("\"/>\n");

        uiPageLifeline.coveredBy.add(uiSelfSendId);
        uiPageLifeline.coveredBy.add(uiSelfReceiveId);
    }

    /**
     * 生成系统交互图Profile定义 (SystemInteractionDiagram)
     *
     * @param diagramId 系统交互图的xmi:id
     * @param lifelineInfos 交互对象信息列表
     * @param messageIds 消息ID列表
     * @param combinedFragmentIds 组合片段ID列表
     * @param systemInteractIds 用户交互ID列表
     * @param baseInteractionId 关联的UML Interaction的xmi:id
     * @param relatedModuleId 关联的系统模块ID
     * @param belongedScenarioId 所属业务场景ID
     * @param diagramName 系统交互图名称
     * @return 系统交互图Profile定义的XML字符串
     */
    private String generateSystemInteractionDiagramProfileDefinition(
            String diagramId,
            List<String> lifelineInfos,
            List<String> messageIds,
            List<String> combinedFragmentIds,
            List<String> systemInteractIds,
            String baseInteractionId,
            String relatedModuleId,
            String belongedScenarioId,
            String diagramName) {

        StringBuilder xmlBuilder = new StringBuilder();

        // 收集所有系统交互对象的Profile ID
        List<String> systemInteractionObjectIds = new ArrayList<>();
        for (String lifeline : lifelineInfos) {
            // 根据lifeline类型生成对应的Profile ID
            if (!lifeline.isEmpty()) {
                systemInteractionObjectIds.add(lifeline);
            }
        }

        xmlBuilder.append("  <SystemInteractionDiagram:SystemInteractionDiagram ")
                .append("xmi:id=\"").append(escapeXml(diagramId)).append("\" ");

        // 添加名称属性
        if (diagramName != null && !diagramName.isEmpty()) {
            xmlBuilder.append("name=\"").append(escapeXml(diagramName)).append("\" ");
        } else {
            xmlBuilder.append("name=\"\" ");
        }

        // 添加systemInteractionObjects属性
        if (!systemInteractionObjectIds.isEmpty()) {
            xmlBuilder.append("systemInteractionObjects=\"");
            for (int i = 0; i < systemInteractionObjectIds.size(); i++) {
                if (i > 0) xmlBuilder.append(" ");
                xmlBuilder.append(escapeXml(systemInteractionObjectIds.get(i)));
            }
            xmlBuilder.append("\" ");
        }

        // 添加interactionMessages属性
        if (!messageIds.isEmpty()) {
            xmlBuilder.append("interactionMessages=\"");
            for (int i = 0; i < messageIds.size(); i++) {
                if (i > 0) xmlBuilder.append(" ");
                xmlBuilder.append(escapeXml(messageIds.get(i)));
            }
            xmlBuilder.append("\" ");
        }

        // 添加systemInteractionCombinedFragments属性
        if (!combinedFragmentIds.isEmpty()) {
            xmlBuilder.append("systemInteractionCombinedFragments=\"");
            for (int i = 0; i < combinedFragmentIds.size(); i++) {
                if (i > 0) xmlBuilder.append(" ");
                xmlBuilder.append(escapeXml(combinedFragmentIds.get(i)));
            }
            xmlBuilder.append("\" ");
        }

        // 添加systemInteracts属性
        if (!systemInteractIds.isEmpty()) {
            xmlBuilder.append("systemInteracts=\"");
            for (int i = 0; i < systemInteractIds.size(); i++) {
                if (i > 0) xmlBuilder.append(" ");
                xmlBuilder.append(escapeXml(systemInteractIds.get(i)));
            }
            xmlBuilder.append("\" ");
        }

        // 添加relatedModule属性
        if (relatedModuleId != null && !relatedModuleId.isEmpty()) {
            xmlBuilder.append("relatedModule=\"").append(escapeXml(relatedModuleId)).append("\" ");
        } else {
            xmlBuilder.append("relatedModule=\"\" ");
        }

        // 添加belongedScenario属性
        if (belongedScenarioId != null && !belongedScenarioId.isEmpty()) {
            xmlBuilder.append("belongedScenario=\"").append(escapeXml(belongedScenarioId)).append("\" ");
        } else {
            xmlBuilder.append("belongedScenario=\"\" ");
        }

        // 添加base_Interaction属性
        if (baseInteractionId != null && !baseInteractionId.isEmpty()) {
            xmlBuilder.append("base_Interaction=\"").append(escapeXml(baseInteractionId)).append("\" ");
        }

        // 结束标签
        xmlBuilder.append("/>\n");

        return xmlBuilder.toString();
    }

    /**
     * 根据Lifeline信息生成对应的Profile ID
     *
     * @param lifeline Lifeline信息
     * @return 对应的Profile ID
     */
    private String generateLifelineProfileId(LifelineInfo lifeline) {
        if (lifeline == null || lifeline.id == null || lifeline.type == null) {
            return "";
        }

        // 根据lifeline类型生成不同的Profile ID前缀
        switch (lifeline.type.toLowerCase()) {
            case "user":
                return "_SystemInteractObject_User_" + lifeline.id;
            case "uipage":
                return "_SystemInteractObject_UIPage_" + lifeline.id;
            case "middleplatformservice":
            case "middleService":
                return "_SystemInteractObject_MiddleService_" + lifeline.id;
            case "backendservice":
            case "backendService":
                return "_SystemInteractObject_BackendService_" + lifeline.id;
            case "entity":
            case "entityobject":
                return "_SystemInteractObject_Entity_" + lifeline.id;
            default:
                // 默认处理
                return "_SystemInteractObject_" + lifeline.id;
        }
    }


    /**
     * 生成系统交互消息Profile，基于实际消息流程
     */
    private void generateInteractionMessageProfiles(StringBuilder xmlBuilder, String userProfileId,
                                                    String uiPageProfileId, String middleServiceProfileId,
                                                    String backendServiceProfileId, String entityProfileId,
                                                    List<String> opSteps, String systemUsecaseName, String tbObjectName) {
        int sequence = 1;
        String preMessageId = "";

        // 1. 生成用户到UI页面的消息Profile（基于操作步骤）
        for (String opStep : opSteps) {
            String messageProfileId = "_Profile_Message_" + generateId();
            //String messageId = "_Message_" + generateId(); // 应关联实际消息ID

            xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(messageProfileId).append("\" ");
            xmlBuilder.append("source=\"").append(userProfileId).append("\" target=\"").append(uiPageProfileId).append("\" ");
            xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
            xmlBuilder.append("messageType=\"userInteract\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

            preMessageId = messageProfileId;
            sequence++;
        }

        // 2. UI页面到中台服务的消息Profile
        String ui2middleMsgProfileId = "_Profile_Message_" + generateId();
        //String ui2middleMsgId = "_Message_" + generateId();
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(ui2middleMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(uiPageProfileId).append("\" target=\"").append(middleServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"page2middleRequest\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = ui2middleMsgProfileId;
        sequence++;

        // 3. 中台服务到后台服务的消息Profile
        String middle2backendMsgProfileId = "_Profile_Message_" + generateId();
        String middle2backendMsgId = "_Message_" + generateId();
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(middle2backendMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(middleServiceProfileId).append("\" target=\"").append(backendServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"middle2backendRequest\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = middle2backendMsgProfileId;
        sequence++;

        // 4. 后台服务到实体的消息Profile
        String backend2entityMsgProfileId = "_Profile_Message_" + generateId();
        String backend2entityMsgId = "_Message_" + generateId();
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(backend2entityMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(backendServiceProfileId).append("\" target=\"").append(entityProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"backend2entityRequest\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = backend2entityMsgProfileId;
        sequence++;

        // 5. 实体到后台服务的返回消息Profile
        String entity2backendMsgProfileId = "_Profile_Message_" + generateId();
        String entity2backendMsgId = "_Message_" + generateId();
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(entity2backendMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(entityProfileId).append("\" target=\"").append(backendServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"entity2backendReply\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = entity2backendMsgProfileId;
        sequence++;

        // 6. 后台服务到中台服务的返回消息Profile
        String backend2middleMsgProfileId = "_Profile_Message_" + generateId();
        String backend2middleMsgId = "_Message_" + generateId();
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(backend2middleMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(backendServiceProfileId).append("\" target=\"").append(middleServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"backend2middleReply\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = backend2middleMsgProfileId;
        sequence++;

        // 7. 中台服务到UI页面的返回消息Profile
        String middle2uiMsgProfileId = "_Profile_Message_" + generateId();
        String middle2uiMsgId = "_Message_" + generateId();
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(middle2uiMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(middleServiceProfileId).append("\" target=\"").append(uiPageProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(messageId).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"middle2pageReply\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");
    }

    // 生成ID的辅助方法     
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    // 辅助方法：根据角色获取系统用户ID
    private String getSystemUserIdByRole(String role) {
        // 实际实现中应从数据库或缓存中查询
        return "_SystemUser_" + role.hashCode();
    }

    // 辅助方法：获取关联的页面ID
    private String getAssociatedPageId(String usecaseName) {
        // 实际实现中应从数据库或缓存中查询
        return "_UIPage_" + usecaseName.hashCode();
    }

    // 辅助方法：获取关联的组件ID
    private String getAssociatedComponentId(String usecaseName) {
        // 实际实现中应从数据库或缓存中查询
        return "_UIComponent_" + usecaseName.hashCode();
    }

    // 辅助方法：获取关联的实体ID
    private String getAssociatedEntityId(String entityName) {
        // 添加空值检查和默认值处理
        if (entityName == null || entityName.trim().isEmpty()) {
            return "_Entity_unknown";
        }
        // 实际实现中应从数据库或缓存中查询
        return "_Entity_" + entityName.trim().hashCode();
    }

    // 辅助方法：提取实体关键字
    private String extractKeywords(String entityName) {
        // 添加空值检查和安全性处理
        if (entityName == null) {
            return "";
        }
        // 去除首尾空格后再判断
        entityName = entityName.trim();
        if (entityName.isEmpty()) {
            return "";
        }
        // 实际实现中可能需要更复杂的逻辑
        String[] parts = entityName.split(" ");
        return parts.length > 0 ? parts[0] : entityName;
    }


    // 解析XML文件
    public void parseUml(String xmlContent) {
        try {
            // 创建支持命名空间的解析工厂
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            // 解析XML内容
            InputSource inputSource = new InputSource(new StringReader(xmlContent));
            Document document = builder.parse(inputSource);
            
            // 配置XPath命名空间上下文
            XPathFactory xPathFactory = XPathFactory.newInstance();
            XPath xpath = xPathFactory.newXPath();
            NamespaceContext nsContext = new NamespaceContext() {
                @Override
                public String getNamespaceURI(String prefix) {
                    return switch (prefix) {
                        case "BusinessObjectNode" -> "http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0";
                        case "BusinessRoleNode" -> "http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0";
                        default -> null;
                    };
                }
                @Override public String getPrefix(String uri) { return null; }
                @Override public Iterator getPrefixes(String uri) { return null; }
            };
            xpath.setNamespaceContext(nsContext);

            // 定义需要解析的标签列表
            String[] targetTags = {
                "BusinessObjectNode:BusinessObject",
                "BusinessRoleNode:BusinessRole"
            };

            for (String tagName : targetTags) {
                String expression = "//" + tagName;
                NodeList nodeList = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);

                for (int i = 0; i < nodeList.getLength(); i++) {
                    Node node = nodeList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element element = (Element) node;
                        String id = element.getAttribute("xmi:id");
                        String name = element.getAttribute("name");
                        
                        if (!id.isEmpty() && !name.isEmpty()) {
                            tagIdCache.put(tagName + ":" + name, id);
                            //System.out.println("Parsed [" + tagName + "]: " + name + " -> " + id);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse XML", e);
        }
    }

    public String getIdByTagNameAndName(String tagName, String name) {
        String key = tagName + ":" + name;
        return tagIdCache.get(key);
    }
}
