package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.SceneUnitException;
import com.sunsheen.mom.common.exception.UploadException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.common.utils.FileUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.ResourceUploadDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.ReferenceVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SceneUnitService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class SceneUnitServiceImpl implements SceneUnitService {

    private final static String DESCIP = "descip";

    private final static String DYNAMIC = "dynamic";

    private final GlobalProperties globalProperties;

    private final TaskService taskService;

    private final String rootPath;

    private final IamApi iamApi;

    private final BaseSourceApi baseSourceApi;

    public SceneUnitServiceImpl(GlobalProperties globalProperties, TaskService taskService, IamApi iamApi, BaseSourceApi baseSourceApi) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.iamApi = iamApi;
        this.baseSourceApi = baseSourceApi;
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String name = addDto.getName();
        String code = addDto.getCode();
        // 新建场景单元的文件和文件夹
        File file = ProjectUtil.createFile(rootPath, projectName, addDto.getParentCode(), code, code + Constants.SUFFIX_UNIT_INFO);
        // 将信息写入场景单元文件
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        SceneUnitMetadata.Reference reference = new SceneUnitMetadata.Reference();
        reference.setBelong(addDto.getParentCode());
        SceneUnitMetadata sn = new SceneUnitMetadata();
        sn.setMeta(meta);
        sn.setReference(reference);
        sn.setSource(new SceneUnitMetadata.Source());
        sn.getSource().setOriginal(OriginalEnums.create.name());
        FileUtil.writeString(JSON.toJSONString(sn), file, CharsetUtil.CHARSET_UTF_8);
        // 写入.oml文件
        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("场景单元[" + name + "]新建成功").data(addDto).build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, code);
        String sceneCode = ref.getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, code).toFile();
        // 删文件
        FileUtil.del(file);
        // 删除.oml文件内容
        List<String> codeList = OmlUtil.delete(rootPath, projectName, code);
        // 删除IAM中权限
        deleteIamPermission(projectName, codeList);
        return Restful.builder().msg("场景单元[" + code + "]删除成功").build();
    }

    @Override
    public Restful save(SceneUnitDto sceneUnitDto) {
        String projectName = sceneUnitDto.getProjectName();
        String code = sceneUnitDto.getCode();
        SceneUnitDto.SceneUnitContent sceneUnit = sceneUnitDto.getSceneUnit();
        String parentCode = OmlUtil.findBelong(rootPath, projectName, code);
        String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, parentCode, code, code + Constants.SUFFIX_UNIT_INFO).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        try {
            SceneUnitMetadata unit = JSON.parseObject(text, SceneUnitMetadata.class);
            // 组装source
            SceneUnitMetadata.Source source = unit.getSource();
            source.setFlow(TransformUtil.transformFlowDtoToMetadata(sceneUnit.getFlow()));
            source.setFlowData(ObjectDataUtil.transformFlowDataDtoToMetadata(sceneUnit.getFlowData()));
            source.setMainBizObject(sceneUnit.getMainBizObject());
            // 修改子集数据
            updSubObjectData(projectName, source.getFlowData());
            // 从source中读取出来解析完放入ref
            SceneUnitMetadata.Reference reference = unit.getReference();
            if (source.getMainBizObject() != null) {
                reference.setMainBizObject(source.getMainBizObject().getOrDefault("code", "").toString());
            }
            // 修改元数据
            BaseMetadata.Meta meta = unit.getMeta();
            meta.setName(sceneUnit.getName());
            meta.setDescribe(sceneUnit.getDescribe());
            FileUtil.writeString(JSON.toJSONString(unit), path, CharsetUtil.CHARSET_UTF_8);
            notificationService(projectName, unit.getSource());
            return Restful.builder().msg("场景保存成功").build();
        } catch (RuntimeException e) {
            // 直接将未修改前的数据重新写入文件
            FileUtil.writeString(text, path, CharsetUtil.CHARSET_UTF_8);
            e.printStackTrace();
            throw new SceneUnitException(e.getMessage(), e.fillInStackTrace());
        }
    }

    //通知服务
    private void notificationService(String projectName, SceneUnitMetadata.Source source) {
        // 通知任务面板
        sendTask(projectName, source);
        // 天假HKDAS虚服务
        addDasService(projectName, source);
    }


    @Override
    public Restful get(String projectName, String code) {
        String belong = OmlUtil.findBelong(rootPath, projectName, code);
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, belong, code, code + Constants.SUFFIX_UNIT_INFO).toFile();
        if (!file.exists()) {
            return Restful.builder().msg("[" + code + "]此场景单元不存在").data(code).build();
        }
        SceneUnitMetadata unitMetadata = FileUtil.readJsonToBean(file, SceneUnitMetadata.class);
        SceneUnitDto.SceneUnitContent unitDto = BeanUtil.copyProperties(unitMetadata.getMeta(), SceneUnitDto.SceneUnitContent.class);
        SceneUnitMetadata.Source source = unitMetadata.getSource();
        unitDto.setFlow(TransformUtil.transformFlowMetadataToDto(source.getFlow()));
        unitDto.setMainBizObject(source.getMainBizObject());
        unitDto.setOriginal(Optional.ofNullable(source.getOriginal()).orElse(OriginalEnums.create.name()));
        unitDto.setFlowData(ObjectDataUtil.transformFlowDataMetadataToDto(rootPath, projectName, source.getFlowData()));

        Path scene = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, belong, belong + Constants.SUFFIX_SCEN_INFO);
        SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
        ObjectDataMetadata flowDataMetadata = Optional.ofNullable(sceneMetadata.getSource().getFlowData().get(code)).orElse(new ObjectDataMetadata());
        unitDto.setObjectData(ObjectDataUtil.transformObjectDataMetadataToDto(rootPath, projectName, flowDataMetadata));
        return Restful.builder().msg("读取场景单元内容成功").data(unitDto).build();
    }

    @Override
    public Restful getRef(String projectName, String code) {
        ReferenceVo referenceVo = new ReferenceVo();
        OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
        for (String key : referenceMap.keySet()) {
            OmlMetadata.Reference reference = referenceMap.get(key);
            String belong = reference.getBelong();
            if (code.equals(belong)) {
                if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                    ReferenceVo.View view = new ReferenceVo.View(reference.getCode(), reference.getName(), reference.getOriginal());
                    view.setPageFlow(reference.getPageFlow());
                    referenceVo.getPage().add(view);
                } else if (key.startsWith(Constants.PAGE_FLOW_CODE_PREFIX_PL)) {
                    ReferenceVo.View view = new ReferenceVo.View(reference.getCode(), reference.getName(), reference.getOriginal());
                    view.setPageFlow(reference.getPageFlow());
                    referenceVo.getPageFlow().add(view);
                }
            }
        }
        return Restful.builder().msg("获取关系数据成功").data(referenceVo).build();
    }

    @Override
    public Restful rename(String projectName, String code, String name) {
        String belong = OmlUtil.findBelong(rootPath, projectName, code);
        Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, belong, code, code + Constants.SUFFIX_UNIT_INFO);
        //更改名字
        ProjectUtil.rename(rootPath, projectName, code, path, name);
        //修改父级:场景内的bizFlow数据
        ProjectUtil.updSceneBizFlow(rootPath, projectName, belong, code, name);
        return Restful.builder().msg("场景单元重命名成功[" + code + "]").build();
    }

    @Override
    public Restful<File> zipHpk(String filename, List<String> codes) {
        String projectName = filename.substring(0, filename.indexOf("."));
        String path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
        Path tmpDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
        Map<String, DomainMetadata> domainResult = new HashMap<>();
        for (String code : codes) {
            String sceneCode = OmlUtil.readOmlReferenceByCode(omlMetadata, code).getBelong();
            String domainCode = OmlUtil.readOmlReferenceByCode(omlMetadata, sceneCode).getBelong();
            // 处理域信息
            Map<String, DomainMetadata> domainMetadataMap = DomainUtil.findDomain(rootPath, projectName, domainCode, null, null);
            domainResult.putAll(domainMetadataMap);
            // 处理对象信息
            Path scene = Paths.get(path, sceneCode, sceneCode + Constants.SUFFIX_SCEN_INFO);
            SceneMetadata sceneMetadata = FileUtil.readJsonToBean(scene, SceneMetadata.class);
            SceneMetadata.Source source = sceneMetadata.getSource();
            TmpUtil.copyObjectToTmp(rootPath, projectName, source.getFlowData().get(code));
            Path path1 = Paths.get(path, sceneCode, code);
            FileUtil.copy(path1, tmpDir);
        }
        File f1 = Paths.get(tmpDir.toString(), Constants.DOMAIN_FILENAME).toFile();
        FileUtil.writeString(JSON.toJSONString(domainResult), f1, CharsetUtil.CHARSET_UTF_8);
        File zipFile = ZipUtil.zip(tmpDir.toFile());
        // 清空tmp目录
        TmpUtil.cleanTmp(rootPath, projectName);
        return Restful.<File>builder().msg("场景单元打包成功").data(zipFile).build();
    }


    /**
     * @param codeList
     */
    private void deleteIamPermission(String projectName, List<String> codeList) {
        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        if (CollUtil.isEmpty(codeList)) {
            return;
        }
        for (String code : codeList) {
            if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                iamApi.delPermission(iamUri, code);
            }
        }

    }

    private void updSubObjectData(String projectName, Map<String, ObjectDataMetadata> flowDataMetadataMap) {
        if (CollUtil.isEmpty(flowDataMetadataMap)) {
            return;
        }
        String biz = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
        for (String key : flowDataMetadataMap.keySet()) {
            ObjectDataMetadata flowDataMetadata = flowDataMetadataMap.get(key);
            if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                // 更改场景单元
                String unit = OmlUtil.findBelong(rootPath, projectName, key);
                String scene = OmlUtil.findBelong(rootPath, projectName, unit);
                File page = Paths.get(biz, scene, unit, key + Constants.SUFFIX_PAGE_INFO).toFile();
                String text = FileUtil.readString(page, CharsetUtil.CHARSET_UTF_8);
                PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
                PageMetadata.Reference reference = pageMetadata.getReference();
                reference.setObjectData(flowDataMetadata);
                FileUtil.writeString(JSON.toJSONString(pageMetadata), page, CharsetUtil.CHARSET_UTF_8);
            }
        }
    }

    private void addDasService(String projectName, SceneUnitMetadata.Source source) {
        String gatewayUrl = globalProperties.getGateway().getUrl();
        Optional.ofNullable(source.getFlowData()).get().forEach((s, flowDataMetadata) -> {
            flowDataMetadata.getService().forEach(service -> {
                String code = service.getCode();
                Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.OBJECT_DIR, code + Constants.SUFFIX_SERVICE_INFO);
                ServiceMetadata serviceMetadata = FileUtil.readJsonToBean(path, ServiceMetadata.class);
                String httpAddr = gatewayUrl + "/" + projectName + "/" + DYNAMIC + "/" + code;
                Map<String, String> params = new HashMap<>();
                params.put(DESCIP, serviceMetadata.getMeta().getName());
                HttpUtil.post(httpAddr, JSON.toJSONString(params));
            });
        });
    }

    private void sendTask(String projectName, SceneUnitMetadata.Source source) {
        List<ObjectDataMetadata.Service> services = Optional.ofNullable(source.getFlowData()).map(stringFlowDataMetadataMap -> {
            List<ObjectDataMetadata.Service> s1 = new ArrayList<>();
            for (ObjectDataMetadata flowDataMetadata : stringFlowDataMetadataMap.values()) {
                s1.addAll(flowDataMetadata.getService());
            }
            return s1;
        }).orElse(new ArrayList<>());

        List<TaskDto> taskDtos = new ArrayList<>();
        for (ObjectDataMetadata.Service service : services) {
            TaskDto taskDto = new TaskDto();
            taskDto.setId(service.getCode());
            taskDto.setTitle(service.getCode());
            taskDto.setDescription(service.getType());
            taskDto.setProjectName(projectName);
            taskDtos.add(taskDto);
        }
        taskService.addTask(taskDtos);
    }

    @Override
    public Restful<List<SceneMetadata>> findAll() {
        List<SceneMetadata> data = Objects.requireNonNull(baseSourceApi.findAllSceneUnit().getBody()).getData();
        return Restful.<List<SceneMetadata>>builder().msg("获取成功！").data(data).build();
    }

    @Override
    public Restful<?> saveToBaseSource(String filename, List<String> split) {
        File zip = zipHpk(filename, split).getData();
        ResourceUploadDto resourceUploadDto = new ResourceUploadDto();
        resourceUploadDto.setType("sceneUnit");
        resourceUploadDto.setFile(zip);
        resourceUploadDto.setName(filename);
        ResponseEntity<Restful> baseSourceResponseResponse = baseSourceApi.uploadResource(resourceUploadDto);
        Restful baseSourceResponse = baseSourceResponseResponse.getBody();
        if (baseSourceResponse.getCode() == Restful.CODE_OK) {
            return Restful.builder().msg("上传成功").build();
        } else {
            throw new UploadException("上传失败,基础资源库错误;返回值信息[" + JSON.toJSONString(baseSourceResponse) + "]");
        }
    }

}
