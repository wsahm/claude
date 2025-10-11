package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.AnalysisDesignPicture;
import com.sunsheen.mom.design.repository.AnalysisDesignPictureRespository;
import com.sunsheen.mom.design.service.AnalysisDesignPictureService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class AnalysisDesignPictureImpl implements AnalysisDesignPictureService {
    @Resource
    private AnalysisDesignPictureRespository analysisDesignPictureRespository;

    @Override
    public Restful saveOrUpdateByItermId(String itermId, String type, String data){
        Restful restful = new Restful();
        AnalysisDesignPicture analysisDesignPicture = analysisDesignPictureRespository.getAnalysisDesignPictureByTypeAndItermId(type, itermId);
        if (analysisDesignPicture==null){
            analysisDesignPicture = new AnalysisDesignPicture();
            analysisDesignPicture.setItermId(itermId);
            analysisDesignPicture.setType(type);
            analysisDesignPicture.setBase64Data(data);
            analysisDesignPictureRespository.save(analysisDesignPicture);
            restful.setMsg("保存成功！");
            return restful;

        }
        else {
            analysisDesignPicture.setBase64Data(data);
            analysisDesignPictureRespository.save(analysisDesignPicture);
            restful.setMsg("更新成功！");
            return restful;
        }
    }

    @Override
    public Restful queryByItermId(String itermId, String type){
        Restful restful = new Restful();
        AnalysisDesignPicture analysisDesignPicture = analysisDesignPictureRespository.getAnalysisDesignPictureByTypeAndItermId(type, itermId);
        if (analysisDesignPicture==null){
            restful.setMsg("未查找到相关图片数据！");
            return restful;

        }
        else {
            restful.setData(analysisDesignPicture.getBase64Data());
            restful.setMsg("查询成功！");
            return restful;
        }
    }
}
