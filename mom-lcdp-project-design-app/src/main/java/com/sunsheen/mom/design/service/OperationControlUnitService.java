package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.OperationControlViewUnit;

import java.util.List;

public interface OperationControlUnitService {
    List<OperationControlViewUnit> getNameAndCode(String content);

    List<String> getNodesName(String content);
}
