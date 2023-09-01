package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface DevopsService {

    Restful build(String projectName);

    Restful delSignal(String projectName, String appId);

    Restful addSignal(String projectName);

    Restful getSignal(String projectName);

    Restful clearSignal(String projectName);
}
