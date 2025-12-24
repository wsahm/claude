package com.sunsheen.mom.generate.strategy.impl.push;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.codec.Base64Encoder;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.strategy.PagePushStrategy;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;

/**
 * mom平台类型项目的页面发布
 */
@Slf4j
@Component(ProjectConstants.BASE_PAGE_PUSH)
public class BasePagePushStrategy implements PagePushStrategy {
    @Resource(name = ProjectConstants.ROOT_PATH)
    private String rootPath;
    @Resource
    private RepositoryCodeService repositoryCodeService;
    @Resource
    private DevopsService devopsService;

    @Override
    public void push(String projectName, List<ProjectPublishDto> publishDtos, String commitMsg, int i) {
        String workPath = PathFactory.getProjectFrontWork(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        // 判断该文件是否存在
        if (!FileUtil.exist(workPath)) {
            throw new DasException("项目[" + projectName + "]不存在");
        }
        // 校验该工程在Jenkins中是否存在构建，存在则不允许发布
        if (devopsService.isJobRun(StringFactory.getProjectDevopsName(projectName))) {
            throw new DasException("项目[" + projectName + "]正在构建中，请勿重复发布");
        }

        // 先pull代码
        Restful pullRestful = repositoryCodeService.pull(workPath, frontName);
        if (Restful.CODE_OK != pullRestful.getCode()) {
            throw new DasException(pullRestful.getMsg());
        }

        FileUtil.del(Paths.get(workPath, ProjectConstants.WEB_SRC_VIEWS_PARENT_FOLDER).toFile());
        // 遍历提交的所有文件
        for (ProjectPublishDto dto : publishDtos) {
            // 内容先url解码
            String code = URLDecoder.decode(dto.getCode(), StandardCharsets.UTF_8);
            // 将文件内容写入到前端传递的目录中
            FileUtil.writeString(code,
                    Paths.get(workPath, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB, dto.getPath()));
        }
        // 提交该项目
        Restful<Commit> restful = repositoryCodeService.commitAndPush(workPath, frontName, StrUtil.isBlank(commitMsg)?"前端发布": commitMsg);
        if (restful.getCode() == Restful.CODE_ERROR) {
            throw new BusinessException(restful.getMsg());
        }
        // 1构建
        if (i == 1) {
            devopsService.build(frontName);
        }
    }
}
