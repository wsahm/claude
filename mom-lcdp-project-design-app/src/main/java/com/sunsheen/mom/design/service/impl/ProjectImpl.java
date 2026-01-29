package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.ProjectService;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.pojo.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;

@Service
public class ProjectImpl implements ProjectService {
    
    private final MajorRepository majorRepository;
    private final FactoryRepository factoryRepository;
    private final SceneRepository sceneRepository;
    private final UseCaseDiagramRepository useCaseDiagramRepository;
    private final FlowDiagramRepository flowDiagramRepository;
    private final DataFlowDiagramRepository dataFlowDiagramRepository;
    private final DataFlowDiagramFactoryRepository dataFlowDiagramFactoryRepository;
    private final SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository;
    private final ERDiagramRepository erDiagramRepository;
    private final ERDiagramEnterpriseRespository erDiagramEnterpriseRespository;
    private final PageDesignSARepository pageDesignSARepository;
    private final PageDesignPLRepository pageDesignPLRepository;
    private final PageDesignViewRepository pageDesignViewRepository;
    private final PageDesignPictureRepository pageDesignPictureRepository;
    private final SceneUnitRepository sceneUnitRepository;
    private final BusinessUseCaseRepository businessUseCaseRepository;
    private final SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    
    @Autowired
    public ProjectImpl(MajorRepository majorRepository, FactoryRepository factoryRepository, SceneRepository sceneRepository,
                      UseCaseDiagramRepository useCaseDiagramRepository, FlowDiagramRepository flowDiagramRepository,
                      DataFlowDiagramRepository dataFlowDiagramRepository, DataFlowDiagramFactoryRepository dataFlowDiagramFactoryRepository,
                      SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository, ERDiagramRepository erDiagramRepository,
                      ERDiagramEnterpriseRespository erDiagramEnterpriseRespository, PageDesignSARepository pageDesignSARepository,
                      PageDesignPLRepository pageDesignPLRepository, PageDesignViewRepository pageDesignViewRepository,
                      PageDesignPictureRepository pageDesignPictureRepository, SceneUnitRepository sceneUnitRepository,
                      BusinessUseCaseRepository businessUseCaseRepository, SystemUseCaseConfirmRepository systemUseCaseConfirmRepository) {
        this.majorRepository = majorRepository;
        this.factoryRepository = factoryRepository;
        this.sceneRepository = sceneRepository;
        this.useCaseDiagramRepository = useCaseDiagramRepository;
        this.flowDiagramRepository = flowDiagramRepository;
        this.dataFlowDiagramRepository = dataFlowDiagramRepository;
        this.dataFlowDiagramFactoryRepository = dataFlowDiagramFactoryRepository;
        this.systemInteractiveTimeDiagramRepository = systemInteractiveTimeDiagramRepository;
        this.erDiagramRepository = erDiagramRepository;
        this.erDiagramEnterpriseRespository = erDiagramEnterpriseRespository;
        this.pageDesignSARepository = pageDesignSARepository;
        this.pageDesignPLRepository = pageDesignPLRepository;
        this.pageDesignViewRepository = pageDesignViewRepository;
        this.pageDesignPictureRepository = pageDesignPictureRepository;
        this.sceneUnitRepository = sceneUnitRepository;
        this.businessUseCaseRepository = businessUseCaseRepository;
        this.systemUseCaseConfirmRepository = systemUseCaseConfirmRepository;
    }
    
    @Override
    @Transactional
    public Restful clearProject(String projectId) {
        if (projectId == null || projectId.isEmpty()){
            return Restful.error("未输入项目ID");
        }
        // 根据projectId找到所有相关的专业
        List<Major> majors = majorRepository.findByProjectId(projectId);
        
        for (Major major : majors) {
            // 根据专业找到所有相关的工厂
            List<Factory> factories = factoryRepository.findByMajorId(major.getId().toString());
            
            for (Factory factory : factories) {
                // 清空数据流分析图工厂
                DataFlowDiagramFactory dataFlowDiagramFactory = dataFlowDiagramFactoryRepository.findByFactoryId(factory.getId());
                if (dataFlowDiagramFactory != null) {
                    dataFlowDiagramFactoryRepository.delete(dataFlowDiagramFactory);
                }
                
                // 根据工厂找到所有相关的业务场景
                List<Scene> scenes = sceneRepository.findByFactoryId(factory.getId());
                
                for (Scene scene : scenes) {
                    // 清空数据流分析图
                    DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(scene.getId());
                    if (dataFlowDiagram != null) {
                        dataFlowDiagramRepository.delete(dataFlowDiagram);
                    }
                    
                    // 根据业务场景找到所有相关的用例分析图
                    List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
                    
                    for (UseCaseDiagram useCaseDiagram : useCaseDiagrams) {
                        // 清空操作流分析图
                        flowDiagramRepository.deleteByUseCaseDiagramId(useCaseDiagram.getId());
                        
                        // 清空用例图下的所有pageDesignXXX的数据
                        List<PageDesignSA> pageDesignSAS = pageDesignSARepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        pageDesignSARepository.deleteAll(pageDesignSAS);
                        
                        List<PageDesignPL> pageDesignPLS = pageDesignPLRepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        pageDesignPLRepository.deleteAll(pageDesignPLS);
                        
                        PageDesignView pageDesignView = pageDesignViewRepository.findByUseCaseDiagramId(useCaseDiagram.getId());
                        if (pageDesignView != null) {
                            pageDesignViewRepository.delete(pageDesignView);
                        }
                        
                        // 清空PageDesignPicture数据
                        List<PageDesignPicture> pageDesignPictures = pageDesignPictureRepository.findByDirectoryId(useCaseDiagram.getId());
                        pageDesignPictureRepository.deleteAll(pageDesignPictures);
                    }
                    
                    // 清空用例分析图
                    useCaseDiagramRepository.deleteAll(useCaseDiagrams);
                    
                    // 清空时序交互分析图
                    // 根据场景找到所有场景单元
                    List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(scene.getId());
                    if (!sceneUnits.isEmpty()) {
                        // 提取场景单元ID列表
                        List<String> sceneUnitIds = new ArrayList<>();
                        for (SceneUnit sceneUnit : sceneUnits) {
                            sceneUnitIds.add(sceneUnit.getId());
                        }
                        
                        // 根据场景单元ID列表找到所有业务用例
                        List<BusinessUseCase> businessUseCases = businessUseCaseRepository.findBySceneUnitIdIn(sceneUnitIds);
                        for (BusinessUseCase businessUseCase : businessUseCases) {
                            // 根据业务用例找到所有系统用例确认
                            List<SystemUseCaseConfirm> systemUseCaseConfirms = systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                            for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                                // 删除对应的系统时序交互图
                                systemInteractiveTimeDiagramRepository.deleteSystemInteractiveTimeDiagramBySystemUseCaseId(systemUseCaseConfirm.getId());
                            }
                        }
                    }
                    
                    // 清空数据库设计数据
                    // 清空ERDiagram数据
                    erDiagramRepository.findBySceneId(scene.getId()).ifPresent(erDiagramRepository::delete);
                    
                    // 清空ERDiagramEnterprise数据
                    erDiagramEnterpriseRespository.findByAreaSceneId(scene.getId()).ifPresent(erDiagramEnterpriseRespository::delete);
                }
            }
        }
        
        return Restful.ok("项目已清空");
    }
}
