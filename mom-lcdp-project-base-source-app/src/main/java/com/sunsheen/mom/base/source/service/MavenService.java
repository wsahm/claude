package com.sunsheen.mom.base.source.service;


import com.sunsheen.mom.base.source.pojo.entity.Maven;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;

import java.util.List;

public interface MavenService {

    Restful add(Maven mavenDto);

    Restful findAll();

    Restful modify(Maven maven);

    Restful deleteById(String[] ids);

    Restful<List<Maven>> findAll(BaseLimitDto limitDto);
}
