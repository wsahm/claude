package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.OmlService;
import com.sunsheen.mom.generate.service.PageFlowService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@Service
public class PageFlowServiceImpl implements PageFlowService {

    private final GlobalProperties globalProperties;

    private final OmlService omlService;

    private final String rootPath;

    public PageFlowServiceImpl(GlobalProperties globalProperties, OmlService omlService) {
        this.globalProperties = globalProperties;
        this.omlService = omlService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful get(String projectName, String code) {
        return null;
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String code = addDto.getCode();
        String name = addDto.getName();
        //创建场景文件夹和文件
        OmlMetadata.Reference ref = omlService.get(projectName, addDto.getParentCode());
        File file = createPageFlow(projectName, ref.getBelong(), addDto.getParentCode(), code);
        //将场景信息文件写入到.page.info文件内
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        BaseMetadata.Reference reference = new BaseMetadata.Reference();
        reference.setBelong(addDto.getParentCode());
        PageFlowMetadata pl = new PageFlowMetadata();
        pl.setMeta(meta);
        pl.setReference(reference);
        pl.setSource(new BaseMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(pl), file, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        omlService.add(projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("页面逻辑流新建[" + name + "]成功").build();
    }

    @Override
    public Restful save(AddDto addDto) {
        return null;
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata metadata = omlService.readOml(rootPath, projectName);
        String sceneunitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneunitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneunitCode, code + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlMetadata.Reference reference = omlService.delete(projectName, code);
        return Restful.builder().msg("页面逻辑流[" + reference.getName() + "]删除成功").build();
    }

    private File createPageFlow(String projectName, String sceneCode, String sceneUnitCode, String pageFlowCode) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneUnitCode, pageFlowCode + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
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
