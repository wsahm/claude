/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateHistoryDto;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import org.springframework.context.ApplicationContext;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author zhengfan
 * @date 2023年11月14日
 */
public interface CreateProjectStrategy<T extends BaseProjectCreateDto> {

    void createProject(T base);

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
}
