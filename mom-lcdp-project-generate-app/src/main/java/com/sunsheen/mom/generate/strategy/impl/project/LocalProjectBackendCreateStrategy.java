package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;

/**
 * 创建本地项目,不关联git仓库,jenkins平台
 */
@Service(ProjectConstants.LOCAL_BACKEND_MODE_BASE)
public class LocalProjectBackendCreateStrategy implements CreateProjectBackendStrategy<BaseProjectMetadata> {

    private static final Logger logger = LoggerFactory.getLogger(LocalProjectBackendCreateStrategy.class);

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final NotificationService notificationService;

    private final IamApi iamApi;

    private final String rootPath;

    public LocalProjectBackendCreateStrategy(ApplicationContext applicationContext, GlobalProperties globalProperties,
                                             IamApi iamApi, NotificationService notificationService) {
        this.applicationContext = applicationContext;
        this.notificationService = notificationService;
        this.globalProperties = globalProperties;
        this.iamApi = iamApi;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        BaseProjectMetadata baseProjectMetadata = BeanUtil.copyProperties(projectCreateDto, BaseProjectMetadata.class);
        String projectName = baseProjectMetadata.getProjectName();
        // 工程工作空间
        String projectWorkPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        // 前端工程名
        String backendName = StringFactory.getProjectBackendName(projectName);
        File projectFile = Paths.get(projectWorkPath, backendName).toFile();
        if (projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工作空间[" + projectName + "]APP已存在").build();
        }
        // 将创建工程信息写入 ~/.business/.project文件下
        ProjectUtil.writeDotProject(rootPath, baseProjectMetadata, projectName);
        baseProjectMetadata.setProjectName(backendName);
        // 创建工程结构
        createDirectoriesAndFiles(applicationContext, projectWorkPath, baseProjectMetadata);
        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        OmlUtil.buildOml(applicationContext, projectWorkPath, backendName);
        //添加iam权限类型
//        addIam(globalProperties, iamApi, rootPath, projectName, projectCreateDto.getProjectAsName());
        logger.info("{}[{}]APP创建成功!", projectName, projectCreateDto.getProjectAsName());
        //通知消息中心
//        notificationService.createProject(projectName, projectCreateDto.getProjectAsName(), projectCreateDto.getCreator());
        return Restful.builder().msg("APP创建成功").build();

    }
}
