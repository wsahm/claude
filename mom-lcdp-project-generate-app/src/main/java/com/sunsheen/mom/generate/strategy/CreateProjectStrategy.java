/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.BaseProject;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import org.springframework.context.ApplicationContext;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author zhengfan
 * @date 2023年11月14日
 */
public interface CreateProjectStrategy<T extends BaseProject> {

    void createProject(ProjectCreateDto projectCreateDto);

    /**
     * 写入工程描述信息
     */
    default void writeDotProject(String rootPath, T projectCreateDto) {
        File file = Paths.get(rootPath, projectCreateDto.getProjectName(), ProjectConstants.DOT_BUSINESS,
                ProjectConstants.DOT_PROJECT).toFile();
        FileUtil.writeString(JSON.toJSONString(projectCreateDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    default void initJenkinsJob(ApplicationContext applicationContext, JenkinsService jenkinsService,
                                T projectCreateDto, String cloneUrl) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto, cloneUrl);
        jenkinsService.createJob(projectCreateDto.getProjectName(), template);
    }

    default void initRepository(RepositoryService repositoryService, RepositoryCodeService repositoryCodeService,
                                String rootPath, String projectName, String cloneUrl) {
        Path path = Paths.get(rootPath, projectName);
        // 初始化.git文件
        repositoryService.initGitDir(path);
        // 关联远程仓库
        repositoryService.relRemoteRepo(path, cloneUrl);
        // 提交代码
        repositoryCodeService.push(path.toString(), cloneUrl, ProjectConstants.FIRST_COMMIT_VALUE);
    }

    default ReposDto createRepos(RepositoryService repositoryService, String projectName, String description) {
        GogsCreateReposPo gogsCreateReposPo = new GogsCreateReposPo(projectName, description);
        gogsCreateReposPo.setPrivate(false);
        Restful<ReposDto> repos = repositoryService.createRepos(gogsCreateReposPo);
        return repos.getData();
    }

    /**
     * 创建工程结构
     */
    default void createDirectoriesAndFiles(ApplicationContext applicationContext, String rootPath, T projectCreateDto) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.PROJECT_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.PROJECT_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto);
        TreeNodeDto projectNodeDto = JSON.parseObject(template, TreeNodeDto.class);
        createDirectoriesAndFiles(applicationContext, rootPath, projectNodeDto, projectCreateDto);
    }

    default void createDirectoriesAndFiles(ApplicationContext applicationContext, String absolutePath, TreeNodeDto projectNodeDto,
                                           T projectCreateDto) {
        // 创建文件夹
        absolutePath = Paths.get(absolutePath, projectNodeDto.getCode()).toString();
        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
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
            InputStream inputStream = ResourceUtil
                    .getStreamSafe(ProjectConstants.TEMPLATE_CLASSPATH + fileNode.getCode());
            if (inputStream != null) {
                String template = IoUtil.read(inputStream, CharsetUtil.CHARSET_UTF_8);
                TemplateStrategy templateStrategy = applicationContext.getBean(fileNode.getCode(),
                        TemplateStrategy.class);
                template = templateStrategy.replace(template, projectCreateDto);
                FileUtil.writeString(template, file, CharsetUtil.CHARSET_UTF_8);
            }
        }
        // 递归创建子文件夹和文件
        for (TreeNodeDto childNode : projectNodeDto.getDirectories()) {
            createDirectoriesAndFiles(applicationContext, absolutePath, childNode, projectCreateDto);
        }
    }

}
