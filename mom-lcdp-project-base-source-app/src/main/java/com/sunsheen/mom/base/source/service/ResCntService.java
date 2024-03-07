package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.dao.ResCntMapper;
import com.sunsheen.mom.base.source.pojo.entity.ResCnt;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;


@Service
public class ResCntService {
    @Resource
    private ResCntMapper resCntMapper;
    private ResCnt resCnt;

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.HotRes> || created at 2023/8/3 11:19
     * @author LQ
     * @Describe 获取热门资源
     * @params []
     */
    public ResCnt getResCnt() {

        try {
            resCnt=new ResCnt();
            //域
            resCnt.setDomainCnt(resCntMapper.getDomainCnt());
            //场景
            resCnt.setSceneCnt(resCntMapper.getSceneCnt());
            //场景单元
            resCnt.setSceneUnitCnt(resCntMapper.getSceneUnitCnt());
            //对象
            resCnt.setObjectCnt(resCntMapper.getObjectCnt());
            //服务
            resCnt.setServiceCnt(resCntMapper.getServiceCnt());
            //页面构件
            resCnt.setPageCompCnt(resCntMapper.getPageCompCnt());
            //逻辑流构件
            resCnt.setLogicCompCnt(resCntMapper.getLogicCompCnt());
            //业务逻辑流构件
            resCnt.setBusLogicCompCnt(resCntMapper.getBusLogicCompCnt());
            //服务构件
            resCnt.setServCompCnt(resCntMapper.getServCompCnt());
            //代码库
            resCnt.setDevCodeCnt(resCntMapper.getDevCodeCnt());
            return resCnt;
        } catch (Exception e) {
            throw e;
        }
    }
}
