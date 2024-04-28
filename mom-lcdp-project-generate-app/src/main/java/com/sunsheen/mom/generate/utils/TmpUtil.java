package com.sunsheen.mom.generate.utils;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.object.ObjectDataMetadata;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TmpUtil {

    /**
     * 延时清空临时目录(六十秒)
     *
     * @param rootPath    根目录
     * @param projectName 项目名
     */
    public static void cleanTmp(String rootPath, String projectName) {
        File tmp = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR).toFile();
        ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutorService.schedule((() -> {
            FileUtil.clean(tmp);
        }), 60, TimeUnit.SECONDS);
    }


    public static void copyObjectToTmp(String rootPath, String projectName, ObjectDataMetadata flowDataMetadata) {
        String objectDir = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIR).toString();
        Path tmpObjectDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName, ProjectConstants.OBJECT_DIR);
        FileUtil.mkdir(tmpObjectDir);
        if (flowDataMetadata == null) {
        	return ;
        }
        flowDataMetadata.getData().forEach(s -> {
            String fileName = s + ProjectConstants.SUFFIX_DATA_INFO;
            Path src = Paths.get(objectDir, fileName);
            if (!Paths.get(tmpObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, tmpObjectDir);
            }
        });
        flowDataMetadata.getRole().forEach(s -> {
            String fileName = s + ProjectConstants.SUFFIX_ROLE_INFO;
            Path src = Paths.get(objectDir, fileName);
            if (!Paths.get(tmpObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, tmpObjectDir);
            }
        });
        flowDataMetadata.getService().forEach(s -> {
            String fileName = s.getCode() + ProjectConstants.SUFFIX_SERVICE_INFO;
            Path src = Paths.get(objectDir, fileName);
            if (!Paths.get(tmpObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, tmpObjectDir);
            }
        });
    }
}
