package com.sunsheen.mom.generate.service.impl.project.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataSaveDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DataService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DataServiceImpl implements DataService {


    private final GlobalProperties globalProperties;

    private final String rootPath;

    public DataServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String parentCode) {
        List<String> codes = new ArrayList<>();
        List<String> roles = new ArrayList<>();
        if (parentCode.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            String sceneCode = OmlUtil.findBelong(rootPath, projectName, parentCode);
            File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                    sceneCode, sceneCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata)
                    .map(SceneMetadata::getSource)
                    .map(SceneMetadata.Source::getFlowData)
                    .map(stringFlowDataMap -> {
                        return stringFlowDataMap.getOrDefault(parentCode, new FlowDataMetadata()).getData();
                    }).orElse(new ArrayList<>());
        } else if (parentCode.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                    parentCode, parentCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata)
                    .map(SceneMetadata::getSource)
                    .map(SceneMetadata.Source::getObjectData)
                    .map(stringFlowDataMap -> {
                        return stringFlowDataMap.getData();
                    }).orElse(new ArrayList<>());
        }
        codes.addAll(roles);

        List<DataDto> dataDtos = new ArrayList<>();
        for (String code : codes) {
            File file1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                    ProjectConstants.OBJECT_DIRECTORY, code + ProjectConstants.SUFFIX_DATA_INFO).toFile();
            String text1 = FileUtil.readString(file1, CharsetUtil.CHARSET_UTF_8);
            DataMetadata dataMetadata = JSON.parseObject(text1, DataMetadata.class);
            BaseMetadata.Meta meta = dataMetadata.getMeta();
            DataDto dataDto = BeanUtil.copyProperties(meta, DataDto.class);
            DataMetadata.Source source = dataMetadata.getSource();
            List<DataDto.Attribute> attributes = BeanUtil.copyToList(source.getAttribute(), DataDto.Attribute.class);
            dataDto.setAttributes(attributes);
            dataDtos.add(dataDto);
        }
        return Restful.builder().msg("获取全部数据对象信息成功").data(dataDtos).build();
    }

    @Override
    public Restful create(DataSaveDto dataSaveDto) {
        String projectName = dataSaveDto.getProjectName();
        DataDto dataDto = dataSaveDto.getData();
        String code = dataDto.getCode();
        String parentCode = dataSaveDto.getParentCode();
        String fileName = code + ProjectConstants.SUFFIX_DATA_INFO;
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据对象已存在[根据物质编码检测],无法新增").build();
        }

        long dateTime = DateUtil.current();
        //组装meta
        DataMetadata.Meta meta = BeanUtil.copyProperties(dataDto, DataMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        //组装source
        DataMetadata.Source source = new DataMetadata.Source();
        source.setAttribute(BeanUtil.copyToList(dataDto.getAttributes(), DataMetadata.Attribute.class));
        DataMetadata dataMetadata = new DataMetadata();
        dataMetadata.setModelVersion("1.0");
        dataMetadata.setMeta(meta);
        dataMetadata.setReference(new BaseMetadata.Reference());
        dataMetadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(dataMetadata), file, CharsetUtil.CHARSET_UTF_8);
        //更新场景对于数据对象的引用关系
        List<String> parentCodes = new ArrayList<>();
        String pc = parentCode;
        OmlMetadata omlMetadata = OmlUtil.readOml(rootPath, projectName);
        Map<String, OmlMetadata.Reference> referenceMap = omlMetadata.getReference();
        do {
            parentCodes.add(pc);
            pc = referenceMap.get(pc).getBelong();
        } while (pc.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ));
        ProjectUtil.addSceneObject(code, null, rootPath, projectName, parentCodes);
        return Restful.builder().msg("新建数据对象成功").build();
    }

    @Override
    public Restful update(DataSaveDto dataSaveDto) {
        String projectName = dataSaveDto.getProjectName();
        String oldCode = dataSaveDto.getCode();
        String fileName = oldCode + ProjectConstants.SUFFIX_DATA_INFO;
        File oldFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据对象不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        DataMetadata dataMetadata = JSON.parseObject(text, DataMetadata.class);
        dataMetadata.getMeta().setName(dataSaveDto.getData().getName());
        dataMetadata.getMeta().setDescribe(dataSaveDto.getData().getDescribe());
        dataMetadata.getMeta().setUpdateTime(DateUtil.current());
        dataMetadata.getSource().setAttribute(BeanUtil.copyToList(dataSaveDto.getData().getAttributes(), DataMetadata.Attribute.class));
        FileUtil.writeString(JSON.toJSONString(dataMetadata), oldFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("修改数据对象成功").build();
    }

}
