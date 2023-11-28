package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.date.DateUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ExampleService;
import com.sunsheen.mom.generate.service.PageFlowService;
import com.sunsheen.mom.generate.service.PageService;
import com.sunsheen.mom.generate.service.impl.project.PageFlowServiceImpl;
import com.sunsheen.mom.generate.service.impl.project.PageServiceImpl;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ExampleServiceImpl implements ExampleService {

    private static final Logger logger = LoggerFactory.getLogger(ExampleServiceImpl.class);

    private final GlobalProperties globalProperties;

    private final PageService pageService;

    private final PageFlowService pageFlowService;

    private final ApplicationContext applicationContext;

    private final String examplePath;

    private final String projectName;

    private final String rootPath;

    public ExampleServiceImpl(GlobalProperties globalProperties, ApplicationContext applicationContext,
                              @Qualifier(ProjectConstants.SUFFIX_PAGE_INFO) CompileStrategy<PageMetadata> compileStrategy1,
                              @Qualifier(ProjectConstants.SUFFIX_PFLO_INFO) CompileStrategy<PageFlowMetadata> compileStrategy2) {
        this.globalProperties = globalProperties;
        examplePath = globalProperties.getExample().getRootPath();
        rootPath = globalProperties.getProject().getRootPath();
        projectName = globalProperties.getExample().getProjectName();
        this.applicationContext = applicationContext;
        this.pageFlowService = new PageFlowServiceImpl(examplePath, compileStrategy2);
        this.pageService = new PageServiceImpl(applicationContext, examplePath, compileStrategy1);
    }


    @Override
    public Restful getExampleAndView(String ip, String type, String nodeCode) {
        File example = Paths.get(rootPath, projectName).toFile();
        if (!example.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("样例工程不存在").build();
        }
        File dir = Paths.get(examplePath, ip, projectName).toFile();
        if (!dir.exists()) {
            //不存在再去创建工程
            createExample(ip);
        }
        //读取视图
        ViewStrategy viewStrategy = applicationContext.getBean(type, ViewStrategy.class);
        String ipPath = Paths.get(examplePath, ip).toString();
        ViewBaseDto viewBaseDto = viewStrategy.view(ipPath, projectName, nodeCode);
        return Restful.<ViewBaseDto>builder().msg("示例工程视图读取成功").data(viewBaseDto).build();
    }

    @Override
    public Restful createExample(String ip) {
        File dir = Paths.get(examplePath, ip, projectName).toFile();
        dir.mkdirs();
        String exName = globalProperties.getExample().getProjectName();
        Path ex = Paths.get(rootPath, exName);
        FileUtil.copyContent(ex, dir.toPath());
        //删除.git文件
        FileUtil.del(Paths.get(dir.getAbsolutePath(), ProjectConstants.PROJECT_GIT_FOLDER));
        return Restful.builder().build();
    }


    @Override
    public Restful reset(String ip) {
        File ipFile = Paths.get(examplePath, ip, globalProperties.getExample().getProjectName()).toFile();
        if (ipFile.exists()) {
            FileUtil.del(ipFile);
        }
        //重新创建
        createExample(ip);
        return Restful.builder().msg("重置成功").build();
    }

    @Override
    public Restful clearAll() {
        File ex = Paths.get(examplePath).toFile();
        if (!ex.exists() || ex.isFile()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("目录不存在").build();
        }
        FileUtil.clean(ex);
        logger.info("清空样例工程成功");
        return Restful.builder().msg("[" + DateUtil.date() + "] 清空样例工程成功").build();
    }

    @Override
    public Restful getPage(String ip, String code) {
        String ipProjectName = Paths.get(ip, projectName).toString();
        return pageService.get(ipProjectName, code);
    }

    @Override
    public Restful getPageFlow(String ip, String code) {
        String ipProjectName = Paths.get(ip, projectName).toString();
        return pageFlowService.get(ipProjectName, code);
    }

}
