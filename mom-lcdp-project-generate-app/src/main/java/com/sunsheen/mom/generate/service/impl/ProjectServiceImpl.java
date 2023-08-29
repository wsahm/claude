package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.FileHelper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.*;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.pojo.CreateRepoDto;
import com.sunsheen.mom.version.gogs.pojo.GogsCreateHooksDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {


    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final static String FIRST_COMMIT_VALUE = "first commit";
    private final static String CONTENT_TYPE_VALUE = "json";
    private final static String POM_XML_VALUE = "pom.xml";
    private final static String BOOTSTRAP_JAVA_VALUE = "Bootstrap.java";
    private final static String APPLICATION_YML_VALUE = "application.yml";
    private final static String PROJECT_TYPE_JAVA = "java";
    private final static String PROJECT_TYPE_REACT = "react";
    private final static String PROJECT_BUILD_BIZ = "biz";
    private final static String DOT_BUSINESS = ".business";
    private final static String DOT_PROJECT = ".project";
    private final static String DOT_IML = ".iml";
    private final static String DOT_BASE_SOURCE = ".base_source";
    private final static String DOT_BASE_SOURCE_IML = ".base_source.iml";
    private final static String DOT_PAGE_PAGEFLOW_IML = ".page_pageflow.iml";
    private final static String SCENE = "scene";

    private final static String OPERATE_TYPE_DELETE = "delete";
    private final static String OPERATE_TYPE_ADD = "add";
    private final static String OPERATE_TYPE_UPDATE = "update";
    private final static String OPERATE_TYPE_REPLACE = "replace";

    private final static String SAVE_TMP_DIR = "tmp";
    private final static String BASE_PARENT_FOLDER = "src" + File.separator + "main" + File.separator;
    private final static String BIZ_PARENT_FOLDER = BASE_PARENT_FOLDER + PROJECT_BUILD_BIZ;

    private final static String CLASSPATH_PATH = "classpath:";
    private final static String PROJECT_CLASSPATH_PATH = CLASSPATH_PATH + "project/";
    private final static String JENKINS_CLASSPATH_PATH = CLASSPATH_PATH + "jenkins/";
    private final static String JENKINS_XML_CLASSPATH_PATH = JENKINS_CLASSPATH_PATH + "jenkins.xml";
    private final static String PROJECT_FOLDER_JSON_PATH = PROJECT_CLASSPATH_PATH + "folder.json";
    private final static String SCENE_MAPPING_JSON_PATH = PROJECT_CLASSPATH_PATH + "scene_mapping.json";

    private final GlobalProperties globalProperties;

    private final BaseSourceApi baseSourceApi;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final RepositoryCodeService repositoryCodeService;

    public ProjectServiceImpl(GlobalProperties globalProperties, BaseSourceApi baseSourceApi,
                              RepositoryService repositoryService, JenkinsService jenkinsService,
                              RepositoryCodeService repositoryCodeService) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.repositoryCodeService = repositoryCodeService;
    }

    @Override
    public Restful list(ProjectListDto projectListDto) {
        List<ProjectCreateDto> projectOperateDtos = new ArrayList<>();
        //获取所有数据
        String rootPath = globalProperties.getProject().getRootPath();
        File[] workSpaces = FileUtil.ls(rootPath);
        for (File project : workSpaces) {
            if (project.isFile()) {
                continue;
            }
            File dotProjectFile = Paths.get(project.getAbsolutePath(), DOT_BUSINESS, DOT_PROJECT).toFile();
            if (dotProjectFile.exists()) {
                String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
                projectOperateDtos.add(JSON.parseObject(contents, ProjectCreateDto.class));
            }
        }

        //筛选
        List<ProjectCreateDto> result = new ArrayList<>();
        for (ProjectCreateDto projectCreateDto : projectOperateDtos) {
            String projectAsName = projectCreateDto.getProjectAsName();
            String paramName = projectListDto.getProjectName();
            if (StrUtil.isEmpty(paramName) || projectAsName.contains(paramName)) {
                result.add(projectCreateDto);
            }
        }

        //排序
        boolean ascendingOrder = ProjectListDto.SORT_DESC_VALUE.equals(projectListDto.getSort()) ? false : true;
        Collections.sort(result, new Comparator<ProjectCreateDto>() {
            @Override
            public int compare(ProjectCreateDto o1, ProjectCreateDto o2) {
                if (ProjectListDto.ORDER_PROJECT_NAME_VALUE.equals(projectListDto.getOrder())) {
                    String name1 = o1.getProjectAsName();
                    String name2 = o2.getProjectAsName();
                    int comparisonResult = name1.compareTo(name2);
                    return ascendingOrder ? comparisonResult : -comparisonResult;
                } else {
                    long updateTime1 = o1.getUpdateTime();
                    long updateTime2 = o2.getUpdateTime();
                    int comparisonResult = Long.compare(updateTime1, updateTime2);
                    return ascendingOrder ? comparisonResult : -comparisonResult; // 控制升序或降序
                }
            }
        });

        //分页
        int limit = projectListDto.getLimit();
        int page = projectListDto.getPage();
        // 计算起始索引
        int startIndex = Math.max((page - 1) * limit, 0);
        // 计算结束索引，不能超过列表的大小
        int endIndex = Math.min(startIndex + limit, result.size());
        // 获取分页数据
        List<ProjectCreateDto> pageItems = result.subList(startIndex, endIndex);

        return Restful.builder().count(result.size()).data(pageItems).msg("查询工程").build();
    }

    @Override
    public Restful create(ProjectCreateDto projectCreateDto) {
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectCreateDto.getProjectName()).toFile();
        if (projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectCreateDto.getProjectName() + "]工程已存在").build();
        }
        createDirectoriesAndFiles(globalProperties.getProject().getRootPath(), projectCreateDto);
        return Restful.builder().msg("工程目录创建成功").build();
    }

    @Override
    public Restful operate(ProjectOperateDto projectOperateDto) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectOperateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String folder = projectOperateDto.getFolder();
        Path path = Paths.get(project.getAbsolutePath(), BASE_PARENT_FOLDER);
        if (StrUtil.isNotEmpty(folder)) {
            path = Paths.get(path.toString(), folder);
        }
        if (PROJECT_TYPE_JAVA.equals(projectOperateDto.getProjectType())) {
            return operateJavaFile(projectOperateDto.getFile(), path, projectOperateDto.getOperate(), project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectOperateDto.getProjectType())) {
            return operateReactFile(projectOperateDto.getFile(), path, projectOperateDto.getOperate(), project.getAbsolutePath());
        } else if (PROJECT_BUILD_BIZ.equals(projectOperateDto.getProjectType())) {
            return operateBizFile(projectOperateDto.getFile(), path, projectOperateDto.getOperate(), project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("暂不支持" + projectOperateDto.getProjectType() + "项目").build();
        }
    }

    @Override
    public Restful reactFileList(String projectName, String folderName) {
        if (!folderName.equals(PROJECT_TYPE_JAVA) && !folderName.equals(PROJECT_TYPE_REACT) && !folderName.equals(PROJECT_BUILD_BIZ)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("folderName参数不正确").build();
        }
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File dotImlFile = Paths.get(project.getAbsolutePath(), DOT_BUSINESS, DOT_IML).toFile();
        if (!dotImlFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程结构文件[~/" + DOT_BUSINESS + "/" + DOT_IML + "]不存在").build();
        }
        ProjectNodeDto root = buildFileTree(dotImlFile, folderName);
        return Restful.builder().msg("文件结构读取成功").data(root).build();
    }

    @Override
    public Restful readFile(String projectName, String fullName) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), BASE_PARENT_FOLDER, fullName).toFile();
        if (!file.isFile()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("读取的目标不是文件").build();
        }
        String content = FileUtil.readString(file, "UTF-8");
        return Restful.builder().msg("文件读取成功").data(content).build();
    }

    @Override
    public Restful delete(String projectName) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (project.exists()) {
            if (FileUtil.del(project)) {
                //删除jenkins的作业
                jenkinsService.delJob(projectName);
                //删除版本管理系统上的代码仓库
                repositoryService.delRepos(projectName);
                return Restful.builder().msg("工程[" + projectName + "]删除成功!").build();
            } else {
                return Restful.builder().msg("工程[" + projectName + "]删除失败!").build();
            }
        }
        return Restful.builder().msg("工程[" + projectName + "]不存在!").build();
    }

    @Override
    public Restful<Path> zipHpk(String filename) {
        String projectName = filename.substring(0, filename.indexOf("."));
        Path path = Paths.get(globalProperties.getProject().getRootPath(), projectName);
        if (!path.toFile().exists()) {
            return Restful.<Path>builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        //将项目中关于场景的数据信息一起打包过去
        buildHpkImlFile(projectName);

        String srcPath = Paths.get(path.toString(), BIZ_PARENT_FOLDER).toString();
        String outDir = Paths.get(globalProperties.getProject().getRootPath(), projectName, SAVE_TMP_DIR, filename).toString();
        File zipFile = ZipUtil.zip(srcPath, outDir);
        Path path1 = Paths.get(zipFile.getAbsolutePath());
        deleteTmpFile(zipFile, projectName);
        return Restful.<Path>builder().data(path1).build();
    }

    private void buildHpkImlFile(String projectName) {
        File imlFile = Paths.get(globalProperties.getProject().getRootPath(), projectName, DOT_BUSINESS, DOT_IML).toFile();
        String imlJson = FileUtil.readString(imlFile, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(imlJson, ProjectNodeDto.class);
        ProjectNodeDto p1 = findNodeByName(projectNodeDto, PROJECT_BUILD_BIZ);
        String s1 = JSON.toJSONString(p1);
        File f1 = Paths.get(globalProperties.getProject().getRootPath(), projectName, BIZ_PARENT_FOLDER, DOT_BUSINESS, DOT_IML).toFile();
        FileUtil.writeString(s1, f1, CharsetUtil.CHARSET_UTF_8);
    }

    private void deleteTmpFile(File zipFile, String projectName) {
        File tmp1 = Paths.get(globalProperties.getProject().getRootPath(), projectName, BIZ_PARENT_FOLDER, DOT_BUSINESS).toFile();
        if (tmp1.exists()) {
            FileUtil.del(tmp1);
        }
        // 定时线程,删除下载完成后,无用的zip文件
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                Boolean noStop = true;
                while (noStop) {
                    try {
                        // 3分钟后删除临时文件
                        TimeUnit.SECONDS.sleep(180);
                        if (FileHelper.deleteFile(zipFile)) {
                            noStop = false;
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        logger.error("删除应用文件出错-" + e.getMessage());
                    }
                }
            }
        });
    }

    /**
     * 创建工程目录
     */
    public void createDirectoriesAndFiles(String root, ProjectCreateDto projectCreateDto) {
        //下载所选择的基础资源
        List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos = downBaseSource(projectCreateDto.getBaseSourceDtos());
        //组装biz目录
        List<ProjectNodeDto> projectNodeDtoAll = buildBizFolder(projectCreateBaseSourceDtos, projectCreateDto.getProjectName());
        //将组装好的biz目录接入工程目录
        String fileContent = ResourceUtil.readUtf8Str(PROJECT_FOLDER_JSON_PATH);
        //替换模板动态数据
        fileContent = replaceParams(fileContent, projectCreateDto);
        ProjectNodeDto projectNodeDto = JSON.parseObject(fileContent, ProjectNodeDto.class);
        projectNodeDto.setName(projectCreateDto.getProjectName());
        projectNodeDto.setAsName(projectCreateDto.getProjectAsName());
        projectNodeDto = buildProjectFolder(projectNodeDto, projectNodeDtoAll);
        //使用序列化执行深拷贝,再此处直接序列化,以防止下面修改name字段
        String cloneProjectNodeDto = JSON.toJSONString(projectNodeDto);
        //将完整的工程目录写入磁盘
        ProjectNodeDto rootNode = new ProjectNodeDto(root);
        createNode(rootNode, projectNodeDto, projectCreateDto);
        //将创建工程信息写入 ~/.business/.projec文件下
        writeDotProject(projectCreateDto, Paths.get(root, projectCreateDto.getProjectName(), DOT_BUSINESS, DOT_PROJECT));
        //将工程结构信息写入 ~/.business/.iml文件下
        writeDotIml(cloneProjectNodeDto, Paths.get(root, projectCreateDto.getProjectName(), DOT_BUSINESS, DOT_IML));
        //将资源引用信息写入磁盘
        writeBaseIml(projectCreateDto.getProjectName(), projectCreateBaseSourceDtos);
        //清空tmp文件夹
        File tmpFile = Paths.get(globalProperties.getProject().getRootPath(), projectCreateDto.getProjectName(), SAVE_TMP_DIR).toFile();
        FileUtil.clean(tmpFile);
        //初始化版本管理
        CreateRepoDto createRepoDto = createRepos(projectCreateDto.getProjectName(), projectCreateDto.getDescription());
        //初始化本地仓库,初始化提交
        initLocalRepository(projectCreateDto.getProjectName(), createRepoDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(projectCreateDto, createRepoDto.getCloneUrl());
        //创建远程仓库的钩子
        createHooks(projectCreateDto.getProjectName());
    }

    private void initJenkinsJob(ProjectCreateDto projectCreateDto, String cloneUrl) {
        String template = IoUtil.read(ResourceUtil.getStream(JENKINS_XML_CLASSPATH_PATH), "UTF-8");
        template = template.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${default_docker_url}", globalProperties.getDocker().getUrl())
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${default_registry_url}", Const.REGISTRY_DOMAIN)
                .replace("${git_repository_url}", cloneUrl);
        jenkinsService.createJob(projectCreateDto.getProjectName(), template);
    }

    private void initLocalRepository(String projectName, String cloneUrl) {
        Path path = Paths.get(globalProperties.getProject().getRootPath(), projectName);
        //初始化.git文件
        repositoryService.initGitDir(path);
        //关联远程仓库
        repositoryService.relRemoteRepo(path, cloneUrl);
        //提交代码
        repositoryCodeService.push(path.toString(), cloneUrl, FIRST_COMMIT_VALUE);
//        repositoryService.initCommit(path, cloneUrl);
    }

    private GogsCreateHooksDto createHooks(String projectName) {
        GogsCreateHooksPo gogsCreateHooksPo = new GogsCreateHooksPo();
        gogsCreateHooksPo.setType(GogsCreateHooksPo.HOOK_TYPE_GOGS_VALUE);
        gogsCreateHooksPo.setActive(true);
        gogsCreateHooksPo.setEvents(Arrays.asList(GogsCreateHooksPo.HOOK_EVENT_PUSH_VALUE, GogsCreateHooksPo.HOOK_EVENT_RELEASE_VALUE));
        GogsCreateHooksPo.Config config = new GogsCreateHooksPo.Config();
        Restful<String> hook = jenkinsService.getHookUrl(projectName);
        config.setUrl(hook.getData());
        config.setContentType(CONTENT_TYPE_VALUE);
        gogsCreateHooksPo.setConfig(config);
        Restful<GogsCreateHooksDto> restful = repositoryService.createHooks(projectName, gogsCreateHooksPo);
        return restful.getData();
    }

    private CreateRepoDto createRepos(String projectName, String description) {
        GogsCreateReposPo gogsCreateReposPo = new GogsCreateReposPo(projectName, description);
        gogsCreateReposPo.setPrivate(false);
        Restful<CreateRepoDto> repos = repositoryService.createRepos(gogsCreateReposPo);
        return repos.getData();
    }

    private String replaceParams(String fileContent, ProjectCreateDto projectCreateDto) {
        return fileContent.replace("${project-name}", projectCreateDto.getProjectName());
    }

    private ProjectNodeDto buildProjectFolder(ProjectNodeDto projectNodeDto, List<ProjectNodeDto> projectNodeDtoAll) {
        ProjectNodeDto p1 = findNodeByName(projectNodeDto, "biz");
        for (ProjectNodeDto directory : projectNodeDtoAll) {
            p1.putDirectorie(directory);
        }
        for (ProjectNodeDto file : projectNodeDtoAll) {
        }
        return projectNodeDto;
    }

    private ProjectNodeDto findNodeByName(ProjectNodeDto currentNode, String targetName) {
        if (currentNode == null) {
            return null;
        }
        if (targetName.equals(currentNode.getName())) {
            return currentNode;
        }
        for (ProjectNodeDto child : currentNode.getDirectories()) {
            ProjectNodeDto result = findNodeByName(child, targetName);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private void writeBaseIml(String projectName, List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos) {
        String imlJson = JSON.toJSONString(projectCreateBaseSourceDtos);
        File baseSourceIml = Paths.get(globalProperties.getProject().getRootPath(), projectName, BIZ_PARENT_FOLDER, DOT_BASE_SOURCE, DOT_BASE_SOURCE_IML).toFile();
        FileUtil.writeString(imlJson, baseSourceIml, CharsetUtil.CHARSET_UTF_8);
    }

    private List<ProjectNodeDto> buildBizFolder(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos, String projectName) {
        List<ProjectNodeDto> biz1 = new ArrayList<>();
        List<ProjectNodeDto> biz2 = new ArrayList<>();
        List<ProjectNodeDto> biz3 = new ArrayList<>();

        //先解压hpk
        String outDir = Paths.get(globalProperties.getProject().getRootPath(), projectName, SAVE_TMP_DIR).toString();
        unHpk(projectCreateBaseSourceDtos, outDir);

        //分类
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
            String code = projectCreateBaseSourceDto.getSourceCode();
            ProjectNodeDto p = new ProjectNodeDto(code, projectCreateBaseSourceDto.getAsName(), code);
            String[] codes = code.split("\\.");
            switch (codes.length) {
                case 1:
                    p.setFiles(loadDomain(outDir, code, p.getAsName()));
                    biz1.add(p);
                    break;
                case 2:
                    p.setFiles(loadDomain(outDir, code, p.getAsName()));
                    biz2.add(p);
                    break;
                case 3:
                    ProjectNodeDto p3 = loadSceneContent(outDir, code, p.getAsName());
                    p.setDirectories(p3.getDirectories());
                    p.setFiles(p3.getFiles());
                    biz3.add(p);
                    break;
            }
        }
        //3级组装进入2级
        for (ProjectNodeDto p3 : biz3) {
            String[] codes = p3.getCode().split("\\.");
            String parentCode = codes[0] + "." + codes[1];
            for (ProjectNodeDto p2 : biz2) {
                if (p2.getCode().equals(parentCode)) {
                    p2.putDirectorie(p3);
                }
            }
        }
        //2级组装进入1级
        for (ProjectNodeDto p2 : biz2) {
            String[] codes = p2.getCode().split("\\.");
            String parentCode = codes[0];
            for (ProjectNodeDto p1 : biz1) {
                if (p1.getCode().equals(parentCode)) {
                    p1.putDirectorie(p2);
                }
            }
        }
        return biz1;
    }

    private void unHpk(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos, String outDir) {
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
            if (SCENE.equals(projectCreateBaseSourceDto.getSourceType())) {
                String code = projectCreateBaseSourceDto.getSourceCode();
                String[] codes = code.split("\\.");
                //解压场景hpk
                String hpkFilePath = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(),
                        codes[0], codes[0] + "." + codes[1], code, projectCreateBaseSourceDto.getSourceVersion(), code + ".hpk").toString();
                ZipUtil.unzip(hpkFilePath, outDir);
            }
        }
    }

    private List<ProjectNodeDto.FileNode> loadDomain(String outDir, String code, String asName) {
        String[] codes = code.split("\\.");
        Path path = Paths.get(outDir, codes[0]);
        if (codes.length == 2) {
            path = Paths.get(path.toString(), codes[0] + "." + codes[1]);
        }
        File unzip = path.toFile();
        if (unzip.isDirectory()) {
            List<ProjectNodeDto.FileNode> fileNodes = readFolderFile(unzip, asName);
            return fileNodes;
        }
        return new ArrayList<>();
    }

    private List<ProjectNodeDto.FileNode> readFolderFile(File unzip, String asName) {
        File[] ls = FileUtil.ls(unzip.getAbsolutePath());
        List<ProjectNodeDto.FileNode> fileNodes = new ArrayList<>();
        for (File file : ls) {
            if (file.isFile()) {
                ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(file.getName());
                fileNode.setAsName(asName + file.getName().substring(file.getName().lastIndexOf(".")));
                fileNodes.add(fileNode);
            }
        }
        return fileNodes;
    }

    private ProjectNodeDto loadSceneContent(String outDir, String code, String sceneAsName) {
        String[] codes = code.split("\\.");
        File unzip = Paths.get(outDir, codes[0], codes[0] + "." + codes[1], code).toFile();
        if (unzip.isDirectory()) {
            ProjectNodeDto projectNodeDto = readFolderContents(unzip, sceneAsName);
            return projectNodeDto;
        }
        return new ProjectNodeDto(sceneAsName);
    }

    private ProjectNodeDto readFolderContents(File folder, String sceneAsName) {
        String fileContent = ResourceUtil.readUtf8Str(SCENE_MAPPING_JSON_PATH);
        List<SceneMappingDto> sceneMappingDtos = JSON.parseArray(fileContent, SceneMappingDto.class);
        Map<String, String> map = sceneMappingAsMap(sceneMappingDtos);
        ProjectNodeDto projectNodeDto = new ProjectNodeDto(folder.getName());
        projectNodeDto.setAsName(map.getOrDefault(folder.getName().trim(), folder.getName()));
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    ProjectNodeDto subDirectory = readFolderContents(file, sceneAsName);
                    projectNodeDto.putDirectorie(subDirectory);
                } else {
                    ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(file.getName());
                    if (DOT_PAGE_PAGEFLOW_IML.equals(file.getName())) {
                        fileNode.setAsName(map.getOrDefault(DOT_PAGE_PAGEFLOW_IML, DOT_PAGE_PAGEFLOW_IML));
                    } else {
                        fileNode.setAsName(sceneAsName + file.getName().substring(file.getName().lastIndexOf(".")));
                    }
                    projectNodeDto.putFile(fileNode);
                }
            }
        }
        return projectNodeDto;
    }


    private Map<String, String> sceneMappingAsMap(List<SceneMappingDto> sceneMappingDtos) {
        Map<String, String> map = new HashMap<>();
        for (SceneMappingDto sceneMappingDto : sceneMappingDtos) {
            map.put(sceneMappingDto.getName(), sceneMappingDto.getAsName());
        }
        return map;
    }

    private List<ProjectCreateBaseSourceDto> downBaseSource(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos) {
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
            String type = projectCreateBaseSourceDto.getSourceType();
            //只需要下载场景级别的,因为场景已经包含了域名的东西
            if (!SCENE.equals(type)) {
                continue;
            }
            String version = projectCreateBaseSourceDto.getSourceVersion();
            String code = projectCreateBaseSourceDto.getSourceCode();
            String[] codes = code.split("\\.");
            File destinationFile = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(),
                    codes[0], codes[0] + "." + codes[1], code, version, code + ".hpk").toFile();
            if (!destinationFile.exists()) {
                //资源不存在再去下载
                String id = projectCreateBaseSourceDto.getId();
                Resource resource = baseSourceApi.downloadFile(type, id);
                if (resource != null && resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        FileUtil.writeFromStream(inputStream, destinationFile);
                        projectCreateBaseSourceDto.setDownSuccess(true);
                    } catch (IOException e) {
                        projectCreateBaseSourceDto.setDownSuccess(false);
                        logger.error("文件下载失败", e);
                    }
                } else {
                    projectCreateBaseSourceDto.setDownSuccess(false);
                    logger.error("[" + projectCreateBaseSourceDto.getAsName() + "]下载失败");
                }
            }
        }
        return projectCreateBaseSourceDtos;
    }

    private void writeDotProject(ProjectCreateDto projectCreateDto, Path path) {
        File file = path.toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    private void writeDotIml(String cloneProjectNodeDto, Path path) {
        File file = path.toFile();
        FileUtil.writeString(cloneProjectNodeDto, file, CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * 迭代创建工程文件目录
     */
    private void createNode(ProjectNodeDto parentNode, ProjectNodeDto currentNode, ProjectCreateDto projectCreateDto) {
        // 创建文件夹
        String directoryPath = parentNode.getName() + File.separator + currentNode.getName();
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 创建文件
        for (ProjectNodeDto.FileNode fileNode : currentNode.getFiles()) {
            Path path = Paths.get(directoryPath, fileNode.getName());
            String classPathFilePath = PROJECT_CLASSPATH_PATH + fileNode.getName();
            if (POM_XML_VALUE.equals(fileNode.getName())) {
                writePom(path.toString(), classPathFilePath, projectCreateDto);
            } else if (BOOTSTRAP_JAVA_VALUE.equals(fileNode.getName())) {
                writeBootstrap(path.toString(), classPathFilePath, projectCreateDto.getProjectName());
            } else if (APPLICATION_YML_VALUE.equals(fileNode.getName())) {
                writeApplicationYml(path.toString(), classPathFilePath, projectCreateDto);
            } else {
                try {
                    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream(classPathFilePath);
                    String bizPath = Paths.get(globalProperties.getProject().getRootPath(), projectCreateDto.getProjectName(), BIZ_PARENT_FOLDER).toFile().getCanonicalPath();
                    String currentPath = path.toFile().getCanonicalPath();
                    if (inputStream != null) {
                        //复制jar包里面的文件
                        Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
                    } else if (currentPath.startsWith(bizPath)) {
                        //复制基础库的内容
                        currentPath = currentPath.replace(bizPath, "");
                        File file = Paths.get(globalProperties.getProject().getRootPath(), projectCreateDto.getProjectName(), SAVE_TMP_DIR, currentPath).toFile();
                        if (file.exists()) {
                            FileUtil.copyFile(file.toPath(), path);
                        }
                    } else {
                        path.toFile().createNewFile();
                    }
                } catch (IOException e) {
                    logger.error("创建工程目录失败", e);
                }
            }

        }
        // 递归创建子文件夹和文件
        for (ProjectNodeDto childNode : currentNode.getDirectories()) {
            currentNode.setName(directoryPath);
            createNode(currentNode, childNode, projectCreateDto);
        }
    }

    private void writeApplicationYml(String path, String classPathFilePath, ProjectCreateDto projectCreateDto) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        template = template.replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-as-name}", projectCreateDto.getProjectAsName());
        FileUtil.writeString(template, path, "UTF-8");
    }

    private void writeBootstrap(String path, String classPathFilePath, String projectName) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        template = template.replace("${project-name}", projectName);
        FileUtil.writeString(template, path, "UTF-8");
    }

    private void writePom(String path, String classPathFilePath, ProjectCreateDto projectCreateDto) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        // 设置替换的参数
        String projectGroupId = "com.sunsheen.mom";
        String projectVersion = "1.0-SNAPSHOT";
        // 替换模板中的占位符
        String replacedXml = template.replace("${project-groupId}", projectGroupId)
                .replace("${project-artifactId}", projectCreateDto.getProjectName())
                .replace("${project-version}", projectVersion)
                .replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-description}", projectCreateDto.getDescription());
        FileUtil.writeString(replacedXml, path, "UTF-8");
    }

    /**
     * java 项目文件写入
     */
    private Restful operateJavaFile(MultipartFile file, Path path, String operate, String projectPath) {
        File javaFileFolder = path.toFile();
        if (!javaFileFolder.exists()) {
            javaFileFolder.mkdirs();
        }
        File javaFile = Paths.get(javaFileFolder.getAbsolutePath(), file.getOriginalFilename()).toFile();
        if (OPERATE_TYPE_ADD.equals(operate)) {
            fileAdd(file, javaFile);
            //然后修改树形映射关系
            updateDotProject(projectPath, javaFileFolder, file.getOriginalFilename());
        } else if (OPERATE_TYPE_UPDATE.equals(operate)) {
            fileAdd(file, javaFile);
        } else if (OPERATE_TYPE_DELETE.equals(operate)) {
            if (javaFile.exists()) {
                FileUtil.del(javaFile);
            }
            deleteDotProject(projectPath, javaFileFolder, file.getOriginalFilename());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持的文件操作:[" + operate + "]").build();
        }
        return Restful.builder().msg("文件操作成功,操作:[" + operate + "]").build();
    }

    private void deleteDotProject(String projectPath, File fileFolder, String fileName) {
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(fileName);
        Path path1 = Paths.get(projectPath, DOT_BUSINESS, DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(projectInfo, ProjectNodeDto.class);
        deleteFileToNode(projectNodeDto, fileFolder.getName(), newFileNode);
        writeDotIml(JSON.toJSONString(projectNodeDto), path1);
    }

    private void updateDotProject(String projectPath, File fileFolder, String fileName) {
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(fileName);
        Path path1 = Paths.get(projectPath, DOT_BUSINESS, DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(projectInfo, ProjectNodeDto.class);
        addFileToNode(projectNodeDto, fileFolder.getName(), newFileNode);
        writeDotIml(JSON.toJSONString(projectNodeDto), path1);
    }

    private boolean addFileToNode(ProjectNodeDto currentNode, String targetNodeName, ProjectNodeDto.FileNode newFileNode) {
        if (currentNode.getName().equals(targetNodeName)) {
            // 找到目标节点，将新文件节点添加到目标节点的文件列表中
            currentNode.putFile(newFileNode);
            return true; // 返回成功
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = addFileToNode(subDirectory, targetNodeName, newFileNode);
                if (added) {
                    return true; // 如果在子节点中找到目标节点，返回成功
                }
            }
            return false; // 如果在当前节点及其子节点中都未找到目标节点，返回失败
        }
    }

    private boolean deleteFileToNode(ProjectNodeDto currentNode, String targetNodeName, ProjectNodeDto.FileNode newFileNode) {
        if (currentNode.getName().equals(targetNodeName)) {
            // 找到目标节点，将新文件节点添加到目标节点的文件列表中
            currentNode.delFile(newFileNode);
            return true;
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = deleteFileToNode(subDirectory, targetNodeName, newFileNode);
                if (added) {
                    return true; // 如果在子节点中找到目标节点，返回成功
                }
            }
            return false; // 如果在当前节点及其子节点中都未找到目标节点，返回失败
        }
    }

    /**
     * biz 项目文件写入
     */
    private Restful operateBizFile(MultipartFile file, Path path, String operate, String projectPath) {
        File fileFolder = path.toFile();
        if (!fileFolder.exists()) {
            fileFolder.mkdirs();
        }
        File bizFile = Paths.get(fileFolder.getAbsolutePath(), file.getOriginalFilename()).toFile();
        if (OPERATE_TYPE_ADD.equals(operate)) {
            fileAdd(file, bizFile);
            //然后修改树形映射关系
            updateDotProject(projectPath, fileFolder, file.getOriginalFilename());
        } else if (OPERATE_TYPE_UPDATE.equals(operate)) {
            fileAdd(file, bizFile);
        } else if (OPERATE_TYPE_DELETE.equals(operate)) {
            if (bizFile.exists()) {
                FileUtil.del(bizFile);
            }
            deleteDotProject(projectPath, fileFolder, file.getOriginalFilename());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持的文件操作:[" + operate + "]").build();
        }
        return Restful.builder().msg("文件操作成功,操作:[" + operate + "]").build();
    }

    private void fileAdd(MultipartFile file, File file1) {
        if (file1.exists()) {
            //存再就删除
            FileUtil.del(file1);
        }
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * react 项目文件写入
     */
    private Restful operateReactFile(MultipartFile file, Path path, String operate, String projectPath) {
        File fileFolder = path.toFile();
        if (!fileFolder.exists()) {
            fileFolder.mkdirs();
        }
        File reactFile = Paths.get(fileFolder.getAbsolutePath(), file.getOriginalFilename()).toFile();
        if (OPERATE_TYPE_ADD.equals(operate)) {
            fileAdd(file, reactFile);
            //然后修改树形映射关系
            updateDotProject(projectPath, fileFolder, file.getOriginalFilename());

        } else if (OPERATE_TYPE_UPDATE.equals(operate)) {
            fileAdd(file, reactFile);
        } else if (OPERATE_TYPE_DELETE.equals(operate)) {
            if (reactFile.exists()) {
                FileUtil.del(reactFile);
            }
            deleteDotProject(projectPath, fileFolder, file.getOriginalFilename());
        } else if (OPERATE_TYPE_REPLACE.equals(operate)) {
            if (!file.getOriginalFilename().endsWith(".zip")) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("react工程替换,必须是zip文件").build();
            }

            if (!FileUtil.isDirEmpty(fileFolder)) {
                FileUtil.clean(fileFolder);
            }
            File tmpFile = createTmp(file, projectPath);
            tmpFile = Paths.get(tmpFile.getAbsolutePath(), file.getOriginalFilename().split("\\.")[0]).toFile();
            FileUtil.copyContent(tmpFile, fileFolder, true);
            FileUtil.clean(tmpFile.getParentFile());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持的文件操作:[" + operate + "]").build();
        }
        return Restful.builder().msg("文件操作成功,操作:[" + operate + "]").build();
    }


    private File createTmp(MultipartFile file, String projectPath) {
        File tmpFile = Paths.get(projectPath, SAVE_TMP_DIR, file.getOriginalFilename()).toFile();
        if (tmpFile.exists()) {
            //存再就删除
            FileUtil.del(tmpFile);
        }
        try {
            file.transferTo(tmpFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ZipUtil.unzip(tmpFile, Paths.get(projectPath, SAVE_TMP_DIR).toFile());
    }

    private ProjectNodeDto buildFileTree(File dotIml, String folderName) {
        String iml = FileUtil.readString(dotIml, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto imlNode = JSON.parseObject(iml, ProjectNodeDto.class);
        ProjectNodeDto result = findNodeByName(imlNode, folderName);
        //构建fullPath字段
        fillFullPath(result, null);
        return result;
    }

    private void fillFullPath(ProjectNodeDto currentNode, String parentPath) {
        if (currentNode == null) {
            return;
        }
        // 构建当前节点的 fullPath
        if (parentPath == null || parentPath.isEmpty()) {
            currentNode.setFullPath(currentNode.getName());
        } else {
            currentNode.setFullPath(parentPath + File.separator + currentNode.getName());
        }
        // 处理文件
        for (ProjectNodeDto.FileNode fileNode : currentNode.getFiles()) {
            fileNode.setFullPath(currentNode.getFullPath() + File.separator + fileNode.getName());
        }
        // 递归处理子节点
        for (ProjectNodeDto directory : currentNode.getDirectories()) {
            fillFullPath(directory, currentNode.getFullPath());
        }
    }
}
