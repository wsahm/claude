package com.sunsheen.mom.generate.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Modifier.Keyword;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.*;
import com.github.javaparser.ast.type.ReferenceType;
import com.sunsheen.mom.generate.constants.EngineConstants;
import com.sunsheen.mom.generate.pojo.bo.EngineMetadataBo;
import com.sunsheen.mom.generate.pojo.metadata.engine.DependencyMetadata;
import com.sunsheen.mom.generate.pojo.metadata.engine.JavaMetadata;
import com.sunsheen.mom.generate.pojo.metadata.engine.MethodMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.*;

/**
 * @author zhengfan
 * @Data 2023年6月1日
 */
@Component
@Slf4j
@SuppressWarnings({"unchecked", "unused"})
public class HearkenLowCodeHandler implements JavaCodeHandler {
    private static final String ARRAY_IDENTIFY = "[]";

    private final GlobalProperties globalProperties;

    public HearkenLowCodeHandler(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    /**
     * loop节点id和其对应的结束id
     */
    Map<String, String> loopMap;

    @Override
    public EngineMetadataBo dataToMetadata(Map<String, Object> data) {
        // 获取循环对应，此段代码后续需要优化
        Map<String, Object> nodesMap = (Map<String, Object>) data.get(EngineConstants.METHOD_NODES);
        List<Map<String, Object>> lineList = (List<Map<String, Object>>) data.get(EngineConstants.METHOD_LINES);
        loopMap = getLoopAndLoopEnd(nodesMap, lineList);

        String className = data.getOrDefault(EngineConstants.CLASS_NAME, "").toString();
        String projectName = data.getOrDefault(EngineConstants.PROJECT_NAME, "").toString();
        String packageName = data.getOrDefault(EngineConstants.PACKAGE_NAME, "").toString();
        if (CharSequenceUtil.isEmpty(packageName)) {
            packageName = EngineConstants.DEFAULT_PACKAGE;
        }
        String methodName = data.getOrDefault(EngineConstants.METHOD_NAME, "").toString();
        String methodType = data.getOrDefault(EngineConstants.METHOD_TYPE, "Object").toString();
        List<String> classModifierList = (List<String>) data.get(EngineConstants.CLASS_MODIFIERS);
        List<String> methodModifierList = (List<String>) data.get(EngineConstants.METHOD_MODIFIERS);
        List<String> importList = (List<String>) data.get(EngineConstants.IMPORTS);
        List<String> exceptionList = (List<String>) data.get(EngineConstants.METHOD_EXCEPTIONS);
        // 不会为空
        Map<String, Object> methodGlobal = (Map<String, Object>) data.get(EngineConstants.METHOD_GLOBAL_FIELDS);
        // 方法相关
        List<Map<String, Object>> methodParameters = (List<Map<String, Object>>) methodGlobal
                .get(EngineConstants.METHOD_PARAMETERS);
        List<Map<String, Object>> methodVariables = (List<Map<String, Object>>) methodGlobal
                .get(EngineConstants.METHOD_FIELD_VARIABLES);
        List<Map<String, Object>> methodReturns = (List<Map<String, Object>>) methodGlobal
                .get(EngineConstants.METHOD_RETURN_VARIABLES);
        // 组装元数据
        JavaMetadata javaMetadata = new JavaMetadata();
        javaMetadata.setClassModifiers(convertModifierKeywordList(classModifierList));
        javaMetadata.setClassName(className);
        javaMetadata.setPackageName(packageName);
        javaMetadata.setProjectName(projectName);
        javaMetadata.setSavePath(globalProperties.getProject().getRootPath() + File.separator + projectName + File.separator
                + "tmp" + File.separator);
        javaMetadata.setImports(convertImportDeclarationList(importList));
        // 组装方法，目前的json只有一个方法
        MethodMetadata methodMetadata = new MethodMetadata();
        methodMetadata.setModifiers(convertModifierList(methodModifierList));
        methodMetadata.setType(methodType);
        methodMetadata.setName(methodName);
        methodMetadata.setParameters(convertParameters(methodParameters));
        methodMetadata.setMethodExceptions(convertExceptions(exceptionList));
        methodMetadata.setMethodBody(convertMethodBody(methodVariables, methodReturns,
                data.get(EngineConstants.METHOD_NODES), data.get(EngineConstants.METHOD_LINES)));

        javaMetadata.setMethodDetails(Arrays.asList(methodMetadata));
        // 依赖列表
        List<Map<String, Object>> dependencyList = (List<Map<String, Object>>) data
                .getOrDefault(EngineConstants.DEPENDENCIES, new ArrayList<>());
        List<DependencyMetadata> dependencyMetadatas = convertListToDependencyMetadataList(dependencyList);

        return new EngineMetadataBo(javaMetadata, dependencyMetadatas);
    }

    /**
     * 依赖列表
     *
     * @param dependencyList
     * @return
     */
    private List<DependencyMetadata> convertListToDependencyMetadataList(List<Map<String, Object>> dependencyList) {
        if (CollUtil.isEmpty(dependencyList)) {
            return Collections.emptyList();
        }
        JSONArray array = JSONUtil.parseArray(dependencyList, false);
        return JSONUtil.toList(array, DependencyMetadata.class);
    }

    /**
     * 类、字段、方法注解
     *
     * @return
     */
    public List<AnnotationExpr> convertAnnotationExprs(List<Map<String, Object>> annotationList) {
        if (CollUtil.isEmpty(annotationList)) {
            return Collections.emptyList();
        }
        List<AnnotationExpr> annotationExprs = new ArrayList<>();
        for (Map<String, Object> annotationMap : annotationList) {
            String annotationName = annotationMap.getOrDefault(EngineConstants.ANNOTATION_NAME, "").toString();
            if (CharSequenceUtil.isNotEmpty(annotationName)) {
                List<Map<String, Object>> pairList = (List<Map<String, Object>>) annotationMap
                        .getOrDefault(EngineConstants.ANNOTATION_PAIRS, Collections.emptyList());
                if (CollUtil.isEmpty(pairList)) {
                    MarkerAnnotationExpr expr = new MarkerAnnotationExpr(annotationName);
                    annotationExprs.add(expr);
                    continue;
                }
                NormalAnnotationExpr expr = new NormalAnnotationExpr();
                expr.setName(annotationName);
                for (Map<String, Object> pair : pairList) {
                    expr.addPair(pair.get(EngineConstants.ANNOTATION_PAIRS_KEY).toString(),
                            pair.get(EngineConstants.ANNOTATION_PAIRS_VALUE).toString());
                }
                annotationExprs.add(expr);
            }
        }
        return annotationExprs;
    }

    /**
     * 类修饰符
     *
     * @param classModifierList
     * @return
     */
    public List<Modifier.Keyword> convertModifierKeywordList(List<String> classModifierList) {
        if (CollUtil.isEmpty(classModifierList)) {
            return new ArrayList<>();
        }
        List<Modifier.Keyword> results = new ArrayList<>();

        for (String modifier : classModifierList) {
            try {
                results.add(Keyword.valueOf(modifier.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.error("参数错误", e);
            }
        }
        return results;
    }

    /**
     * 组装方法、字段修饰符
     *
     * @param modifierList
     * @return
     */
    public List<Modifier> convertModifierList(List<String> modifierList) {
        if (CollUtil.isEmpty(modifierList)) {
            return new ArrayList<>();
        }
        List<Modifier> results = new ArrayList<>();

        for (String modifier : modifierList) {
            try {
                results.add(new Modifier(Keyword.valueOf(modifier.toUpperCase())));
            } catch (IllegalArgumentException e) {
                log.error("参数错误", e);
            }
        }
        return results;
    }

    /**
     * 组装导入
     *
     * @param imports
     * @return
     */
    public List<ImportDeclaration> convertImportDeclarationList(List<String> imports) {
        if (CollUtil.isEmpty(imports)) {
            return new ArrayList<>();
        }
        List<ImportDeclaration> importDeclarationList = new ArrayList<>();
        for (String importDeclartion : imports) {
            if (importDeclartion.indexOf(".") != -1) {
                importDeclarationList.add(new ImportDeclaration(importDeclartion, false, false));
            }
        }
        return importDeclarationList;
    }

    /**
     * 组装方法参数列表
     *
     * @param methodParameters
     * @return
     */
    public List<Parameter> convertParameters(List<Map<String, Object>> methodParameters) {
        if (CollUtil.isEmpty(methodParameters)) {
            return new ArrayList<>();
        }
        List<Parameter> parameters = new ArrayList<>();
        for (Map<String, Object> methodParameter : methodParameters) {
            Parameter parameter = new Parameter();

            parameter.setName(methodParameter.getOrDefault(EngineConstants.METHOD_GLOBAL_NAME, "").toString());
            String type = methodParameter.getOrDefault(EngineConstants.METHOD_GLOBAL_TYPE, "").toString();
            boolean isArray = Boolean.parseBoolean(
                    methodParameter.getOrDefault(EngineConstants.METHOD_GLOBAL_ARRAY, "false").toString());
            if (isArray) {
                type += ARRAY_IDENTIFY;
            }
            parameter.setType(type);
            // 注解尚未加

            parameters.add(parameter);
        }
        return parameters;

    }

    /**
     * 组装方法异常
     *
     * @param exceptions
     * @return
     */
    public List<ReferenceType> convertExceptions(List<String> exceptions) {
        if (CollUtil.isEmpty(exceptions)) {
            return new ArrayList<>();
        }
        List<ReferenceType> exceptionList = new ArrayList<>();
        for (String exception : exceptions) {
            exceptionList.add(StaticJavaParser.parseClassOrInterfaceType(exception));
        }
        return exceptionList;
    }

    /**
     * 组装方法体
     *
     * @return 代码块
     */
    public BlockStmt convertMethodBody(List<Map<String, Object>> methodVariables,
                                       List<Map<String, Object>> methodReturns, Object nodes, Object lines) {
        BlockStmt methodBody = new BlockStmt();
        // 方法体开始时设置的变量
        addMethodFields(methodBody, methodVariables);
        addMethodFields(methodBody, methodReturns);
        // 连线或节点为空，则可以直接返回
        if (lines == null || nodes == null) {
            return methodBody;
        }
        List<Map<String, Object>> lineList = (List<Map<String, Object>>) lines;
        Map<String, Object> nodesMap = (Map<String, Object>) nodes;
        if (CollUtil.isEmpty(lineList) || CollUtil.isEmpty(nodesMap)) {
            return methodBody;
        }
        String startId = queryStartId(nodesMap);
        if (CharSequenceUtil.isEmpty(startId)) {
            return methodBody;
        }
        List<String> nodeIdList = queryNextNodeList(startId, lineList);
        dealNode(methodBody, nodeIdList, nodesMap, lineList);

        return methodBody;
    }

    /**
     * 处理节点
     *
     * @param methodBody 代码块
     * @param nodeIdList
     * @param nodesMap   节点Map
     * @param lineList   线列表
     */
    private void dealNode(BlockStmt methodBody, List<String> nodeIdList, Map<String, Object> nodesMap,
                          List<Map<String, Object>> lineList) {
        for (String nodeId : nodeIdList) {
            Map<String, Object> node = (Map<String, Object>) nodesMap.getOrDefault(nodeId, Collections.emptyMap());
            String nodeType = node.getOrDefault(EngineConstants.METHOD_NODES_TYPE, "").toString();

            if (EngineConstants.METHOD_NODES_ASSIGNMENT.equals(nodeType)) {
                dealAssianNode(methodBody, node);
                dealNode(methodBody, queryNextNodeList(nodeId, lineList), nodesMap, lineList);
            } else if (EngineConstants.METHOD_NODES_CUSTOM.equals(nodeType)) {
                dealCustomNode(methodBody, node);
                dealNode(methodBody, queryNextNodeList(nodeId, lineList), nodesMap, lineList);
            } else if (EngineConstants.METHOD_NODES_IF.equals(nodeType)) {
                dealIfNode(methodBody, node, nodesMap, lineList);
            } else if (EngineConstants.METHOD_NODES_FOR.equals(nodeType)) {
                dealForNode(methodBody, node, nodesMap, lineList);
            } else if (EngineConstants.METHOD_NODES_FOR_END.equals(nodeType)) {
                return;
            } else if (EngineConstants.METHOD_NODES_RETURN.equals(nodeType)) {
                dealReturnNode(methodBody, node);
            }
        }
    }

    /**
     * 处理for节点
     *
     * @param methodBody
     * @param node       当前节点
     * @param nodesMap   节点Map
     * @param lineList
     */
    private void dealForNode(BlockStmt methodBody, Map<String, Object> node, Map<String, Object> nodesMap,
                             List<Map<String, Object>> lineList) {
        List<Map<String, Object>> nodeArguments = (List<Map<String, Object>>) node
                .getOrDefault(EngineConstants.METHOD_NODES_ARGUMENTS, Collections.emptyList());
        if (CollUtil.isEmpty(nodeArguments)) {
            return;
        }

        ForStmt forStmt = new ForStmt();
        BlockStmt forBodyStmt = new BlockStmt();
        methodBody.addStatement(forStmt);
        forStmt.setBody(forBodyStmt);
        for (Map<String, Object> argumentMap : nodeArguments) {
            String argumentKey = argumentMap.getOrDefault(EngineConstants.METHOD_NODES_ARGUMENTS_KEY, "").toString();
            String argumentValue = argumentMap.getOrDefault(EngineConstants.METHOD_NODES_ARGUMENTS_VALUE, "")
                    .toString();
            if (CharSequenceUtil.isEmpty(argumentValue)) {
                continue;
            }
            // 未考虑int i = testMethod(1,2,3),j=0;;i = testMethod(6) 这种循环，但这种结构一般来说不会发生
            switch (argumentKey) {
                case EngineConstants.METHOD_NODES_ARGUMENTS_INIT:
                    NodeList<Expression> initExpressions = parseExpressions(argumentValue);
                    forStmt.setInitialization(initExpressions);
                    break;
                case EngineConstants.METHOD_NODES_ARGUMENTS_COMPARE:
                    forStmt.setCompare(StaticJavaParser.parseExpression(argumentValue));
                    break;
                case EngineConstants.METHOD_NODES_ARGUMENTS_UPDATE:
                    NodeList<Expression> updateExpressions = parseExpressions(argumentValue);
                    forStmt.setUpdate(updateExpressions);
                    break;
                default:
                    break;
            }
        }
        String nodeId = queryNodeId(node);
        dealNode(forBodyStmt, queryNextNodeList(nodeId, lineList), nodesMap, lineList);
        String forEndId = loopMap.getOrDefault(nodeId, "");

        // 循环结束后的节点
        dealNode(methodBody, queryNextNodeList(forEndId, lineList), nodesMap, lineList);
    }

    /**
     * 解析for循环定义的初值和改变值
     *
     * @param argumentValue
     * @return
     */
    private NodeList<Expression> parseExpressions(String argumentValue) {
        String[] values = argumentValue.split(",");
        NodeList<Expression> expressions = new NodeList<>();
        for (String value : values) {
            Expression expression;
            try {
                expression = StaticJavaParser.parseExpression(value);
            } catch (Exception e) {
                // 发生异常 格式为 type name = value, e.g., int i = 0
                value = value.replace(EngineConstants.ASSIGN, EngineConstants.BLANK);
                String[] valueItems = value.split("\\s+");
                VariableDeclarator variableDeclarator = new VariableDeclarator();
                variableDeclarator.setType(valueItems[0]);
                variableDeclarator.setName(valueItems[1]);
                variableDeclarator.setInitializer(valueItems[2]);

                expression = new VariableDeclarationExpr(variableDeclarator);
            }
            expressions.add(expression);
        }
        return expressions;
    }

    /**
     * 处理返回节点
     *
     * @param methodBody
     * @param node
     */
    private void dealReturnNode(BlockStmt methodBody, Map<String, Object> node) {
        Map<String, Object> nodeConfigMap = (Map<String, Object>) node.getOrDefault(EngineConstants.METHOD_NODES_CONFIG,
                Collections.emptyMap());
        if (CollUtil.isNotEmpty(nodeConfigMap)) {

            List<Map<String, Object>> paramList = (List<Map<String, Object>>) nodeConfigMap
                    .getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS, Collections.emptyList());
            if (CollUtil.isEmpty(paramList)) {
                return;
            }
            Map<String, Object> paramMap = paramList.get(0);
            if (CollUtil.isNotEmpty(paramMap)) {
                String value = paramMap.getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS_VALUE, "").toString();
                ReturnStmt returnStmt = new ReturnStmt(value);

                methodBody.addStatement(returnStmt);
            }
        }
    }

    /**
     * 处理if节点
     *
     * @param methodBody
     * @param node
     * @param nodesMap
     * @param lineList
     * @return
     */
    private String dealIfNode(BlockStmt methodBody, Map<String, Object> node, Map<String, Object> nodesMap,
                              List<Map<String, Object>> lineList) {
        Map<String, Object> nodeConfigMap = (Map<String, Object>) node.getOrDefault(EngineConstants.METHOD_NODES_CONFIG,
                Collections.emptyMap());
        if (CollUtil.isNotEmpty(nodeConfigMap)) {
            List<Map<String, Object>> params = (List<Map<String, Object>>) nodeConfigMap
                    .getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS, Collections.emptyList());
            if (CollUtil.isNotEmpty(params)) {
                // 这里是条件 if、else
                List<IfStmt> ifStmts = new ArrayList<>();

                for (Map<String, Object> paraMap : params) {
                    IfStmt ifStmt = new IfStmt();
                    String value = paraMap.getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS_VALUE, "")
                            .toString();
                    String key = paraMap.getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS_KEY, "").toString();
                    ifStmt.setCondition(StaticJavaParser.parseExpression(value));

                    String nextNodeId = getNodeTargetIdByLineId(key, lineList);
                    BlockStmt thenStmt = new BlockStmt();
                    ifStmt.setThenStmt(thenStmt);
                    ifStmts.add(ifStmt);
                    dealNode(thenStmt, Arrays.asList(nextNodeId), nodesMap, lineList);
                }

                // 变为else if
                for (int i = ifStmts.size() - 1; i > 0; i--) {
                    IfStmt ifStmt = ifStmts.get(i - 1);
                    ifStmt.setElseStmt(ifStmts.get(i));
                }
                methodBody.addStatement(ifStmts.get(0));
                // 拼接else部分
                BlockStmt elseStmt = new BlockStmt();
                String nodeId = queryNodeId(node);
                dealNode(elseStmt, Arrays.asList(queryElseNode(nodeId, lineList)), nodesMap, lineList);
                IfStmt ifStmt = ifStmts.get(ifStmts.size() - 1);
                ifStmt.setElseStmt(elseStmt);
            }
        }

        return null;
    }

    /**
     * 处理自定义节点
     *
     * @param methodBody
     * @param node
     */
    private void dealCustomNode(BlockStmt methodBody, Map<String, Object> node) {
        Map<String, Object> nodeConfigMap = (Map<String, Object>) node.getOrDefault(EngineConstants.METHOD_NODES_CONFIG,
                Collections.emptyMap());
        if (CollUtil.isNotEmpty(nodeConfigMap)) {
            Map<String, Object> params = (Map<String, Object>) nodeConfigMap
                    .getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS, Collections.emptyList());
            if (CollUtil.isNotEmpty(params)) {
                String statement = params.get(EngineConstants.METHOD_NODES_CONFIG_PARAMS_VALUE).toString();
                // 当自定义节点有多条语句时，需要将其拆分或以{}包围，拆分未来考虑（比较麻烦）
                // methodBody.addStatement(EngineConstants.LEFT_BRACKET+statement+EngineConstants.RIGHT_BRACKET);
                // 通过"{","}"与栈分隔
                // //z /**/无法识别，突然发现是不是没必要识别，因为我只是生成代码，不影响使用就行，那么，我可以直接用上一行代码直接加{}不就行了吗
                String[] lines = statement.split(EngineConstants.LINE_FEED);
                // 存放"{","}"
                Deque<String> stack = new LinkedList<>();
                // 存放块状注释
                Deque<String> blockComment = new LinkedList<>();
                StringBuilder nodeStatement = new StringBuilder();
                for (String line : lines) {
                    // 兼容\n\n\n
                    if (CharSequenceUtil.isBlank(line)) {
                        continue;
                    }
                    if (line.contains(EngineConstants.LEFT_BRACKET)) {
                        stack.push(line);
                    }
                    // "代码提到前面来，兼容for(){\n}\nfor(){\n}\n"
                    if (line.contains(EngineConstants.RIGHT_BRACKET)) {
                        stack.pop();
                    }
                    if (stack.isEmpty()) {
                        if (line.startsWith(EngineConstants.CUSTOM_CODE_LINE_COMMENT)
                                || CollUtil.isNotEmpty(blockComment)) {
                            continue;
                        }
                        // 因为可能/*xx */所以，不continue
                        if (line.startsWith(EngineConstants.CUSTOM_CODE_BLOCK_COMMENT_PREFIX)) {
                            blockComment.push(line);
                        }
                        if (line.endsWith(EngineConstants.CUSTOM_CODE_BLOCK_COMMENT_SUFFIX)) {
                            blockComment.pop();
                            continue;
                        }
                        nodeStatement.append(line).append(EngineConstants.LINE_FEED);
                        methodBody.addStatement(nodeStatement.toString());
                        nodeStatement = new StringBuilder();
                    } else {
                        nodeStatement.append(line).append(EngineConstants.LINE_FEED);
                    }

                }
                // 当"{}"是自定义最后一个statement时
                if (CharSequenceUtil.isNotEmpty(nodeStatement)) {
                    methodBody.addStatement(nodeStatement.toString());
                }
            }
        }
    }

    /**
     * 处理赋值节点
     *
     * @param methodBody
     * @param node
     */
    private void dealAssianNode(BlockStmt methodBody, Map<String, Object> node) {
        Map<String, Object> nodeConfigMap = (Map<String, Object>) node.getOrDefault(EngineConstants.METHOD_NODES_CONFIG,
                Collections.emptyMap());
        if (CollUtil.isNotEmpty(nodeConfigMap)) {
            List<Map<String, Object>> params = (List<Map<String, Object>>) nodeConfigMap
                    .getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS, Collections.emptyList());
            if (CollUtil.isNotEmpty(params)) {
                for (Map<String, Object> paraMap : params) {
                    String name = paraMap.getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS_NAME, "").toString();
                    String value = paraMap.getOrDefault(EngineConstants.METHOD_NODES_CONFIG_PARAMS_VALUE, "")
                            .toString();
                    methodBody.addStatement(name + EngineConstants.ASSIGN + value + EngineConstants.SEMICOLON);
                }
            }
        }
    }

    /**
     * 根据连线信息获取target id
     *
     * @param lineId
     * @param lineList
     * @return
     */
    private String getNodeTargetIdByLineId(String lineId, List<Map<String, Object>> lineList) {
        for (Map<String, Object> lineMap : lineList) {
            if (lineId.equals(lineMap.get(EngineConstants.METHOD_LINES_ID))) {

                return ((Map<String, Object>) lineMap.get(EngineConstants.METHOD_LINES_TARGET))
                        .get(EngineConstants.METHOD_LINES_CELL).toString();
            }
        }
        return null;
    }

    /**
     * else连线后的节点id
     *
     * @param nodeId
     * @param lineList
     * @return
     */
    private String queryElseNode(String nodeId, List<Map<String, Object>> lineList) {
        for (Map<String, Object> lineMap : lineList) {
            String lineType = lineMap.get(EngineConstants.METHOD_LINES_TYPE).toString();
            String sourceId = ((Map<String, Object>) lineMap.get(EngineConstants.METHOD_LINES_SOURCE))
                    .get(EngineConstants.METHOD_LINES_CELL).toString();

            if (EngineConstants.METHOD_LINES_TYPE_ELSE.equals(lineType) && sourceId.equals(nodeId)) {
                return ((Map<String, Object>) lineMap.get(EngineConstants.METHOD_LINES_TARGET))
                        .get(EngineConstants.METHOD_LINES_CELL).toString();
            }
        }
        return null;
    }

    /**
     * 方法体内变量，全局
     *
     * @param methodBody
     * @param methodFields
     */
    private void addMethodFields(BlockStmt methodBody, List<Map<String, Object>> methodFields) {
        if (CollUtil.isNotEmpty(methodFields)) {
            for (Map<String, Object> methodField : methodFields) {
                String name = methodField.getOrDefault(EngineConstants.METHOD_GLOBAL_NAME, "").toString();
                String type = methodField.getOrDefault(EngineConstants.METHOD_GLOBAL_TYPE, "").toString();
                String value = methodField.getOrDefault(EngineConstants.METHOD_GLOBAL_VALUE, "").toString();
                boolean isArray = Boolean.parseBoolean(
                        methodField.getOrDefault(EngineConstants.METHOD_GLOBAL_ARRAY, "false").toString());

                VariableDeclarator variableDeclarator = new VariableDeclarator();
                if (isArray) {
                    type += ARRAY_IDENTIFY;
                }
                variableDeclarator.setType(type);
                variableDeclarator.setName(name);
                if (CharSequenceUtil.isNotEmpty(value)) {
                    variableDeclarator.setInitializer(value);
                }

                methodBody.addStatement(new ExpressionStmt(new VariableDeclarationExpr(variableDeclarator)));
            }
        }
    }

    /**
     * 找到开始节点id
     *
     * @param nodesMap
     * @return
     */
    private String queryStartId(Map<String, Object> nodesMap) {
        for (Map.Entry<String, Object> entry : nodesMap.entrySet()) {
            Map<String, Object> valueMap = (Map<String, Object>) entry.getValue();
            if (EngineConstants.METHOD_NODES_START.equals(valueMap.get(EngineConstants.METHOD_NODES_TYPE))) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * 获取当前节点的下个节点列表
     *
     * @param nodeId
     * @param lineList
     * @return
     */
    private List<String> queryNextNodeList(String nodeId, List<Map<String, Object>> lineList) {
        List<String> nodeIdList = new ArrayList<>();
        for (Map<String, Object> lineMap : lineList) {
            String sourceId = ((Map<String, Object>) lineMap.get(EngineConstants.METHOD_LINES_SOURCE))
                    .get(EngineConstants.METHOD_LINES_CELL).toString();
            if (sourceId.equals(nodeId)) {
                nodeIdList.add(((Map<String, Object>) lineMap.get(EngineConstants.METHOD_LINES_TARGET))
                        .get(EngineConstants.METHOD_LINES_CELL).toString());
            }
        }

        return nodeIdList;
    }

    /**
     * 获取下个节点id
     *
     * @param nodeId
     * @param lineList
     * @return
     */
    private String queryNextNode(String nodeId, List<Map<String, Object>> lineList) {
        List<String> nodeIdList = queryNextNodeList(nodeId, lineList);
        return nodeIdList.get(0);
    }

    /**
     * 获取当前节点id
     *
     * @param node
     * @return
     */
    private String queryNodeId(Map<String, Object> node) {
        return node.getOrDefault(EngineConstants.METHOD_NODES_ID, "").toString();
    }

    /**
     * 获取某种类型的节点列表
     *
     * @param nodesMap
     * @return
     */
    private List<String> queryNodeListByType(Map<String, Object> nodesMap, String type) {
        List<String> nodeList = new ArrayList<>();
        if (CollUtil.isEmpty(nodesMap)) {
            return nodeList;
        }
        for (Map.Entry<String, Object> entry : nodesMap.entrySet()) {
            String key = entry.getKey();
            Map<String, Object> node = (Map<String, Object>) entry.getValue();
            if (type.equals(node.get(EngineConstants.METHOD_NODES_TYPE))) {
                nodeList.add(queryNodeId(node));
            }
        }

        return nodeList;
    }

    /**
     * 循环与其对应结束的对应关系
     *
     * @param nodesMap
     * @param lineList
     * @return
     */
    private Map<String, String> getLoopAndLoopEnd(Map<String, Object> nodesMap, List<Map<String, Object>> lineList) {
        Map<String, String> result = new HashMap<>();
        // 所有循环节点id

        List<String> loopIdList = queryNodeListByType(nodesMap, EngineConstants.METHOD_NODES_FOR);
        if (CollUtil.isEmpty(loopIdList)) {
            return result;
        }
        List<String> loopEndIdList = queryNodeListByType(nodesMap, EngineConstants.METHOD_NODES_FOR_END);
        for (String loopId : loopIdList) {
            getLoopEndId(loopId, loopId, lineList, loopIdList, loopEndIdList);
        }

        int length = childLoopMap.size();
        for (int i = 0; i < length; i++) {
            String key = queryMinChildLoop(childLoopMap);
            String value = getLoopEndIdAndchangeChild(childLoopMap, childLoopEndMap, key);
            result.put(key, value);
        }

        return result;
    }

    /**
     * 循环及其子循环
     */
    Map<String, List<String>> childLoopMap = new HashMap<>();
    /**
     * 循环及其之后的所有结束
     */
    Map<String, List<String>> childLoopEndMap = new HashMap<>();

    /**
     * 修改后，组装两个map
     *
     * @param rootId
     * @param nodeId
     * @param lineList
     * @param loopIdList
     * @param loopEndIdList
     * @return
     */
    private void getLoopEndId(String rootId, String nodeId, List<Map<String, Object>> lineList, List<String> loopIdList,
                              List<String> loopEndIdList) {
        List<String> nextNodeIdList = queryNextNodeList(nodeId, lineList);
        if (CollUtil.isEmpty(nextNodeIdList)) {
            return;
        }
        for (String nextNodeId : nextNodeIdList) {
            if (loopIdList.contains(nextNodeId)) {
                // 表示该路径有嵌套查询
                List<String> childLoopList = childLoopMap.getOrDefault(rootId, new ArrayList<>());
                childLoopList.add(nextNodeId);
                childLoopMap.put(rootId, childLoopList);

                getLoopEndId(rootId, nextNodeId, lineList, loopIdList, loopEndIdList);
            } else if (loopEndIdList.contains(nextNodeId)) {
                // 有结束
                List<String> childLoopList = childLoopEndMap.getOrDefault(rootId, new ArrayList<>());
                childLoopList.add(nextNodeId);
                childLoopEndMap.put(rootId, childLoopList);

                getLoopEndId(rootId, nextNodeId, lineList, loopIdList, loopEndIdList);
            } else {
                // 给最后一层循环或单个循环增加"{}"
                List<String> childLoopList = childLoopMap.getOrDefault(rootId, new ArrayList<>());
                childLoopMap.put(rootId, childLoopList);
                // 继续遍历
                getLoopEndId(rootId, nextNodeId, lineList, loopIdList, loopEndIdList);
            }
        }
    }

    /**
     * 获取循环Map中的最小值，表示它是最后一个循环
     *
     * @param childLoopMap
     * @return
     */
    private String queryMinChildLoop(Map<String, List<String>> childLoopMap) {
        for (Map.Entry<String, List<String>> entry : childLoopMap.entrySet()) {
            List<String> childLoopList = entry.getValue();
            if (childLoopList.isEmpty()) {
                return entry.getKey();
            }
            if (childLoopList.size() == 1) {
                return childLoopList.get(0);
            }
        }
        return null;
    }

    /**
     * 获取结束id并且从id对应的map中移除
     *
     * @param childLoopMap
     * @param childLoopEndMap
     * @param nodeId
     * @return
     */
    private String getLoopEndIdAndchangeChild(Map<String, List<String>> childLoopMap,
                                              Map<String, List<String>> childLoopEndMap, String nodeId) {
        for (Map.Entry<String, List<String>> entry : childLoopMap.entrySet()) {
            List<String> childLoopList = entry.getValue();

            childLoopList.remove(nodeId);
        }
        if (CollUtil.isNotEmpty(childLoopMap)) {
            childLoopMap.remove(nodeId);
        }
        if (CollUtil.isEmpty(childLoopEndMap)) {
            return null;
        }
        String loopEndId = childLoopEndMap.get(nodeId).get(0);

        for (Map.Entry<String, List<String>> entry : childLoopEndMap.entrySet()) {
            List<String> childLoopEndList = entry.getValue();
            childLoopEndList.remove(loopEndId);
        }
        if (CollUtil.isNotEmpty(childLoopEndMap)) {
            childLoopEndMap.remove(nodeId);
        }

        return loopEndId;

    }
}
