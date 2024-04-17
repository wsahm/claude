package com.sunsheen.mom.generate.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.*;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ObjectReferenceVo;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class ProjectUtil {

    /**
     * 向场景和场景单元里面添加属性,如果物质编码相同,则不会添加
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

    /**
     * 复制页面逻辑流
     * 迭代复制页面逻辑流所引用的页面逻辑流
     *
     * @param pageFlowCodeStrategy 获取页面逻辑流流物质编码的策略类
     * @param rootPath             根目录
     * @param projectName          项目名字
     * @param sourceParentPath     被复制的页面逻辑流所在的文件夹(场景单元)
     * @param targetParentPath     复制到的页面逻辑流所在的文件夹(场景单元)
     * @param flow                 被复制的页面逻辑流的物质编码集合
     * @return 复制后的页面逻辑流, 物质编码会更改;返回更改后的最新的物质编码
     */
    public static List<String> copyPageFlow(MaterialCodeStrategy pageFlowCodeStrategy, String rootPath, String projectName, String sourceParentPath, String targetParentPath, List<String> flow) {
        if (CollUtil.isEmpty(flow)) {
            return new ArrayList<>();
        }
        List<String> newFlowCode = new ArrayList<>();
        for (String s : flow) {
            Path sourcePageFlow = Paths.get(sourceParentPath, s + ProjectConstants.SUFFIX_PFLO_INFO);
            String newPageFlowCode = pageFlowCodeStrategy.getCode();
            Path targetPageFlow = Paths.get(targetParentPath, newPageFlowCode + ProjectConstants.SUFFIX_PFLO_INFO);
            FileUtil.copy(sourcePageFlow, targetPageFlow);
            PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(targetPageFlow, PageFlowMetadata.class);
            pageFlowMetadata.getMeta().setCode(newPageFlowCode);
            pageFlowMetadata.getMeta().setName(pageFlowMetadata.getMeta().getName() + "_副本");
            List<String> pageFlows = pageFlowMetadata.getSource().getPageFlows();
            pageFlowMetadata.getSource().setPageFlows(copyPageFlow(pageFlowCodeStrategy, rootPath, projectName, sourceParentPath, targetParentPath, pageFlows));
            //更新数据,并写入文件
            FileUtil.writeString(pageFlowMetadata, targetPageFlow);
            //写入关系到oml;
            List<PageFlowCompMetadata> pageFlowCompMetadataList = pageFlowMetadata.getComponent();
            Set<String> service = new HashSet<>();
            for (PageFlowCompMetadata plcm : pageFlowCompMetadataList) {
                service.addAll(Optional.ofNullable(plcm.getReference().getService()).orElse(new ArrayList<>()));
            }
            //将逻辑流加入oml内
            OmlUtil.add(rootPath, projectName, newPageFlowCode, pageFlowMetadata.getMeta().getName(), targetPageFlow.getParent().toFile().getName(), OriginalEnums.create.name(), pageFlowMetadata.getSource().getPageFlows(), new ArrayList<>(service));
            newFlowCode.add(newPageFlowCode);
        }
        return newFlowCode;
    }


    public static void writeUnit(List<String> objectCodes, String serviceType, String rootPath, String projectName, String unitCode) {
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


    /**
     * 新建创建文件
     *
     * @param rootPath    工作空间地址
     * @param projectName 工程名字
     * @param codes       文件地址,由物质编码组成,全路径(场景物质编码/场景单元/文件名字)
     * @return
     */
    public static File createFile(String rootPath, String projectName, String... codes) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER);
        for (String code : codes) {
            path = Paths.get(path.toString(), code);
        }
        File file = path.toFile();
        FileUtil.mkParentDirs(file);
        try {
            file.createNewFile();
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取工作空间的所有工程数据
     *
     * @param rootPath 根目录
     * @return
     */
    public static List<BaseProjectMetadata> getWorkspaceProject(String rootPath) {
        List<BaseProjectMetadata> projects = new ArrayList<>();
        // 获取所有数据
        File[] workSpaces = FileUtil.ls(rootPath);
        for (File project : workSpaces) {
            if (project.isFile()) {
                continue;
            }
            File dotProjectFile = Paths.get(project.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile();
            if (dotProjectFile.exists()) {
                String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
                projects.add(JSON.parseObject(contents, BaseProjectMetadata.class));
            }
        }
        return projects;
    }


    public static List<ProjectListVo> sort(List<ProjectListVo> list, String order, String sort) {
        // 排序
        boolean ascendingOrder = PageProjectDto.SORT_DESC_VALUE.equals(sort) ? false : true;
        Collections.sort(list, new Comparator<ProjectListVo>() {
            @Override
            public int compare(ProjectListVo o1, ProjectListVo o2) {
                if (PageProjectDto.ORDER_PROJECT_NAME_VALUE.equals(order)) {
                    String name1 = o1.getProjectAsName();
                    String name2 = o2.getProjectAsName();
                    int comparisonResult = name1.compareTo(name2);
                    return ascendingOrder ? comparisonResult : -comparisonResult;
                } else {
                    long updateTime1 = o1.getUpdateTime();
                    long updateTime2 = o2.getUpdateTime();
                    int comparisonResult = Long.compare(updateTime1, updateTime2);
                    return ascendingOrder ? comparisonResult : -comparisonResult; // 控制升序或降序
                }
            }
        });
        return list;
    }

    /**
     * 写入工程信息
     *
     * @param rootPath    根目录
     * @param baseProject 工程信息实体
     * @param <T>
     */
    public static <T extends BaseProjectMetadata> void writeDotProject(String rootPath, T baseProject) {
        Path path = Paths.get(rootPath, baseProject.getProjectName(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT);
        FileUtil.writeString(baseProject, path);
    }

    /**
     * 根据物质编码,查找引用关系
     *
     * @param files
     * @param code
     * @return
     */
    public static List<ObjectReferenceVo> findReference(File[] files, String code) {
        List<ObjectReferenceVo> objectReferenceVos = new ArrayList<>();
        for (File file : files) {
            String fileName = file.getName();
            if (file.isDirectory()) {
                File[] bizFiles = FileUtil.ls(file.toPath());
                objectReferenceVos.addAll(findReference(bizFiles, code));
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

    public static ObjectReferenceVo findReference(FlowDataMetadata flowDataMetadata, String objectCode, String mainBizObject, String code, String name) {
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

    /**
     * 删除数据对象的引用
     *
     * @return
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

    public static Map<String, FlowDataMetadata> delObjectData(Map<String, FlowDataMetadata> flowDataMetadataMap, String code) {
        for (String key : flowDataMetadataMap.keySet()) {
            FlowDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
            delObjectData(flowDataMetadata, code);
        }
        return flowDataMetadataMap;
    }

    public static FlowDataMetadata delObjectData(FlowDataMetadata flowDataMetadata, String code) {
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


    /**
     * 修改场景单元内子集的名字
     *
     * @param rootPath      根路径
     * @param projectName   项目名字
     * @param sceneCode     场景code
     * @param sceneUnitCode 场景单元code
     * @param code          页面或页面逻辑流的code
     * @param name          修改后的名字
     */
    public static void updUnitSourceFlow(String rootPath, String projectName, String sceneCode, String sceneUnitCode, String code, String name) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, sceneUnitCode + ProjectConstants.SUFFIX_UNIT_INFO);
        SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(path, SceneUnitMetadata.class);
        Optional.ofNullable(sceneUnitMetadata.getSource().getFlow().getChildren()).orElse(new ArrayList<>()).stream().filter(flowChildren -> flowChildren.getId().equals(code)).forEach(flowChildren -> {
            flowChildren.setAsName(name);
            flowChildren.setLabel(name);
        });
        FileUtil.writeString(sceneUnitMetadata, path);
    }

    /**
     * 修改场景内子集的名字
     *
     * @param rootPath    根目录
     * @param projectName 项目名
     * @param sceneCode   场景code
     * @param code        场景单元的code
     * @param name        修改后的名字
     */
    public static void updSceneBizFlow(String rootPath, String projectName, String sceneCode, String code, String name) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneCode + ProjectConstants.SUFFIX_SCEN_INFO);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(path, SceneMetadata.class);
        Optional.ofNullable(sceneMetadata.getSource().getBizFlow().getNodes()).ifPresent(nodes -> {
            nodes.entrySet().stream().filter(entry -> entry.getKey().equals(code)).forEach(entry -> {
                SceneFlowMetadata.Node node = entry.getValue();
                node.setName(name);
                entry.setValue(node);
            });
            // 将修改后的节点集合重新放回 Optional 对象中
            sceneMetadata.getSource().getBizFlow().setNodes(nodes);
        });
        FileUtil.writeString(sceneMetadata, path);
    }

    /**
     * 修改汉语名称
     *
     * @param path 文件地址
     * @param name 改后的名字
     */
    public static void rename(String rootPath, String projectName, String code, Path path, String name) {
        String content = FileUtil.readUtf8String(path.toFile());
        if (code.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            //场景
            SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);
            //重命名
            sceneMetadata.getMeta().setName(name);
            content = JSONUtil.toJsonStr(sceneMetadata);
        } else if (code.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            //场景单元
            SceneUnitMetadata sceneUnitMetadata = JSON.parseObject(content, SceneUnitMetadata.class);
            //重命名
            sceneUnitMetadata.getMeta().setName(name);
            content = JSONUtil.toJsonStr(sceneUnitMetadata);
        } else if (code.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
            //场景单元
            PageMetadata pageMetadata = JSON.parseObject(content, PageMetadata.class);
            //重命名
            pageMetadata.getMeta().setName(name);
            content = JSONUtil.toJsonStr(pageMetadata);
        } else if (code.startsWith(ProjectConstants.PAGE_FLOW_CODE_PREFIX_PL)) {
            //场景单元
            PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
            //重命名
            pageFlowMetadata.getMeta().setName(name);
            content = JSONUtil.toJsonStr(pageFlowMetadata);
        }
        //回写文件
        FileUtil.writeString(content, path);
        //修改oml文件
        OmlUtil.rename(rootPath, projectName, code, name);
    }
}
