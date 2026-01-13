package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface ResourceComponentService {
    Restful<?> updateComponentDescriptions(List<MomResourceComponentExcelDTO> excelDataList);

    Restful<File> exportComponentReport();

    File downloadAllResourcesAsZip();

    /**
     * 导出业务构件使用说明
     * @param file
     * @return
     */
    Restful<File> exportComponentReportByExcel(MultipartFile file) throws IOException;
}