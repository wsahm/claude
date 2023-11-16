package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectHistory;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service(ProjectConstants.PROJECT_MODE_HISTORY)
public class HistoryProjectCreateStrategy implements CreateProjectStrategy<ProjectHistory> {

    private static final Logger logger = LoggerFactory.getLogger(BaseSourceProjectCreateStrategy.class);

    private final GlobalProperties globalProperties;

    private final RepositoryCodeService repositoryCodeService;

    private final ApplicationContext applicationContext;

    private final String rootPath;

    public HistoryProjectCreateStrategy(GlobalProperties globalProperties, RepositoryCodeService repositoryCodeService,
                                        ApplicationContext applicationContext) {
        this.globalProperties = globalProperties;
        this.repositoryCodeService = repositoryCodeService;
        this.applicationContext = applicationContext;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public void createProject(ProjectCreateDto projectCreateDto) {
        ProjectHistory projectHistory = BeanUtil.copyProperties(projectCreateDto, ProjectHistory.class);
        String projectName = projectHistory.getProjectName();
        ProjectListVo projectListVo = projectHistory.getProjectListVo();
        String sourceType = projectListVo.getSourceType();
        if (ProjectListVo.SOURCE_TYPE_GOGS.equals(sourceType)) {
            // 从git上拉取
            repositoryCodeService.clone(rootPath, projectListVo.getProjectName(), true);
            // 更改工程名称
            Path path = Paths.get(rootPath, projectListVo.getProjectName());
            FileUtil.rename(path, projectName, false);
        } else {
            Path newPath = Paths.get(rootPath, projectName);
            Path oldPath = Paths.get(rootPath, projectListVo.getProjectName());
            FileUtil.copyContent(oldPath, newPath);
        }
        //删除.git文件
        File gitFile = Paths.get(rootPath, projectName, ProjectConstants.PROJECT_GIT_FOLDER).toFile();
        FileUtil.del(gitFile);
        //重写~/.business/.project文件
        ProjectUtil.writeDotProject(rootPath, projectHistory);
        //重新编译.oml
        OmlUtil.buildOml(applicationContext, rootPath, projectName);
        //修改Bootstrap.java文件里的包名和付目录的名字
        updBootstrapJava(projectListVo.getProjectName(), projectName);
        //修改application.yml文件
        updApplicationYml(projectListVo.getProjectName(), projectName);
    }

    private void updBootstrapJava(String oldProjectName, String newProjectName) {
        Path java = Paths.get(rootPath, oldProjectName, ProjectConstants.JAVA_PARENT_FOLDER);
        List<File> files = FileUtil.loopFiles(java, pathname -> {
            String fileName = pathname.getName();
            if (fileName.equals(ProjectConstants.BOOTSTRAP_JAVA)) {
                return true;
            }
            return false;
        });
        if (files.size() != 1) {
            logger.error("启动类不止1个或0个.");
            throw new IllegalArgumentException("启动类不止1个或0个.");
        }
        File file = files.get(0);
        String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        text = text.replace(oldProjectName, newProjectName);
        FileUtil.writeString(text, file, CharsetUtil.CHARSET_UTF_8);
        //修改Bootstrap.java文件上层的包名
        File parentFile = file.getParentFile();
        FileUtil.rename(parentFile, newProjectName, false);
    }

    private void updApplicationYml(String oldProjectName, String newProjectName) {
        File application = Paths.get(rootPath, newProjectName, ProjectConstants.BASE_PARENT_FOLDER,
                ProjectConstants.RESOURCES, ProjectConstants.APPLICATION_YML).toFile();
        String text1 = FileUtil.readString(application, CharsetUtil.CHARSET_UTF_8);
        text1 = text1.replace(oldProjectName, newProjectName);
        FileUtil.writeString(text1, application, CharsetUtil.CHARSET_UTF_8);
    }
}
