package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;
import com.sunsheen.mom.design.pojo.entity.PageDesignPL;
import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import com.sunsheen.mom.design.pojo.entity.PageDesignView;

import java.io.IOException;
import java.util.List;


public interface PageDesignService {

    Restful getRecommandList();

    Restful getContent(RecommendRequest recommendRequest) throws IOException;

    PageDesignView getView(String UseCaseDiagramId);

    Restful saveView(PageDesignView pageDesignView);

    Restful getPL(String itemId);

    Restful savePL(PageDesignPL pageDesignPL);

    Restful getSA(String itemId);

    Restful saveSA(PageDesignSA pageDesignSA);
    
    /**
     * 将PL和PG内容创建为文件并压缩为压缩包
     * @param useCaseDiagramId 用例图ID
     * @return 压缩包文件的字节数组
     */
    byte[] createAndZipFiles(String useCaseDiagramId) throws IOException;
}