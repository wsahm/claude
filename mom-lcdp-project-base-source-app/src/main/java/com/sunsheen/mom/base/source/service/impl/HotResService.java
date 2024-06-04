package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.base.source.dao.HotResMapper;
import com.sunsheen.mom.base.source.pojo.entity.HotRes;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotResService {
    @Resource
    private HotResMapper hotResMapper;

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.HotRes> || created at 2023/8/3 11:19
     * @author LQ
     * @Describe 获取热门资源
     * @params []
     */
    public List<HotRes> getHotResList(int pageNum, int pageSize) {
        try {
            List<HotRes> hotRes = hotResMapper.getHotResList((pageNum - 1) * pageSize);
            return CollUtil.page(pageNum - 1, pageSize, hotRes);
        } catch (Exception e) {
            throw e;
        }
    }
}
