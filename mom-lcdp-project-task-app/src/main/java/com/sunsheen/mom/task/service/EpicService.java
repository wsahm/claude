package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.EpicInfo;
import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface EpicService {
    // 根据史诗id查询关联关系
    Result getRelateByEpicId(String epicId);
    // 根据条件查询史诗
    Result getEpicByCondition(Map<String, Object> param);
    // 新增史诗
    Result addEpic(EpicInfo epicInfo);
    // 删除史诗
    Result deleteEpicById(String epicId);
    // 更新史诗
    Result updateEpic(EpicInfo epicInfo);
    // 获取前置史诗信息
    Result getPreEpicInfo(String epicId);
}
