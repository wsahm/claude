package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.CmdUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.*;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {


    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private static final String EXCLUDED_FOLDER_NAME = "node_modules";

    private final static String POM_XML_VALUE = "pom.xml";
    private final static String PROJECT_TYPE_JAVA = "java";
    private final static String PROJECT_TYPE_REACT = "react";
    private final static String PROJECT_BUILD_WEB = "web";
    private final static String PROJECT_BUILD_BIZ = "biz";
    private final static String DOT_BUSINESS = ".business";
    private final static String DOT_PROJECT = ".project";


    private final static String OPERATE_TYPE_DELETE = "delete";
    private final static String OPERATE_TYPE_ADD = "add";
    private final static String OPERATE_TYPE_UPDATE = "update";
    private final static String OPERATE_TYPE_REPLACE = "replace";

    private final static String SAVE_TMP_DIR = "tmp";
    private final static String BASE_PARENT_FOLDER = "src" + File.separator + "main" + File.separator;
    private final static String JAVA_PARENT_FOLDER = BASE_PARENT_FOLDER + PROJECT_TYPE_JAVA;
    private final static String REACT_PARENT_FOLDER = BASE_PARENT_FOLDER + PROJECT_TYPE_REACT;
    private final static String BIZ_PARENT_FOLDER = BASE_PARENT_FOLDER + PROJECT_BUILD_BIZ;

    private final static String PROJECT_CLASSPATH_PATH = "classpath:project/";
    private final static String PROJECT_FOLDER_JSON_PATH = PROJECT_CLASSPATH_PATH + "folder.json";

    private final GlobalProperties globalProperties;

    private final BaseSourceApi baseSourceApi;

    public ProjectServiceImpl(GlobalProperties globalProperties, BaseSourceApi baseSourceApi) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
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
        String fileContent = ResourceUtil.readUtf8Str(PROJECT_FOLDER_JSON_PATH);
        createDirectoriesAndFiles(globalProperties.getProject().getRootPath(), projectCreateDto, fileContent);
        return Restful.builder().msg("工程目录创建成功").build();
    }

    @Override
    public Restful operate(ProjectOperateDto projectOperateDto) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectOperateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectOperateDto.getProjectType())) {
            return operateJavaFile(projectOperateDto.getFile(), project.getAbsolutePath(), projectOperateDto.getFolder(), projectOperateDto.getOperate());
        } else if (PROJECT_TYPE_REACT.equals(projectOperateDto.getProjectType())) {
            return operateReactFile(projectOperateDto.getFile(), project.getAbsolutePath(), projectOperateDto.getFolder(), projectOperateDto.getOperate());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("暂不支持" + projectOperateDto.getProjectType() + "项目").build();
        }
    }

    @Override
    public Restful reactFileList(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File projectFolder;
        ProjectNodeDto root;
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            projectFolder = Paths.get(project.getAbsolutePath(), JAVA_PARENT_FOLDER).toFile();
            root = buildFileTree(projectFolder, PROJECT_TYPE_JAVA);
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            projectFolder = Paths.get(project.getAbsolutePath(), REACT_PARENT_FOLDER).toFile();
            root = buildFileTree(projectFolder, PROJECT_TYPE_REACT);
        } else if (PROJECT_BUILD_BIZ.equals(projectType)) {
            projectFolder = Paths.get(project.getAbsolutePath(), BIZ_PARENT_FOLDER).toFile();
            root = buildFileTree(projectFolder, PROJECT_BUILD_BIZ);
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            projectFolder = Paths.get(project.getAbsolutePath(), BASE_PARENT_FOLDER).toFile();
            root = buildFileTree(projectFolder, BASE_PARENT_FOLDER);
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持的工程类型").build();
        }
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
    public Restful build(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            return buildJavaProject(project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            return buildReactProject(project.getAbsolutePath());
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            return buildWebProject(project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持" + projectType + "类型的项目编译").build();
        }
    }

    @Override
    public Restful mvnPackage(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            return packageJavaProject(project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            return packageReactProject(project.getAbsolutePath());
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            return packageWebProject(project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持" + projectType + "类型的项目打包").build();
        }
    }

    @Override
    public Restful packageDown(String projectName) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("功能未开发").build();
    }

    @Override
    public Restful clear(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            return clearJavaProject(project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            return clearReactProject(project.getAbsolutePath());
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            return clearWebProject(project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持" + projectType + "类型的项目编译").build();
        }
    }

    @Override
    public Restful delete(String projectName) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (project.exists()) {
            if (FileUtil.del(project)) {
                return Restful.builder().msg("工程[" + projectName + "]删除成功!").build();
            } else {
                return Restful.builder().msg("工程[" + projectName + "]删除失败!").build();
            }
        }
        return Restful.builder().msg("工程[" + projectName + "]不存在!").build();
    }

    /**
     * 打包整体项目(包含java和前端)
     */
    private Restful packageWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean", "package"};
        String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
        return Restful.builder().msg("打包成功").data(result).build();
    }

    /**
     * 打包react项目
     */
    private Restful packageReactProject(String projectPath) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("功能未开发").build();
    }

    /**
     * 打包java项目
     */
    private Restful packageJavaProject(String projectPath) {
        //目前打包java和web是一样的
        return packageWebProject(projectPath);
    }

    /**
     * 清理web项目(含盖java和前端)
     */
    private Restful clearWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean"};
        String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
        return Restful.builder().msg("清理成功").data(result).build();
    }

    /**
     * 清理react项目
     */
    private Restful clearReactProject(String projectPath) {
        //目前web打包和react打包没有区别.
        return clearWebProject(projectPath);
    }

    /**
     * 清理java项目
     */
    private Restful clearJavaProject(String projectPath) {
        //目前web打包和java打包没有区别.
        return clearWebProject(projectPath);
    }


    /**
     * 编译web项目(含盖java和前端)
     */
    private Restful buildWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean", "compile"};
        String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
        return Restful.builder().msg("编译成功").data(result).build();
    }

    /**
     * 编译react项目
     */
    private Restful buildReactProject(String projectPath) {
        //目前web打包和react打包没有区别.
        return buildWebProject(projectPath);
    }

    /**
     * 编译java项目
     */
    private Restful buildJavaProject(String projectPath) {
        //目前web打包和java打包没有区别.
        return buildWebProject(projectPath);
    }

    /**
     * 创建工程目录
     */
    public void createDirectoriesAndFiles(String root, ProjectCreateDto projectCreateDto, String json) {
        ProjectNodeDto rootNode = new ProjectNodeDto(root);
        ProjectNodeDto projectNodeDto = JSON.parseObject(json, ProjectNodeDto.class);
        projectNodeDto.setName(projectCreateDto.getProjectName());
        createNode(rootNode, projectNodeDto, projectCreateDto.getProjectName());
        //下载所选择的基础资源
        downBaseSource(projectCreateDto.getProjectName(), projectCreateDto.getBaseSourceDtos());
        //将创建工程信息写入 ~/.business/.projec文件下
        writeDotProject(projectCreateDto, Paths.get(root, projectCreateDto.getProjectName(), DOT_BUSINESS, DOT_PROJECT));
    }

    private void downBaseSource(String projectName, List<ProjectCreateBaseSourceDto> projectCreateBaseSourceDtos) {
        for (ProjectCreateBaseSourceDto projectCreateBaseSourceDto : projectCreateBaseSourceDtos) {
            String sourceName = projectCreateBaseSourceDto.getSourceName();
            String version = projectCreateBaseSourceDto.getSourceVersion();
            String code = projectCreateBaseSourceDto.getSourceCode();
            File destinationFile = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(), code, version, sourceName).toFile();
            if (!destinationFile.exists()) {
                //资源不存在再去下载
                String id = projectCreateBaseSourceDto.getId();
                String type = projectCreateBaseSourceDto.getSourceType();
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
                    logger.error("[" + projectCreateBaseSourceDto.getAsName() + "]不存在,下载失败");
                }
            }
        }
        //写入关系引用文件
        String imlJson = JSON.toJSONString(projectCreateBaseSourceDtos);
        File baseSourceIml = Paths.get(globalProperties.getProject().getRootPath(), projectName, BIZ_PARENT_FOLDER, "base_source", "base_source.iml").toFile();
        FileUtil.writeString(imlJson, baseSourceIml, CharsetUtil.CHARSET_UTF_8);
    }

    private void writeDotProject(ProjectCreateDto projectCreateDto, Path path) {
        File file = path.toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * 迭代创建工程文件目录
     */
    private void createNode(ProjectNodeDto parentNode, ProjectNodeDto currentNode, String projectName) {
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
                writePom(path.toString(), classPathFilePath, projectName);
            } else {
                try {
                    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream(classPathFilePath);
                    if (inputStream != null) {
                        Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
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
            createNode(currentNode, childNode, projectName);
        }
    }

    private void writePom(String path, String classPathFilePath, String projectName) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        // 设置替换的参数
        String projectGroupId = "com.sunsheen";
        String projectVersion = "1.0-SNAPSHOT";
        String projectDescription = "测试样例工程";
        // 替换模板中的占位符
        String replacedXml = template.replace("${project-groupId}", projectGroupId)
                .replace("${project-artifactId}", projectName)
                .replace("${project-version}", projectVersion)
                .replace("${project-name}", projectName)
                .replace("${project-description}", projectDescription);
        FileUtil.writeString(replacedXml, path.toString(), "UTF-8");
    }

    /**
     * java 项目文件写入
     */
    private Restful operateJavaFile(MultipartFile file, String projectPath, String folder, String operate) {
        String fileName = file.getOriginalFilename();
        try {

            File javaFileFolder = Paths.get(projectPath, JAVA_PARENT_FOLDER, folder.replace(Matcher.quoteReplacement("."), Matcher.quoteReplacement(File.separator))).toFile();
            if (!javaFileFolder.exists()) {
                javaFileFolder.mkdirs();
            }
            File javaFile = Paths.get(javaFileFolder.getAbsolutePath(), fileName).toFile();

            if (OPERATE_TYPE_ADD.equals(operate) || OPERATE_TYPE_UPDATE.equals(operate)) {
                if (javaFile.exists()) {
                    //存再就删除
                    FileUtil.del(javaFile);
                }
                file.transferTo(javaFile);
            } else if (OPERATE_TYPE_DELETE.equals(operate)) {
                if (javaFile.exists()) {
                    FileUtil.del(javaFile);
                }
            } else {
                return Restful.builder().code(Restful.CODE_ERROR).msg("不支持的文件操作:[" + operate + "]").build();
            }
            return Restful.builder().msg("文件操作成功,操作:[" + operate + "]").build();
        } catch (IOException e) {
            logger.error("文件操作异常", e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("文件操作异常,操作:[" + operate + "]").build();
        }

    }

    /**
     * react 项目文件写入
     */
    private Restful operateReactFile(MultipartFile file, String projectPath, String folder, String operate) {
        String fileName = file.getOriginalFilename();
        Path path = Paths.get(projectPath, REACT_PARENT_FOLDER);
        if (StrUtil.isNotEmpty(folder)) {
            path = Paths.get(path.toFile().getAbsolutePath(), folder.replaceAll("\\.", File.separator));
        }
        File reactFileFolder = path.toFile();
        if (!reactFileFolder.exists()) {
            reactFileFolder.mkdirs();
        }
        File reactFile = Paths.get(reactFileFolder.getAbsolutePath(), fileName).toFile();
        if (OPERATE_TYPE_ADD.equals(operate) || OPERATE_TYPE_UPDATE.equals(operate)) {
            if (reactFile.exists()) {
                //存再就删除
                FileUtil.del(reactFile);
            }
            try {
                file.transferTo(reactFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (OPERATE_TYPE_DELETE.equals(operate)) {
            if (reactFile.exists()) {
                FileUtil.del(reactFile);
            }
        } else if (OPERATE_TYPE_REPLACE.equals(operate)) {
            if (!fileName.endsWith(".zip")) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("react工程替换,必须是zip文件").build();
            }

            if (!FileUtil.isDirEmpty(reactFileFolder)) {
                FileUtil.clean(reactFileFolder);
            }
            File tmpFile = createTmp(file, projectPath);
            tmpFile = Paths.get(tmpFile.getAbsolutePath(), file.getOriginalFilename().split("\\.")[0]).toFile();
            FileUtil.copyContent(tmpFile, reactFileFolder, true);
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

    private ProjectNodeDto buildFileTree(File folder, String rootFolderName) {
        ProjectNodeDto root = new ProjectNodeDto(rootFolderName, rootFolderName);
        if (BASE_PARENT_FOLDER.equals(rootFolderName)) {
            buildFileTree(folder, root, folder.toPath());
        } else {
            buildFileTree(folder, root, folder.getParentFile().toPath());
        }
        return root;
    }

    private void buildFileTree(File folder, ProjectNodeDto parentNode, Path basePath) {
        if (isExcludedFolder(folder.getName())) {
            return; // 排除指定文件夹
        }
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    ProjectNodeDto childNode = new ProjectNodeDto(getRelativePath(basePath, file.toPath()).toString(), file.getName());
                    parentNode.getDirectories().add(childNode);
                    buildFileTree(file, childNode, basePath);
                } else {
                    ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(getRelativePath(basePath, file.toPath()).toString(), file.getName());
                    parentNode.getFiles().add(fileNode);
                }
            }
        }
    }

    private static Path getRelativePath(Path basePath, Path filePath) {
        return basePath.relativize(filePath);
    }

    private static boolean isExcludedFolder(String folderName) {
        return folderName.equals(EXCLUDED_FOLDER_NAME);
    }
}
