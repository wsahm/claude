package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageSaveDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.PageService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@Service
public class PageServiceImpl implements PageService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public PageServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful get(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
        PageDto page = BeanUtil.copyProperties(pageMetadata.getSource(), PageDto.class);
        return Restful.builder().msg("页面[" + code + "]读取成功").data(page).build();
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String code = addDto.getCode();
        String name = addDto.getName();
        //创建场景文件夹和文件
        OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, addDto.getParentCode());
        File file = createPage(projectName, ref.getBelong(), addDto.getParentCode(), code);
        //将场景信息文件写入到.page.info文件内
        BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
        long dateTime = DateUtil.current();
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        PageMetadata.Reference reference = new PageMetadata.Reference();
        reference.setBelong(addDto.getParentCode());
        PageMetadata pageMetadata = new PageMetadata();
        pageMetadata.setMeta(meta);
        pageMetadata.setReference(reference);
        pageMetadata.setSource(new PageMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("页面新建[" + name + "]成功").build();
    }

    @Override
    public Restful save(PageSaveDto pageSaveDto) {
        String projectName = pageSaveDto.getProjectName();
        String code = pageSaveDto.getCode();
        PageDto pageDto = pageSaveDto.getPageDto();
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageMetadata pageMetadata = JSON.parseObject(text, PageMetadata.class);
        PageMetadata.Source source = BeanUtil.copyProperties(pageDto, PageMetadata.Source.class);
        pageMetadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(pageMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("页面[" + code + "]保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlMetadata.Reference reference = OmlUtil.delete(rootPath, projectName, code);
        return Restful.builder().msg("页面[" + reference.getName() + "]删除成功").build();
    }

    private File createPage(String projectName, String sceneCode, String sceneUnitCode, String pageCode) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneUnitCode, pageCode + ProjectConstants.SUFFIX_PAGE_INFO).toFile();
        FileUtil.mkParentDirs(file);
        try {
            file.createNewFile();
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
