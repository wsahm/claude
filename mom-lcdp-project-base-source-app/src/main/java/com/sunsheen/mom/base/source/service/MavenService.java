package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.dao.MavenMapper;
import com.sunsheen.mom.base.source.pojo.MavenDto;
import com.sunsheen.mom.base.source.pojo.entity.Maven;
import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class MavenService {


    private final MavenMapper mavenMapper;

    public MavenService(MavenMapper mavenMapper) {
        this.mavenMapper = mavenMapper;
    }

    public Result add(MavenDto mavenDto) {
        Maven maven = BeanUtil.copyProperties(mavenDto, Maven.class);
        maven.setId(StrUtil.uuid().replace("-", ""));
        long dateTime = new Date().getTime();
        maven.setCreateTime(dateTime);
        maven.setUpdateTime(dateTime);
        int i = mavenMapper.add(maven);
        Result result = new Result();
        if (i > 0) {
            return result.setOk(null);
        }
        return result.setErr(null);
    }

    public Result findAll() {
        List<Maven> mavens = mavenMapper.findAll();
        Result result = new Result();
        return result.setOk(mavens);
    }
}
