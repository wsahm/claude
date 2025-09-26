package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;

import java.io.IOException;
import java.util.List;


public interface PageDesignService {

    Restful getRecommandList();

    Restful getContent(RecommendRequest recommendRequest) throws IOException;
}
