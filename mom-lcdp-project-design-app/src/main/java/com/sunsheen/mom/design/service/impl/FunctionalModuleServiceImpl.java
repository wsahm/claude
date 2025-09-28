package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.FunctionalModuleService;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FunctionalModuleServiceImpl implements FunctionalModuleService {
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

    @Override
    @Transactional
    public Restful getFunctionalModuleDiagram(String sceneId) {
        // 获取确认的系统用例图、生成功能模块图
        List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
        // 获取用例名称 - 模块名
        // 获取确认的系统用例 - 模块功能点
        int moduleX = 0, moduleY = 10;
        int functionX = 10, functionY = 60, fWidth = 30, fHeight = 220;
        String connectLineStyle = "edgeStyle=elbowEdgeStyle;rounded=0;elbow=vertical;html=1;labelBackgroundColor=#ffffff;jettySize=auto;orthogonalLoop=1;strokeWidth=1;fontSize=14;endArrow=none;endFill=0;entryX=0.5;entryY=0;entryDx=0;entryDy=0;exitX=0.5;exitY=1;exitDx=0;exitDy=0;";
        // 先放置无功能点的模块
        for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
            String moduleId = generateId();
            String moduleName = useCaseDiagram.getName();
            List<Element> derivativeSystemUseCaseList = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent());
            if (derivativeSystemUseCaseList == null || derivativeSystemUseCaseList.isEmpty()){
                moduleX += 20;
                drawioBuilder.addRectangle(moduleId, moduleName, moduleX, moduleY, 120, 30, false);
                moduleX += 120;
            }
        }
        moduleY += 50; functionY += moduleY;
        // 有功能点的模块
        for (UseCaseDiagram useCaseDiagram : useCaseDiagramList){
            String moduleId = generateId();
            String moduleName = useCaseDiagram.getName();
            List<Element> derivativeSystemUseCaseList = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent());

            if (derivativeSystemUseCaseList != null && !derivativeSystemUseCaseList.isEmpty()){
                int lastFunctionX = functionX + (derivativeSystemUseCaseList.size() * 40); //
                if (functionX > 827 || lastFunctionX > 827){ // 大于页宽度时换行布局、功能点的宽度大于 827
                    functionX = 10;
                    moduleY = functionY + fHeight + 20;
                    functionY = moduleY + 60;
                }
                moduleX = functionX + (derivativeSystemUseCaseList.size() * 40) / 2;
                drawioBuilder.addRectangle(moduleId, moduleName, moduleX, moduleY, 120, 30, false);
                functionX += 60;
                for (Element ds : derivativeSystemUseCaseList) {
                    String value = ds.getAttributeValue("value");
                    String id = generateId();
                    drawioBuilder.addRectangle(id, value, functionX, functionY, fWidth, fHeight, true);
                    drawioBuilder.addConnection(generateId(), moduleId, id, connectLineStyle);
                    functionX = functionX + 40;
                }
            }
        }

        String result = drawioBuilder.generateXml();
        FunctionalModuleDiagram fmDiagram = new FunctionalModuleDiagram();
        fmDiagram.setDiagramContent(result);
        fmDiagram.setUseCaseDiagramId(sceneId);
        return Restful.builder().data(fmDiagram).build();
    }

    @Override
    public Restful saveFunctionalModuleDiagram() {
        return  Restful.builder().msg("保存成功").build();
    }

    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
}
