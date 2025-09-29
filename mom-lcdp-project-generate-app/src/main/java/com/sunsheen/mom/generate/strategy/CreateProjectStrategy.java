/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import org.springframework.context.ApplicationContext;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.devops.pojo.enums.JenkinsCreateViewEnums;
import com.sunsheen.mom.devops.pojo.view.CreateViewDto;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年11月14日
 */
public interface CreateProjectStrategy<T extends BaseMetadata> {
    ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(5, 10, 5, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
    Map<String, CountDownLatch> GIT_CREATE_REPOS_STATUS = new ConcurrentHashMap<>();

    Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException;

    /**
     * 检查项目是否存在
     *
     * @param repositoryService 代码仓库服务实例
     * @param jenkinsService    jenkins服务实例
     * @param rootPath          项目根目录
     * @param projectName       项目名字
     * @return
     */
    default Restful projectExist(RepositoryService repositoryService, JenkinsService jenkinsService, String rootPath, String projectName) {
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工作空间[" + projectName + "]工程已存在").build();
        }
        Restful<Boolean> r1 = repositoryService.isReposExist(projectName);
        if (r1.getData()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("Git[" + projectName + "]工程已存在").build();
        }
        Restful<Boolean> r2 = jenkinsService.isJobExist(projectName);
        if (r2.getData()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("Jenkins[" + projectName + "]工程已存在").build();
        }
        return Restful.builder().build();
    }

