package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.dao.MavenMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.entity.Maven;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class MavenService {


    @Resource
    private MavenMapper mavenMapper;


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
    public Result modify(Maven maven) {
//        Maven maven = BeanUtil.copyProperties(mavenDto, Maven.class);
        System.out.println(maven);
        long dateTime = new Date().getTime();
        maven.setUpdateTime(dateTime);
        int i = mavenMapper.modify(maven);
        Result result = new Result();
        if (i > 0) {
            return result.setOk(null);
        }
        return result.setErr(null);
    }

    public Result deleteById(String[] ids) {


        Result result = new Result();
        if(ids.length<=0){
            return result.setErr(null);
        }
        for (String id : ids) {
            int i = mavenMapper.deleteById(id);
            if(i<0)return result.setErr(null);
        }
        return result.setOk(null);

    }
}
