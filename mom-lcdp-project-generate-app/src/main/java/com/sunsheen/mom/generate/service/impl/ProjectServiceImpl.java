package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.CmdUtil;
import com.sunsheen.mom.generate.pojo.dto.ProjectDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.properties.GenerateProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final static String POM_XML_VALUE = "pom.xml";
    private final static String PROJECT_TYPE_JAVA = "java";
    private final static String PROJECT_TYPE_REACT = "react";
    private final static String PROJECT_BUILD_WEB = "web";

    private final static String OPERATE_TYPE_DELETE = "delete";
    private final static String OPERATE_TYPE_ADD = "add";
    private final static String OPERATE_TYPE_UPDATE = "update";
    private final static String OPERATE_TYPE_REPLACE = "replace";

    private final static String SAVE_TMP_DIR = "tmp";
    private final static String BASE_PARENT_FOLDER = "src" + File.separator + "main" + File.separator;
    private final static String JAVA_PARENT_FOLDER = BASE_PARENT_FOLDER + "java";
    private final static String REACT_PARENT_FOLDER = BASE_PARENT_FOLDER + "react";

    private final static String PROJECT_CLASSPATH_PATH = "classpath:project/";
    private final static String PROJECT_FOLDER_JSON_PATH = PROJECT_CLASSPATH_PATH + "folder.json";

    private final GenerateProperties generateProperties;

    public ProjectServiceImpl(GenerateProperties generateProperties) {
        this.generateProperties = generateProperties;
    }

    @Override
    public Restful create(String projectName) {
        String fileContent = ResourceUtil.readUtf8Str(PROJECT_FOLDER_JSON_PATH);
        try {
            createDirectoriesAndFiles(generateProperties.getRootPath(), projectName, fileContent);
        } catch (Exception e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程创建失败").build();
        }
        return Restful.builder().msg("工程目录创建成功").build();
    }

    @Override
    public Restful operate(ProjectDto projectDto) {
        File project = Paths.get(generateProperties.getRootPath(), projectDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectDto.getProjectType())) {
            return operateJavaFile(projectDto.getFile(), project.getAbsolutePath(), projectDto.getFolder(), projectDto.getOperate());
        } else if (PROJECT_TYPE_REACT.equals(projectDto.getProjectType())) {
            return operateReactFile(projectDto.getFile(), project.getAbsolutePath(), projectDto.getFolder(), projectDto.getOperate());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("暂不支持" + projectDto.getProjectType() + "项目").build();
        }
    }

    @Override
    public Restful build(String projectName, String projectType) {
        File project = Paths.get(generateProperties.getRootPath(), projectName).toFile();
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
        File project = Paths.get(generateProperties.getRootPath(), projectName).toFile();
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
        File project = Paths.get(generateProperties.getRootPath(), projectName).toFile();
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

    /**
     * 打包整体项目(包含java和前端)
     */
    private Restful packageWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean", "package"};
        try {
            String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
            return Restful.builder().msg("打包成功").data(result).build();
        } catch (IOException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("打包失败").build();
        }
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
        try {
            String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
            return Restful.builder().msg("清理成功").data(result).build();
        } catch (IOException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("清理失败").build();
        }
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
        try {
            String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
            return Restful.builder().msg("编译成功").data(result).build();
        } catch (IOException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("编译失败").build();
        }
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
    public void createDirectoriesAndFiles(String root, String projectName, String json) throws IOException {
        ProjectNodeDto rootNode = new ProjectNodeDto(root);
        ProjectNodeDto projectNodeDto = JSON.parseObject(json, ProjectNodeDto.class);
        projectNodeDto.setName(projectName);
        createNode(rootNode, projectNodeDto, projectName);
    }

    /**
     * 迭代创建工程文件目录
     */
    private void createNode(ProjectNodeDto parentNode, ProjectNodeDto currentNode, String projectName) throws IOException {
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
                Files.copy(ResourceUtil.getStream(classPathFilePath), path, StandardCopyOption.REPLACE_EXISTING);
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
            File javaFileFolder = Paths.get(projectPath, JAVA_PARENT_FOLDER, folder.replaceAll("\\.", File.separator)).toFile();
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
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("文件操作异常,操作:[" + operate + "]").build();
        }

    }

    /**
     * react 项目文件写入
     */
    private Restful operateReactFile(MultipartFile file, String projectPath, String folder, String operate) {
        String fileName = file.getOriginalFilename();
        try {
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
                file.transferTo(reactFile);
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
        } catch (IOException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("文件操作异常,操作:[" + operate + "]").build();
        }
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

}
