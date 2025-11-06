package com.sunsheen.mom.generate.service.impl.project.object;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.pojo.vo.reference.ObjectReferenceVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.RoleService;
import com.sunsheen.mom.generate.utils.ObjectDataUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;

@Service
public class RoleServiceImpl implements RoleService {

    private final GlobalProperties globalProperties;


    private final String rootPath;

    private final BaseSourceApi baseSourceApi;

    public RoleServiceImpl(GlobalProperties globalProperties, BaseSourceApi baseSourceApi) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.baseSourceApi = baseSourceApi;
    }

    @Override
    public Restful getAll(String projectName, String parentCode) {
        List<String> codes = new ArrayList<>();
        List<String> roles = new ArrayList<>();
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        if (parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            String sceneCode = OmlUtil.findBelong(frontWork, frontName, parentCode);
            File file = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, sceneCode, sceneCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource).map(SceneMetadata.Source::getFlowData).map(stringFlowDataMap -> {
                return stringFlowDataMap.getOrDefault(parentCode, new ObjectDataMetadata()).getRole();
            }).orElse(new ArrayList<>());
        } else if (parentCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            File file = Paths.get(frontWork, frontName, ProjectConstants.FACTORY_SCENE_PARENT_FOLDER, parentCode, parentCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            roles = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource).map(SceneMetadata.Source::getObjectData).map(stringFlowDataMap -> {
                return stringFlowDataMap.getRole();
            }).orElse(new ArrayList<>());
        }
        codes.addAll(roles);
        List<RoleDto.RoleContent> roleContents = new ArrayList<>();
        for (String code : codes) {
            File file1 = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, code + Constants.SUFFIX_ROLE_INFO).toFile();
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
        String fileName = code + Constants.SUFFIX_ROLE_INFO;
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, fileName).toFile();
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
        ObjectDataUtil.addSceneObject(frontWork, frontName, CollUtil.newArrayList(code), null, parentCode, null);
        return Restful.builder().msg("新建角色成功").build();
    }


    @Override
    public Restful update(RoleDto roleSaveDto) {
        if (roleSaveDto.getRole() == null) {
            return Restful.error("角色信息不能为空");
        }
        RoleDto.RoleContent roleContent = roleSaveDto.getRole();
        if (StrUtil.isBlank(roleContent.getName())) {
            return Restful.error("角色名称不能为空");
        }
        if (roleContent.getName().length() > 200) {
            return Restful.error("角色名称不能大于200个字符");
        }
        if (StrUtil.isNotBlank(roleContent.getDescribe()) && roleContent.getDescribe().length() > 1000) {
            return Restful.error("角色描述不能大于1000个字符");
        }
        String projectName = roleSaveDto.getProjectName();
        String oldCode = roleSaveDto.getCode();
        String fileName = oldCode + Constants.SUFFIX_ROLE_INFO;
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File oldFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, fileName).toFile();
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
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER);
        List<ObjectReferenceVo> objectReferenceVos = ObjectDataUtil.findReference(path, code);
        return Restful.builder().msg("检索引用关系成功").data(objectReferenceVos).build();
    }

    @Override
    public Restful delete(String projectName, String code, List<String> reference) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER,
                Constants.MODEL_DIR, code + Constants.SUFFIX_ROLE_INFO).toFile();
        if (file.exists()) {
            //删除文件
            FileUtil.del(file);
        }
        //剔除此文件所关联的
        if (CollUtil.isNotEmpty(reference)) {
            ObjectDataUtil.delObjectDataByReference(frontWork, frontName, code, reference);
        }
        return Restful.builder().msg("数据对象删除成功").build();
    }

    @Override
    public Restful<?> listBaseSource() {
        return baseSourceApi.findAllRole();
    }
}
