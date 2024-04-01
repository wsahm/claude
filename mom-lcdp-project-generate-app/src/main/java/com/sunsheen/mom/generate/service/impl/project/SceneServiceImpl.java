package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.exception.SceneException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionGroupDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneSaveDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.*;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SceneCodeStrategy;
import com.sunsheen.mom.generate.utils.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SceneServiceImpl implements SceneService {

    private final static String DESCIP = "descip";

    private final static String DYNAMIC = "dynamic";

    /**
     * 无状态的场景匹配正则表达式
     */
    private final static String STATELESS_SCENE_CODE_REGULAR = "CJ\\.0\\.0000\\.0000\\.0000\\.0\\.0000\\.0000\\.0\\.0000\\.[A-Z]{4}";

    private final TaskService taskService;

    private final GlobalProperties globalProperties;

    private final DomainService domainService;

    private final String rootPath;

    private final MaterialCodeStrategy sceneCodeStrategy;

    private final IamApi iamApi;

    private final CompileStrategy compileStrategy;

    private final ApplicationContext applicationContext;

    public SceneServiceImpl(GlobalProperties globalProperties, TaskService taskService, DomainService domainService, SceneCodeStrategy sceneCodeStrategy, IamApi iamApi, @Qualifier(ProjectConstants.SUFFIX_SCEN_INFO) CompileStrategy compileStrategy, ApplicationContext applicationContext) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.domainService = domainService;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.sceneCodeStrategy = sceneCodeStrategy;
        this.iamApi = iamApi;
        this.compileStrategy = compileStrategy;
        this.applicationContext = applicationContext;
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
        String parentCode = Optional.ofNullable(addDto.getParentCode()).orElse("");
        //创建场景文件夹和文件
        File sceneInfo = ProjectUtil.createFile(rootPath, projectName, code, code + ProjectConstants.SUFFIX_SCEN_INFO);
        //将场景信息文件写入到.scen.info文件内
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        SceneMetadata.Reference reference = new SceneMetadata.Reference();
        reference.setBelong(parentCode);
        if (!ReUtil.isMatch(STATELESS_SCENE_CODE_REGULAR, code)) {
            String belongDomain = domainService.findBelongDomain(projectName, parentCode).getData();
            String belongSubDomain = domainService.findBelongSubDomain(projectName, parentCode).getData();
            reference.setBelongDomain(belongDomain);
            reference.setMainBizDomain(parentCode);
            reference.setBelongSubDomain(belongSubDomain);
        }
        SceneMetadata sceneMetadata = new SceneMetadata();
        sceneMetadata.setMeta(meta);
        sceneMetadata.setReference(reference);
        sceneMetadata.setSource(loadSource(projectName, code, parentCode));
        FileUtil.writeString(JSON.toJSONString(sceneMetadata), sceneInfo, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        OmlUtil.add(rootPath, projectName, code, name, parentCode);
        addIamPermissionGroup(projectName, code, name);
        return Restful.builder().msg("场景新建[" + name + "]成功").data(addDto).build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();
        String code = sceneSaveDto.getCode();
        SceneDto sceneDto = sceneSaveDto.getScene();
        String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        try {
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            //组装source
            SceneMetadata.Source source = sceneMetadata.getSource();
            source.setArguments(sceneDto.getArguments());

            SceneFlowMetadata sceneFlowMetadata = sceneDto.getBizFlow();
            source.setBizFlow(sceneFlowMetadata);
            source.setFlow(new HashMap<>());
            source.setFlowData(TransformUtil.flowDataTransformDtoToMetadata(sceneDto.getFlowData()));
            source.setPreScene(sceneDto.getPreScene());
            source.setAssociateDomain(sceneDto.getAssociateDomain());
            source.setMainBizDomain(sceneDto.getMainBizDomain());
            source.setMainBizObject(sceneDto.getMainBizObject());
            //处理子集flowData
            updSubObjectData(projectName, source.getFlowData());
            //从source中读取出来解析完放入ref
            SceneMetadata.Reference reference = sceneMetadata.getReference();
            reference.setPreScene(source.getPreScene().getOrDefault("code", "").toString());
            String mainBizDomain = source.getMainBizDomain().getOrDefault("code", "").toString();
            //顶级场景需要根据主业务域更新belong,子场景不需要
            if (StrUtil.isEmpty(reference.getBelong())) {
                reference.setBelong(mainBizDomain);
            } else {
                String belong = reference.getBelong();
                if (!belong.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                    reference.setBelong(mainBizDomain);
                }
            }
            reference.setBelongDomain(domainService.findBelongDomain(projectName, mainBizDomain).getData());
            reference.setBelongSubDomain(domainService.findBelongSubDomain(projectName, mainBizDomain).getData());
            reference.setMainBizDomain(mainBizDomain);
            List<String> associateDomain = source.getAssociateDomain().stream().map(map -> map.get("code")).filter(Objects::nonNull).map(Object::toString).collect(Collectors.toList());
            reference.setAssociateDomain(associateDomain);
            //主业务对象
            String mainBizObject = source.getMainBizObject().getOrDefault("code", "").toString();
            reference.setMainBizObject(mainBizObject);
            //获取新的物质编码
            String newCode = sceneCodeStrategy.update(code, mainBizDomain, mainBizObject.substring(3));
            BaseMetadata.Meta meta = sceneMetadata.getMeta();
            if (!newCode.equals(code)) {
                meta.setCode(newCode);
                //物质编剑麻变更后,需要重新为path文件地址赋值
                path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, newCode, newCode + ProjectConstants.SUFFIX_SCEN_INFO).toString();
            }
            if (StrUtil.isNotEmpty(sceneDto.getName())) {
                meta.setName(sceneDto.getName());
            }
            meta.setDescribe(sceneDto.getDescribe());

            //物质编码更改后,同步更新oml文件和其关联文件
            updRelevance(projectName, code, newCode, reference.getBelong());

            //从基础资源库加载场景
            List<BaseSourceDownload> baseSourceDownloads = flowSource(sceneFlowMetadata, projectName);

            //通知任务面板
            sendTask(projectName, sceneMetadata.getSource());

            //添加hkdas虚服务
            addDasService(projectName, sceneMetadata.getSource());
            // 如果物质编码更新了,那么同步更新iam权限组
            if (!newCode.equals(code)) {
                updIamPermissionGroupCode(projectName, code, newCode);
            }
            FileUtil.writeString(JSON.toJSONString(sceneMetadata), path, CharsetUtil.CHARSET_UTF_8);
            //重载oml
            buildOml(baseSourceDownloads, projectName, newCode);
            return Restful.builder().msg("场景保存成功").data(newCode).build();
        } catch (RuntimeException e) {
            //如果出现报错,直接将未修改前的数据重新写入
            FileUtil.writeString(text, path, CharsetUtil.CHARSET_UTF_8);
            e.printStackTrace();
            throw new SceneException(e.getMessage(), e.fillInStackTrace());
        }
    }

    /**
     * 从基础资源库下载场景
     */
    private List<BaseSourceDownload> flowSource(SceneFlowMetadata sceneFlowMetadata, String projectName) {
        Map<String, SceneFlowMetadata.Node> nodeMap = sceneFlowMetadata.getNodes();
        List<BaseSourceDownload> baseSourceDownloads = new ArrayList<>();
        for (String key : nodeMap.keySet()) {
            SceneFlowMetadata.Node node = nodeMap.get(key);
            String original = node.getOriginal();
            if (StrUtil.isNotEmpty(original) && OriginalEnums.base_source.name().equals(original)) {
                //组装基础资源库下载数据
                SceneFlowMetadata.Parameter parameter = node.getParameter();
                BaseSourceDownload baseSourceDownload = new BaseSourceDownload();
                baseSourceDownload.setId(parameter.getId());
                baseSourceDownload.setSourceCode(parameter.getCode());
                baseSourceDownload.setSourceVersion(parameter.getVersion());
                baseSourceDownload.setSourceType(parameter.getType());
                baseSourceDownloads.add(baseSourceDownload);
            }
        }
        if (CollUtil.isEmpty(baseSourceDownloads)) {
            return baseSourceDownloads;
        }
        //下载基础资源
        List<BaseSourceDownload> bsd = compileStrategy.downBaseSource(baseSourceDownloads);
        //加载场景
        compileStrategy.loadScene(bsd, projectName);
        return bsd;
    }

    private void buildOml(List<BaseSourceDownload> baseSourceDownloads, String projectName, String parentCode) {
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            String code = baseSourceDownload.getSourceCode();
            buildMetaAndSource(projectName, code, parentCode);
        }
        //重载oml
        OmlUtil.buildOml(applicationContext, rootPath, projectName);
    }

    /**
     * 构件从基础资源库下载来的场景元数据(来源和直属域相关信息)
     */
    private void buildMetaAndSource(String projectName, String code, String parentCode) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(path, SceneMetadata.class);
        sceneMetadata.getReference().setBelong(parentCode);
        //表示来源是基础资源库
        sceneMetadata.setSource(Optional.ofNullable(sceneMetadata.getSource()).orElse(new SceneMetadata.Source()));
        sceneMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
        FileUtil.writeString(sceneMetadata, path);
        File[] files = FileUtil.ls(path.getParent());
        for (File file : files) {
            String fileName = file.getName();
            if (fileName.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY) && file.isDirectory()) {
                Path dyPath = Paths.get(file.getPath(), fileName + ProjectConstants.SUFFIX_UNIT_INFO);
                SceneUnitMetadata sceneUnitMetadata = FileUtil.readJsonToBean(dyPath, SceneUnitMetadata.class);
                sceneUnitMetadata.setSource(Optional.ofNullable(sceneUnitMetadata.getSource()).orElse(new SceneUnitMetadata.Source()));
                sceneUnitMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
                FileUtil.writeString(sceneUnitMetadata, dyPath);
                File[] dyFiles = FileUtil.ls(dyPath.getParent());
                for (File dy : dyFiles) {
                    String dyName = dy.getName();
                    if (dyName.startsWith(ProjectConstants.PAGE_FLOW_CODE_PREFIX_PL) && dy.isFile()) {
                        Path pagePath = Paths.get(dy.getPath());
                        PageMetadata pageMetadata = FileUtil.readJsonToBean(pagePath, PageMetadata.class);
                        pageMetadata.setSource(Optional.ofNullable(pageMetadata.getSource()).orElse(new PageMetadata.Source()));
                        pageMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
                        FileUtil.writeString(pageMetadata, pagePath);
                    } else if (dyName.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG) && dy.isFile()) {
                        Path plPath = Paths.get(dy.getPath());
                        PageFlowMetadata pageFlowMetadata = FileUtil.readJsonToBean(plPath, PageFlowMetadata.class);
                        pageFlowMetadata.setSource(Optional.ofNullable(pageFlowMetadata.getSource()).orElse(new PageFlowMetadata.Source()));
                        pageFlowMetadata.getSource().setOriginal(OriginalEnums.base_source.name());
                        FileUtil.writeString(pageFlowMetadata, plPath);
                    }
                }
            }
        }

    }

    private void updSubObjectData(String projectName, Map<String, FlowDataMetadata> flowDataMetadataMap) {
        if (CollUtil.isEmpty(flowDataMetadataMap)) {
            return;
        }
        String biz = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
        for (String key : flowDataMetadataMap.keySet()) {
            FlowDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
            if (key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                //更改场景
                Path subScene = Paths.get(biz, key, key + ProjectConstants.SUFFIX_SCEN_INFO);
                SceneMetadata subSceneMetadata = FileUtil.readJsonToBean(subScene, SceneMetadata.class);
                subSceneMetadata.getSource().setObjectData(flowDataMetadata);
                subSceneMetadata.getReference().setObjectData(subSceneMetadata.source.getObjectData());
                FileUtil.writeString(subSceneMetadata, subScene);
            } else if (key.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
                //更改场景单元
                String pc = OmlUtil.findBelong(rootPath, projectName, key);
                File unit = Paths.get(biz, pc, key, key + ProjectConstants.SUFFIX_UNIT_INFO).toFile();
                String text = FileUtil.readString(unit, CharsetUtil.CHARSET_UTF_8);
                SceneUnitMetadata unitMetadata = com.alibaba.fastjson.JSON.parseObject(text, SceneUnitMetadata.class);
                SceneUnitMetadata.Reference reference = unitMetadata.getReference();
                reference.setObjectData(flowDataMetadata);
                FileUtil.writeString(com.alibaba.fastjson.JSON.toJSONString(unitMetadata), unit, CharsetUtil.CHARSET_UTF_8);
            }
        }
    }

    private void addDasService(String projectName, SceneMetadata.Source source) {
        String gatewayUrl = globalProperties.getGateway().getUrl();
        Optional.ofNullable(source.getObjectData().getService()).get().forEach(service -> {
            String code = service.getCode();
            Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, code + ProjectConstants.SUFFIX_SERVICE_INFO);
            ServiceMetadata serviceMetadata = FileUtil.readJsonToBean(path, ServiceMetadata.class);
            String httpAddr = gatewayUrl + "/" + projectName + "/" + DYNAMIC + "/" + code;
            Map<String, String> params = new HashMap<>();
            params.put(DESCIP, serviceMetadata.getMeta().getName());
            HttpUtil.post(httpAddr, JSON.toJSONString(params));
        });
    }

    private void sendTask(String projectName, SceneMetadata.Source source) {
        List<FlowDataMetadata.Service> services = Optional.ofNullable(source.getObjectData().getService()).orElse(new ArrayList<>());
        List<TaskDto> taskDtos = new ArrayList<>();
        for (FlowDataMetadata.Service service : services) {
            TaskDto taskDto = new TaskDto();
            taskDto.setId(service.getCode());
            taskDto.setTitle(service.getCode());
            taskDto.setDescription(service.getType());
            taskDto.setProjectName(projectName);
            taskDtos.add(taskDto);
        }
        taskService.addTask(taskDtos);
    }

    /**
     * 物质编码更改后,同步更新oml文件和其关联文件
     */
    public void updRelevance(String projectName, String oldCode, String newCode, String belong) {
        if (!newCode.equals(oldCode)) {
            String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, oldCode, oldCode + ProjectConstants.SUFFIX_SCEN_INFO).toString();
            //更新oml文件和其关联文件
            updReference(projectName, oldCode, newCode, belong);
            //修改场景的文件名字和文件夹名字
            File file = new File(path);
            FileUtil.rename(file, newCode + ProjectConstants.SUFFIX_SCEN_INFO, false);
            File parent = file.getParentFile();
            FileUtil.rename(parent, newCode, false);
            //物质编码更改后,修改父级source里面的flow和flowData的里面的物质编码引用关系
            updParentScene(projectName, oldCode, newCode);
        }
    }

    /**
     * 物质编码更改后,修改父级source里面的flow和flowData的里面的物质编码引用关系
     */
    private void updParentScene(String projectName, String oldCode, String newCode) {
        String belong = OmlUtil.findBelong(rootPath, projectName, newCode);
        if (belong.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            File parentScene = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, belong, belong + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(parentScene, CharsetUtil.CHARSET_UTF_8);
            text = text.replace(oldCode, newCode);
            FileUtil.writeString(text, parentScene, CharsetUtil.CHARSET_UTF_8);
        }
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
                // 删权限组
                iamApi.delPermissionGroup(projectName, key);
            } else if (key.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG)) {
                // 删权限
                iamApi.delPermissions(key);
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
        SceneMetadata.Source source = Optional.ofNullable(sceneMetadata.getSource()).orElse(new SceneMetadata.Source());
        sceneDto.setFlow(source.getFlow());
        sceneDto.setBizFlow(source.getBizFlow());
        sceneDto.setArguments(source.getArguments());
        sceneDto.setPreScene(source.getPreScene());
        sceneDto.setAssociateDomain(source.getAssociateDomain());
        sceneDto.setMainBizDomain(source.getMainBizDomain());
        sceneDto.setMainBizObject(source.getMainBizObject());
        sceneDto.setOriginal(Optional.ofNullable(source.getOriginal()).orElse(OriginalEnums.create.name()));
        sceneDto.setFlowData(TransformUtil.flowDataTransformMetadataToDto(rootPath, projectName, source.getFlowData()));
        return Restful.builder().msg("读取场景内容成功").data(sceneDto).build();
    }

    /**
     * 更新oml文件和其关联文件
     *
     * @param projectName
     * @param oldCode
     * @param newCode
     * @return
     */
    private void updReference(String projectName, String oldCode, String newCode, String belong) {
        List<String> keys = OmlUtil.updCode(rootPath, projectName, oldCode, newCode, belong);
        String biz = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
        for (String key : keys) {
            File f1 = null;
            if (key.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                f1 = Paths.get(biz, key, key + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            } else if (key.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
                f1 = Paths.get(biz, oldCode, key, key + ProjectConstants.SUFFIX_UNIT_INFO).toFile();
            }
            if (f1 != null && f1.exists() && f1.isFile()) {
                String sceneText = FileUtil.readString(f1, CharsetUtil.CHARSET_UTF_8);
                SceneMetadata sm = JSON.parseObject(sceneText, SceneMetadata.class);
                sm.getReference().setBelong(newCode);
                FileUtil.writeString(JSON.toJSONString(sm), f1, CharsetUtil.CHARSET_UTF_8);
            }
        }
    }

    /**
     * 加载source数据
     *
     * @return
     */
    private SceneMetadata.Source loadSource(String projectName, String code, String parentCode) {
        SceneMetadata.Source source = new SceneMetadata.Source();
        if (StrUtil.isNotEmpty(parentCode) && parentCode.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            //如果新建的是子场景,则将选中的节点数据信息带入子场景
            Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, parentCode, parentCode + ProjectConstants.SUFFIX_SCEN_INFO);
            SceneMetadata smd = FileUtil.readJsonToBean(path, SceneMetadata.class);
            FlowDataMetadata flowDataMetadata = Optional.ofNullable(smd.getSource().getFlowData()).map(stringFlowDataMetadataMap -> {
                return stringFlowDataMetadataMap.getOrDefault(code, new FlowDataMetadata());
            }).orElse(new FlowDataMetadata());
            source.setObjectData(flowDataMetadata);
        }
        source.setOriginal(OriginalEnums.create.name());
        return source;
    }

    private void updIamPermissionGroupCode(String projectName, String code, String newCode) {
        iamApi.updPermissionGroupCode(projectName, code, newCode);
    }

    private void addIamPermissionGroup(String projectName, String sceneCode, String sceneName) {
        PermissionGroupDto permissionGroupDto = new PermissionGroupDto();
        permissionGroupDto.setCode(projectName);
        PermissionGroupDto.PermissionGroup permissionGroup = new PermissionGroupDto.PermissionGroup();
        permissionGroup.setCode(sceneCode);
        if (CharSequenceUtil.isEmpty(sceneName)) {
            sceneName = sceneCode;
        }
        permissionGroup.setName(sceneName);
        permissionGroupDto.setPermissionGroup(permissionGroup);
        iamApi.addPermissionGroups(permissionGroupDto);
    }
}
