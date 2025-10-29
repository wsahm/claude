package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;
import com.sunsheen.mom.design.pojo.entity.PageDesignPL;
import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import com.sunsheen.mom.design.pojo.entity.PageDesignView;

import java.io.IOException;
import java.util.List;


public interface PageDesignService {

    Restful getRecommandList(String projectId,String name,String type);

    Restful getContent(RecommendRequest recommendRequest) throws IOException;

    PageDesignView getView(String UseCaseDiagramId);

    Restful saveView(PageDesignView pageDesignView);

    Restful getPL(String itemId);

    Restful savePL(PageDesignPL pageDesignPL);

    Restful getSA(String itemId);

    Restful saveSA(PageDesignSA pageDesignSA);

    byte[] createAndZipFiles(String useCaseDiagramId,String taskId) throws IOException;

    Restful deletePL(String id);

    Restful deleteSA(String id);
}