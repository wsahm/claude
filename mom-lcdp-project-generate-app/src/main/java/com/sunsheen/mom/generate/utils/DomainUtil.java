package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;

public class DomainUtil {


    public static Map<String, DomainMetadata> findDomain(String rootPath, String projectName, String code, String mainBizDomain, List<String> associateDomain) {
        File domain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String domainText = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, DomainMetadata> domainMap = JSON.parseObject(domainText, new TypeReference<>() {
        });

        Map<String, DomainMetadata> domainResult = new HashMap<>();
        if (StrUtil.isNotEmpty(code) && (code.startsWith(Constants.DOMAIN_CODE_PREFIX_YW) || code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY))) {
            DomainMetadata domainMetadata = domainMap.get(code);
            domainResult.putIfAbsent(code, domainMetadata);
        }


        if (StrUtil.isNotEmpty(mainBizDomain)) {
            DomainMetadata domainMetadata = domainMap.get(mainBizDomain);
            if (domainMetadata != null) {
                domainResult.putIfAbsent(mainBizDomain, domainMetadata);
            }
        }

        if (CollUtil.isNotEmpty(associateDomain)) {
            for (String ad : associateDomain) {
                if (ad.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY) || ad.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
                    DomainMetadata domainMetadata = domainMap.get(ad);
                    domainResult.putIfAbsent(ad, domainMetadata);
                }
            }
        }
        return domainResult;
    }

}
