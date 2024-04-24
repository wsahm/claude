package com.sunsheen.mom.generate.service.impl.project.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.pojo.vo.ObjectReferenceVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.RoleService;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.ObjectDataUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RoleServiceImpl implements RoleService {

    private final GlobalProperties globalProperties;


    private final String rootPath;

    public RoleServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String parentCode) {
        List<String> codes = new ArrayList<>();
        List<String> roles = new ArrayList<>();
        if (parentCode.startsWith(ProjectConstants.SCENE_UNIT_CODE_PREFIX_DY)) {
            String sceneCode = OmlUtil.findBelong(rootPath, projectName, parentCode);
            File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource).map(SceneMetadata.Source::getFlowData).map(stringFlowDataMap -> {
                return stringFlowDataMap.getOrDefault(parentCode, new FlowDataMetadata()).getRole();
            }).orElse(new ArrayList<>());
        } else if (parentCode.startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
            File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, parentCode, parentCode + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource).map(SceneMetadata.Source::getObjectData).map(stringFlowDataMap -> {
                return stringFlowDataMap.getRole();
            }).orElse(new ArrayList<>());
        }
        codes.addAll(roles);
        List<RoleDto.RoleContent> roleContents = new ArrayList<>();
        for (String code : codes) {
            File file1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, code + ProjectConstants.SUFFIX_ROLE_INFO).toFile();
            String text1 = FileUtil.readString(file1, CharsetUtil.CHARSET_UTF_8);
            RoleMetadata roleMetadata = JSON.parseObject(text1, RoleMetadata.class);
            BaseMetadata.Meta meta = roleMetadata.getMeta();
            RoleDto.RoleContent roleContent = BeanUtil.copyProperties(meta, RoleDto.RoleContent.class);
            roleContents.add(roleContent);
        }
        return Restful.builder().msg("获取全部角色信息成功").data(roleContents).build();
    }


    @Override
    public Restful create(RoleDto roleSaveDto) {
        String projectName = roleSaveDto.getProjectName();
        RoleDto.RoleContent roleContent = roleSaveDto.getRole();
        String code = roleContent.getCode();
        String parentCode = roleSaveDto.getParentCode();
        String fileName = code + ProjectConstants.SUFFIX_ROLE_INFO;
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, fileName).toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色对象已存在[根据物质编码检测],无法新增").build();
        }
        long dateTime = DateUtil.current();
        //组装meta
        RoleMetadata.Meta meta = BeanUtil.copyProperties(roleContent, RoleMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        RoleMetadata roleMetadata = new RoleMetadata();
        roleMetadata.setModelVersion("1.0");
        roleMetadata.setMeta(meta);
        roleMetadata.setReference(new BaseMetadata.Reference());
        roleMetadata.setSource(new BaseMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(roleMetadata), file, CharsetUtil.CHARSET_UTF_8);
        //更新场景对于角色对象的引用关系
        ObjectDataUtil.addSceneObject(rootPath, projectName, CollUtil.newArrayList(code), null, parentCode, null);
        return Restful.builder().msg("新建角色成功").build();
    }


    @Override
    public Restful update(RoleDto roleSaveDto) {
        String projectName = roleSaveDto.getProjectName();
        String oldCode = roleSaveDto.getCode();
        String fileName = oldCode + ProjectConstants.SUFFIX_ROLE_INFO;
        File oldFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色对象不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        RoleMetadata roleMetadata = JSON.parseObject(text, RoleMetadata.class);
        roleMetadata.getMeta().setName(roleSaveDto.getRole().getName());
        roleMetadata.getMeta().setDescribe(roleSaveDto.getRole().getDescribe());
        roleMetadata.getMeta().setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(roleMetadata), oldFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("修改角色成功").build();
    }

    @Override
    public Restful findReference(String projectName, String code) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER);
        List<ObjectReferenceVo> objectReferenceVos = ObjectDataUtil.findReference(path, code);
        return Restful.builder().msg("检索引用关系成功").data(objectReferenceVos).build();
    }

    @Override
    public Restful delete(String projectName, String code, List<String> reference) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                ProjectConstants.OBJECT_DIR, code + ProjectConstants.SUFFIX_ROLE_INFO).toFile();
        if (file.exists()) {
            //删除文件
            FileUtil.del(file);
        }
        //剔除此文件所关联的
        if (CollUtil.isNotEmpty(reference)) {
            ObjectDataUtil.delObjectDataByReference(rootPath, projectName, code, reference);
        }
        return Restful.builder().msg("数据对象删除成功").build();
    }
}
