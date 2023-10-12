package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface MaterialCodeService {

    Restful<String> getCode(String type, String... params);

}
