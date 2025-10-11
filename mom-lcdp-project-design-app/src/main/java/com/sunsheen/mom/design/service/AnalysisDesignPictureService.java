package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface AnalysisDesignPictureService {
    Restful saveOrUpdateByItermId(String itermId, String type, String data);

    Restful queryByItermId(String itermId, String type);
}
