package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.FileHelper;
import com.sunsheen.jfids.das.common.helper.NetHelper;
import com.sunsheen.mom.common.exception.ProjectTreeException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.InfoFileMetadata;
import com.sunsheen.mom.generate.pojo.dto.*;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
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
import java.nio.file.Path;
import java.nio.file.Paths;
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

    private final static String DOT_PROJECT = ".project";
    private final static String DOT_BASE_SOURCE = ".base_source";
    private final static String DOT_BASE_SOURCE_IML = ".base_source.iml";
    private final static String SCENE = "scene";
    private final static String SUB_SCENE = "sub_scene";

    private final static String OPERATE_TYPE_DELETE = "delete";
    private final static String OPERATE_TYPE_ADD = "add";
    private final static String OPERATE_TYPE_UPDATE = "update";
    private final static String OPERATE_TYPE_REPLACE = "replace";

    private final static String JENKINS_XML_CLASSPATH_PATH = ProjectManagerConstants.JENKINS_CLASSPATH_PATH + "jenkins.xml";
    private final static String PROJECT_FOLDER_JSON_PATH = ProjectManagerConstants.PROJECT_CLASSPATH_PATH + "folder.json";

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
            File dotProjectFile = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, DOT_PROJECT).toFile();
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
    public Restful save(ProjectOperateDto projectOperateDto) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectOperateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String folder = projectOperateDto.getFolder();
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER);
        if (StrUtil.isNotEmpty(folder)) {
            path = Paths.get(path.toString(), folder);
        }
        String type = projectOperateDto.getProjectType();
        if (!ProjectManagerConstants.PROJECT_TYPE_JAVA.equals(type)
                && !ProjectManagerConstants.PROJECT_TYPE_REACT.equals(type)
                && !ProjectManagerConstants.PROJECT_BUILD_BIZ.equals(type)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("暂不支持" + projectOperateDto.getProjectType() + "项目").build();
        }
        String projectRelativePath = Paths.get(projectOperateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, folder).toString();
        return save(projectOperateDto, path, projectRelativePath, project.getAbsolutePath());
    }

    @Override
    public Restful save(ProjectOperateDto projectOperateDto, Path path, String projectRelativePath, String projectPath) {
        MultipartFile file = projectOperateDto.getFile();
        String operate = projectOperateDto.getOperate();
        String asName = projectOperateDto.getAsName();
        File fileFolder = path.toFile();
        if (!fileFolder.exists()) {
            fileFolder.mkdirs();
        }
        File reactFile = Paths.get(fileFolder.getAbsolutePath(), file.getOriginalFilename()).toFile();
        if (OPERATE_TYPE_ADD.equals(operate)) {
            fileAdd(file, reactFile);
            //然后修改树形映射关系
            updateDotProject(projectPath, projectRelativePath, file.getOriginalFilename(), asName);
        } else if (OPERATE_TYPE_UPDATE.equals(operate)) {
            fileAdd(file, reactFile);
        } else if (OPERATE_TYPE_DELETE.equals(operate)) {
            if (reactFile.exists()) {
                FileUtil.del(reactFile);
            }
            deleteDotProject(projectPath, projectRelativePath, file.getOriginalFilename(), asName);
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


    @Override
    public Restful reactFileList(String projectName, String fullPath) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String root = Paths.get(fullPath).getName(0).toString();
        String fileName = Paths.get(fullPath).getFileName().toString();
        File dotImlFile = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        String iml = FileUtil.readString(dotImlFile, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto imlNode = JSON.parseObject(iml, ProjectNodeDto.class);
        ProjectNodeDto result = ProjectNodeUtil.findNodeByName(imlNode, root);
        //构建fullPath字段
        ProjectNodeUtil.fillFullPath(result, null);
        if (!root.equals(ProjectManagerConstants.PROJECT_TYPE_JAVA) &&
                !root.equals(ProjectManagerConstants.PROJECT_TYPE_REACT) &&
                !root.equals(ProjectManagerConstants.PROJECT_BUILD_BIZ)) {
            return Restful.builder().msg("文件结构读取成功").data(result).build();
        }
        result = ProjectNodeUtil.findNodeByName(result, fileName);
        return Restful.builder().msg("文件结构读取成功").data(result).build();
    }

    @Override
    public Restful readFile(String projectName, String fullName) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullName).toFile();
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

        String srcPath = Paths.get(path.toString(), ProjectManagerConstants.BIZ_PARENT_FOLDER).toString();
        String outDir = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.SAVE_TMP_DIR, filename).toString();
        File zipFile = ZipUtil.zip(srcPath, outDir);
        Path path1 = Paths.get(zipFile.getAbsolutePath());
        deleteTmpFile(zipFile, projectName);
        return Restful.<Path>builder().data(path1).build();
    }

    private void buildHpkImlFile(String projectName) {
        String rootPath = globalProperties.getProject().getRootPath();
        File imlFile = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        ProjectNodeDto p1 = ProjectNodeUtil.buildFileTree(imlFile, ProjectManagerConstants.PROJECT_BUILD_BIZ);
        String s1 = JSON.toJSONString(p1);
        File f1 = Paths.get(rootPath, projectName, ProjectManagerConstants.BIZ_PARENT_FOLDER, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        FileUtil.writeString(s1, f1, CharsetUtil.CHARSET_UTF_8);
    }

    private void deleteTmpFile(File zipFile, String projectName) {
        File tmp1 = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BIZ_PARENT_FOLDER, ProjectManagerConstants.DOT_BUSINESS).toFile();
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
        //解压hpk到临时目录
        unHpk(projectCreateBaseSourceDtos, projectCreateDto.getProjectName());
        //组装biz目录
        List<ProjectNodeDto> projectNodeDtoAll = buildBizFolder(projectCreateDto.getProjectName());
        //将组装好的biz目录接入工程目录
        String fileContent = ResourceUtil.readUtf8Str(PROJECT_FOLDER_JSON_PATH);
        //替换模板动态数据
        fileContent = replaceParams(fileContent, projectCreateDto);
        ProjectNodeDto projectNodeDto = JSON.parseObject(fileContent, ProjectNodeDto.class);
        projectNodeDto.setName(projectCreateDto.getProjectName());
        projectNodeDto.setAsName(projectCreateDto.getProjectAsName());
        projectNodeDto = buildProjectFolder(projectCreateDto.getProjectName(), projectNodeDto, projectNodeDtoAll);
        //使用序列化执行深拷贝,再此处直接序列化,以防止下面修改name字段
        String cloneProjectNodeDto = JSON.toJSONString(projectNodeDto);
        //将完整的工程目录写入磁盘
        ProjectNodeDto rootNode = new ProjectNodeDto(root);
        String rootPath = globalProperties.getProject().getRootPath();
        ProjectNodeUtil.createNode(rootPath, rootNode, projectNodeDto, projectCreateDto, true);
        //将创建工程信息写入 ~/.business/.projec文件下
        writeDotProject(projectCreateDto, Paths.get(root, projectCreateDto.getProjectName(), ProjectManagerConstants.DOT_BUSINESS, DOT_PROJECT));
        //将工程结构信息写入 ~/.business/.iml文件下
        ProjectNodeUtil.writeDotIml(cloneProjectNodeDto, Paths.get(root, projectCreateDto.getProjectName(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML));
        //将资源引用信息写入磁盘
        writeBaseIml(projectCreateDto.getProjectName(), projectCreateBaseSourceDtos);
        //清空tmp文件夹
        File tmpFile = Paths.get(rootPath, projectCreateDto.getProjectName(), ProjectManagerConstants.SAVE_TMP_DIR).toFile();
//        FileUtil.clean(tmpFile);
//        //初始化版本管理
//        CreateRepoDto createRepoDto = createRepos(projectCreateDto.getProjectName(), projectCreateDto.getDescription());
//        //初始化本地仓库,初始化提交
//        initLocalRepository(projectCreateDto.getProjectName(), createRepoDto.getCloneUrl());
//        //初始化jenkins作业
//        initJenkinsJob(projectCreateDto, createRepoDto.getCloneUrl());
//        //创建远程仓库的钩子
//        createHooks(projectCreateDto.getProjectName());
    }

    private void initJenkinsJob(ProjectCreateDto projectCreateDto, String cloneUrl) {
        String template = IoUtil.read(ResourceUtil.getStream(JENKINS_XML_CLASSPATH_PATH), "UTF-8");
        String projectManagerUrl = NetHelper.getLocalHost() + ":" + Const.RESTFUL_PORT + Const.RESTFUL_PREFIX;
        template = template.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${default_docker_url}", globalProperties.getDocker().getUrl())
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${default_registry_url}", globalProperties.getRegistry().getUrl())
                .replace("${git_repository_url}", cloneUrl)
                .replace("${project-manager-url}", projectManagerUrl)
                .replace("${default_manager_appid}", globalProperties.getRegistry().getManagerAppId());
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

    private ProjectNodeDto buildProjectFolder(String projectName, ProjectNodeDto projectNodeDto, List<ProjectNodeDto> projectNodeDtoAll) {
        //构建fullPath字段
        ProjectNodeUtil.fillFullPath(projectNodeDto, null);
        String bizFullPath = Paths.get(projectName, ProjectManagerConstants.BIZ_PARENT_FOLDER).toString();
        ProjectNodeDto p1 = ProjectNodeUtil.findNodeByFullPath(projectNodeDto, bizFullPath);
        for (ProjectNodeDto directory : projectNodeDtoAll) {
            p1.putDirectorie(directory);
        }
        return projectNodeDto;
    }

    private void writeBaseIml(String projectName, List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos) {
        String imlJson = JSON.toJSONString(projectCreateBaseSourceDtos);
        File baseSourceIml = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BIZ_PARENT_FOLDER, DOT_BASE_SOURCE, DOT_BASE_SOURCE_IML).toFile();
        FileUtil.writeString(imlJson, baseSourceIml, CharsetUtil.CHARSET_UTF_8);
    }

    private List<ProjectNodeDto> convert(String absolutePath) {
        File directory = new File(absolutePath);
        if (!directory.exists() || !directory.isDirectory()) {
            throw new ProjectTreeException("tmp目录不存在");
        }
        //获取场景的数据信息
        String fileContent = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_JONS_PATH);
        ProjectNodeDto p1 = JSON.parseObject(fileContent, ProjectNodeDto.class);
        Map<String, String> map = convertToMap(p1);
        //获取场景单元的数据信息
        String s1 = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_UNIT_JONS_PATH);
        ProjectNodeDto p2 = JSON.parseObject(s1, ProjectNodeDto.class);
        map.putAll(convertToMap(p2));

        ProjectNodeDto projectNodeDto = readDirectoryRecursive(directory, map);
        return projectNodeDto.getDirectories();
    }

    private ProjectNodeDto readDirectoryRecursive(File directory, Map<String, String> map) {
        String asName = getAsName(directory, map);
        ProjectNodeDto projectNode = new ProjectNodeDto(directory.getName());
        projectNode.setAsName(asName);
        for (File file : directory.listFiles()) {
            if (file.isDirectory()) {
                ProjectNodeDto subDirectory = readDirectoryRecursive(file, map);
                projectNode.putDirectorie(subDirectory);
            } else {
                ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(file.getName());
                fileNode.setAsName(asName + file.getName().substring(file.getName().lastIndexOf(".")));
                projectNode.putFile(fileNode);
            }
        }
        return projectNode;
    }

    public String getAsName(File directory, Map<String, String> map) {
        String fileName = directory.getName();
        Boolean flag = false;
        String suffix = "";
        if (fileName.startsWith("YW") || fileName.startsWith("ZY")) {
            suffix = ".domn.info";
        } else if (fileName.startsWith("CJ")) {
            suffix = ".scen.info";
        } else if (fileName.startsWith("DY")) {
            suffix = ".unit.info";
        } else {
            if (map.containsKey(fileName)) {
                flag = true;
            }
        }
        String asName = fileName;
        if (flag) {
            asName = map.get(fileName);
        } else {
            File f1 = Paths.get(directory.getAbsolutePath(), fileName + suffix).toFile();
            if (f1.exists() && f1.isFile()) {
                String s1 = FileUtil.readString(f1, CharsetUtil.CHARSET_UTF_8);
                InfoFileMetadata infoFileMetadata = JSON.parseObject(s1, InfoFileMetadata.class);
                asName = infoFileMetadata.getDescribe().getAsName();
            }
        }
        return asName;
    }

    public Map<String, String> convertToMap(ProjectNodeDto projectNodeDto) {
        Map<String, String> result = new HashMap<>();
        if (projectNodeDto != null) {
            result.put(projectNodeDto.getName(), projectNodeDto.getAsName());
            List<ProjectNodeDto> directories = projectNodeDto.getDirectories();
            if (directories != null && !directories.isEmpty()) {
                for (ProjectNodeDto subNode : directories) {
                    result.putAll(convertToMap(subNode));
                }
            }
        }
        return result;
    }

