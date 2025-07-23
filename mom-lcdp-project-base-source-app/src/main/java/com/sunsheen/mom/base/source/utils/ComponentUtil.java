package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.PropsUtil;
import com.sunsheen.jfids.system.bizass.annotation.BixComponentPackage;
import com.sunsheen.jfids.system.bizass.annotation.Component;
import com.sunsheen.jfids.system.bizass.annotation.Params;
import com.sunsheen.jfids.system.bizass.annotation.Returns;
import com.sunsheen.jfids.system.bizass.core.ABaseComponent;
import com.sunsheen.mom.base.source.constants.MicroServiceConst;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentItem;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.ReferenceIdProjection;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import io.github.classgraph.*;
import org.springframework.beans.factory.annotation.Qualifier;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ComponentUtil {
    public static final String CAPITAL_LETTER_26 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String getCode(String prefix) {
        return prefix + "." + RandomUtil.randomString(CAPITAL_LETTER_26, 4);
    }
    /**
     * @param res
     * @param jarFile
     */
    public static void setMavenPom(BusinessComponentDto res, File jarFile) {
        // 1. 获取 JAR 包内所有文件路径
        try (ZipFile zipFile = ZipUtil.toZipFile(jarFile, StandardCharsets.UTF_8)) {
            // 2. 遍历所有条目
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {

                ZipEntry entry = entries.nextElement();
                String entryName = entry.getName();
                // 3. 匹配 pom.properties 路径
                if (entryName.startsWith("META-INF/maven/") && entryName.endsWith("/pom.properties")) {
                    // 4. 读取文件内容
                    try (InputStream in = zipFile.getInputStream(entry)) {
                        Properties properties = PropsUtil.toProperties(in);
                        if (properties != null) {
                            res.setGroupId(properties.getProperty(MicroServiceConst.GROUP_ID_KEY));
                            res.setArtifactId(properties.getProperty(MicroServiceConst.ARTIFACT_ID_KEY));
                            res.setVersion(properties.getProperty(MicroServiceConst.MAVEN_VERSION_KEY));
                        }
                    }
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Map<String, Object> analyze(ClassInfo classInfo) {
        Map<String, Object> componentMap = new HashMap<>();
        try {
            // 1. 类基本信息
            componentMap.put("classname", classInfo.getName());
            componentMap.put("packagename", classInfo.getPackageName());

            // 2. 解析类上的 @BixComponentPackage 注解
            AnnotationInfo bixAnnotation = classInfo.getAnnotationInfo(BixComponentPackage.class.getName());
            if (bixAnnotation != null) {
                componentMap.putAll(getAnnotationAttributes(bixAnnotation));
            } else {
                componentMap.put("dirname", "其他");
            }

            // 3. 解析字段上的 @Qualifier 注解
            List<Map<String, Object>> qualifierList = new ArrayList<>();
            for (FieldInfo fieldInfo : classInfo.getFieldInfo()) {
                AnnotationInfo qualifierAnnotation = fieldInfo.getAnnotationInfo(Qualifier.class.getName());
                if (qualifierAnnotation != null) {
                    Map<String, Object> fieldMap = getAnnotationAttributes(qualifierAnnotation);
                    if (fieldMap.get("value") != null) {
                        fieldMap.put("type", fieldInfo.getTypeDescriptor().toStringWithSimpleNames());
                        fieldMap.put("name", fieldInfo.getName());
                    }
                    qualifierList.add(fieldMap);
                }
            }
            componentMap.put(Qualifier.class.getSimpleName(), qualifierList);

            // 4. 解析方法（名为 "run"）上的注解
            MethodInfo runMethod = classInfo.getMethodInfo("run").stream()
                    .filter(item -> item.hasAnnotation(Component.class)).findFirst().orElse(null);
            if (runMethod != null) {
                // 4.1 解析 @Component 注解
                AnnotationInfo componentAnnotation = runMethod.getAnnotationInfo(Component.class.getName());
                if (componentAnnotation != null) {
                    componentMap.put(Component.class.getSimpleName(), getAnnotationAttributes(componentAnnotation));
                }

                // 4.2 解析 @Params 注解
                AnnotationInfo paramsAnnotation = runMethod.getAnnotationInfo(Params.class.getName());
                if (paramsAnnotation != null) {
                    List<Map<String, Object>> paramsList = new ArrayList<>();
                    // 假设 Params 注解的 value 是 ParamItem 数组
                    Object[] paramItems = (Object[]) paramsAnnotation.getParameterValues().get("value").getValue();
                    for (Object paramItem : paramItems) {
                        // 此处需要根据 ParamItem 的 ClassInfo 进一步解析
                        // 假设 paramItem 是注解，使用 getAnnotationAttributes 处理
                        paramsList.add(getAnnotationAttributes((AnnotationInfo) paramItem));
                    }
                    componentMap.put(Params.class.getSimpleName(), paramsList);
                }

                // 4.3 解析 @Returns 注解（逻辑与 @Params 类似）
                AnnotationInfo returnsAnnotation = runMethod.getAnnotationInfo(Returns.class.getName());
                if (returnsAnnotation != null) {
                    List<Map<String, Object>> returnsList = new ArrayList<>();
                    Object[] returnItems = (Object[]) returnsAnnotation.getParameterValues().get("value").getValue();
                    for (Object returnItem : returnItems) {
                        returnsList.add(getAnnotationAttributes((AnnotationInfo) returnItem));
                    }
                    componentMap.put(Returns.class.getSimpleName(), returnsList);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return componentMap;
    }

    // 辅助方法：从 AnnotationInfo 提取属性
    public static Map<String, Object> getAnnotationAttributes(AnnotationInfo annotationInfo) {
        Map<String, Object> attributes = new HashMap<>();
        if (annotationInfo != null) {
            // 直接获取注解参数值（无需反射）
            annotationInfo.getParameterValues().forEach(item -> {

                attributes.put(item.getName(), item.getValue());
            });
        }
        return attributes;
    }

    public static BusinessComponentDto analyze(File jarFile) {
        BusinessComponentDto res = new BusinessComponentDto();
        ComponentUtil.setMavenPom(res, jarFile);

        ClassGraph classGraph = new ClassGraph().overrideClasspath(jarFile).enableAllInfo();
        try (ScanResult scanResult = classGraph.scan();) {
            ClassInfoList list = scanResult.getAllClasses()
                    .filter(item -> item.extendsSuperclass(ABaseComponent.class));
            List<BusinessComponentItem> data = new ArrayList<>();
            list.forEach(item -> data.add(TransformUtil.transformToHearkenComponentItem(analyze(item))));
            res.setComponents(data);
            return res;
        }
    }

    public static List<ComponentTreeVo> convertComponent(ResourceRepository resourceRepository, String typeEnum,
                                                         ResourceTypeRepository resourceTypeRepository, ReferenceRepository referenceRepository) {
        List<Resource> list = resourceRepository.findAllByResourceType_code(typeEnum);
        List<ResourceType> resourceType = resourceTypeRepository.findByCodeIn(Arrays.asList(ResourceTypeEnums.domain.name(), ResourceTypeEnums.subDomain.name(), ResourceTypeEnums.componentType.name()));
        List<Resource> componentTypes = resourceRepository.findAllByResourceTypeIn(resourceType);
        Map<String, Resource> componentTypeMap = componentTypes.stream().collect(Collectors.toMap(Resource::getId, Function.identity(), (k1, k2) -> k1));

        List<ReferenceIdProjection> projectionList = referenceRepository.findProjectionsByResourceTypeCode(Arrays.asList(ResourceTypeEnums.domain.name(),
                ResourceTypeEnums.subDomain.name(),
                typeEnum,
                ResourceTypeEnums.componentType.name()));
        Map<String, List<ReferenceIdProjection>> referenceGroup = projectionList.stream().collect(Collectors.groupingBy(ReferenceIdProjection::getResourceId));

        List<ComponentTreeVo> vo = new ArrayList<>();
        for (Resource resource : list) {
            tree(resource, vo, componentTypeMap, referenceGroup);
        }
        // 处理数量
        for (ComponentTreeVo treeVo : vo) {
            handlerChildrenCount(treeVo);
        }
        return vo;
    }

    private static List<ComponentTreeVo> tree(Resource resource, List<ComponentTreeVo> vos,
                                        Map<String, Resource> componentTypeMap, Map<String, List<ReferenceIdProjection>> referenceGroup) {
        if (Objects.isNull(resource)) {
            return null;
        }
        List<ComponentTreeVo> children = new ArrayList<>();
        for (ReferenceIdProjection reference : referenceGroup.get(resource.getId())) {
            Resource belong = componentTypeMap.get(reference.getParentId());
            List<ComponentTreeVo> tree = tree(belong, vos, componentTypeMap, referenceGroup);
            ComponentTreeVo vo = new ComponentTreeVo();
            // 如果树为空，则说明是根节点，需要从寻找之前有没有这个根节点
            if (Objects.isNull(tree) || tree.isEmpty()) {
                // 如果是根节点，需要判断其是域还是基础的分类，是域则添加到业务构件中去
                if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())
                        || ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())) {
                    handlerRootNode(vos, resource, vo, "业务构件", "-2");

                }
                // 如果是普通分类则添加到基础构件中
                if (ResourceTypeEnums.componentType.name().equals(resource.getResourceType().getCode())) {
                    handlerRootNode(vos, resource, vo, "基础构件", "-3");
                }
            }
            // 有父级则需要看父级中有没有这个节点，有就引用
            if (Objects.nonNull(tree) && !tree.isEmpty()) {
                Optional<ComponentTreeVo> first = tree.getFirst().getChildren().stream().filter(item -> item.getId().equals(resource.getId())).findFirst();
                if (first.isPresent()) {
                    vo = first.get();
                }
            }
            vo.setName(resource.getName());
            vo.setId(resource.getId());
            vo.setParentId(resource.getBelong());
            // 子节点为空则初始化
            if (Objects.isNull(vo.getChildren())) {
                vo.setChildren(new ArrayList<>());
            }
            vo.setIsLeaf(ResourceTypeEnums.serviceAssemble.name().equals(resource.getResourceType().getCode()));
            vo.setNum(vo.getIsLeaf() ? 1 : 0);
            vo.setComponentCount(vo.getIsLeaf() ? 1 : 0);
            if (Objects.nonNull(tree) && !tree.isEmpty()) {
                for (ComponentTreeVo treeVo : tree) {
                    Optional<ComponentTreeVo> first = treeVo.getChildren().stream().filter(item -> item.getId().equals(resource.getId())).findFirst();
                    if (first.isPresent()) {
                        continue;
                    }
                    treeVo.getChildren().add(vo);
                }
            }
            children.add(vo);
        }
        return children;
    }

    /**
     * 处理根节点
     * @param vos
     * @param resource
     * @param vo
     * @param type
     * @param id
     * @return
     */
    private static ComponentTreeVo handlerRootNode(List<ComponentTreeVo> vos, Resource resource, ComponentTreeVo vo, String type, String id) {
        Optional<ComponentTreeVo> first = vos.stream().filter(v -> type.equals(v.getName())).findFirst();
        if (first.isPresent()) {
            List<ComponentTreeVo> rootChildren = first.get().getChildren();
            Optional<ComponentTreeVo> optional = rootChildren.stream().filter(v -> v.getId().equals(resource.getId())).findFirst();
            if (optional.isPresent()) {
                vo = optional.get();
            }else {
                rootChildren.add(vo);
            }
        }else {
            ComponentTreeVo rootNode = new ComponentTreeVo();
            rootNode.setName(type);
            rootNode.setIsLeaf(false);
            rootNode.setNum(0);
            rootNode.setParentId("-1");
            rootNode.setId(id);
            rootNode.setChildren(new ArrayList<>());
            rootNode.getChildren().add(vo);
            vos.add(rootNode);
        }
        return vo;
    }

    public static  void handlerChildrenCount(ComponentTreeVo treeVo) {
        if (Objects.isNull(treeVo.getChildren()) || treeVo.getChildren().isEmpty()) {
            return;
        }
        treeVo.getChildren().forEach(ComponentUtil::handlerChildrenCount);
        treeVo.setNum(treeVo.getChildren().stream().mapToInt(ComponentTreeVo::getNum).sum());
        treeVo.setComponentCount(treeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
    }
}
