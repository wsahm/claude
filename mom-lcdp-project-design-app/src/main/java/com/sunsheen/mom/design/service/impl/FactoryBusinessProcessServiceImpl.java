package com.sunsheen.mom.design.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.ProcessDiagramSavaDto;
import com.sunsheen.mom.design.pojo.dto.parse.FlowDataDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.FactoryBusinessProcessService;
import com.sunsheen.mom.design.util.DrawioParser;

import com.sunsheen.mom.design.util.ProgressDiagramConvertUtil;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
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
    @Resource
    private BusinessProcessDiagramDevelopmentRepository businessProcessDiagramDevelopmentRepository;

    @Override
    public Restful getAllFactoryBusinessProcessData() {
        return Restful.builder().data(factoryBusinessProcessRepository.findAll()).build();
    }

    @Override
    public Restful getFactoryBusinessProcessData(String businessFlowId) {
        BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findById(businessFlowId).get();

        // 查是否有保存的图
        BusinessProcessDiagramDevelopment businessProcessDiagramDevelopment = businessProcessDiagramDevelopmentRepository.findByBusinessProcessDiagramId(Integer.valueOf(businessProcessDiagram.getId()));
        if (businessProcessDiagramDevelopment != null && businessProcessDiagramDevelopment.getContent()!=null){
            FlowDataDto bean = JSONUtil.toBean(businessProcessDiagramDevelopment.getContent(), FlowDataDto.class);
            return Restful.builder().data(bean).build();
        }

        String processDiagram = businessProcessDiagram.getProcessDiagram();
        try {
            String convert = ProgressDiagramConvertUtil.convert(processDiagram, businessProcessDiagram.getFactoryId());
            FlowDataDto bean = JSONUtil.toBean(convert, FlowDataDto.class);
            return Restful.builder().data(bean).build();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Restful getFactoryBusinessDataFlowData(String businessFlowId) {
        BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findById(businessFlowId).get();
        Map<String, Object> result = new HashMap<>();
        result.put("content", businessProcessDiagram.getDataFlowDiagram());
        result.put("success", true);
        return Restful.builder().data(result).build();
    }

    @Override
    public Restful save(ProcessDiagramSavaDto processDiagramSavaDto) {
        BusinessProcessDiagramDevelopment byBusinessProcessDiagramId = businessProcessDiagramDevelopmentRepository.findByBusinessProcessDiagramId(Integer.valueOf(processDiagramSavaDto.getBusinessFlowId()));
        if (byBusinessProcessDiagramId != null){
            byBusinessProcessDiagramId.setContent(processDiagramSavaDto.getFlowDataDto().toString());
            businessProcessDiagramDevelopmentRepository.save(byBusinessProcessDiagramId);
        }else{
            BusinessProcessDiagramDevelopment businessProcessDiagramDevelopment = new BusinessProcessDiagramDevelopment();
            businessProcessDiagramDevelopment.setBusinessProcessDiagramId(Integer.valueOf(processDiagramSavaDto.getBusinessFlowId()));
            businessProcessDiagramDevelopment.setContent(JSONUtil.toJsonStr(processDiagramSavaDto.getFlowDataDto()));
            businessProcessDiagramDevelopmentRepository.save(businessProcessDiagramDevelopment);
        }

        return Restful.ok("保存成功");
    }
}
