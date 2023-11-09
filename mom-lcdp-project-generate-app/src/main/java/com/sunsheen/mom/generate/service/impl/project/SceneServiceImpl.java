package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneSaveDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SceneServiceImpl implements SceneService {

    private final TaskService taskService;

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public SceneServiceImpl(GlobalProperties globalProperties, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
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
        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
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
        source.setFlowData(transformFlowData(sceneDto.getFlowData()));
        source.setPreScene(sceneDto.getPreScene());
        source.setAssociateDomain(sceneDto.getAssociateDomain());
        source.setMainBizDomain(sceneDto.getMainBizDomain());
        source.setMainBizObject(sceneDto.getMainBizObject());
        //从source中读取出来解析完放入ref
        SceneMetadata.Reference reference = sceneMetadata.getReference();
        reference.setPreScene(source.getPreScene().get("code").toString());
        reference.setMainBizDomain(source.getMainBizDomain().get("code").toString());
        reference.setMainBizObject(source.getMainBizObject().get("code").toString());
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
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlMetadata.Reference reference = OmlUtil.delete(rootPath, projectName, code);
        return Restful.builder().msg("场景[" + reference.getName() + "]删除成功").build();
    }

    @Override
    public Restful get(String projectName, String code) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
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
        Map<String, SceneMetadata.FlowData> maps = source.getFlowData();
        Map<String, FlowDataDto> results = new HashMap<>();
        for (String key : maps.keySet()) {
            SceneMetadata.FlowData flowData = maps.get(key);
            FlowDataDto flowDataDto = new FlowDataDto();
            flowDataDto.setData(flowData.getData().stream()
                    .map(s -> {
                        File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                                ProjectConstants.OBJECT_DIRECTORY, s + ProjectConstants.SUFFIX_DATA_INFO).toFile();
                        return FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
                    }).map(s -> {
                        DataMetadata dataMetadata = JSON.parseObject(s, DataMetadata.class);
                        DataDto dataDto = BeanUtil.copyProperties(dataMetadata.getMeta(), DataDto.class);
                        List<DataDto.Attribute> attributes = BeanUtil.copyToList(dataMetadata.getSource().getAttribute(), DataDto.Attribute.class);
                        dataDto.setAttributes(attributes);
                        return dataDto;
                    }).collect(Collectors.toList()));

            flowDataDto.setRole(flowData.getRole().stream()
                    .map(s -> {
                        File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                                ProjectConstants.OBJECT_DIRECTORY, s + ProjectConstants.SUFFIX_ROLE_INFO).toFile();
                        return FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
                    }).map(s -> {
                        RoleMetadata roleMetadata = JSON.parseObject(s, RoleMetadata.class);
                        RoleDto dataDto = BeanUtil.copyProperties(roleMetadata.getMeta(), RoleDto.class);
                        return dataDto;
                    }).collect(Collectors.toList()));

            flowDataDto.setService(flowData.getService().stream()
                    .map(service -> {
                        String c = service.getCode();
                        File f = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                                ProjectConstants.OBJECT_DIRECTORY, c + ProjectConstants.SUFFIX_ROLE_INFO).toFile();
                        String text = FileUtil.readString(f, CharsetUtil.CHARSET_UTF_8);
                        ServiceMetadata serviceMetadata = JSON.parseObject(text, ServiceMetadata.class);
                        ServiceDto serviceDto = BeanUtil.copyProperties(serviceMetadata.getMeta(), ServiceDto.class);
                        List<ServiceDto.Attribute> attributes = BeanUtil.copyToList(serviceMetadata.getSource().getAttribute(), ServiceDto.Attribute.class);
                        serviceDto.setType(service.getType());
                        serviceDto.setAttributes(attributes);
                        return serviceDto;
                    }).collect(Collectors.toList()));
            results.put(key, flowDataDto);
        }
        sceneDto.setFlowData(results);
        return Restful.builder().msg("读取场景内容成功").data(sceneDto).build();
    }


    private Map<String, SceneMetadata.FlowData> transformFlowData(Map<String, FlowDataDto> map) {
        Map<String, SceneMetadata.FlowData> saveMap = new HashMap<>();
        for (String key : map.keySet()) {
            FlowDataDto flowDataDto = map.get(key);
            saveMap.put(key, transformFlowData(flowDataDto));
        }
        return saveMap;
    }

    private SceneMetadata.FlowData transformFlowData(FlowDataDto flowDataDto) {
        List<SceneMetadata.Service> code1 = flowDataDto.getService().stream()
                .map(Objects::nonNull)
                .map(serviceDto -> {
                    return BeanUtil.copyProperties(serviceDto, SceneMetadata.Service.class);
                })
                .collect(Collectors.toList());
        List<String> code2 = flowDataDto.getData().stream()
                .map(DataDto::getCode)
                .collect(Collectors.toList());
        List<String> code3 = flowDataDto.getRole().stream()
                .map(RoleDto::getCode)
                .collect(Collectors.toList());
        SceneMetadata.FlowData save = new SceneMetadata.FlowData();
        save.setService(code1);
        save.setData(code2);
        save.setRole(code3);
        return save;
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
