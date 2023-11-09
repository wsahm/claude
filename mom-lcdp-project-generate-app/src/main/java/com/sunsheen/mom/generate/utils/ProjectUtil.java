package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;

import java.io.File;
import java.nio.file.Paths;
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
        int i = 0;
        if (sceneCodes.get(0).startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            i = 1;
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

            if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                se.getObjectData().getService().add(new SceneMetadata.Service(code, serviceType));
            } else if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                se.getObjectData().getData().add(code);
            } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                se.getObjectData().getRole().add(code);
            }
            if (i > 0) {
                //修改flowData数据
                se.getFlowData().computeIfAbsent(sceneCodes.get(i - 1), k -> new SceneMetadata.FlowData());
                if (code.startsWith(ProjectConstants.SERVICE_CODE_PREFIX_DX_V)) {
                    se.getFlowData().get(sceneCodes.get(i - 1)).getService().add(new SceneMetadata.Service(code, serviceType));
                } else if (code.startsWith(ProjectConstants.DATA_CODE_PREFIX_DX_D)) {
                    se.getFlowData().get(sceneCodes.get(i - 1)).getData().add(code);
                } else if (code.startsWith(ProjectConstants.ROLE_CODE_PREFIX_DX_R)) {
                    se.getFlowData().get(sceneCodes.get(i - 1)).getRole().add(code);
                }
            }
            FileUtil.writeString(JSON.toJSONString(sceneMetadata), scene, CharsetUtil.CHARSET_UTF_8);
        }
    }
}
