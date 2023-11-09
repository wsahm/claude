package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageFlowSaveDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.PageFlowService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Map;

@Service
public class PageFlowServiceImpl implements PageFlowService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public PageFlowServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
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
        OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, addDto.getParentCode());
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
        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("页面逻辑流新建[" + name + "]成功").build();
    }

    @Override
    public Restful save(PageFlowSaveDto pageFlowSaveDto) {
        String projectName = pageFlowSaveDto.getProjectName();
        String code = pageFlowSaveDto.getCode();
        Map<String, Object> map = pageFlowSaveDto.getPageDto();

        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageFlowMetadata pageFlowMetadata = JSON.parseObject(text, PageFlowMetadata.class);
        pageFlowMetadata.getSource();
        return null;
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneUnitCode, code + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlMetadata.Reference reference = OmlUtil.delete(rootPath, projectName, code);
        return Restful.builder().msg("页面逻辑流[" + reference.getName() + "]删除成功").build();
    }

    private File createPageFlow(String projectName, String sceneCode, String sceneUnitCode, String pageFlowCode) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                sceneUnitCode, pageFlowCode + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        FileUtil.mkParentDirs(file);
        try {
            file.createNewFile();
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
