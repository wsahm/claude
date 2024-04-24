package com.sunsheen.mom.generate.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DomainUtil {


    public static Map<String, DomainMetadata> findDomain(String rootPath, String projectName, String code, String mainBizDomain, List<String> associateDomain) {
        File domain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String domainText = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, DomainMetadata> domainMap = JSON.parseObject(domainText, new TypeReference<>() {
        });

        Map<String, DomainMetadata> domainResult = new HashMap<>();
        if (StrUtil.isNotEmpty(code) && (code.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW) || code.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY))) {
            DomainMetadata domainMetadata = domainMap.get(code);
            domainResult.putIfAbsent(code, domainMetadata);
        }


        if (StrUtil.isNotEmpty(mainBizDomain)) {
            Object mainBizDomainData = domainMap.get(mainBizDomain);
            if (mainBizDomainData != null) {
                DomainMetadata domainMetadata = JSON.parseObject(mainBizDomainData.toString(), DomainMetadata.class);
                domainResult.putIfAbsent(mainBizDomain, domainMetadata);
            }
        }

        if (CollUtil.isNotEmpty(associateDomain)) {
            for (String ad : associateDomain) {
                if (ad.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY) || ad.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW)) {
                    DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(ad).toString(), DomainMetadata.class);
                    domainResult.putIfAbsent(ad, domainMetadata);
                }
            }
        }
        return domainResult;
    }

}
