package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;

public interface DomainService {

    Restful count(List<String> skip);

    Restful tree(List<String> skip, String condition);

    Restful create(Resource resource);

    Restful update(Resource resource);

    Restful findReference(String id);

    Restful delete(String id);

    Restful treeIndustry(List<String> skip, String condition, String id);

    Restful<List<Industry>> getType();
}
