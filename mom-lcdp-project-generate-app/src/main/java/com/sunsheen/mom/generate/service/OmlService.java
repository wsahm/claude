package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface OmlService {
    Restful belong(String projectName, String code);

    Restful pageAll(String projectName);
}
