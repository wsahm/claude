package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Npm;
import com.sunsheen.mom.common.pojo.Restful;

public interface NpmService {
    Restful add(Npm npmDto);

    Restful findAll();

    Restful modify(Npm Npm);

    Restful deleteById(String[] ids);
}
