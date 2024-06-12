package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.dao.NpmMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.NpmService;
import com.sunsheen.mom.common.pojo.dto.NpmDto;
import com.sunsheen.mom.common.pojo.entity.Maven;
import com.sunsheen.mom.common.pojo.entity.Npm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
@Service
@RequiredArgsConstructor
public class NpmServiceImpl implements NpmService {

    private final NpmMapper npmMapper;
    @Override
    public Result add(NpmDto npmDto) {
        Npm npm = BeanUtil.copyProperties(npmDto, Npm.class);
        npm.setId(StrUtil.uuid().replace("-", ""));
        long dateTime = new Date().getTime();
        npm.setCreateTime(dateTime);
        npm.setUpdateTime(dateTime);
        int i = npmMapper.add(npm);
        Result result = new Result();
        if (i > 0) {
            return result.setOk(null);
        }
        return result.setErr(null);
    }

    @Override
    public Result findAll() {
        List<Npm> npms = npmMapper.findAll();
        Result result = new Result();
        return result.setOk(npms);
    }

    @Override
    public Result modify(Npm npm) {
        long dateTime = new Date().getTime();
        npm.setUpdateTime(dateTime);
        int i = npmMapper.modify(npm);
        Result result = new Result();
        if (i > 0) {
            return result.setOk(null);
        }
        return result.setErr(null);
    }

    @Override
    public Result deleteById(String[] ids) {
        Result result = new Result();
        if(ids.length<=0){
            return result.setErr(null);
        }
        for (String id : ids) {
            int i = npmMapper.deleteById(id);
            if(i<0)return result.setErr(null);
        }
        return result.setOk(null);
    }
}
