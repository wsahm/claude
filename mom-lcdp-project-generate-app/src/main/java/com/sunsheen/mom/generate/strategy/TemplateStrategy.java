package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;

/**
 * 创建工程时,针对不同的魔板定义的策略模式
 */
public interface TemplateStrategy {

    String replace(String content, BaseProjectCreateDto projectCreateDto, String... params);
}
