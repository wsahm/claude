package com.sunsheen.mom.generate.utils;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.BaseProject;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProjectUtil {

    /**
     * 向多场景单元里面添加属性
     *
     * @param code        要添加的对象属性物质编码
     * @param rootPath    工作空间绝对地址
     * @param projectName 工程名字
     * @param sceneCodes  场景的物质编码
     */
    public static void addSceneObject(String code, String serviceType, String rootPath, String projectName, List<String> sceneCodes) {
        //判断是添加在场景还是场景单元
        int i = 0;
        //如果是场景单元
        if (sceneCodes.get(0).startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            i = 1;
            //写入场景单元信息
            writeUnit(code, serviceType, rootPath, projectName, sceneCodes.get(0));
        }
        for (; i < sceneCodes.size(); i++) {
            String sceneCode = sceneCodes.get(i);
            File scene = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                    sceneCode, sceneCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();

            String text = FileUtil.readString(scene, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            if (sceneMetadata.getSource() == null) {
                sceneMetadata.setSource(new SceneMetadata.Source());
            }
            SceneMetadata.Source se = sceneMetadata.getSource();

            if (ObjectUtil.isEmpty(se.getObjectData())) {
                se.setObjectData(new FlowDataMetadata());
            }
            if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                FlowDataMetadata.Service s1 = new FlowDataMetadata.Service(code, serviceType);
                se.getObjectData().getService().add(s1);
            } else if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                se.getObjectData().getData().add(code);
            } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                se.getObjectData().getRole().add(code);
            }
            sceneMetadata.getReference().setObjectData(JSON.parseObject(JSON.toJSONString(se.getObjectData()), FlowDataMetadata.class));

            //场景里面FlowData
            if (i > 0) {
                //修改flowData数据
                se.getFlowData().computeIfAbsent(sceneCodes.get(i - 1), k -> new FlowDataMetadata());
                if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                    se.getFlowData().get(sceneCodes.get(i - 1)).getService().add(new FlowDataMetadata.Service(code, serviceType));
                } else if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                    se.getFlowData().get(sceneCodes.get(i - 1)).getData().add(code);
                } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                    se.getFlowData().get(sceneCodes.get(i - 1)).getRole().add(code);
                }
            }
            FileUtil.writeString(JSON.toJSONString(sceneMetadata), scene, CharsetUtil.CHARSET_UTF_8);
        }
    }

    public static void writeUnit(String code, String serviceType, String rootPath, String projectName, String unitCode) {
        String pc = OmlUtil.findBelong(rootPath, projectName, unitCode);
        File unit = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                pc, unitCode, unitCode + ProjectConstants.SUFFIX_UNIT_INFO).toFile();
        String text = FileUtil.readString(unit, CharsetUtil.CHARSET_UTF_8);
        SceneUnitMetadata unitMetadata = JSON.parseObject(text, SceneUnitMetadata.class);
        SceneUnitMetadata.Reference reference = unitMetadata.getReference();
        FlowDataMetadata objectData = reference.getObjectData();
        if (ObjectUtil.isEmpty(objectData)) {
            objectData = new FlowDataMetadata();
            reference.setObjectData(objectData);
        }
        if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
            FlowDataMetadata.Service s1 = new FlowDataMetadata.Service(code, serviceType);
            reference.getObjectData().getService().add(s1);
        } else if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
            reference.getObjectData().getData().add(code);
        } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
            reference.getObjectData().getRole().add(code);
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
    public static List<BaseProject> getWorkspaceProject(String rootPath) {
        List<BaseProject> projects = new ArrayList<>();
        // 获取所有数据
        File[] workSpaces = FileUtil.ls(rootPath);
        for (File project : workSpaces) {
            if (project.isFile()) {
                continue;
            }
            File dotProjectFile = Paths
                    .get(project.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
                    .toFile();
            if (dotProjectFile.exists()) {
                String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
                projects.add(JSON.parseObject(contents, BaseProject.class));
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
    public static <T extends BaseProject> void writeDotProject(String rootPath, T baseProject) {
        Path path = Paths.get(rootPath, baseProject.getProjectName(), ProjectConstants.DOT_BUSINESS,
                ProjectConstants.DOT_PROJECT);
        FileUtil.writeString(baseProject, path);
    }

}
