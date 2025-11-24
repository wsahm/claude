package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.FlowDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;

    @Override
    public Restful getGeneralFlowTotalDiagram(String sceneId) {
        FlowDiagramTotal flowDiagramTotal = getFlowDiagramTotal(sceneId);
        return Restful.builder().data(flowDiagramTotal).build();
    }

    public FlowDiagramTotal getFlowDiagramTotal(String sceneId) {
        FlowDiagramTotal flowDiagramTotal = flowDiagramTotalRepository.findBySceneId(sceneId);
        // 如果没有图数据，生成图并返回
        if (flowDiagramTotal == null){
            Scene scene = sceneRepository.findById(sceneId).orElse(null);
            List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
            // 角色->用例图Set  收集场景下所有用例图中的角色
            Set<Actor> actorSet = new HashSet<>();
            for (UseCaseDiagram useCaseDiagram : useCaseDiagramList){
                List<Actor> actors = drawioParser.getActors(useCaseDiagram.getDiagramContent());
                if(actors != null) actorSet.addAll(actors);
            }

            for (Actor actor : actorSet){
                useCaseDiagramList.forEach(ucd->{
                    List<Actor> actors = drawioParser.getActors(ucd.getDiagramContent());
                    if(actors != null){
                        List<String> names = actors.stream().map(Actor::getName).toList();

                        // 如果当前图中的角色可以对应上，将当前图中相关数据添加到 actor 下
                        if (names.contains(actor.getName())) {
                            List<Element> derivativeSystemUseCases = drawioParser.getDerivativeSystemUseCase(ucd.getDiagramContent());

                            // 对于每个确认用例，前缀添加用例图名，且如果所属角色对应，添加到角色下
                            derivativeSystemUseCases.forEach(derivativeSystemUseCase->{
                                Element parentByLevel = drawioParser.getParentByLevel(derivativeSystemUseCase, ucd.getDiagramContent(), 3);
                                String belongActorName = parentByLevel.getAttributeValue("value");

                                // 如果所属角色对应待添加数据角色
                                if (belongActorName.equals(actor.getName())){
                                    actor.addDiagrams(ucd.getName()+"-"+derivativeSystemUseCase.getAttributeValue("value"));
                                }
                            });
                        }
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
            return flowDiagramTotalRepository.save(flowDiagramTotal1);
        }
        return flowDiagramTotal;
    }

    public String buildFlowChartTotal(Set<Actor> actorSet,String sceneName){
        List<Actor> actorList = new ArrayList<>(actorSet);
        for (int i =0;i<actorList.size();i++){
            Actor actor = actorList.get(i);
            // 构建角色泳道
            drawioBuilder.addSwimmingLane(DrawioConstants.SWIMMING_LANE_ID_PREFIX+actor.getName(),actor.getName(),DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(i*DrawioConstants.SWIMMINGLANE_WIDTH),DrawioConstants.SWIMMING_LANE_START_Y);
            // 在每个泳道下添加用例图元素
            for (int j = 0;j < actor.getDiagrams().size();j++){
                String diagrams = actor.getDiagrams().get(j);
                drawioBuilder.addSwimmingLaneElement(DrawioConstants.SWIMMING_LANE_ELEMENT_ID_PREFIX+diagrams+"_"+i,diagrams,DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(i *DrawioConstants.SWIMMINGLANE_WIDTH)+20,DrawioConstants.SWIMMING_LANE_START_Y+70*(j+1));

            }
        }
        // 构建泳道标题
        drawioBuilder.addSwimmingLaneTitle(DrawioConstants.SWIMMING_LANE_TITLE_ID_PREFIX,sceneName,DrawioConstants.SWIMMING_LANE_COLUMN_START_X,DrawioConstants.SWIMMING_LANE_START_Y-30,DrawioConstants.SWIMMINGLANE_WIDTH*actorSet.size());
        return drawioBuilder.generateXml();
    }

    @Override
    @Transactional
    public Restful deleteFlowTotalDiagram(String sceneId) {
        flowDiagramTotalRepository.deleteFlowDiagramTotalBySceneId(sceneId);
        return Restful.builder().msg("删除总图成功").build();
    }

    @Override
    @Transactional
    public Restful getFlowDiagram(String useCaseDiagramId) {
        FlowDiagram byUseCaseDiagramId = flowDiagramRepository.findByUseCaseDiagramId(useCaseDiagramId);
        if (byUseCaseDiagramId!=null){
            return Restful.builder().data(byUseCaseDiagramId).build();
        }
        // 获取角色、生成泳道
        UseCaseDiagram useCaseDiagram = useCaseDiagramRepository.findById(useCaseDiagramId).orElse(null);
        List<Actor> actors1 = drawioParser.getActors(useCaseDiagram.getDiagramContent());
        List<Actor> actors = actors1.stream().distinct().toList();
        for (int i = 0;i<actors.size();i++){
            drawioBuilder.addSwimmingLane(DrawioConstants.SWIMMING_LANE_ID_PREFIX+actors.get(i).getName(),actors.get(i).getName(),DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(i*DrawioConstants.SWIMMINGLANE_WIDTH),DrawioConstants.SWIMMING_LANE_START_Y);
            // 添加确认系统用例
            List<Element> derivativeSystemUseCaseList = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent(), DrawioConstants.ACTOR_TYPE);
            // 遍历每个确认系统用例，查询其角色是否与当前角色对应
            int finalI = i;
            derivativeSystemUseCaseList.forEach(ds->{
                Map<String, Element> stringElementMap = drawioParser.getelementMap(useCaseDiagram.getDiagramContent());
                Element parentByLevel = drawioParser.getParentByLevel(ds, stringElementMap, 3);
                // 如果确认系统用例的所属角色和当前角色匹配，并检查此确认系统用例是否被排除，则泳道添加此确认系统用例
                if (DrawioConstants.ACTOR_TYPE.equals(parentByLevel.getAttributeValue("type"))&&actors.get(finalI).getName().equals(parentByLevel.getAttributeValue("value"))&& !isExlusionElement(ds,useCaseDiagram.getDiagramContent())){
                    drawioBuilder.addSwimmingLaneElement(ds.getAttributeValue("id"),ds.getAttributeValue("value"),DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(finalI *DrawioConstants.SWIMMINGLANE_WIDTH)+20,DrawioConstants.SWIMMING_LANE_START_Y+70*(derivativeSystemUseCaseList.indexOf(ds)+1));
                }
            });
        }
        List<Element> derivativeSystemUseCaseSystemList = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent(), DrawioConstants.DERIVATIVE_SYSTEM_USE_CASE_SYSTEM);
        // 判断 如果存在属于系统的确认系统用例 则添加系统泳道
        if (derivativeSystemUseCaseSystemList!=null&&!derivativeSystemUseCaseSystemList.isEmpty()){
            // 添加系统泳道
            drawioBuilder.addSwimmingLane(DrawioConstants.SWIMMING_LANE_ID_PREFIX+"System","系统",DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(actors.size()*DrawioConstants.SWIMMINGLANE_WIDTH),DrawioConstants.SWIMMING_LANE_START_Y);
            // 添加确认系统用例
            derivativeSystemUseCaseSystemList.forEach(ds->{
                drawioBuilder.addSwimmingLaneElement(ds.getAttributeValue("id"),ds.getAttributeValue("value"),DrawioConstants.SWIMMING_LANE_COLUMN_START_X+(actors.size()*DrawioConstants.SWIMMINGLANE_WIDTH+20),DrawioConstants.SWIMMING_LANE_START_Y+70*(derivativeSystemUseCaseSystemList.indexOf(ds)+1));
            });
        }
        String result = drawioBuilder.generateXml();
        FlowDiagram flowDiagram = new FlowDiagram();
        flowDiagram.setContent(result);
        flowDiagram.setUseCaseDiagramId(useCaseDiagramId);
        FlowDiagram save = flowDiagramRepository.save(flowDiagram);
        return Restful.builder().data(save).build();
    }

    @Override
    public Restful getSystemUseCase(String itemId) {
        SystemUseCaseConfirm byItemId = systemUseCaseConfirmRepository.findByItemId(itemId);
        if (byItemId == null){
            SystemUseCaseConfirm systemUseCaseConfirm = new SystemUseCaseConfirm();
            systemUseCaseConfirm.setItemId(itemId);
            return Restful.builder().data(systemUseCaseConfirm).build();
        }
        return Restful.builder().data(byItemId).build();
    }

    @Override
    public Restful saveFlowDiagram(FlowDiagramSaveDto flowDiagramSaveDto) {
        FlowDiagram flowDiagram = new FlowDiagram(flowDiagramSaveDto.getFlowDiagramId(), flowDiagramSaveDto.getContent(), flowDiagramSaveDto.getUseCaseDiagramId());
        flowDiagramRepository.save(flowDiagram);
        return  Restful.builder().msg("保存成功").build();
    }

    @Override
    public Restful saveFlowDiagramTotal(FlowDiagramTotalSaveDto flowDiagramTotalSaveDto) {
        FlowDiagramTotal flowDiagramTotal = new FlowDiagramTotal();
        flowDiagramTotal.setId(flowDiagramTotalSaveDto.getTotalFlowDiagramId());
        flowDiagramTotal.setContent(flowDiagramTotalSaveDto.getContent());
        flowDiagramTotal.setSceneId(flowDiagramTotalSaveDto.getSceneId());
        flowDiagramTotal.setIsNeedUpdate(0);
        FlowDiagramTotal save = flowDiagramTotalRepository.save(flowDiagramTotal);
        return Restful.builder().data(save).build();
    }

    @Override
    public Restful deleteFlowDiagram(String usecaseDiagramId) {
        flowDiagramRepository.deleteByUseCaseDiagramId(usecaseDiagramId);
        return null;
    }

    @Override
    @Transactional
    public Restful resetFlowTotalDiagram(String sceneId) {
        deleteFlowTotalDiagram(sceneId);
        FlowDiagramTotal flowDiagramTotal = getFlowDiagramTotal(sceneId);
        return Restful.builder().data(flowDiagramTotal).build();
    }

    private boolean isExlusionElement(Element ds, String diagramContent) {
        List<Element> connectedEdges = drawioParser.getConnectedEdges(ds, diagramContent);
        if (connectedEdges.size() == 1 ){
            Element edge = connectedEdges.getFirst();
            if (edge.getAttributeValue("value").equals(DrawioConstants.EDGE_EXCLUSION)){
                return true;
            }
        }
        return false;
    }
}
