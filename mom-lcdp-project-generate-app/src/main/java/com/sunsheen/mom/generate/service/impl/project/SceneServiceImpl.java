package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneSaveDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.OmlService;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.TaskService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SceneServiceImpl implements SceneService {

    private final TaskService taskService;

    private final OmlService omlService;

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public SceneServiceImpl(GlobalProperties globalProperties, TaskService taskService, OmlService omlService) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.omlService = omlService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }


    @Override
    public Restful getAll(String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        OmlMetadata metadata = JSON.parseObject(text, OmlMetadata.class);
        Map<String, OmlMetadata.Reference> referenceMap = metadata.getReference();
        List<OmlMetadata.Reference> result = new ArrayList<>();
        for (String key : referenceMap.keySet()) {
            if (key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                OmlMetadata.Reference r = referenceMap.get(key);
                result.add(r);
            }
        }
        return Restful.builder().data(result).build();
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String code = addDto.getCode();
        String name = addDto.getName();
        //创建场景文件夹和文件
        File sceneInfo = createScene(projectName, code);
        //将场景信息文件写入到.scen.info文件内
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        SceneMetadata.Reference reference = new SceneMetadata.Reference();
        reference.setBelong(addDto.getParentCode());
        SceneMetadata sceneMetadata = new SceneMetadata();
        sceneMetadata.setMeta(meta);
        sceneMetadata.setReference(reference);
        sceneMetadata.setSource(new SceneMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(sceneMetadata), sceneInfo, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        omlService.add(projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("场景新建[" + name + "]成功").build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();


        //通知任务面板
        taskService.addTask(projectName, sceneSaveDto.getScene());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlMetadata.Reference reference = omlService.delete(projectName, code);
        return Restful.builder().msg("场景[" + reference.getName() + "]删除成功").build();
    }

    @Override
    public Restful get(String projectName, String code) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);


        return Restful.builder().msg("读取场景内容成功").build();
    }


    /**
     * 创建场景目录和文件
     *
     * @return 场景.scen.info文件
     */
    private File createScene(String projecNamet, String sceneCode) {
        File file = Paths.get(rootPath, projecNamet, ProjectConstants.BIZ_PARENT_FOLDER,
                sceneCode, sceneCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
        //创建场景文件夹
        FileUtil.mkParentDirs(file);
        //创建场景文件
        try {
            file.createNewFile();
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
