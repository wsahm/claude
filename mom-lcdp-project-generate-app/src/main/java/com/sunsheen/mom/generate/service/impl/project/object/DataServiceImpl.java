package com.sunsheen.mom.generate.service.impl.project.object;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.metadata.object.DataModelJsonMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataDto;
import com.sunsheen.mom.generate.pojo.vo.reference.ObjectReferenceVo;
import com.sunsheen.mom.generate.service.DataService;
import com.sunsheen.mom.generate.utils.ObjectDataUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;

@Service
public class DataServiceImpl implements DataService {

    private final String rootPath;

    public DataServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH)String rootPath) {
        this.rootPath = rootPath;
    }

    @Override
    public Restful getAll(String projectName, String parentCode) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        List<String> codes = new ArrayList<>();
        List<String> roles = new ArrayList<>();
        if (parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            String sceneCode = OmlUtil.findBelong(frontWork, frontName, parentCode);

            File file = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, sceneCode, sceneCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource).map(SceneMetadata.Source::getFlowData).map(stringFlowDataMap -> {
                return stringFlowDataMap.getOrDefault(parentCode, new ObjectDataMetadata()).getData();
            }).orElse(new ArrayList<>());
        } else if (parentCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            File file = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, parentCode, parentCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource).map(SceneMetadata.Source::getObjectData).map(stringFlowDataMap -> {
                return stringFlowDataMap.getData();
            }).orElse(new ArrayList<>());
        }
        codes.addAll(roles);

        List<DataDto.DataContent> dataDtos = new ArrayList<>();
        for (String code : codes) {
            File file1 = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, code + Constants.SUFFIX_DATA_INFO).toFile();
            String text1 = FileUtil.readString(file1, CharsetUtil.CHARSET_UTF_8);
            DataModelJsonMetadata dataMetadata = JSON.parseObject(text1, DataModelJsonMetadata.class);
            BaseMetadata.Meta meta = dataMetadata.getMeta();
            DataDto.DataContent dataDto = BeanUtil.copyProperties(meta, DataDto.DataContent.class);
            DataModelJsonMetadata.Source source = dataMetadata.getSource();
            List<DataDto.Attribute> attributes = JSON.parseArray(source.getContent(), DataDto.Attribute.class);
            dataDto.setAttributes(attributes);
            dataDtos.add(dataDto);
        }
        return Restful.builder().msg("获取全部数据对象信息成功").data(dataDtos).build();
    }

    @Override
    public Restful create(DataDto dataSaveDto) {
        String projectName = dataSaveDto.getProjectName();
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        DataDto.DataContent dataDto = dataSaveDto.getData();
        String code = dataDto.getCode();
        String parentCode = dataSaveDto.getParentCode();
        String fileName = code + Constants.SUFFIX_DATA_INFO;
        File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, fileName).toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据对象已存在[根据物质编码检测],无法新增").build();
        }

        long dateTime = DateUtil.current();
        //组装meta
        DataModelJsonMetadata.Meta meta = BeanUtil.copyProperties(dataDto, DataModelJsonMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        //组装source
        DataModelJsonMetadata.Source source = new DataModelJsonMetadata.Source();
        source.setContent(JSON.toJSONString(dataDto.getAttributes()));
        DataModelJsonMetadata dataMetadata = new DataModelJsonMetadata();
        dataMetadata.setModelVersion("1.0");
        dataMetadata.setMeta(meta);
        dataMetadata.setReference(new BaseMetadata.Reference());
        dataMetadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(dataMetadata), file, CharsetUtil.CHARSET_UTF_8);
        //更新场景对于数据对象的引用关系
        ObjectDataUtil.addSceneObject(frontWork, frontName, CollUtil.newArrayList(code), null, parentCode, null);
        return Restful.builder().msg("新建数据对象成功").build();
    }

    @Override
    public Restful update(DataDto dataSaveDto) {
        if (dataSaveDto.getData() == null) {
            return Restful.error("数据对象信息不能为空");
        }
        DataDto.DataContent data = dataSaveDto.getData();
        if (StrUtil.isBlank(data.getName())) {
            return Restful.error("数据对象名称不能为空");
        }
        if (data.getName().length() > 200) {
            return Restful.error("数据对象名称不能大于200个字符");
        }
        if (StrUtil.isNotBlank(data.getDescribe()) && data.getDescribe().length() > 1000) {
            return Restful.error("数据对象描述不能大于1000个字符");
        }
        if (Objects.nonNull(data.getAttributes())) {
            for (DataDto.Attribute attribute : data.getAttributes()) {
                if (StrUtil.isBlank(attribute.getName()) && StrUtil.isBlank(attribute.getType())
                        && StrUtil.isBlank(attribute.getDescription())) {
                    continue;
                }
                if (StrUtil.isBlank(attribute.getName())) {
                    return Restful.error("数据对象属性字段名称不能为空");
                }
                if (StrUtil.isBlank(attribute.getType())) {
                    return Restful.error("数据对象属性字段类型不能为空");
                }
            }
        }
        String projectName = dataSaveDto.getProjectName();
        String oldCode = dataSaveDto.getCode();
        String fileName = oldCode + Constants.SUFFIX_DATA_INFO;
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File oldFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据对象不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        DataModelJsonMetadata dataMetadata = JSON.parseObject(text, DataModelJsonMetadata.class);
        dataMetadata.getMeta().setName(dataSaveDto.getData().getName());
        dataMetadata.getMeta().setDescribe(dataSaveDto.getData().getDescribe());
        dataMetadata.getMeta().setUpdateTime(DateUtil.current());
        dataMetadata.getSource().setContent(JSON.toJSONString(dataSaveDto.getData().getAttributes()));
        FileUtil.writeString(JSON.toJSONString(dataMetadata), oldFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("修改数据对象成功").build();
    }

    @Override
    public Restful<List<ObjectReferenceVo>> findReference(String projectName, String code) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER);
        List<ObjectReferenceVo> objectReferenceVos = ObjectDataUtil.findReference(path, code);
        return Restful.ok("检索引用关系成功", objectReferenceVos);
    }

    @Override
    public Restful delete(String projectName, String code, List<String> reference) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File dataFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER,
                Constants.MODEL_DIR, code + Constants.SUFFIX_DATA_INFO).toFile();
        if (dataFile.exists()) {
            //删除文件
            FileUtil.del(dataFile);
        }
        //剔除此文件所关联的
        if (CollUtil.isNotEmpty(reference)) {
            ObjectDataUtil.delObjectDataByReference(frontWork, frontName, code, reference);
        }
        return Restful.builder().msg("数据对象删除成功").build();
    }
}
