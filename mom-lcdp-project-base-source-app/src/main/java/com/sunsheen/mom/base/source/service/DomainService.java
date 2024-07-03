package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;

public interface DomainService {

    Restful count(List<String> skip);

    Restful tree(List<String> skip);
}
