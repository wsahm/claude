package com.sunsheen.mom.base.source.utils;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
public class TmpUtil {

    public static void cleanTmp(String rootPath) {
        File tmp = Paths.get(rootPath).toFile();
        FileUtil.del(tmp);
    }

    public synchronized static void copyObjectToTmp(String rootPath, String projectName, List<Resource> data, String randomPath) {
        String objectDir = Paths.get(rootPath).toString();
        Path tmpObjectDir = Paths.get(rootPath, randomPath, projectName);
        Path dataObjectDir = Paths.get(tmpObjectDir.toString(), "object");
        Path unitObjectDir = Paths.get(tmpObjectDir.toString(), projectName);
        Path topObjectDir = Paths.get(tmpObjectDir.toString(), Constants.DOMAIN_FILENAME);
        FileUtil.mkdir(tmpObjectDir);
        FileUtil.mkdir(tmpObjectDir + File.separator + "object");
        FileUtil.mkdir(tmpObjectDir + File.separator + projectName);
        data.forEach(s -> {
            String fileName = s.getFileName();
            Path src = Paths.get(objectDir, s.getBucket(), s.getCode(), s.getVersion(), fileName);
            if ("data".equals(s.getBucket()) && !Paths.get(dataObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src,  dataObjectDir);
            } else if ("domain".equals(s.getBucket()) && !Paths.get(topObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src, topObjectDir);
            } else if (!Paths.get(unitObjectDir.toString(), fileName).toFile().exists()) {
                FileUtil.copy(src,  unitObjectDir);
            }
        });
    }
}
