package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;

import com.sunsheen.jfids.das.spring.common.exception.DasException;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectHistoryMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.strategy.impl.template.ApplicationYmlTemplateStrategy;
import com.sunsheen.mom.generate.strategy.impl.template.BootstrapJavaTemplateStrategy;
import com.sunsheen.mom.generate.strategy.impl.template.PomXmlTemplateStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemNavigationService;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 根据历史工程创建工程
 */
@Service(ProjectConstants.PROJECT_MODE_HISTORY)
public class HistoryProjectCreateStrategy implements CreateProjectStrategy {

    private static final Logger logger = LoggerFactory.getLogger(BaseSourceProjectCreateStrategy.class);

    private final RepositoryCodeService repositoryCodeService;

    private final RepositoryService repositoryService;

    private final NotificationService notificationService;

    private final JenkinsService jenkinsService;

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final String rootPath;
    
    private String oldProjectName;

    private final JenkinsProperties jenkinsProperties;

    private final JenkinsViewService jenkinsViewService;

    private final PermissionTypeService permissionTypeService;
    private final SystemNavigationService systemNavigationService;
    private final GogsProperties gogsProperties;

    public HistoryProjectCreateStrategy(GlobalProperties globalProperties,
                                        @Nullable RepositoryCodeService repositoryCodeService,
                                        ApplicationContext applicationContext,
                                        @Nullable RepositoryService repositoryService,
                                        @Nullable JenkinsService jenkinsService,
                                        NotificationService notificationService, JenkinsProperties jenkinsProperties,
                                        JenkinsViewService jenkinsViewService, PermissionTypeService permissionTypeService,
                                        SystemNavigationService systemNavigationService, GogsProperties gogsProperties) {
        this.repositoryCodeService = repositoryCodeService;
        this.applicationContext = applicationContext;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.notificationService = notificationService;
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.jenkinsProperties = jenkinsProperties;
        this.jenkinsViewService = jenkinsViewService;
        this.permissionTypeService = permissionTypeService;
        this.systemNavigationService = systemNavigationService;
        this.gogsProperties = gogsProperties;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        ProjectHistoryMetadata projectHistoryMetadata = BeanUtil.copyProperties(projectCreateDto, ProjectHistoryMetadata.class);
        String projectName = projectHistoryMetadata.getProjectName();
        // 工程工作空间
        String projectWorkPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        // 前端工程名
        String frontName = StringFactory.getProjectFrontName(projectName, projectCreateDto.getType());
        Restful restful = projectExist(repositoryService, jenkinsService, projectWorkPath, frontName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }
        ProjectListVo projectListVo = projectHistoryMetadata.getProjectListVo();
        
        this.oldProjectName = StringFactory.getProjectFrontName(projectListVo.getProjectName());
        
        String sourceType = projectListVo.getSourceType();
        if (ProjectListVo.SOURCE_TYPE_GOGS.equals(sourceType)) {
            // 从git上拉取
            repositoryCodeService.clone(projectWorkPath, oldProjectName, true);
            // 更改工程名称
            Path path = Paths.get(projectWorkPath, oldProjectName);
            FileUtil.rename(path, frontName, false);
        } else {
            Path newPath = Paths.get(projectWorkPath, frontName);
            Path oldPath = Paths.get(projectWorkPath, oldProjectName);
            FileUtil.copyContent(oldPath, newPath);
        }
        //删除.git文件
        File gitFile = Paths.get(projectWorkPath, projectName, ProjectConstants.PROJECT_GIT_FOLDER).toFile();
        FileUtil.del(gitFile);
        //重写~/.business/.project文件
        ProjectUtil.writeDotProject(rootPath, projectHistoryMetadata, projectName);
        //重新编译.oml
        OmlUtil.buildOml(applicationContext, projectWorkPath, frontName);
        //修改Bootstrap.java文件里的包名和付目录的名字
        updBootstrapJava(projectListVo.getProjectName(), projectName);
        //修改application.yml文件
        updApplicationYml(projectListVo.getProjectName(), projectName);
        //修改pom.xml文件
        updPomXml(projectListVo.getProjectName(), projectName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, frontName, projectCreateDto.getDescription(), gogsProperties.getIsPrivate());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, projectWorkPath, frontName, reposDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, projectHistoryMetadata, reposDto.getCloneUrl(), projectCreateDto.getDeployNodes(), jenkinsProperties, jenkinsViewService);
        //添加iam权限类型
        addIam(globalProperties, systemNavigationService, rootPath, projectName, projectCreateDto.getProjectAsName());
        //消息通知
        notificationService.createProject(projectName, projectCreateDto.getProjectAsName(), projectCreateDto.getCreator());
        return Restful.builder().msg("工程目录创建成功").build();
    }
    /**
     * 针对基于历史工程创建的工程，在复制工程本身代码时，也需要将工程对应的导航菜单等信息也一同进行复制拷贝。不然拷贝后的系统在进行仿真运行时，可能不会出现菜单。
     */
	public void addIam(GlobalProperties globalProperties, SystemNavigationService iamApi, String rootPath, String projectName, String projectAsName) {
       
    	if(StrUtil.isEmpty( this.oldProjectName)) {
        	throw new DasException("待复制的历史工程标识为空!");
        }
    	URI uri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);

        iamApi.copyNavigation(this.oldProjectName ,projectName,projectAsName);
    }

    private void updPomXml(String oldProjectName, String newProjectName) {
        File pom = Paths.get(rootPath, newProjectName, ProjectConstants.POM_XML).toFile();
        String text = FileUtil.readString(pom, CharsetUtil.CHARSET_UTF_8);
        TemplateStrategy templateStrategy = applicationContext.getBean(PomXmlTemplateStrategy.class);
        Map<String, String> params = new HashMap<>();
        params.put(oldProjectName, newProjectName);
        text = templateStrategy.replace(text, params);
        FileUtil.writeString(text, pom, CharsetUtil.CHARSET_UTF_8);
    }

    private void updBootstrapJava(String oldProjectName, String newProjectName) {
        Path java = Paths.get(rootPath, newProjectName, ProjectConstants.JAVA_PARENT_FOLDER);
        List<File> files = FileUtil.loopFiles(java, pathname -> {
            String fileName = pathname.getName();
            if (fileName.equals(ProjectConstants.BOOTSTRAP_JAVA)) {
                return true;
            }
            return false;
        });
        if (files.size() != 1) {
            logger.error("启动类只能有一个;结果:[" + files.size() + "]个启动类");
            throw new IllegalArgumentException("启动类只能有一个;结果:[" + files.size() + "]个启动类");
        }
        File file = files.get(0);
        TemplateStrategy templateStrategy = applicationContext.getBean(BootstrapJavaTemplateStrategy.class);
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        Map<String, String> params = new HashMap<>();
        params.put(oldProjectName, newProjectName);
        text = templateStrategy.replace(text, params);
        FileUtil.writeString(text, file, CharsetUtil.CHARSET_UTF_8);

        //修改Bootstrap.java文件上层的包名
        File parentFile = file.getParentFile();
        FileUtil.rename(parentFile, newProjectName, false);
    }

    private void updApplicationYml(String oldProjectName, String newProjectName) {
        File application = Paths.get(rootPath, newProjectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.RESOURCES, ProjectConstants.APPLICATION_YML).toFile();
        String text = FileUtil.readString(application, CharsetUtil.CHARSET_UTF_8);
        TemplateStrategy templateStrategy = applicationContext.getBean(ApplicationYmlTemplateStrategy.class);
        Map<String, String> params = new HashMap<>();
        params.put(oldProjectName, newProjectName);
        text = templateStrategy.replace(text, params);
        FileUtil.writeString(text, application, CharsetUtil.CHARSET_UTF_8);
    }
}
