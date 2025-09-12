//
//package com.sunsheen.mom.design.service.impl;
//
//import com.sunsheen.mom.design.buider.DrawioBuilder;
//import com.sunsheen.mom.design.buider.impl.TemplateBasedDrawioBuilder;
//import com.sunsheen.mom.design.constants.DrawioConstants;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class DataFlowDiagramService {
//
//    private final DrawioBuilder drawioBuilder;
//
//    @Autowired
//    public DataFlowDiagramService(TemplateBasedDrawioBuilder drawioBuilder) {
//        this.drawioBuilder = drawioBuilder;
//    }
//
//    public String generateDFDFromJson(Map<String, Object> jsonData) {
//        // 添加外部实体
//        addExternalEntities(jsonData);
//
//        // 添加处理过程
//        addProcesses(jsonData);
//
//        // 添加数据存储
//        addDataStores(jsonData);
//
//        // 添加数据流连接
//        addDataFlows(jsonData);
//
//        // 生成并返回XML
//        return drawioBuilder.generateXml();
//    }
//
//    private void addExternalEntities(Map<String, Object> jsonData) {
//        List<Map<String, Object>> externalEntities = (List<Map<String, Object>>) jsonData.get("external_entities");
//        if (externalEntities != null) {
//            int x = DrawioConstants.DFD_EXTERNAL_ENTITY_X;
//            int y = DrawioConstants.DFD_START_Y;
//            int index = 0;
//
//            for (Map<String, Object> entity : externalEntities) {
//                String id = (String) entity.get("id");
//                String name = (String) entity.get("name");
//
//                // 每行放置3个实体，垂直间距150，水平间距200
//                int posX = x + (index % 3) * DrawioConstants.DFD_EXTERNAL_ENTITY_SPACING_X;
//                int posY = y + (index / 3) * DrawioConstants.DFD_EXTERNAL_ENTITY_SPACING_Y;
//
//                drawioBuilder.addActor(id, name, posX, posY);
//                index++;
//            }
//        }
//    }
//
//    private void addProcesses(Map<String, Object> jsonData) {
//        List<Map<String, Object>> processes = (List<Map<String, Object>>) jsonData.get("processes");
//        if (processes != null) {
//            int x = DrawioConstants.DFD_PROCESS_X;
//            int y = DrawioConstants.DFD_START_Y;
//            int index = 0;
//
//            for (Map<String, Object> process : processes) {
//                String id = (String) process.get("id");
//                String name = (String) process.get("name");
//
//                // 在中间区域放置处理过程，每个垂直间距90
//                int posX = x;
//                int posY = y + index * DrawioConstants.DFD_PROCESS_SPACING_Y;
//
//                // 使用矩形表示处理过程
//                drawioBuilder.addUseCase(id, name, posX, posY, "process",
//                        DrawioConstants.DFD_PROCESS_STYLE);
//                index++;
//            }
//        }
//    }
//
//    private void addDataStores(Map<String, Object> jsonData) {
//        List<Map<String, Object>> dataStores = (List<Map<String, Object>>) jsonData.get("data_stores");
//        if (dataStores != null) {
//            int x = DrawioConstants.DFD_DATA_STORE_X;
//            int y = DrawioConstants.DFD_START_Y;
//            int index = 0;
//
//            for (Map<String, Object> store : dataStores) {
//                String id = (String) store.get("id");
//                String name = (String) store.get("name");
//
//                // 在右侧区域放置数据存储，每个垂直间距80
//                int posX = x;
//                int posY = y + index * DrawioConstants.DFD_DATA_STORE_SPACING_Y;
//
//                // 使用特定样式表示数据存储（数据库形状）
//                drawioBuilder.addUseCase(id, name, posX, posY, "datastore",
//                        DrawioConstants.DFD_DATA_STORE_STYLE);
//                index++;
//            }
//        }
//    }
//
//    private void addDataFlows(Map<String, Object> jsonData) {
//        List<Map<String, Object>> dataFlows = (List<Map<String, Object>>) jsonData.get("data_flows");
//        if (dataFlows != null) {
//            for (Map<String, Object> flow : dataFlows) {
//                String id = (String) flow.get("id");
//                String source = (String) flow.get("source");
//                String destination = (String) flow.get("destination");
//
//                drawioBuilder.addConnection(id, source, destination);
//            }
//        }
//    }
//
//}