package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ServiceDto;
import com.sunsheen.mom.generate.pojo.vo.ObjectReferenceVo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;

public class ObjectDataUtil {

    /**
     * 根据数据对象的物质编码,查找引用此数据对象的场景和场景单元
     *
     * @param path biz目录
     * @param code 对象的物质编码
     * @return
     */
    public static List<ObjectReferenceVo> findReference(Path path, String code) {
//    	Path scenePath = Paths.get(path.toString(), ProjectConstants.FACTORY, ProjectConstants.SCENE);
//    	Path unitPath = Paths.get(path.toString(), ProjectConstants.UNIT);
    
        File[] bizFiles = FileUtil.ls(path);
        List<ObjectReferenceVo> objectReferenceVos = new ArrayList<>();
        for (File file : bizFiles) {
            String fileName = file.getName();
            if (file.isDirectory()) {
                objectReferenceVos.addAll(findReference(file.toPath(), code));
            } else {
                if (fileName.startsWith(Constants.SCENE_CODE_PREFIX_CJ) && fileName.endsWith(Constants.SUFFIX_SCEN_INFO)) {
                    SceneMetadata sceneMetadata = FileUtil.readJsonToBean(file, SceneMetadata.class);
                    ObjectDataMetadata flowDataMetadata = sceneMetadata.getReference().getObjectData();
                    ObjectReferenceVo vo = findReference(flowDataMetadata, code, sceneMetadata.getReference().getMainBizObject(), sceneMetadata.getMeta().getCode(), sceneMetadata.getMeta().getName());
                    if (ObjectUtil.isNotEmpty(vo)) {
                        vo.setType(ProjectConstants.SCENE);
                        objectReferenceVos.add(vo);
                    }
                } else if (fileName.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY) && fileName.endsWith(Constants.SUFFIX_UNIT_INFO)) {
                    SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(file, SceneUnitMetadata.class);
                    ObjectDataMetadata flowDataMetadata = sceneUnitMetadata.getReference().getObjectData();
                    ObjectReferenceVo vo = findReference(flowDataMetadata, code, sceneUnitMetadata.getReference().getMainBizObject(), sceneUnitMetadata.getMeta().getCode(), sceneUnitMetadata.getMeta().getName());
                    if (ObjectUtil.isNotEmpty(vo)) {
                        vo.setType(ProjectConstants.SCENE_UNIT);
                        objectReferenceVos.add(vo);
                    }
                }
            }
        }
        return objectReferenceVos;
    }

    /**
     * 删除场景和场景单元内对于此数据对象的引用
     *
     * @param rootPath    根目录
     * @param projectName 项目名
     * @param code        数据对象的物质编码
     * @param reference   引用关系
     */
    public static void delObjectDataByReference(String rootPath, String projectName, String code, List<String> reference) {
        for (String ref : reference) {
            if (ref.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
                Path scene = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ref, ref + Constants.SUFFIX_SCEN_INFO);
                SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
                ObjectDataMetadata objectData = sceneMetadata.getSource().getObjectData();
                ObjectDataMetadata newFlowData = delObjectData(objectData, code);
                sceneMetadata.getSource().setObjectData(newFlowData);
                sceneMetadata.getReference().setObjectData(newFlowData);
                Map<String, ObjectDataMetadata> flowDataMetadataMap = sceneMetadata.getSource().getFlowData();
                sceneMetadata.getSource().setFlowData(delObjectData(flowDataMetadataMap, code));
                FileUtil.writeString(sceneMetadata, scene);
            } else if (ref.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
                String scene = OmlUtil.findBelong(rootPath, projectName, ref);
                Path unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, scene, ref, ref + Constants.SUFFIX_UNIT_INFO);
                SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(unit, SceneUnitMetadata.class);
                ObjectDataMetadata objectData = sceneUnitMetadata.getReference().getObjectData();
                ObjectDataMetadata newFlowData = delObjectData(objectData, code);
                sceneUnitMetadata.getReference().setObjectData(newFlowData);
                Map<String, ObjectDataMetadata> flowDataMetadataMap = sceneUnitMetadata.getSource().getFlowData();
                sceneUnitMetadata.getSource().setFlowData(delObjectData(flowDataMetadataMap, code));
                FileUtil.writeString(sceneUnitMetadata, unit);
            }
        }
    }

    /**
     * 向场景和场景单元里面添加数据对象,如果物质编码相同,则不会添加
     *
     * @param rootPath    工作空间绝对地址
     * @param projectName 工程名字
     * @param objectCodes 要添加的对象属性物质编码
     * @param serviceType 虚服务的类型
     * @param parentCode  物质编码
     * @param childCode   子集物质编码
     */
    public static void addSceneObject(String rootPath, String projectName, List<String> objectCodes, String serviceType, String parentCode, String childCode) {
        if (!parentCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ) && !parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            return;
        }
        if (CollUtil.isEmpty(objectCodes)) {
            return;
        }
        if (parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            //写入场景单元信息
            writeUnit(objectCodes, serviceType, rootPath, projectName, parentCode);
        } else if (parentCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            //场景处理
            File scene = Paths.get(rootPath, projectName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, parentCode, parentCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(scene, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            if (sceneMetadata.getSource() == null) {
                sceneMetadata.setSource(new SceneMetadata.Source());
            }
            SceneMetadata.Source se = sceneMetadata.getSource();

            if (ObjectUtil.isEmpty(se.getObjectData())) {
                se.setObjectData(new ObjectDataMetadata());
            }
            for (String objectCode : objectCodes) {
                if (objectCode.startsWith(Constants.SERVICE_CODE_PREFIX_DX_V)) {
                    ObjectDataMetadata.Service s1 = new ObjectDataMetadata.Service(objectCode, serviceType);
                    CollUtil.addIfAbsent(se.getObjectData().getService(), s1);
                } else if (objectCode.startsWith(Constants.DATA_CODE_PREFIX_DX_D)) {
                    CollUtil.addIfAbsent(se.getObjectData().getData(), objectCode);
                } else if (objectCode.startsWith(Constants.ROLE_CODE_PREFIX_DX_R)) {
                    CollUtil.addIfAbsent(se.getObjectData().getRole(), objectCode);
                }
            }
            sceneMetadata.getReference().setObjectData(JSON.parseObject(JSON.toJSONString(se.getObjectData()), ObjectDataMetadata.class));
            //场景里面FlowData
            if (StrUtil.isNotEmpty(childCode)) {
                //修改flowData数据
                if (ObjectUtil.isEmpty(se.getFlowData())) {
                    se.setFlowData(new HashMap<>());
                }
                for (String objectCode : objectCodes) {
                    se.getFlowData().computeIfAbsent(childCode, k -> new ObjectDataMetadata());
                    if (objectCode.startsWith(Constants.SERVICE_CODE_PREFIX_DX_V)) {
                        CollUtil.addIfAbsent(se.getFlowData().get(childCode).getService(), new ObjectDataMetadata.Service(objectCode, serviceType));
                    } else if (objectCode.startsWith(Constants.DATA_CODE_PREFIX_DX_D)) {
                        CollUtil.addIfAbsent(se.getFlowData().get(childCode).getData(), objectCode);
                    } else if (objectCode.startsWith(Constants.ROLE_CODE_PREFIX_DX_R)) {
                        CollUtil.addIfAbsent(se.getFlowData().get(childCode).getRole(), objectCode);
                    }
                }
            }
            FileUtil.writeString(JSON.toJSONString(sceneMetadata), scene, CharsetUtil.CHARSET_UTF_8);
        }
        String belong = OmlUtil.findBelong(rootPath, projectName, parentCode);
        addSceneObject(rootPath, projectName, objectCodes, serviceType, belong, parentCode);
    }

    /**
     * 将FlowDataMetadata转换成前端可读的ObjectDataDto
     *
     * @param rootPath         根目录
     * @param projectName      项目名
     * @param flowDataMetadata flowDataMetadata数据集
     * @return
     */
    public static ObjectDataDto transformObjectDataMetadataToDto(String rootPath, String projectName, ObjectDataMetadata flowDataMetadata) {
        ObjectDataDto objectDataDto = new ObjectDataDto();
        List<ServiceDto.ServiceContent> serviceContents = Optional.ofNullable(flowDataMetadata).flatMap(stringFlowDataMap -> Optional.ofNullable(stringFlowDataMap.getService())).orElse(new ArrayList<>()).stream().map(service -> {
            File file1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, service.getCode() + Constants.SUFFIX_SERVICE_INFO).toFile();
            ServiceMetadata serviceMetadata = FileUtil.readJsonToBean(file1, ServiceMetadata.class);
            ServiceMetadata.Meta meta = serviceMetadata.getMeta();
            ServiceDto.ServiceContent serviceContent = BeanUtil.copyProperties(meta, ServiceDto.ServiceContent.class);
            serviceContent.setType(service.getType());
            serviceContent.setBind(serviceMetadata.getSource().getBind());
            serviceContent.setAppCode(serviceMetadata.getSource().getAppCode());
            List<ServiceDto.Attribute> attributes = BeanUtil.copyToList(serviceMetadata.getSource().getAttribute(), ServiceDto.Attribute.class);
            serviceContent.setAttributes(attributes);
            return serviceContent;
        }).collect(Collectors.toList());

        List<RoleDto.RoleContent> roleContentList = Optional.ofNullable(flowDataMetadata).flatMap(stringFlowDataMap -> Optional.ofNullable(stringFlowDataMap.getRole())).orElse(Collections.emptyList()).stream().map(role -> {
            File file1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, role + Constants.SUFFIX_ROLE_INFO).toFile();
            RoleMetadata roleMetadata = FileUtil.readJsonToBean(file1, RoleMetadata.class);
            RoleMetadata.Meta meta = roleMetadata.getMeta();
            RoleDto.RoleContent roleContent = BeanUtil.copyProperties(meta, RoleDto.RoleContent.class);
            return roleContent;
        }).collect(Collectors.toList());

        List<DataDto.DataContent> dataContents = Optional.ofNullable(flowDataMetadata).flatMap(stringFlowDataMap -> Optional.ofNullable(stringFlowDataMap.getData())).orElse(Collections.emptyList()).stream().map(data -> {
            File file1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, data + Constants.SUFFIX_DATA_INFO).toFile();
            DataMetadata dataMetadata = FileUtil.readJsonToBean(file1, DataMetadata.class);
            DataMetadata.Meta meta = dataMetadata.getMeta();
            DataDto.DataContent dataContent = BeanUtil.copyProperties(meta, DataDto.DataContent.class);
            return dataContent;
        }).collect(Collectors.toList());

        objectDataDto.setService(serviceContents);
        objectDataDto.setRole(roleContentList);
        objectDataDto.setData(dataContents);
        return objectDataDto;
    }

    /**
     * 数据转换,将FlowDataMetadata转成FlowDataDto
     *
     * @return
     */
    public static Map<String, ObjectDataDto> transformFlowDataMetadataToDto(String rootPath, String projectName, Map<String, ObjectDataMetadata> maps) {
        Map<String, ObjectDataDto> results = new HashMap<>();
        for (String key : maps.keySet()) {
            ObjectDataMetadata flowDataMetadata = maps.get(key);
            results.put(key, transformObjectDataMetadataToDto(rootPath, projectName, flowDataMetadata));
        }
        return results;
    }


    /**
     * 数据转换,将FlowDataDto转成FlowDataMetadata
     *
     * @return
     */
    public static Map<String, ObjectDataMetadata> transformFlowDataDtoToMetadata(Map<String, ObjectDataDto> map) {
        Map<String, ObjectDataMetadata> saveMap = new HashMap<>();
        for (String key : map.keySet()) {
            ObjectDataDto objectDataDto = map.get(key);
            saveMap.put(key, transformFlowDataDtoToMetadata(objectDataDto));
        }
        return saveMap;
    }

    private static ObjectDataMetadata transformFlowDataDtoToMetadata(ObjectDataDto objectDataDto) {
        List<ObjectDataMetadata.Service> code1 = Optional.ofNullable(objectDataDto.getService())
                .orElse(new ArrayList<>()).stream().map(serviceContent -> {
                    return BeanUtil.copyProperties(serviceContent, ObjectDataMetadata.Service.class);
                }).collect(Collectors.toList());
        List<String> code2 = Optional.ofNullable(objectDataDto.getData()).orElse(new ArrayList<>()).stream().map(DataDto.DataContent::getCode).collect(Collectors.toList());
        List<String> code3 = Optional.ofNullable(objectDataDto.getRole()).orElse(new ArrayList<>()).stream().map(RoleDto.RoleContent::getCode).collect(Collectors.toList());
        ObjectDataMetadata save = new ObjectDataMetadata();
        save.setService(code1);
        save.setData(code2);
        save.setRole(code3);
        return save;
    }

    private static Map<String, ObjectDataMetadata> delObjectData(Map<String, ObjectDataMetadata> flowDataMetadataMap, String code) {
        for (String key : flowDataMetadataMap.keySet()) {
            ObjectDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
            delObjectData(flowDataMetadata, code);
        }
        return flowDataMetadataMap;
    }

    private static ObjectDataMetadata delObjectData(ObjectDataMetadata flowDataMetadata, String code) {
        if (code.startsWith(Constants.DATA_CODE_PREFIX_DX_D)) {
            List<String> newData = flowDataMetadata.getData().stream().filter(data -> !code.equals(data)).toList();
            flowDataMetadata.setData(newData);
        } else if (code.startsWith(Constants.ROLE_CODE_PREFIX_DX_R)) {
            List<String> newRole = flowDataMetadata.getRole().stream().filter(role -> !code.equals(role)).toList();
            flowDataMetadata.setRole(newRole);
        } else if (code.startsWith(Constants.SERVICE_CODE_PREFIX_DX_V)) {
            List<ObjectDataMetadata.Service> newService = flowDataMetadata.getService().stream().filter(service -> !code.equals(service.getCode())).toList();
            flowDataMetadata.setService(newService);
        }
        return flowDataMetadata;
    }

    private static ObjectReferenceVo findReference(ObjectDataMetadata flowDataMetadata, String objectCode, String mainBizObject, String code, String name) {
        if (ObjectUtil.isEmpty(flowDataMetadata)) {
            return null;
        }
        boolean flag1 = Optional.ofNullable(flowDataMetadata.getService()).orElse(new ArrayList<>()).stream().anyMatch(service -> objectCode.equals(service.getCode()));
        boolean flag2 = Optional.ofNullable(flowDataMetadata.getData()).orElse(new ArrayList<>()).stream().anyMatch(objectCode::equals);
        boolean flag3 = Optional.ofNullable(flowDataMetadata.getRole()).orElse(new ArrayList<>()).stream().anyMatch(objectCode::equals);
        if (flag1 || flag2 || flag3) {
            ObjectReferenceVo vo = new ObjectReferenceVo();
            vo.setCode(code);
            vo.setName(name);
            vo.setMainBizObject(false);
            if (objectCode.equals(mainBizObject)) {
                vo.setMainBizObject(true);
            }
            return vo;
        }
        return null;
    }


    private static void writeUnit(List<String> objectCodes, String serviceType, String rootPath, String projectName, String unitCode) {
//        String pc = OmlUtil.findBelong(rootPath, projectName, unitCode);
        File unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, unitCode, unitCode + Constants.SUFFIX_UNIT_INFO).toFile();
        String text = FileUtil.readString(unit, CharsetUtil.CHARSET_UTF_8);
        SceneUnitMetadata unitMetadata = JSON.parseObject(text, SceneUnitMetadata.class);
        SceneUnitMetadata.Reference reference = unitMetadata.getReference();
        ObjectDataMetadata objectData = reference.getObjectData();
        if (ObjectUtil.isEmpty(objectData)) {
            objectData = new ObjectDataMetadata();
            reference.setObjectData(objectData);
        }
        for (String code : objectCodes) {
            if (code.startsWith(Constants.SERVICE_CODE_PREFIX_DX_V)) {
                ObjectDataMetadata.Service s1 = new ObjectDataMetadata.Service(code, serviceType);
                reference.getObjectData().getService().add(s1);
            } else if (code.startsWith(Constants.DATA_CODE_PREFIX_DX_D)) {
                reference.getObjectData().getData().add(code);
            } else if (code.startsWith(Constants.ROLE_CODE_PREFIX_DX_R)) {
                reference.getObjectData().getRole().add(code);
            }
        }
        FileUtil.writeString(JSON.toJSONString(unitMetadata), unit, CharsetUtil.CHARSET_UTF_8);
    }


}
