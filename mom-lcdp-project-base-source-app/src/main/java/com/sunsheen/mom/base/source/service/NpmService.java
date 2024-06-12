package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.common.pojo.dto.NpmDto;
import com.sunsheen.mom.common.pojo.entity.Maven;
import com.sunsheen.mom.common.pojo.entity.Npm;

import java.util.List;

public interface NpmService {
    public Result add(NpmDto npmDto);

    public Result findAll();

    public Result modify(Npm Npm);

    public Result deleteById(String[] ids);
}
