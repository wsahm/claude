package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Maven;
import com.sunsheen.mom.base.source.repository.MavenRepository;
import com.sunsheen.mom.base.source.service.MavenService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MavenServiceImpl implements MavenService {

    private final MavenRepository mavenRepository;

    public Restful add(Maven maven) {
        maven.setId(StrUtil.uuid().replace("-", ""));
        long dateTime = new Date().getTime();
        maven.setCreateTime(dateTime);
        maven.setUpdateTime(dateTime);
        mavenRepository.save(maven);
        return Restful.builder().build();
    }

    public Restful findAll() {
        List<Maven> mavens = mavenRepository.findAll();
        return Restful.builder().data(mavens).build();
    }

    public Restful modify(Maven maven) {
        long dateTime = new Date().getTime();
        maven.setUpdateTime(dateTime);
        mavenRepository.save(maven);
        return Restful.builder().build();
    }

    public Restful deleteById(String[] ids) {
        for (String id : ids) {
            mavenRepository.deleteById(id);
        }
        return Restful.builder().build();

    }

    @Override
    public Restful<List<Maven>> findAll(BaseLimitDto limitDto) {
        List<Maven> mavens;
        if (StrUtil.isEmpty(limitDto.getName())) {
            mavens = mavenRepository.findAll();
        } else {
            mavens = mavenRepository.findByArtifactIdLike('%' + limitDto.getName() + '%');
        }
        return Restful.<List<Maven>>builder().data(mavens).build();
    }
}
