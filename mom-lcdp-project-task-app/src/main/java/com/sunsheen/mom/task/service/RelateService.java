package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface RelateService {
    // 新增关联关系
    Result addRelate(Map<String, Object> param);
}
