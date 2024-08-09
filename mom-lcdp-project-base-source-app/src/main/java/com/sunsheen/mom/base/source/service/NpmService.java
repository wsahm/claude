package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Npm;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;

import java.util.List;

public interface NpmService {
    Restful add(Npm npmDto);

    Restful findAll();

    Restful modify(Npm Npm);

    Restful deleteById(String[] ids);

	Restful<List<Npm>> findAll(BaseLimitDto limitDto);
}
