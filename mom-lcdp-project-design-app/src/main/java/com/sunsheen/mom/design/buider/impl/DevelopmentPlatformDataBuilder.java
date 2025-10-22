package com.sunsheen.mom.design.buider.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.dto.DesignDataDto;
import com.sunsheen.mom.design.constants.DataModelConstant;
import com.sunsheen.mom.design.pojo.dto.DataModelJsonDto;
import com.sunsheen.mom.design.pojo.dto.DesignDataOutputDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.util.DataModelTypeConvertUtil;
import com.sunsheen.mom.design.util.DrawioParser;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.sunsheen.mom.common.constants.Constants;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DevelopmentPlatformDataBuilder {
    private final MajorRepository majorRepository;
    private final FactoryRepository factoryRepository;
    private final SceneRepository sceneRepository;
    private final UseCaseDiagramRepository useCaseDiagramRepository;
    private final PageDesignViewRepository pageDesignViewRepository;
    private final PageDesignPLRepository pageDesignPLRepository;
    private final PageDesignSARepository pageDesignSARepository;
    private final DrawioParser drawioParser;
    private final DataFlowDiagramRepository dataFlowDiagramRepository;
    private final BusinessObjectRepository businessObjectRepository;
    private final BusinessObjectDataItemRepository businessObjectDataItemRepository;
    private final Configuration freemarkerConfig;
    private final ObjectMapper objectMapper;

    @Autowired
    public DevelopmentPlatformDataBuilder(MajorRepository majorRepository, FactoryRepository factoryRepository, SceneRepository sceneRepository, UseCaseDiagramRepository useCaseDiagramRepository, PageDesignViewRepository pageDesignViewRepository, PageDesignPLRepository pageDesignPLRepository, PageDesignSARepository pageDesignSARepository, DrawioParser drawioParser, DataFlowDiagramRepository dataFlowDiagramRepository, BusinessObjectRepository businessObjectRepository, BusinessObjectDataItemRepository businessObjectDataItemRepository, Configuration freemarkerConfig, ObjectMapper objectMapper) {
        this.majorRepository = majorRepository;
        this.factoryRepository = factoryRepository;
        this.sceneRepository = sceneRepository;
        this.useCaseDiagramRepository = useCaseDiagramRepository;
        this.pageDesignViewRepository = pageDesignViewRepository;
        this.pageDesignPLRepository = pageDesignPLRepository;
        this.pageDesignSARepository = pageDesignSARepository;
        this.drawioParser = drawioParser;
        this.dataFlowDiagramRepository = dataFlowDiagramRepository;
        this.businessObjectRepository = businessObjectRepository;
        this.businessObjectDataItemRepository = businessObjectDataItemRepository;
        this.freemarkerConfig = freemarkerConfig;
        this.objectMapper = objectMapper;
    }

    public List<DesignDataOutputDto> buildDesignData(String projectId){
        List<DesignDataOutputDto> result = new ArrayList<>();
        List<DesignDataDto> designDataDtos = buildStructureData(projectId);
        for (DesignDataDto designDataDto :designDataDtos){
            if (designDataDto.getType().equals(Constants.PAGE_FLOW_CODE_PREFIX_PL)){
                PageDesignPL pageDesignView = pageDesignPLRepository.findById(designDataDto.getCode().replace(Constants.PAGE_FLOW_CODE_PREFIX_PL,"")).orElse(null);
                if (pageDesignView!=null){
                    String plcontent = pageDesignView.getContent();
                    result.add(new DesignDataOutputDto(designDataDto.getCode(),plcontent));
                }
            }
            if (designDataDto.getType().equals(Constants.PAGE_CODE_PREFIX_PG)){
                PageDesignView pageDesignView = pageDesignViewRepository.findById(designDataDto.getCode().replace(Constants.PAGE_CODE_PREFIX_PG,"")).orElse(null);
                if (pageDesignView!=null){
                    String pgcontent = pageDesignView.getContent();
                    result.add(new DesignDataOutputDto(designDataDto.getCode(),pgcontent));
                }
            }
            if (designDataDto.getType().equals(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA)){
                PageDesignSA pageDesignSA = pageDesignSARepository.findById(designDataDto.getCode().replace(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA,"")).orElse(null);
                if (pageDesignSA!=null){
                    String sacontent = pageDesignSA.getContent();
                    result.add(new DesignDataOutputDto(designDataDto.getCode(),sacontent));
                }
            }
            if (designDataDto.getType().equals(Constants.DATA_MODEL_JSON_PREFIX_DM)){
                BusinessObject businessObject = businessObjectRepository.findByNameAndProjectId(designDataDto.getName(), projectId);
                if (businessObject == null) continue;
                List<BusinessObjectDataItem> items = businessObjectDataItemRepository.findByBusinessObjectId(businessObject.getId());
                if (items == null) continue;

                // 构建content的json内容
                List<DataModelJsonDto> dataModelJsonDtos = new ArrayList<>();
                items.forEach(item->{
                    dataModelJsonDtos.add(new DataModelJsonDto(String.valueOf(item.getId()),item.getName(), DataModelTypeConvertUtil.convert(item.getType()),null));
                });
                String resultJsonString;
                try {
                    resultJsonString = objectMapper.writeValueAsString(dataModelJsonDtos);
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }

                // 构建模板
                try {
                    Template template = freemarkerConfig.getTemplate("DataModel.ftl");
                    Map<String, Object> dataModel = new HashMap<>();
                    dataModel.put("code",designDataDto.getCode());
                    dataModel.put("name",designDataDto.getName());
                    dataModel.put("content",resultJsonString);
                    StringWriter writer = new StringWriter();
                    template.process(dataModel, writer);
                    String fileContent = writer.toString();
                    result.add(new DesignDataOutputDto(designDataDto.getCode(),fileContent));
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }
            }
        }
        return result;
    }

    public List<DesignDataDto> buildStructureData(String projectId){
        List<DesignDataDto> designDataDtos = new ArrayList<>();
        List<Major> majors = majorRepository.findByProjectId(projectId);
        // 插入专业数据
        for (Major major : majors){
            designDataDtos.add(new DesignDataDto(Constants.PROFESSIONAL_CODE_PREFIX_PRO+major.getId().toString(), major.getName(),Constants.PROFESSIONAL_CODE_PREFIX_PRO,null));
            List<Factory> factories = factoryRepository.findByMajorId(major.getId().toString());
            // 插入工厂数据
            for (Factory factory:factories){
                designDataDtos.add(new DesignDataDto(Constants.PRO_FACTORY_CODE_PREFIX_PROF+factory.getId(),factory.getName(),Constants.PRO_FACTORY_CODE_PREFIX_PROF,Constants.PROFESSIONAL_CODE_PREFIX_PRO+major.getId().toString()));
                List<Scene> scenes = sceneRepository.findByFactoryId(factory.getId());
                // 插入场景数据
                for (Scene scene : scenes){
                    designDataDtos.add(new DesignDataDto(Constants.SCENE_CODE_PREFIX_CJ+scene.getId(),scene.getName(),Constants.SCENE_CODE_PREFIX_CJ,Constants.PRO_FACTORY_CODE_PREFIX_PROF+factory.getId()));
                    List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
                    // 插入单元数据
                    for (UseCaseDiagram useCaseDiagram : useCaseDiagrams){
                        designDataDtos.add(new DesignDataDto(Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId(),useCaseDiagram.getName(),Constants.SCENE_UNIT_CODE_PREFIX_DY,Constants.SCENE_CODE_PREFIX_CJ+scene.getId()));
                        // 插入PG数据
                        PageDesignView pageDesignView = pageDesignViewRepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        if (pageDesignView !=null){
                            designDataDtos.add(new DesignDataDto(Constants.PAGE_CODE_PREFIX_PG+pageDesignView.getId(),pageDesignView.getName(),Constants.PAGE_CODE_PREFIX_PG,Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId()));
                            // 插入PL数据
                            List<PageDesignPL> pageDesignPLS = pageDesignPLRepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                            for (PageDesignPL pageDesignPL : pageDesignPLS){
                                designDataDtos.add(new DesignDataDto(Constants.PAGE_FLOW_CODE_PREFIX_PL+pageDesignPL.getId(),pageDesignPL.getName(),Constants.PAGE_FLOW_CODE_PREFIX_PL,Constants.PAGE_CODE_PREFIX_PG+pageDesignView.getId())); // 页面逻辑流属于PG
                            }
                        }
                        // 插入SA数据
                        List<PageDesignSA> pageDesignSAS = pageDesignSARepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        for (PageDesignSA pageDesignSA : pageDesignSAS){
                            designDataDtos.add(new DesignDataDto(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA+pageDesignSA.getId(),pageDesignSA.getName(),Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA,Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId()));
                        }
                        // 插入角色数据
                        List<Actor> actors = drawioParser.getActors(useCaseDiagram.getDiagramContent());
                        if (actors==null||actors.isEmpty()) continue;
                        for (Actor actor : actors){
                            designDataDtos.add(new DesignDataDto(actor.getId(),actor.getName(),Constants.ROLE_CODE_PREFIX_DX_R,Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId()));
                        }
                        // 插入数据对象数据
                        DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(scene.getId());
                        if (dataFlowDiagram!=null){
                            List<String> objectsOfDataFlowDiagrams = drawioParser.getObjectsOfDataFlowDiagram(dataFlowDiagram.getDfd1DrawioContent());
                            if (objectsOfDataFlowDiagrams!=null&&!objectsOfDataFlowDiagrams.isEmpty()){
                                objectsOfDataFlowDiagrams.forEach(ob->{
                                    if (!judgeExitCode(designDataDtos,Constants.DATA_MODEL_JSON_PREFIX_DM+ob)){
                                        designDataDtos.add(new DesignDataDto(Constants.DATA_MODEL_JSON_PREFIX_DM+ob,ob,Constants.DATA_MODEL_JSON_PREFIX_DM,Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId()));
                                    }
                                });
                            }
                        }
                    }
                }
            }
        }
        return designDataDtos;
    }

    /**
     * 若存在重复code，返回true
     * @param designDataDtos
     * @param code
     * @return
     */
    private Boolean judgeExitCode(List<DesignDataDto> designDataDtos,String code){
        return designDataDtos.stream().anyMatch(dto-> dto.getCode().equals(code));
    }
}
