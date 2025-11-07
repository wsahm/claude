
package com.sunsheen.mom.design.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.util.DataFlowDFD0DrawioBuilder;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.pojo.dto.DataFlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.DataFlowDiagramService;
import com.sunsheen.mom.design.util.DataFlowDFD1DrawioBuilder;
import com.sunsheen.mom.design.util.DataFlowDFD1SubDrawioBuildUtil;
import com.sunsheen.mom.design.util.DrawioParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class DataFlowDiagramServiceImpl implements DataFlowDiagramService {

    private final DrawioBuilder drawioBuilder;
    private final DataFlowDiagramRepository dataFlowDiagramRepository;
    private final UseCaseDiagramRepository useCaseDiagramRepository;
    private final DataFlowDiagramFactoryRepository dataFlowDiagramFactoryRepository;
    private final SceneRepository sceneRepository;
    private final BusinessProcessDiagramRepository businessProcessDiagramRepository;
    private final DataFlowDFD0DrawioBuilder dataFlowDFD0DrawioBuilder;
    private final DataFlowDFD1DrawioBuilder dataFlowDFD1DrawioBuilder;
    private final DrawioParser drawioParser;
    private final DataFlowDFD1SubDrawioBuildUtil dataFlowDFD1SubDrawioBuildUtil;

    @Autowired
    public DataFlowDiagramServiceImpl(@Qualifier("drawioBuilder") DrawioBuilder drawioBuilder, DataFlowDiagramRepository dataFlowDiagramRepository, UseCaseDiagramRepository useCaseDiagramRepository, DataFlowDiagramFactoryRepository dataFlowDiagramFactoryRepository, SceneRepository sceneRepository, BusinessProcessDiagramRepository businessProcessDiagramRepository, DataFlowDFD0DrawioBuilder dataFlowDFD0DrawioBuilder, DataFlowDFD1DrawioBuilder dataFlowDFD1DrawioBuilder, DrawioParser drawioParser, DataFlowDFD1SubDrawioBuildUtil dataFlowDFD1SubDrawioBuildUtil) {
        this.drawioBuilder = drawioBuilder;
        this.dataFlowDiagramRepository = dataFlowDiagramRepository;
        this.useCaseDiagramRepository = useCaseDiagramRepository;
        this.dataFlowDiagramFactoryRepository = dataFlowDiagramFactoryRepository;
        this.sceneRepository = sceneRepository;
        this.businessProcessDiagramRepository = businessProcessDiagramRepository;
        this.dataFlowDFD0DrawioBuilder = dataFlowDFD0DrawioBuilder;
        this.dataFlowDFD1DrawioBuilder = dataFlowDFD1DrawioBuilder;
        this.drawioParser = drawioParser;
        this.dataFlowDFD1SubDrawioBuildUtil = dataFlowDFD1SubDrawioBuildUtil;
    }

    @Override
    public Restful getDataFlowDiagram(String sceneId) {
        try{
            DataFlowDiagram bySceneId = dataFlowDiagramRepository.findBySceneId(sceneId);
            if(bySceneId == null) {
                // 由场景id查工厂
                Scene scene = sceneRepository.findById(sceneId).get();
                // 构建场景下的dfd1图
                List<BusinessProcessDiagram> businessProcessDiagrams = businessProcessDiagramRepository.findByFactoryId(scene.getFactoryId());
                for (BusinessProcessDiagram businessProcessDiagram : businessProcessDiagrams){
                    String result = dataFlowDFD1SubDrawioBuildUtil.parseAndGenerateDrawioForProcess(businessProcessDiagram.getDataFlowDiagram(), scene);
                    if (result!=null){
                        DataFlowDiagram bySceneId1 = new DataFlowDiagram();
                        bySceneId1.setSceneId(sceneId);
                        bySceneId1.setDfd1DrawioContent(result);
                        return Restful.builder().data(bySceneId1).build();
                    }
                }
                // 构建不出，则返回空图对象
                DataFlowDiagram bySceneId1 = new DataFlowDiagram();
                bySceneId1.setSceneId(sceneId);
                return Restful.builder().data(bySceneId1).build();
            } else{
                bySceneId.setContent(null);
                return Restful.builder().data(bySceneId).build();
            }
        }catch (Exception e){
            DataFlowDiagram dataFlowDiagram = new DataFlowDiagram();
            dataFlowDiagram.setSceneId(sceneId);
            return Restful.builder().data(dataFlowDiagram).build();
        }
    }

    @Override
    public Restful save(DataFlowDiagramSaveDto dataFlowDiagramSaveDto) {

        if (dataFlowDiagramSaveDto.getId()!=null){
            DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findById(dataFlowDiagramSaveDto.getId()).orElse(new DataFlowDiagram());
            BeanUtil.copyProperties(dataFlowDiagramSaveDto,dataFlowDiagram);
            dataFlowDiagramRepository.save(dataFlowDiagram);
            return Restful.builder().msg("保存成功").build();
        }else {
            DataFlowDiagram dataFlowDiagramBySceneId = dataFlowDiagramRepository.findBySceneId(dataFlowDiagramSaveDto.getSceneId());
            if(dataFlowDiagramBySceneId!=null){
                // 防止操作不按步骤，导致重复保存
                dataFlowDiagramBySceneId.setDfd1DrawioContent(dataFlowDiagramSaveDto.getDfd1DrawioContent());
                dataFlowDiagramRepository.save(dataFlowDiagramBySceneId);
                return Restful.builder().msg("保存成功").build();
            }
            DataFlowDiagram dataFlowDiagram = new DataFlowDiagram();
            BeanUtil.copyProperties(dataFlowDiagramSaveDto,dataFlowDiagram);
            dataFlowDiagramRepository.save(dataFlowDiagram);
            return Restful.builder().msg("保存成功").build();
        }

    }

    public String generateDFDFromJson(Map<String, Object> jsonData) {
        // 添加外部实体
        addExternalEntities(jsonData);
        // 添加处理过程
        addProcesses(jsonData);
        // 添加数据存储
        addDataStores(jsonData);
        // 添加数据流连接
        addDataFlows(jsonData);
        // 生成并返回XML
        return drawioBuilder.generateXml();
    }

    public String generateDFDF1romJson(Map<String, Object> jsonData,String sceneId) {
        // 添加外部实体
        addDFD1ExternalEntities(jsonData);
        // 添加处理过程
        addDfd1Processes(sceneId);
        // 添加数据存储
        addDfd1DataStores(jsonData);
        // 添加数据流连接
        addDfd1DataFlows(jsonData);
        // 生成并返回XML
        return drawioBuilder.generateXml();
    }

    private void addExternalEntities(Map<String, Object> jsonData) {
        List<Map<String, Object>> externalEntities = (List<Map<String, Object>>) jsonData.get("external_entities");
        if (externalEntities != null) {
            // 计算左侧垂直排列的坐标
            int x = DrawioConstants.DFD_EXTERNAL_ENTITY_X;
            int y = DrawioConstants.DFD_START_Y;
            int index = 0;
            for (Map<String, Object> entity : externalEntities) {
                String id = (String) entity.get("id");
                String name = (String) entity.get("name");
                // 左侧垂直排列，避免重叠
                int posX = x;
                int posY = y + index * DrawioConstants.DFD_EXTERNAL_ENTITY_SPACING_Y;
                drawioBuilder.addUseCase(id, name, posX, posY,DrawioConstants.DFD_EXTERNAL_ENTITY_TYPE,"rounded=0;whiteSpace=wrap;html=1;");
                index++;
            }
        }
    }

    private void addProcesses(Map<String, Object> jsonData) {
        List<Map<String, Object>> processes = (List<Map<String, Object>>) jsonData.get("processes");
        if (processes != null) {
            // 在顶部横向排列处理过程
            int y = DrawioConstants.DFD_START_Y - 130;
            int index = 0;
            int startX = DrawioConstants.DFD_PROCESS_START_X;
            for (Map<String, Object> process : processes) {
                String id = (String) process.get("id");
                String name = (String) process.get("name");
                // 在顶部横向居中排列处理过程
                int posX = startX + index * 120;
                int posY = y;
                // 使用矩形表示处理过程
                drawioBuilder.addUseCase(id, name, posX, posY, "process",
                        DrawioConstants.DFD_PROCESS_STYLE);
                index++;
            }
        }
    }

    private void addDataStores(Map<String, Object> jsonData) {
        List<Map<String, Object>> dataStores = (List<Map<String, Object>>) jsonData.get("data_stores");
        if (dataStores != null) {
            // 计算右侧垂直排列的坐标
            int x = DrawioConstants.DFD_DATA_STORE_X;
            int y = DrawioConstants.DFD_START_Y;
            int index = 0;
            for (Map<String, Object> store : dataStores) {
                String id = (String) store.get("id");
                String name = (String) store.get("name");
                // 右侧垂直排列，避免重叠
                int posY = y + index * DrawioConstants.DFD_DATA_STORE_SPACING_Y;
                // 使用特定样式表示数据存储
                drawioBuilder.addUseCase(id, name, x, posY, "datastore",
                        DrawioConstants.DFD_DATA_STORE_STYLE);
                index++;
            }
        }
    }

    private void addDataFlows(Map<String, Object> jsonData) {
        List<Map<String, Object>> dataFlows = (List<Map<String, Object>>) jsonData.get("data_flows");
        if (dataFlows != null) {
            for (Map<String, Object> flow : dataFlows) {
                String id = (String) flow.get("id");
                String source = (String) flow.get("source");
                String name = (String) flow.get("name");
                String destination = (String) flow.get("destination");
                if (source.contains(DrawioConstants.DFD_EXTERNAL_ENTITIES)&&destination.contains(DrawioConstants.DFD_PROCESS_NAME)){
                    drawioBuilder.addConnection(id, source, destination,"edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0.5;entryY=1;entryDx=0;entryDy=0;")
                            .addText(DrawioConstants.TEXT_PREFIX+id,name,id);
                } else if (source.contains(DrawioConstants.DFD_PROCESS_NAME)&&destination.contains(DrawioConstants.DFD_EXTERNAL_ENTITIES)) {
                    drawioBuilder.addConnection(id, source, destination,"edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=1;entryY=0.5;entryDx=0;entryDy=0;exitX=0.5;exitY=1;exitDx=0;exitDy=0;").addText(DrawioConstants.TEXT_PREFIX+id,name,id);;
                } else if (source.contains(DrawioConstants.DFD_PROCESS_NAME)&&destination.contains(DrawioConstants.DFD_DATA_STORE_NAME)){
                    drawioBuilder.addConnection(id, source, destination,"edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=0.5;exitY=1;exitDx=0;exitDy=0;").addText(DrawioConstants.TEXT_PREFIX+id,name,id);;
                } else if (source.contains(DrawioConstants.DFD_DATA_STORE_NAME)&&destination.contains(DrawioConstants.DFD_PROCESS_NAME)) {
                    drawioBuilder.addConnection(id, source, destination,"edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0.5;entryY=1;entryDx=0;entryDy=0;").addText(DrawioConstants.TEXT_PREFIX+id,name,id);;
                } else if(source.contains(DrawioConstants.DFD_EXTERNAL_ENTITIES)&&destination.contains(DrawioConstants.DFD_DATA_STORE_NAME)){
                    drawioBuilder.addConnection(id, source, destination,"edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;").addText(DrawioConstants.TEXT_PREFIX+id,name,id);;
                } else if (source.contains(DrawioConstants.DFD_DATA_STORE_NAME)&&destination.contains(DrawioConstants.DFD_EXTERNAL_ENTITIES)) {
                    drawioBuilder.addConnection(id, source, destination,"edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=1;entryY=0.5;entryDx=0;entryDy=0;").addText(DrawioConstants.TEXT_PREFIX+id,name,id);;
                }
            }
        }
    }

    private void addDfd1Processes(String sceneId) {
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        int index = 0;
        for (UseCaseDiagram useCaseDiagram : bySceneId) {
            int y = DrawioConstants.DFD_START_Y - 130;
            int startX = DrawioConstants.DFD_PROCESS_START_X;
            String id = useCaseDiagram.getId();
            String name = useCaseDiagram.getName();
            // 在顶部横向居中排列处理过程
            int posX = startX + index * 150;
            // 使用矩形表示处理过程
            drawioBuilder.addUseCase(id, name, posX, y, "process",
                    DrawioConstants.DFD_PROCESS_STYLE);
            index++;
        }
    }

    private void addDFD1ExternalEntities(Map<String, Object> jsonData) {
        List<Map<String, Object>> externalEntities = (List<Map<String, Object>>) jsonData.get("external_entities");
        if (externalEntities != null) {
            // 计算左侧垂直排列的坐标
            int x = DrawioConstants.DFD_EXTERNAL_ENTITY_X;
            int y = DrawioConstants.DFD_START_Y;
            int index = 0;
            for (Map<String, Object> entity : externalEntities) {
                if (!hasConnectionWithProcess((String)entity.get("id"),jsonData)) {
                    continue;
                }
                String id = (String) entity.get("id");
                String name = (String) entity.get("name");
                // 左侧垂直排列，避免重叠
                int posX = x;
                int posY = y + index * DrawioConstants.DFD_EXTERNAL_ENTITY_SPACING_Y;
                drawioBuilder.addUseCase(id, name, posX, posY,DrawioConstants.DFD_EXTERNAL_ENTITY_TYPE,"rounded=0;whiteSpace=wrap;html=1;");
                index++;
            }
        }
    }

    private void addDfd1DataStores(Map<String, Object> jsonData) {
        List<Map<String, Object>> dataStores = (List<Map<String, Object>>) jsonData.get("data_stores");
        if (dataStores != null) {
            // 计算右侧垂直排列的坐标
            int x = DrawioConstants.DFD_DATA_STORE_X;
            int y = DrawioConstants.DFD_START_Y;
            int index = 0;
            for (Map<String, Object> store : dataStores) {
                if (!hasConnectionWithProcess((String)store.get("id"),jsonData)) {
                    continue;
                }
                String id = (String) store.get("id");
                String name = (String) store.get("name");
                // 右侧垂直排列，避免重叠
                int posX = x;
                int posY = y + index * DrawioConstants.DFD_DATA_STORE_SPACING_Y;
                // 使用特定样式表示数据存储
                drawioBuilder.addUseCase(id, name, posX, posY, "datastore",
                        DrawioConstants.DFD_DATA_STORE_STYLE);
                index++;
            }
        }
    }

    private void addDfd1DataFlows(Map<String, Object> jsonData) {
        List<Map<String, Object>> dataFlows = (List<Map<String, Object>>) jsonData.get("data_flows");
        Set<String> flowSource = new HashSet<>();
        if (dataFlows != null) {
            int cntEE = 2;
            int cntDS = 0;
            for (Map<String, Object> flow : dataFlows) {
                String id = (String) flow.get("id");
                String source = (String) flow.get("source");
                String destination = (String) flow.get("destination");
                if (source.contains(DrawioConstants.DFD_EXTERNAL_ENTITIES)&&destination.contains(DrawioConstants.DFD_PROCESS_NAME)){
                    if (flowSource.contains(source)) continue;
                     drawioBuilder.addConnection(id,source,"",DrawioConstants.DFD1_TARGETPOINTX_EE,120*(cntEE),DrawioConstants.DFD1_TARGETPOINT_EE_STYLE)
                             .addText(DrawioConstants.TEXT_PREFIX+id,(String) flow.get("name"),id);
                    flowSource.add(source);
                    cntEE++;
                }
                if (source.contains(DrawioConstants.DFD_DATA_STORE_NAME)&&destination.contains(DrawioConstants.DFD_PROCESS_NAME)){
                    if (flowSource.contains(source)) continue;
                    drawioBuilder.addConnection(id,source,"",DrawioConstants.DFD1_TARGETPOINTX_DS,100*(cntDS)+DrawioConstants.DFD1_TARGETPOINTY_DS_START,DrawioConstants.DFD1_TARGETPOINT_EE_STYLE)
                            .addText(DrawioConstants.TEXT_PREFIX+id,(String) flow.get("name"),id);
                    flowSource.add(source);
                    cntDS++;
                }
//                if (source.contains(DrawioConstants.DFD_PROCESS_NAME)&&destination.contains(DrawioConstants.DFD_DATA_STORE_NAME)){
//                    if (flowSource.contains(source)) continue;
//                    drawioBuilder.addConnection(id,"",destination,200,100*(cntDS)+DrawioConstants.DFD1_TARGETPOINTY_DS_START,DrawioConstants.DFD1_TARGETPOINT_EE_STYLE)
//                            .addText(DrawioConstants.TEXT_PREFIX+id,(String) flow.get("name"),id);
//                    flowSource.add(source);
//                    cntDS++;
//                }
            }
        }
    }

    private boolean hasConnectionWithProcess(String id,Map<String, Object> jsonData) {
        List<Map<String, Object>> dataFlows = (List<Map<String, Object>>) jsonData.get("data_flows");
        if (dataFlows != null) {
            for (Map<String, Object> flow : dataFlows) {
                String source = (String)flow.get("source");
                String destination = (String)flow.get("destination");
                if (source.equals(id)&&destination.contains(DrawioConstants.DFD_PROCESS_NAME)||source.contains(DrawioConstants.DFD_PROCESS_NAME)&&destination.equals(id)){
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public Restful getObjects(String sceneId) {
        List<String> objects = new ArrayList<>();
        Scene scene = sceneRepository.findById(sceneId).orElse(null);
        String factoryId = scene.getFactoryId();
        List<BusinessProcessDiagram> businessProcessDiagram = businessProcessDiagramRepository.findByFactoryId(factoryId);
        businessProcessDiagram.forEach(bpd->{
            String dataFlowDiagram = bpd.getDataFlowDiagram();
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                // 解析整个JSON对象
                Map<String, Object> jsonData = objectMapper.readValue(dataFlowDiagram, new TypeReference<Map<String, Object>>(){});

                // 获取nodes数组
                List<Map<String, Object>> nodes = (List<Map<String, Object>>) jsonData.get("nodes");

                // 遍历nodes，筛选type为DataStoreModel的节点
                for (Map<String, Object> node : nodes) {
                    String type = (String) node.get("type");
                    if ("DataStoreModel".equals(type)) {
                        String name = (String) node.get("name");
                        if (name != null && !name.isEmpty() && !objects.contains(name)) {
                            objects.add(name);
                        }
                    }
                }
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });
        return Restful.builder().data(objects).build();
    }

    @Override
    public Restful getDataFlowDiagramFactory(String bpdId) {
        BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findById(bpdId).orElse(null);
        if (businessProcessDiagram != null) {
            try {
                String dataFlowDiagram = businessProcessDiagram.getDataFlowDiagram();
                String content = dataFlowDFD0DrawioBuilder.parseAndGenerateDrawio(dataFlowDiagram);
                String content2 = dataFlowDFD1DrawioBuilder.parseAndGenerateDrawio(dataFlowDiagram, businessProcessDiagram.getFactoryId());
                DataFlowDiagramFactory dataFlowDiagramFactory = new DataFlowDiagramFactory();
                dataFlowDiagramFactory.setDfd0Content(content);
                dataFlowDiagramFactory.setDfd1Content(content2);
                dataFlowDiagramFactory.setFactoryId(businessProcessDiagram.getFactoryId());

                DataFlowDiagramFactory byFactoryId = dataFlowDiagramFactoryRepository.findByFactoryId(businessProcessDiagram.getFactoryId());
                if (byFactoryId!=null){
                    dataFlowDiagramFactory.setId(byFactoryId.getId());
                    DataFlowDiagramFactory save = dataFlowDiagramFactoryRepository.save(dataFlowDiagramFactory);
                    return Restful.builder().data(save).build();
                }else {
                    DataFlowDiagramFactory save = dataFlowDiagramFactoryRepository.save(dataFlowDiagramFactory);
                    return Restful.builder().data(save).build();
                }
            }catch (Exception e){
                DataFlowDiagramFactory dataFlowDiagramFactory = new DataFlowDiagramFactory();
                dataFlowDiagramFactory.setFactoryId(businessProcessDiagram.getFactoryId());
                return Restful.builder().data(dataFlowDiagramFactory).build();
            }
        } else {
            return Restful.builder().data(bpdId).build();
        }
    }

    @Override
    public Restful saveDataFlowDiagramFactory(DataFlowDiagramFactory dataFlowDiagramFactory) {
        DataFlowDiagramFactory save = dataFlowDiagramFactoryRepository.save(dataFlowDiagramFactory);
        return Restful.builder().msg("保存成功").data(save).build();
    }

    @Override
    @Transactional
    public Restful reset(String sceneId) {
        try{
            DataFlowDiagram bySceneId = dataFlowDiagramRepository.findBySceneId(sceneId);
            // 由场景id查工厂
            Scene scene = sceneRepository.findById(sceneId).get();
            // 构建场景下的dfd1图
            List<BusinessProcessDiagram> businessProcessDiagrams = businessProcessDiagramRepository.findByFactoryId(scene.getFactoryId());
            for (BusinessProcessDiagram businessProcessDiagram : businessProcessDiagrams){
                String result = dataFlowDFD1SubDrawioBuildUtil.parseAndGenerateDrawioForProcess(businessProcessDiagram.getDataFlowDiagram(), scene);
                if (result!=null){
                    DataFlowDiagram bySceneId1 = new DataFlowDiagram();
                    bySceneId1.setSceneId(sceneId);
                    bySceneId1.setDfd1DrawioContent(result);
                    if (bySceneId != null) {
                        dataFlowDiagramRepository.delete(bySceneId);
                    }
                    DataFlowDiagram save = dataFlowDiagramRepository.save(bySceneId1);
                    return Restful.builder().data(save).msg("重置成功").build();
                }
            }
            // 构建不出，则返回失败
            return Restful.error("重置失败");
        }catch (Exception e){
            throw new RuntimeException("重置失败", e);
        }
    }

    /**
     * 获取进程库
     */
    @Override
    public Restful getProcessLibrary(String sceneId) {
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        List<String> list = bySceneId.stream().map(UseCaseDiagram::getName).toList();
        return Restful.builder().data(list).build();
    }

    @Override
    public Restful getActors(String sceneId) {
        List<String> actorStr = new ArrayList<>();
        List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(sceneId);
        useCaseDiagrams.forEach(useCaseDiagram -> {
            List<Actor> actors = drawioParser.getActors(useCaseDiagram.getDiagramContent());
            if (actors!=null){
                List<String> list = actors.stream().map(Actor::getName).toList();
                actorStr.addAll(list);
            }
        });
        return Restful.builder().data(actorStr).build();
    }
}