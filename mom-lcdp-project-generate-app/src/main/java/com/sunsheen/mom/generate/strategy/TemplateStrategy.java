package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;

import java.util.Map;

/**
 * 创建工程时,针对不同的魔板定义的策略模式
 * 若存在于classpath:template下，必须有对应实现类
 */
public interface TemplateStrategy {

    String replace(String content, BaseMetadata baseProjectMetadata, String... params);


    default String replace(String content, Map<String, String> params) {
        for (String key : params.keySet()) {
            String value = params.get(key);
            content = content.replace(key, value);
        }
        return content;
    }
}
