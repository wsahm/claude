package com.sunsheen.mom.design.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.SceneUnit;
import com.sunsheen.mom.design.pojo.vo.SceneInfoVo;
import com.sunsheen.mom.design.pojo.vo.SceneUnitInfoVo;
import com.sunsheen.mom.design.pojo.vo.SceneUnitVo;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.SceneUnitRepository;
import com.sunsheen.mom.design.service.SceneService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SceneServiceImpl implements SceneService {
    @Resource
    SceneRepository sceneRepository;
    @Resource
    SceneUnitRepository sceneUnitRepository;

    @Override
    public Restful getscennDescription(String id) {
        Scene scene = sceneRepository.findById(id).get();
        SceneInfoVo sceneInfoVo = new SceneInfoVo();
        BeanUtil.copyProperties(scene,sceneInfoVo);
        String[] itemsArray = scene.getBusinessRules().split("(?=\\d+\\.)");
        sceneInfoVo.setBusinessRuleList(Arrays.asList(itemsArray));
        // 流程图节点设置类型
//        sceneInfoVo.setFlowChart(sceneInfoVo.getFlowChart().replace("\"type\": \"start\"", "\"type\": \"circle\"")
//                .replace("\"type\": \"end\"","\"type\": \"circle\"")
//                .replace("\"type\": \"node\"","\"type\": \"rect\"")
//                .replace("\"type\": \"connection\"","\"type\": \"polyline\""));
        return Restful.builder().data(sceneInfoVo).build();
    }

    @Override
    public Restful getSceneUnitList(String sceneId) {
        List<SceneUnit> sceneUnitList = sceneUnitRepository.findBySceneId(sceneId);
        List<SceneUnitVo> vos= new ArrayList<>();
        sceneUnitList.forEach(x->{
            vos.add(new SceneUnitVo(x.getId(),x.getName()));
        });
        return Restful.builder().data(vos).build();
    }

    @Override
    public Restful getSceneUnitDetail(String sceneUnitId) {
        SceneUnit sceneUnit = sceneUnitRepository.findById(sceneUnitId).get();
        SceneUnitInfoVo sceneUnitInfoVo = new SceneUnitInfoVo();
        BeanUtil.copyProperties(sceneUnit,sceneUnitInfoVo);
        return Restful.builder().data(sceneUnitInfoVo).build();
    }
}
