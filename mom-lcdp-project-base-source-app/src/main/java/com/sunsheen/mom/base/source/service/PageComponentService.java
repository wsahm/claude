package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;

import java.util.List;

public interface PageComponentService {
    Restful findAll();

    Restful<List<PageComponentVo>> findAll(BaseLimitDto limitDto);
}
