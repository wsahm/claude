package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.Optional;

@Service
public class OmlUtil {

    public static void add(String rootPath, String projectName, String code, String name, String belong) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference ref = new OmlMetadata.Reference();
        ref.setName(name);
        ref.setCode(code);
        ref.setBelong(belong);
        metadata.getReference().put(code, ref);
        writeOml(metadata, rootPath, projectName);
    }

    public static OmlMetadata.Reference delete(String rootPath, String projectName, String code) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference delete = metadata.getReference().get(code);
        metadata.getReference().remove(code);
        writeOml(metadata, rootPath, projectName);
        return delete;
    }

    public static OmlMetadata.Reference get(String rootPath, String projectName, String code) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference ref = metadata.getReference().get(code);
        return ref;
    }

    public static String findBelong(String rootPath, String projectName, String code) {
        return Optional.ofNullable(get(rootPath, projectName, code)).map(OmlMetadata.Reference::getBelong).orElse("");
    }

    public static OmlMetadata readOml(String rootPath, String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        String text = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        OmlMetadata metadata = JSON.parseObject(text, OmlMetadata.class);
        return Optional.ofNullable(metadata).orElse(new OmlMetadata());
    }

    public static void writeOml(OmlMetadata metadata, String rootPath, String projectName) {
        String path = Paths.get(rootPath, projectName, ProjectConstants.DOT_OML_RELATIVE_PATH).toString();
        FileUtil.writeString(JSON.toJSONString(metadata), path, CharsetUtil.CHARSET_UTF_8);
    }


    public static String findBelongDomain(OmlMetadata omlMetadata, String code) {
        if (code.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW)) {
            return code;
        }
        String belong = omlMetadata.getReference().get(code).getBelong();
        return findBelongDomain(omlMetadata, belong);
    }

    public static String findBelongSubDomain(OmlMetadata omlMetadata, String code) {
        if (code.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            return code;
        }
        String belong = omlMetadata.getReference().get(code).getBelong();
        return findBelongDomain(omlMetadata, belong);
    }
}
