package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataDto;
import com.sunsheen.mom.generate.pojo.vo.reference.ObjectReferenceVo;

import java.util.List;

public interface DataService {

    Restful getAll(String projectName, String parentCode);

    Restful create(DataDto dataSaveDto);

    Restful update(DataDto dataSaveDto);

    Restful<List<ObjectReferenceVo>> findReference(String projectName, String code);

    Restful delete(String projectName, String code, List<String> reference);
}
