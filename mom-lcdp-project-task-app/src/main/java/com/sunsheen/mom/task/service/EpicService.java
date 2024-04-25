package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface EpicService {
    // 根据史诗id查询关联关系
    Result getRelateByEpicId(String epicId);
}
