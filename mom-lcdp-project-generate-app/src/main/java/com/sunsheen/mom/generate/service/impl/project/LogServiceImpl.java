/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.AppUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.LogService;

import cn.hutool.core.collection.CollUtil;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
@Service
public class LogServiceImpl implements LogService {

    private final String rootPath;

    public LogServiceImpl(GlobalProperties globalProperties) {
        rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful list(String projectName, int pageNum, int pageSize) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File file = Paths.get(frontWork, frontName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_LOG).toFile();
        List<String> data = FileUtil.readUtf8Lines(file);
        CollUtil.reverse(data);
        pageNum = Math.max((pageNum - 1), 0);
        List<String> result = CollUtil.page(pageNum, pageSize, data);
        return Restful.builder().data(result).build();
    }

    @Override
    public Restful systemLog() {
        Path log = Paths.get(AppUtil.getHome(), Constants.LOGS);
        File[] logFile = FileUtil.ls(log);
        List<File> result = Arrays.stream(logFile).filter(file -> file.getName().endsWith(Constants.LOG) || file.getName().endsWith(Constants.ZIP)).sorted((file1, file2) -> Long.compare(file2.lastModified(), file1.lastModified())).toList();
        return Restful.builder().count(result.size()).data(result).build();
    }

    @Override
    public Restful readLog(String fileName, Integer limit) {
        File log = Paths.get(AppUtil.getHome(), Constants.LOGS, fileName).toFile();
        List<String> logList = FileUtil.readUtf8Lines(log);
        Collections.reverse(logList);
        limit = Math.min(limit, logList.size());
        List<String> result = CollUtil.page(0, limit, logList);
        return Restful.builder().count(logList.size()).data(result).build();
    }

    @Override
    public Restful<File> download(String fileName) {
        File log = Paths.get(AppUtil.getHome(), Constants.LOGS, fileName).toFile();
        return Restful.<File>builder().data(log).build();
    }

}
