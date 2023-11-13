package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneSaveDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.TransformUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SceneServiceImpl implements SceneService {

    private final TaskService taskService;

    private final GlobalProperties globalProperties;

    private final DomainService domainService;

    private final String rootPath;

    public SceneServiceImpl(GlobalProperties globalProperties, TaskService taskService, DomainService domainService) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.domainService = domainService;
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
        String parentCode = addDto.getParentCode();
        //创建场景文件夹和文件
        File sceneInfo = ProjectUtil.createFile(rootPath, projectName, code, code + ProjectConstants.SUFFIX_SCEN_INFO);
        //将场景信息文件写入到.scen.info文件内
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        SceneMetadata.Reference reference = new SceneMetadata.Reference();
        OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
        reference.setBelong(parentCode);
        String belongDomain = domainService.findBelongDomain(projectName, parentCode).getData();
        String belongSubDomain = domainService.findBelongSubDomain(projectName, parentCode).getData();
        reference.setBelongDomain(belongDomain);
        reference.setBelongSubDomain(belongSubDomain);
        SceneMetadata sceneMetadata = new SceneMetadata();
        sceneMetadata.setMeta(meta);
        sceneMetadata.setReference(reference);
        sceneMetadata.setSource(new SceneMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(sceneMetadata), sceneInfo, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        OmlUtil.add(rootPath, projectName, code, name, parentCode);
        return Restful.builder().msg("场景新建[" + name + "]成功").data(addDto).build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();
        String code = sceneSaveDto.getCode();
        SceneDto sceneDto = sceneSaveDto.getScene();
        String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
        //组装source
        SceneMetadata.Source source = sceneMetadata.getSource();
        source.setArguments(sceneDto.getArguments());
        source.setFlow(sceneDto.getFlow());
        source.setFlowData(TransformUtil.flowDataTransformDtoToMetadata(sceneDto.getFlowData()));
        source.setPreScene(sceneDto.getPreScene());
        source.setAssociateDomain(sceneDto.getAssociateDomain());
        source.setMainBizDomain(sceneDto.getMainBizDomain());
        source.setMainBizObject(sceneDto.getMainBizObject());
        //从source中读取出来解析完放入ref
        SceneMetadata.Reference reference = sceneMetadata.getReference();
        reference.setPreScene(source.getPreScene().getOrDefault("code", "").toString());
        reference.setMainBizDomain(source.getMainBizDomain().getOrDefault("code", "").toString());
        reference.setMainBizObject(source.getMainBizObject().getOrDefault("code", "").toString());
        List<String> associateDomain = source.getAssociateDomain().stream()
                .map(map -> map.get("code"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.toList());
        reference.setAssociateDomain(associateDomain);
        //修改元数据
        BaseMetadata.Meta meta = sceneMetadata.getMeta();
        meta.setName(sceneDto.getName());
        meta.setDescribe(sceneDto.getDescribe());
        FileUtil.writeString(JSON.toJSONString(sceneMetadata), path, CharsetUtil.CHARSET_UTF_8);
        //通知任务面板
        taskService.addTask(projectName, sceneSaveDto.getScene());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        //删除.oml文件内容
        List<String> keys = OmlUtil.delete(rootPath, projectName, code);
        for (String key : keys) {
            if (key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, key).toFile();
                //删文件
                FileUtil.del(file);
            }
        }
        return Restful.builder().msg("场景[" + code + "]删除成功").build();
    }

    @Override
    public Restful get(String projectName, String code) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
        if (!file.exists()) {
            return Restful.builder().msg("没有此场景").build();
        }
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);
        SceneDto sceneDto = BeanUtil.copyProperties(sceneMetadata.getMeta(), SceneDto.class);
        SceneMetadata.Source source = sceneMetadata.getSource();
        sceneDto.setFlow(source.getFlow());
        sceneDto.setArguments(source.getArguments());
        sceneDto.setPreScene(source.getPreScene());
        sceneDto.setAssociateDomain(source.getAssociateDomain());
        sceneDto.setMainBizDomain(source.getMainBizDomain());
        sceneDto.setMainBizObject(source.getMainBizObject());
        sceneDto.setFlowData(TransformUtil.flowDataTransformMetadataToDto(rootPath, projectName, source.getFlowData()));
        return Restful.builder().msg("读取场景内容成功").data(sceneDto).build();
    }
}
