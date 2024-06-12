package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.dao.ResCntMapper;
import com.sunsheen.mom.base.source.pojo.entity.ResCnt;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;


@Slf4j
@RequiredArgsConstructor
@Service
public class ResCntService {
    @Resource
    private ResCntMapper resCntMapper;
    //    private ResCnt resCnt;
    private final ThreadPoolTaskExecutor executor;
//    final  executor;

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.HotRes> || created at 2023/8/3 11:19
     * @author LQ
     * @Describe 获取热门资源
     * @params []
     */
    public ResCnt getResCnt() throws ExecutionException, InterruptedException {
        long start = System.currentTimeMillis();
        Future<Integer> domainCnt = executor.submit(() -> resCntMapper.getDomainCnt());
        Future<Integer> sceneCnt = executor.submit(() -> resCntMapper.getSceneCnt());
        Future<Integer> sceneUnitCnt = executor.submit(() -> resCntMapper.getSceneUnitCnt());
        Future<Integer> objectCnt = executor.submit(() -> resCntMapper.getObjectCnt());
        Future<Integer> serviceCnt = executor.submit(() -> resCntMapper.getServiceCnt());
        Future<Integer> pageCompCnt = executor.submit(() -> resCntMapper.getPageCompCnt());
        Future<Integer> logicCompCnt = executor.submit(() -> resCntMapper.getLogicCompCnt());
        Future<Integer> busLogicCnt = executor.submit(() -> resCntMapper.getBusLogicCompCnt());
        Future<Integer> servCompCnt = executor.submit(() -> resCntMapper.getServCompCnt());
        Future<Integer> devCodeCnt = executor.submit(() -> resCntMapper.getDevCodeCnt());
        Future<Integer> npmCnt = executor.submit(() -> resCntMapper.getNpmCnt());
        Future<Integer> mavenCnt = executor.submit(() -> resCntMapper.getMavenCnt());
        ResCnt resCnt = new ResCnt();
        //域
        resCnt.setDomainCnt(domainCnt.get());
        //场景
        resCnt.setSceneCnt(sceneCnt.get());
        //场景单元
        resCnt.setSceneUnitCnt(sceneUnitCnt.get());
        //对象
        resCnt.setObjectCnt(objectCnt.get());
        //服务
        resCnt.setServiceCnt(serviceCnt.get());
        //页面构件
        resCnt.setPageCompCnt(pageCompCnt.get());
        //逻辑流构件
        resCnt.setLogicCompCnt(logicCompCnt.get());
        //业务逻辑流构件
        resCnt.setBusLogicCompCnt(busLogicCnt.get());
        //服务构件
        resCnt.setServCompCnt(servCompCnt.get());
        //代码库
        resCnt.setDevCodeCnt(devCodeCnt.get());
        //npm仓库
        resCnt.setNpmCnt(npmCnt.get());
        //maven仓库
        resCnt.setMavenCnt(mavenCnt.get());
        log.info("首页查询耗时：{}ms", System.currentTimeMillis() - start);
        return resCnt;
    }
}
