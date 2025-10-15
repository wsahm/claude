package com.sunsheen.mom.design.buider.impl;

import com.sunsheen.mom.common.pojo.dto.DesignDataDto;
import com.sunsheen.mom.design.pojo.dto.DesignDataOutputDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.sunsheen.mom.common.constants.Constants;

import java.util.ArrayList;
import java.util.List;

@Service
public class DevelopmentPlatformDataBuilder {
    private final MajorRepository majorRepository;
    private final FactoryRepository factoryRepository;
    private final SceneRepository sceneRepository;
    private final UseCaseDiagramRepository useCaseDiagramRepository;
    private final PageDesignViewRepository pageDesignViewRepository;
    private final PageDesignPLRepository pageDesignPLRepository;
    private final PageDesignSARepository pageDesignSARepository;

    @Autowired
    public DevelopmentPlatformDataBuilder(MajorRepository majorRepository, FactoryRepository factoryRepository, SceneRepository sceneRepository, UseCaseDiagramRepository useCaseDiagramRepository, PageDesignViewRepository pageDesignViewRepository, PageDesignPLRepository pageDesignPLRepository, PageDesignSARepository pageDesignSARepository) {
        this.majorRepository = majorRepository;
        this.factoryRepository = factoryRepository;
        this.sceneRepository = sceneRepository;
        this.useCaseDiagramRepository = useCaseDiagramRepository;
        this.pageDesignViewRepository = pageDesignViewRepository;
        this.pageDesignPLRepository = pageDesignPLRepository;
        this.pageDesignSARepository = pageDesignSARepository;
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
                        if (pageDesignView !=null)designDataDtos.add(new DesignDataDto(Constants.PAGE_CODE_PREFIX_PG+pageDesignView.getId(),pageDesignView.getName(),Constants.PAGE_CODE_PREFIX_PG,Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId()));
                        // 插入PL数据
                        List<PageDesignPL> pageDesignPLS = pageDesignPLRepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        for (PageDesignPL pageDesignPL : pageDesignPLS){
                            designDataDtos.add(new DesignDataDto(Constants.PAGE_FLOW_CODE_PREFIX_PL+pageDesignPL.getId(),pageDesignPL.getName(),Constants.PAGE_FLOW_CODE_PREFIX_PL,Constants.PAGE_CODE_PREFIX_PG+pageDesignView.getId())); // 页面逻辑流属于PG
                        }
                        // 插入SA数据
                        List<PageDesignSA> pageDesignSAS = pageDesignSARepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        for (PageDesignSA pageDesignSA : pageDesignSAS){
                            designDataDtos.add(new DesignDataDto(Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA+pageDesignSA.getId(),pageDesignSA.getName(),Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA,Constants.SCENE_UNIT_CODE_PREFIX_DY+useCaseDiagram.getId()));
                        }
                    }
                }
            }
        }
        return designDataDtos;
    }
}
