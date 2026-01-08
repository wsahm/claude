package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.common.pojo.Restful;

import java.io.File;
import java.util.List;

public interface ResourceComponentService {
    Restful<?> updateComponentDescriptions(List<MomResourceComponentExcelDTO> excelDataList);

    Restful<File> exportComponentReport();
}
