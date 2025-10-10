package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.FactoryBusinessProcessService;
import com.sunsheen.mom.design.util.DrawioParser;

import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FactoryBusinessProcessServiceImpl implements FactoryBusinessProcessService {
    @Resource
    FlowDiagramRepository flowDiagramRepository;
    @Resource
    FlowDiagramTotalRepository flowDiagramTotalRepository;
    @Resource
    DrawioParser drawioParser;
    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Resource
    private FactoryBusinessProcessRepository factoryBusinessProcessRepository;
    @Resource
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;

    @Override
    public Restful getAllFactoryBusinessProcessData() {
        
        return Restful.builder().data(factoryBusinessProcessRepository.findAll()).build();
    }

    @Override
    public Restful getFactoryBusinessProcessData(String factoryId) {
        BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findByFactoryId(factoryId);
        Map<String, Object> result = new HashMap<>();
        if (businessProcessDiagram != null) {
            result.put("content", businessProcessDiagram.getProcessDiagram());
            result.put("success", true);
        }
        else {
            result.put("content", "");
            result.put("success", false);
        }
        return Restful.builder().data(result).build();
    }
}
