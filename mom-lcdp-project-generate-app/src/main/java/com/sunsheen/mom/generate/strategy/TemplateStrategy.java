package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.dto.project.create.BaseProject;

/**
 * 创建工程时,针对不同的魔板定义的策略模式
 */
public interface TemplateStrategy {

    String replace(String content, BaseProject projectCreateDto, String... params);
}