    default void initJenkinsJob(ApplicationContext applicationContext, JenkinsService jenkinsService, T projectCreateDto, String cloneUrl,
                                String deployNodes, JenkinsProperties jenkinsProperties, JenkinsViewService jenkinsViewService) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_XML);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_XML, TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto, cloneUrl, deployNodes);
        // 如果没有配置viewName，则直接创建在默认view中
        if (StrUtil.isBlank(jenkinsProperties.getParams().getViewName())) {
            jenkinsService.createJob(projectCreateDto.getProjectName(), template);
            return;
        }
        // 设置了这创建在对应的view中
        // 先创建view
        CreateViewDto createViewDto = new CreateViewDto();
        createViewDto.setName(jenkinsProperties.getParams().getViewName());
        createViewDto.setMode(JenkinsCreateViewEnums.LIST_VIEW);
        jenkinsViewService.createView(createViewDto);
        // 然后创建job
        jenkinsViewService.createJob(projectCreateDto.getProjectName(), template, jenkinsProperties.getParams().getViewName());
    }

    default void initRepository(RepositoryService repositoryService, RepositoryCodeService repositoryCodeService, String rootPath, String projectName, String cloneUrl) {
        Path path = Paths.get(rootPath, projectName);
        // 初始化.git文件
        repositoryService.initGitDir(path);
        // 关联远程仓库
        repositoryService.relRemoteRepo(path, cloneUrl);
        // 提交代码
        // 提交代码异步执行
        EXECUTOR.execute(() -> {
            GIT_CREATE_REPOS_STATUS.put(projectName, new CountDownLatch(1));
            try {
                Restful<Commit> restful = repositoryCodeService.commitAndPush(path.toString(), cloneUrl, ProjectConstants.FIRST_COMMIT_VALUE);
                if (restful.getCode()!=Restful.CODE_OK) {
                    throw new BusinessException(restful.getMsg());
                }
            }finally {
                GIT_CREATE_REPOS_STATUS.get(projectName).countDown();
                GIT_CREATE_REPOS_STATUS.remove(projectName);
            }

        });
    }

    default ReposDto createRepos(RepositoryService repositoryService, String projectName, String description, Boolean isPrivate) {
        GogsCreateReposPo gogsCreateReposPo = new GogsCreateReposPo(projectName, description);
        gogsCreateReposPo.setPrivate(isPrivate);
        Restful<ReposDto> repos = repositoryService.createRepos(gogsCreateReposPo);
        return repos.getData();
    }

    /**
     * 创建一个仓库钩子
     * @param repositoryService
     * @param repoName
     * @param url
     * @param orgName 群组或者用户名
     */
    default void createHooks(RepositoryService repositoryService, String repoName, String url, String orgName) {
    	GogsCreateHooksPo createHooksDto = new GogsCreateHooksPo();
    	createHooksDto.setActive(false);
    	createHooksDto.setType(GogsCreateHooksPo.HOOK_TYPE_GOGS_VALUE);
    	createHooksDto.setEvents(CollUtil.toList(GogsCreateHooksPo.HOOK_EVENT_PUSH_VALUE));
    	createHooksDto.setConfig(new GogsCreateHooksPo.Config(url, GogsCreateHooksPo.HOOK_CONFIG_CONTENT_TYPE_JSON_VALUE));
        repositoryService.createOrgHooks(repoName, orgName, createHooksDto);
    }

    /**
     * 初始一个仓库的webhook用于触发cicd
     * @param repositoryService
     * @param repoName
     * @param jenkinsProperties
     * @param orgName
     */
    default void initWebhook(RepositoryService repositoryService, String repoName, JenkinsProperties jenkinsProperties, String orgName) {
        String url = StringFactory.getJenkinsWebhookTriggerUrl(jenkinsProperties.getUrl(), repoName + "-token");
        createHooks(repositoryService, repoName, url, orgName);
    }

    /**
     * 创建工程结构
     */
    default void createDirectoriesAndFiles(ApplicationContext applicationContext, String rootPath, T projectCreateDto) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.PROJECT_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.PROJECT_JSON, TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto);
        TreeNodeDto projectNodeDto = JSON.parseObject(template, TreeNodeDto.class);
        createDirectoriesAndFiles(applicationContext, rootPath, projectNodeDto, projectCreateDto);
        //构造system模块
        buildSystemJson(rootPath, projectCreateDto.getProjectName());
    }

    default void createDirectoriesAndFiles(ApplicationContext applicationContext, String absolutePath, TreeNodeDto projectNodeDto, T projectCreateDto) {
        // 创建文件夹
        absolutePath = Paths.get(absolutePath, projectNodeDto.getCode()).toString();
        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 如果有originalDir属性则复制源目标目录下的文件和文件夹到当前文件夹下
        if (StrUtil.isNotBlank(projectNodeDto.getOriginalDir())) {
            String resourcePath = "template/" + projectNodeDto.getOriginalDir();
            URL sourceUrl = ResourceUtil.getResource(resourcePath);
            if (Objects.nonNull(sourceUrl)) {
                // 判断是否为 JAR 内资源
                if ("jar".equals(sourceUrl.getProtocol())) {
                    copyJarResourcesManually(resourcePath, absolutePath);
                } else {
                    // 文件系统直接复制
                    FileUtil.copyContent(new File(sourceUrl.getPath()), new File(absolutePath), true);
                }
            }
        }
        // 创建文件
        for (TreeNodeDto.FileNode fileNode : projectNodeDto.getFiles()) {
            File file = Paths.get(absolutePath, fileNode.getCode()).toFile();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            InputStream inputStream = ResourceUtil.getStreamSafe(ProjectConstants.TEMPLATE_CLASSPATH + fileNode.getCode());
            if (inputStream != null) {
                String template = IoUtil.read(inputStream, CharsetUtil.CHARSET_UTF_8);
                TemplateStrategy templateStrategy = applicationContext.getBean(fileNode.getCode(), TemplateStrategy.class);
                template = templateStrategy.replace(template, projectCreateDto);
                FileUtil.writeString(template, file, CharsetUtil.CHARSET_UTF_8);
            }
        }
        // 递归创建子文件夹和文件
        for (TreeNodeDto childNode : projectNodeDto.getDirectories()) {
            createDirectoriesAndFiles(applicationContext, absolutePath, childNode, projectCreateDto);
        }

    }

    /**
     * 调度iam,添加权限类型
     */
    default void addIam(GlobalProperties globalProperties, PermissionTypeService iamApi, String rootPath, String projectName, String projectAsName) {
        IamTypeDto iamTypeDto = new IamTypeDto();
        iamTypeDto.setCode(projectName);
        iamTypeDto.setName(projectAsName);
        iamTypeDto.setType("1");
        URI uri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        iamApi.addType(iamTypeDto);
    }

    /**
     * 构建System模块
     */
    default void buildSystemJson(String rootPath, String projectName) {
        String systemPath = Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER).toString();
        List<String> systemFiles = FileUtil.listFileNames(systemPath);
        List<com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata.Meta> result = new ArrayList<>();
        for (String code : systemFiles) {
            if (ProjectConstants.SYSTEM_JSON.equals(code)) {
                continue;
            }
            PageMetadata pageMetadata = FileUtil.readJsonToBean(Paths.get(rootPath, projectName, ProjectConstants.BIZ_SYSTEM_PARENT_FOLDER, code), PageMetadata.class);
            String name = pageMetadata.getMeta().getName();
            com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata.Meta meta = new com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata.Meta();
            meta.setCode(code);
            meta.setName(name);
            result.add(meta);
        }
        FileUtil.writeString(JSONUtil.toJsonStr(result), Paths.get(systemPath, ProjectConstants.SYSTEM_JSON).toFile(), CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * 手动解析 JAR 包并复制资源
     */
    default void copyJarResourcesManually(String sourcePath, String targetDir) {
        try {
            // 获取资源根路径的 URL
            URL jarUrl = ResourceUtil.getResource(sourcePath);
            JarURLConnection jarConnection = (JarURLConnection) jarUrl.openConnection();

            try (JarFile jarFile = jarConnection.getJarFile()) {
                Enumeration<JarEntry> entries = jarFile.entries();

                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String entryName = entry.getName();

                    // 过滤出目标资源路径下的条目
                    if (entryName.startsWith(sourcePath)) {
                        String relativePath = entryName.substring(sourcePath.length());
                        File targetFile = new File(targetDir, relativePath);

                        if (entry.isDirectory()) {
                            targetFile.mkdirs();
                        } else {
                            try (InputStream is = jarFile.getInputStream(entry)) {
                                FileUtil.writeFromStream(is, targetFile);
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("复制 JAR 资源失败", e);
        }
    }

}
