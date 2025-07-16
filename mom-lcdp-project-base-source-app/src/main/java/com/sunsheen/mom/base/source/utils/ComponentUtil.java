package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.PropsUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.system.bizass.annotation.BixComponentPackage;
import com.sunsheen.jfids.system.bizass.annotation.Component;
import com.sunsheen.jfids.system.bizass.annotation.Params;
import com.sunsheen.jfids.system.bizass.annotation.Returns;
import com.sunsheen.jfids.system.bizass.core.ABaseComponent;
import com.sunsheen.mom.base.source.constants.MicroServiceConst;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentItem;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.common.pojo.Restful;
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

    public static List<ComponentTreeVo> convertComponent(ResourceRepository resourceRepository, String typeEnum, ResourceTypeRepository resourceTypeRepository) {
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> list = resourceRepository.findAllByResourceType_code(typeEnum);
        List<ResourceType> resourceType = resourceTypeRepository.findByCodeIn(Arrays.asList(ResourceTypeEnums.domain.name(), ResourceTypeEnums.subDomain.name(), ResourceTypeEnums.componentType.name()));
        List<Resource> componentTypes = resourceRepository.findAllByResourceTypeIn(resourceType);
        Map<String, Resource> componentTypeMap = componentTypes.stream().collect(Collectors.toMap(Resource::getId, Function.identity(), (k1, k2) -> k1));

        List<ComponentTreeVo> vo = new ArrayList<>();
        for (com.sunsheen.mom.base.source.pojo.entity.Resource resource : list) {
            // 按照上传时的构件类型进行分组
            String type = resource.getAttachment("type").toString();
            ComponentTreeVo treeVo = null;
            if (StrUtil.isBlank(type)) {
                treeVo = children(resource, "-1");
                vo.add(treeVo);
                continue;
            }
            String[] types = type.split("/");
            for (int i = 0; i < types.length; i++) {
                String item = types[i];
                Optional<ComponentTreeVo> first = i == 0 ?vo.stream().filter(v -> v.getName().equals(item)).findFirst()
                        : treeVo.getChildren().stream().filter(v -> v.getName().equals(item)).findFirst();
                if (first.isEmpty()) {
                    ComponentTreeVo componentTreeVo = new ComponentTreeVo();
                    componentTreeVo.setName(item);
                    componentTreeVo.setIsLeaf(false);
                    componentTreeVo.setId(item);
                    componentTreeVo.setNum(0);
                    componentTreeVo.setComponentCount(0);
                    componentTreeVo.setParentId(i == 0 ? "-1": types[i - 1]);
                    componentTreeVo.setChildren(new ArrayList<>());
                    if (i == 0) {
                        vo.add(componentTreeVo);
                    }else {
                        treeVo.getChildren().add(componentTreeVo);
                    }
                    treeVo = componentTreeVo;
                    continue;
                }
                treeVo = first.get();
            }
            treeVo.getChildren().add(children(resource, treeVo.getId()));
        }
        // 处理数量
        for (ComponentTreeVo treeVo : vo) {
            handlerChildrenCount(treeVo);
        }
        return vo;
    }
    public static  void handlerChildrenCount(ComponentTreeVo treeVo) {
        if (Objects.isNull(treeVo.getChildren())) {
            return;
        }
        treeVo.getChildren().forEach(ComponentUtil::handlerChildrenCount);
        treeVo.setNum(treeVo.getChildren().stream().mapToInt(ComponentTreeVo::getNum).sum());
        treeVo.setComponentCount(treeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
    }

    public static  ComponentTreeVo children(com.sunsheen.mom.base.source.pojo.entity.Resource resource, String typeId) {
        ComponentTreeVo componentTreeVo1 = new ComponentTreeVo();
        componentTreeVo1.setName(resource.getName());
        componentTreeVo1.setIsLeaf(true);
        componentTreeVo1.setId(resource.getId());
        componentTreeVo1.setParentId(typeId);
        componentTreeVo1.setChildren(null);
        componentTreeVo1.setComponentCount(1);
        componentTreeVo1.setNum(1);
        return componentTreeVo1;
    }
}
