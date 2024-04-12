package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageFlowDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.service.PageFlowService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.*;

@Service
public class PageFlowServiceImpl implements PageFlowService {

    private final String rootPath;

    private final CompileStrategy<PageFlowMetadata> compileStrategy;

    public PageFlowServiceImpl(String rootPath, @Qualifier(ProjectConstants.SUFFIX_PFLO_INFO) CompileStrategy<PageFlowMetadata> compileStrategy) {
        this.compileStrategy = compileStrategy;
        this.rootPath = rootPath;
    }

    @Override
    public Restful get(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageFlowMetadata pageFlowMetadata = JSON.parseObject(text, PageFlowMetadata.class);
        PageFlowDto.PageFlowContentDto pageFlowDto = BeanUtil.copyProperties(pageFlowMetadata.getSource(), PageFlowDto.PageFlowContentDto.class);
        pageFlowDto.setOriginal(Optional.ofNullable(pageFlowMetadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
        return Restful.builder().msg("页面逻辑流[" + code + "]查询成功").data(pageFlowDto).build();
    }

    @Override
    public Restful create(AddDto addDto) {
        String projectName = addDto.getProjectName();
        String code = addDto.getCode();
        String name = addDto.getName();
        //创建场景文件夹和文件
        OmlMetadata.Reference ref = OmlUtil.get(rootPath, projectName, addDto.getParentCode());
        File file = ProjectUtil.createFile(rootPath, projectName, ref.getBelong(), addDto.getParentCode(), code + ProjectConstants.SUFFIX_PFLO_INFO);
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
        pl.setSource(new PageFlowMetadata.Source());
        pl.getSource().setOriginal(OriginalEnums.create.name());
        FileUtil.writeString(JSON.toJSONString(pl), file, CharsetUtil.CHARSET_UTF_8);
        //写入.oml文件
        OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());
        return Restful.builder().msg("页面逻辑流新建[" + name + "]成功").build();
    }

    @Override
    public Restful save(PageFlowDto pageFlowDto) {
        String projectName = pageFlowDto.getProjectName();
        String code = pageFlowDto.getCode();
        PageFlowDto.PageFlowContentDto pageFlowContentDto = pageFlowDto.getPageFlowDto();
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        PageFlowMetadata pageFlowMetadata = JSON.parseObject(text, PageFlowMetadata.class);
        PageFlowMetadata.Source source = BeanUtil.copyProperties(pageFlowContentDto, PageFlowMetadata.Source.class);
        pageFlowMetadata.setSource(source);
        //解析逻辑流构件关系
        PageFlowMetadata pfm = compileStrategy.analyzeCompMetadata(JSON.toJSONString(source));
        List<PageFlowCompMetadata> pageFlowCompMetadataList = pfm.getComponent();
        pageFlowMetadata.setComponent(pageFlowCompMetadataList);
        //将关系映射文件写入写入oml文件
        Set<String> service = new HashSet<>();
        for (PageFlowCompMetadata pfcm : pageFlowCompMetadataList) {
            service.addAll(Optional.ofNullable(pfcm.getReference().getService()).orElse(new ArrayList<>()));
        }
        List<String> pageFlows = pageFlowContentDto.getPageFlows();
        Set<String> plSet = new HashSet<>();
        if (CollUtil.isNotEmpty(pageFlows)) {
            plSet.addAll(pageFlows);
        }
        OmlUtil.updReferenceByPageAndPageFlow(rootPath, projectName, code, plSet, service);
        FileUtil.writeString(JSON.toJSONString(pageFlowMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("页面逻辑流[" + code + "]保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        OmlMetadata metadata = OmlUtil.readOml(rootPath, projectName);
        String sceneUnitCode = metadata.getReference().get(code).getBelong();
        String sceneCode = metadata.getReference().get(sceneUnitCode).getBelong();
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, sceneUnitCode, code + ProjectConstants.SUFFIX_PFLO_INFO).toFile();
        //删文件
        FileUtil.del(file);
        //删除.oml文件内容
        OmlUtil.delete(rootPath, projectName, code);
        //逻辑流被删除了,需要将页面里面的引用关系也删除
        delPageComponent(file, code);
        return Restful.builder().msg("页面逻辑流[" + code + "]删除成功").build();
    }

    /**
     * 删除逻辑流后,需要删除页面上对逻辑流的引用关系
     */
    private void delPageComponent(File file, String code) {
        File[] files = FileUtil.ls(file.getParent());
        for (File f : files) {
            String fileName = f.getName();
            if (fileName.startsWith(ProjectConstants.PAGE_CODE_PREFIX_PG) && fileName.endsWith(ProjectConstants.SUFFIX_PAGE_INFO)) {
                PageMetadata pageMetadata = FileUtil.readJsonToBean(f, PageMetadata.class);
                List<PageCompMetadata> pageCompMetadata = pageMetadata.getComponent();
                for (PageCompMetadata comp : pageCompMetadata) {
                    PageCompMetadata.Reference pcr = comp.getReference();
                    List<String> flow = Optional.ofNullable(pcr.getPageFlow()).orElse(new ArrayList<>());
                    flow.remove(code);
                }
            }
        }
    }
}

