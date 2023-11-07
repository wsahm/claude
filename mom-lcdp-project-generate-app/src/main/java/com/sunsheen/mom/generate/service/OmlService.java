package com.sunsheen.mom.generate.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;

import java.nio.file.Paths;

public interface OmlService {

    void add(String projectName, String code, String name, String belong);

    OmlMetadata.Reference delete(String projectName, String code);

    OmlMetadata.Reference get(String projectName, String code);

    default OmlMetadata readOml(String rootPath, String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        OmlMetadata metadata = JSON.parseObject(text, OmlMetadata.class);
        return metadata;
    }

    default void writeOml(OmlMetadata metadata, String rootPath, String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        FileUtil.writeString(JSON.toJSONString(metadata), path, CharsetUtil.CHARSET_UTF_8);
    }
}
