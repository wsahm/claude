package com.sunsheen.mom.generate.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.vo.ObjectReferenceVo;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class ObjectDataUtil {


    /**
     * 根据数据对象的物质编码,查找引用此数据对象的场景和场景单元
     *
     * @param path biz目录
     * @param code 对象的物质编码
     * @return
     */
    public static List<ObjectReferenceVo> findReference(Path path, String code) {
        File[] bizFiles = FileUtil.ls(path);
        List<ObjectReferenceVo> objectReferenceVos = new ArrayList<>();
        for (File file : bizFiles) {
            String fileName = file.getName();
            if (file.isDirectory()) {
                objectReferenceVos.addAll(findReference(file.toPath(), code));
            } else {
                if (fileName.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ) && fileName.endsWith(ProjectConstants.SUFFIX_SCEN_INFO)) {
                    SceneMetadata sceneMetadata = FileUtil.readJsonToBean(file, SceneMetadata.class);
                    FlowDataMetadata flowDataMetadata = sceneMetadata.getReference().getObjectData();
                    ObjectReferenceVo vo = findReference(flowDataMetadata, code, sceneMetadata.getReference().getMainBizObject(), sceneMetadata.getMeta().getCode(), sceneMetadata.getMeta().getName());
                    if (ObjectUtil.isNotEmpty(vo)) {
                        vo.setType(ProjectConstants.SCENE);
                        objectReferenceVos.add(vo);
                    }
                } else if (fileName.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY) && fileName.endsWith(ProjectConstants.SUFFIX_UNIT_INFO)) {
                    SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(file, SceneUnitMetadata.class);
                    FlowDataMetadata flowDataMetadata = sceneUnitMetadata.getReference().getObjectData();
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
            if (ref.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                Path scene = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ref, ref + ProjectConstants.SUFFIX_SCEN_INFO);
                SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
                FlowDataMetadata objectData = sceneMetadata.getSource().getObjectData();
                FlowDataMetadata newFlowData = delObjectData(objectData, code);
                sceneMetadata.getSource().setObjectData(newFlowData);
                sceneMetadata.getReference().setObjectData(newFlowData);
                Map<String, FlowDataMetadata> flowDataMetadataMap = sceneMetadata.getSource().getFlowData();
                sceneMetadata.getSource().setFlowData(delObjectData(flowDataMetadataMap, code));
                FileUtil.writeString(sceneMetadata, scene);
            } else if (ref.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
                String scene = OmlUtil.findBelong(rootPath, projectName, ref);
                Path unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, scene, ref, ref + ProjectConstants.SUFFIX_UNIT_INFO);
                SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(unit, SceneUnitMetadata.class);
                FlowDataMetadata objectData = sceneUnitMetadata.getReference().getObjectData();
                FlowDataMetadata newFlowData = delObjectData(objectData, code);
                sceneUnitMetadata.getReference().setObjectData(newFlowData);
                Map<String, FlowDataMetadata> flowDataMetadataMap = sceneUnitMetadata.getSource().getFlowData();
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
        if (!parentCode.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ) && !parentCode.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            return;
        }
        if (CollUtil.isEmpty(objectCodes)) {
            return;
        }
        if (parentCode.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            //写入场景单元信息
            writeUnit(objectCodes, serviceType, rootPath, projectName, parentCode);
        } else if (parentCode.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            //场景处理
            File scene = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, parentCode, parentCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(scene, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            if (sceneMetadata.getSource() == null) {
                sceneMetadata.setSource(new SceneMetadata.Source());
            }
            SceneMetadata.Source se = sceneMetadata.getSource();

            if (ObjectUtil.isEmpty(se.getObjectData())) {
                se.setObjectData(new FlowDataMetadata());
            }
            for (String objectCode : objectCodes) {
                if (objectCode.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                    FlowDataMetadata.Service s1 = new FlowDataMetadata.Service(objectCode, serviceType);
                    CollUtil.addIfAbsent(se.getObjectData().getService(), s1);
                } else if (objectCode.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                    CollUtil.addIfAbsent(se.getObjectData().getData(), objectCode);
                } else if (objectCode.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                    CollUtil.addIfAbsent(se.getObjectData().getRole(), objectCode);
                }
            }
            sceneMetadata.getReference().setObjectData(JSON.parseObject(JSON.toJSONString(se.getObjectData()), FlowDataMetadata.class));
            //场景里面FlowData
            if (StrUtil.isNotEmpty(childCode)) {
                //修改flowData数据
                if (ObjectUtil.isEmpty(se.getFlowData())) {
                    se.setFlowData(new HashMap<>());
                }
                for (String objectCode : objectCodes) {
                    se.getFlowData().computeIfAbsent(childCode, k -> new FlowDataMetadata());
                    if (objectCode.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                        CollUtil.addIfAbsent(se.getFlowData().get(childCode).getService(), new FlowDataMetadata.Service(objectCode, serviceType));
                    } else if (objectCode.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                        CollUtil.addIfAbsent(se.getFlowData().get(childCode).getData(), objectCode);
                    } else if (objectCode.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                        CollUtil.addIfAbsent(se.getFlowData().get(childCode).getRole(), objectCode);
                    }
                }
            }
            FileUtil.writeString(JSON.toJSONString(sceneMetadata), scene, CharsetUtil.CHARSET_UTF_8);
        }
        String belong = OmlUtil.findBelong(rootPath, projectName, parentCode);
        addSceneObject(rootPath, projectName, objectCodes, serviceType, belong, parentCode);
    }


    private static Map<String, FlowDataMetadata> delObjectData(Map<String, FlowDataMetadata> flowDataMetadataMap, String code) {
        for (String key : flowDataMetadataMap.keySet()) {
            FlowDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
            delObjectData(flowDataMetadata, code);
        }
        return flowDataMetadataMap;
    }

    private static FlowDataMetadata delObjectData(FlowDataMetadata flowDataMetadata, String code) {
        if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
            List<String> newData = flowDataMetadata.getData().stream().filter(data -> !code.equals(data)).toList();
            flowDataMetadata.setData(newData);
        } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
            List<String> newRole = flowDataMetadata.getRole().stream().filter(role -> !code.equals(role)).toList();
            flowDataMetadata.setRole(newRole);
        } else if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
            List<FlowDataMetadata.Service> newService = flowDataMetadata.getService().stream().filter(service -> !code.equals(service.getCode())).toList();
            flowDataMetadata.setService(newService);
        }
        return flowDataMetadata;
    }


    private static ObjectReferenceVo findReference(FlowDataMetadata flowDataMetadata, String objectCode, String mainBizObject, String code, String name) {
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
        String pc = OmlUtil.findBelong(rootPath, projectName, unitCode);
        File unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, pc, unitCode, unitCode + ProjectConstants.SUFFIX_UNIT_INFO).toFile();
        String text = FileUtil.readString(unit, CharsetUtil.CHARSET_UTF_8);
        SceneUnitMetadata unitMetadata = JSON.parseObject(text, SceneUnitMetadata.class);
        SceneUnitMetadata.Reference reference = unitMetadata.getReference();
        FlowDataMetadata objectData = reference.getObjectData();
        if (ObjectUtil.isEmpty(objectData)) {
            objectData = new FlowDataMetadata();
            reference.setObjectData(objectData);
        }
        for (String code : objectCodes) {
            if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                FlowDataMetadata.Service s1 = new FlowDataMetadata.Service(code, serviceType);
                reference.getObjectData().getService().add(s1);
            } else if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                reference.getObjectData().getData().add(code);
            } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                reference.getObjectData().getRole().add(code);
            }
        }
        FileUtil.writeString(JSON.toJSONString(unitMetadata), unit, CharsetUtil.CHARSET_UTF_8);
    }


}