//    private List<ProjectNodeDto> convert(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos, String absolutePath) {
//        List<ProjectNodeDto> projectNodeDtos = new ArrayList<>();
//        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
//            List<ProjectCreateBaseSourceDto> children = projectCreateBaseSourceDto.getChildren();
//            String name = projectCreateBaseSourceDto.getSourceCode();
//            String asName = projectCreateBaseSourceDto.getAsName();
//            String code = projectCreateBaseSourceDto.getSourceCode();
//            ProjectNodeDto projectNodeDto = new ProjectNodeDto(name, asName, code);
//            List<ProjectNodeDto.FileNode> fileList = new ArrayList<>();
//            File file = Paths.get(absolutePath, code).toFile();
//            String loopAbsolutePath = file.getAbsolutePath();
//            if (file.isDirectory()) {
//                File[] files = FileUtil.ls(loopAbsolutePath);
//                for (File f1 : files) {
//                    if (f1.isFile()) {
//                        ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(f1.getName());
//                        fileNode.setAsName(asName + f1.getName().substring(f1.getName().lastIndexOf(".")));
//                        fileList.add(fileNode);
//                    }
//                }
//            }
//            if (SCENE.equals(projectCreateBaseSourceDto.getSourceType())) {
//                String fileContent = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_JONS_PATH);
//                projectNodeDto = JSON.parseObject(fileContent, ProjectNodeDto.class);
//                projectNodeDto.setAsName(asName);
//                projectNodeDto.setName(name);
//                projectNodeDto.setCode(code);
//                projectNodeDto.getFiles().clear();
//                loopAbsolutePath = Paths.get(loopAbsolutePath, SUB_SCENE).toString();
//            }
//            if (CollUtil.isNotEmpty(children)) {
//                List<ProjectNodeDto> list = projectNodeDto.getDirectories();
//                boolean flag = true;
//                for (ProjectNodeDto p : list) {
//                    if (SUB_SCENE.equals(p.getName())) {
//                        p.setDirectories(convert(children, loopAbsolutePath));
//                        flag = false;
//                    }
//                }
//                if (flag) {
//                    projectNodeDto.setDirectories(convert(children, loopAbsolutePath));
//                }
//            }
//            projectNodeDto.setFiles(fileList);
//            projectNodeDtos.add(projectNodeDto);
//        }
//        return projectNodeDtos;
//    }

    private List<ProjectNodeDto> buildBizFolder(String projectName) {
        String absolutePath = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.SAVE_TMP_DIR).toString();
        List<ProjectNodeDto> projectNodeDtos = convert(absolutePath);
        return projectNodeDtos;
    }

    private void unHpk(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos, String projectName) {
        String outDir = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.SAVE_TMP_DIR).toString();
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
            if (SCENE.equals(projectCreateBaseSourceDto.getSourceType())) {
                String code = projectCreateBaseSourceDto.getSourceCode();
                //解压场景hpk
                String hpkFilePath = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(),
                        code, projectCreateBaseSourceDto.getSourceVersion(), code + ".hpk").toString();
                ZipUtil.unzip(hpkFilePath, outDir);
            }
        }
    }

    private List<ProjectCreateBaseSourceDto> screen(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos) {
        List<ProjectCreateBaseSourceDto> result = new ArrayList<>();
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
            List<ProjectCreateBaseSourceDto> children = projectCreateBaseSourceDto.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                result.addAll(screen(children));
            } else {
                String type = projectCreateBaseSourceDto.getSourceType();
                if (SCENE.equals(type)) {
                    result.add(projectCreateBaseSourceDto);
                }
            }
        }
        return result;
    }

    private List<ProjectCreateBaseSourceDto> downBaseSource(List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos) {
        List<ProjectCreateBaseSourceDto> downList = screen(projectCreateBaseSourceDtos);
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : downList) {
            String type = projectCreateBaseSourceDto.getSourceType();
            String version = projectCreateBaseSourceDto.getSourceVersion();
            String code = projectCreateBaseSourceDto.getSourceCode();
            File destinationFile = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(), code, version, code + ".hpk").toFile();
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
        return downList;
    }

    private void writeDotProject(ProjectCreateDto projectCreateDto, Path path) {
        File file = path.toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    private void deleteDotProject(String projectPath, String fileFolder, String fileName, String asName) {
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(asName);
        if (StrUtil.isEmpty(asName)) {
            newFileNode.setAsName(fileName);
        }
        Path path1 = Paths.get(projectPath, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(projectInfo, ProjectNodeDto.class);
        ProjectNodeUtil.deleteFileToNode(projectNodeDto, fileFolder, newFileNode);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path1);
    }

    private void updateDotProject(String projectPath, String folder, String fileName, String asName) {
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(asName);
        if (StrUtil.isEmpty(asName)) {
            newFileNode.setAsName(fileName);
        }
        newFileNode.setFullPath(folder + File.separator + fileName);
        Path path1 = Paths.get(projectPath, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(projectInfo, ProjectNodeDto.class);
        addFileToNode(projectNodeDto, folder, newFileNode);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path1);
    }

    private boolean addFileToNode(ProjectNodeDto currentNode, String targetFillPath, ProjectNodeDto.FileNode newFileNode) {
        if (currentNode.getFullPath().equals(targetFillPath)) {
            // 找到目标节点，将新文件节点添加到目标节点的文件列表中
            currentNode.putFile(newFileNode);
            return true; // 返回成功
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = addFileToNode(subDirectory, targetFillPath, newFileNode);
                if (added) {
                    return true; // 如果在子节点中找到目标节点，返回成功
                }
            }
            return false; // 如果在当前节点及其子节点中都未找到目标节点，返回失败
        }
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

    private File createTmp(MultipartFile file, String projectPath) {
        File tmpFile = Paths.get(projectPath, ProjectManagerConstants.SAVE_TMP_DIR, file.getOriginalFilename()).toFile();
        if (tmpFile.exists()) {
            //存再就删除
            FileUtil.del(tmpFile);
        }
        try {
            file.transferTo(tmpFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ZipUtil.unzip(tmpFile, Paths.get(projectPath, ProjectManagerConstants.SAVE_TMP_DIR).toFile());
    }
}
