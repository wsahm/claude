package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.pojo.entity.FlowDiagram;
import com.sunsheen.mom.design.pojo.entity.FlowDiagramTotal;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.repository.FlowDiagramRepository;
import com.sunsheen.mom.design.repository.FlowDiagramTotalRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.UseCaseDiagramRepository;
import com.sunsheen.mom.design.service.FlowDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class FlowDiagramServiceImpl implements FlowDiagramService {
    @Resource
    FlowDiagramRepository flowDiagramRepository;
    @Resource
    FlowDiagramTotalRepository flowDiagramTotalRepository;
    @Resource
    DrawioParser drawioParser;
    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Resource
    private DrawioBuilder drawioBuilder;
    @Autowired
    private SceneRepository sceneRepository;

    @Override
    public Restful getGeneralFlowTotalDiagram(String sceneId) {
        FlowDiagramTotal flowDiagramTotal = flowDiagramTotalRepository.findBySceneId(sceneId);
        // 如果没有图数据，生成图并返回
        if (flowDiagramTotal == null){
            Scene scene = sceneRepository.findById(sceneId).orElse(null);
            List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
            // 角色->用例图Set
            Set<Actor> actorSet = new HashSet<>();
            for (UseCaseDiagram useCaseDiagram : useCaseDiagramList){
                List<Actor> actors = drawioParser.getActors(useCaseDiagramRepository.findById(useCaseDiagram.getId()).get().getDiagramContent());
                if(actors != null) actorSet.addAll(actors);
            }
            for (Actor actor : actorSet){
                useCaseDiagramList.forEach(ucd->{
                    List<Actor> actors = drawioParser.getActors(ucd.getDiagramContent());
                    if(actors != null){
                        List<String> names = actors.stream().map(Actor::getName).toList();
                        if (names.contains(actor.getName())) actor.addDiagrams(ucd.getName());
                    }
                });
            }
            // 构建流程总图
            String result = null;
            if (scene != null) {
                result = buildFlowChartTotal(actorSet,scene.getName());
            }
            FlowDiagramTotal flowDiagramTotal1 = new FlowDiagramTotal();
            flowDiagramTotal1.setSceneId(sceneId);
            flowDiagramTotal1.setContent(result);
            FlowDiagramTotal save = flowDiagramTotalRepository.save(flowDiagramTotal1);
            return Restful.builder().data(save).build();
        }
        return Restful.builder().data(flowDiagramTotal).build();
    }

    public String buildFlowChartTotal(Set<Actor> actorSet,String sceneName){
        List<Actor> actorList = new ArrayList<>(actorSet);
        for (int i =0;i<actorList.size();i++){
            Actor actor = actorList.get(i);
            // 构建角色泳道
            drawioBuilder.addSwimmingLane(DrawioConstants.SWIMMING_LANE_ID_PREFIX+actor.getName(),actor.getName(),DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(i*120),DrawioConstants.SWIMMING_LANE_START_Y);
            // 在每个泳道下添加用例图元素
            for (int j = 0;j < actor.getDiagrams().size();j++){
                String diagrams = actor.getDiagrams().get(j);
                drawioBuilder.addSwimmingLaneElement(DrawioConstants.SWIMMING_LANE_ELEMENT_ID_PREFIX+diagrams+"_"+i,diagrams,DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(i *120)+20,DrawioConstants.SWIMMING_LANE_START_Y+70*(j+1));

            }
        }
        // 构建泳道标题
        drawioBuilder.addSwimmingLaneTitle(DrawioConstants.SWIMMING_LANE_TITLE_ID_PREFIX,sceneName,DrawioConstants.SWIMMING_LANE_COLUMN_START_X,DrawioConstants.SWIMMING_LANE_START_Y-30,120*actorSet.size());
        return drawioBuilder.generateXml();
    }

    @Override
    public Restful deleteFlowTotalDiagram(String sceneId) {
        flowDiagramTotalRepository.deleteFlowDiagramTotalBySceneId(sceneId);
        return Restful.builder().msg("删除总图成功").build();
    }

}
