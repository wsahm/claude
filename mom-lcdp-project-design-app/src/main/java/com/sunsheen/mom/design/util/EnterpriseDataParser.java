package com.sunsheen.mom.design.util;

import cn.hutool.core.bean.BeanUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.parse.*;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.vo.SseInfoVo;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.FactoryViewService;
import com.sunsheen.mom.design.service.OperationControlUnitService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EnterpriseDataParser {
    @Resource
    SceneSourceRepository sceneSourceRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private SceneUnitRepository sceneUnitRepository;
    @Resource
    private RoleRepository roleRepository;
    @Resource
    private SystemUseCaseRepository systemUseCaseRepository;
    @Resource
    private BusinessUseCaseRepository businessUseCaseRepository;
    @Autowired
    private BusinessObjectRepository businessObjectRepository;
    @Autowired
    private BusinessObjectDataItemRepository businessObjectDataItemRepository;
    @Autowired
    private FactoryBusinessProcessRepository factoryBusinessProcessRepository;
    @Autowired
    private DataFlowDiagramFactoryRepository dataFlowDiagramFactoryRepository;
    @Autowired
    private FactoryPhysicsModelRepository factoryPhysicsModelRepository;
    @Autowired
    private MajorRepository majorRepository;
    @Autowired
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private OperationControlViewRepository operationControlViewRepository;;
    @Autowired
    private OperationControlAreaRepository operationControlAreaRepository;
    @Autowired
    private OperationControlUnitRepository operationControlUnitRepository;
    @Resource
    private OperationControlUnitService operationControlUnitService;
    @Resource
    private OperationControlViewUnitRepository operationControlViewUnitRepository;
    @Resource
    private OperationControlIndicatorRespository operationControlIndicatorRespository;
    @Autowired
    private LogUtil logUtil;
    @Autowired
    private FactoryViewService factoryViewService;

    @Transactional(rollbackFor = Exception.class)
    public void parseData(String jsonContent, String projectId, String taskId) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            EnterpriseDto enterpriseDto = objectMapper.readValue(jsonContent, new TypeReference<EnterpriseDto>() {
            });
            FeedbackSchedulePercentage(taskId, "数据解析存储...", 10);
            for (ProjectDto projectDto : enterpriseDto.getProjects()) {
                String projectName = projectDto.getName();
                Project byProjectId = projectRepository.getByMomrcProjectId(projectId);
                if (byProjectId == null) {
                    Project project = new Project();
                    project.setProjectName(projectName);
                    project.setMomrcProjectId(projectId);
                    projectRepository.save(project);
                    logUtil.log(String.format("完成%s的初始化设计建模", projectName));
                }
                else {
                    byProjectId.setProjectName(projectName);
                    projectRepository.save(byProjectId);
//                    logUtil.log(String.format("完成%s的设计建模转换", projectName));
                }
                FeedbackSchedulePercentage(taskId, "企业域解析存储...", 20);
                saveControlAreas(projectDto.getOperationControlAreas(), projectId);
                FeedbackSchedulePercentage(taskId, "企业视图解析存储...", 30);
                saveControlViews(projectDto.getOperationControlViews(), projectId);
                FeedbackSchedulePercentage(taskId, "企业指标解析存储...", 40);
                saveControlIndicators(projectDto.getOperationControlIndicators(), projectId);
                FeedbackSchedulePercentage(taskId, "业务角色解析存储...", 50);
                saveRoles(projectDto.getRoles(), projectId);
                FeedbackSchedulePercentage(taskId, "业务对象解析存储...", 70);
                saveObjects(projectDto.getObjects(), projectId);
                FeedbackSchedulePercentage(taskId, "业务流程、场景及场景单元解析存储...", 80);
                saveSpeciality(projectDto.getSpecialities(), projectId);
                FeedbackSchedulePercentage(taskId, "解析存储...", 100);
                SseSession.completeSse(taskId);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private void FeedbackSchedulePercentage(String taskId, String info, Integer percentage) {
        SseInfoVo sseInfoVo = new SseInfoVo();
        sseInfoVo.setPercentage(percentage);
        sseInfoVo.setOp(info);
        SseSession.SendSse(taskId, sseInfoVo);
    }

    protected void saveControlIndicators(List<OperationControlIndicatorDto> operationControlIndicators, String projectId) {
        if (operationControlIndicators == null){
            return;
        }
        for (OperationControlIndicatorDto operationControlIndicatorDto : operationControlIndicators) {
            OperationControlIndicator opCtrlIndicator = operationControlIndicatorRespository.findByDimensionAndNameAndTypeAndProjectId(
                    operationControlIndicatorDto.getDimension(), operationControlIndicatorDto.getName(), operationControlIndicatorDto.getType(), projectId
            );
            if (opCtrlIndicator == null) {
                opCtrlIndicator = new OperationControlIndicator();
                opCtrlIndicator.setName(operationControlIndicatorDto.getName());
                opCtrlIndicator.setType(operationControlIndicatorDto.getType());
                opCtrlIndicator.setProjectId(projectId);
                opCtrlIndicator.setDimension(operationControlIndicatorDto.getDimension());
                opCtrlIndicator.setCode(operationControlIndicatorDto.getCode());
                opCtrlIndicator.setAttachment(operationControlIndicatorDto.getAttachment());
                opCtrlIndicator.setInput(operationControlIndicatorDto.getInput());
                opCtrlIndicator.setOutput(operationControlIndicatorDto.getOutput());
                opCtrlIndicator.setFormula(operationControlIndicatorDto.getFormula());
                opCtrlIndicator.setFormulaDescription(operationControlIndicatorDto.getFormulaDescription());
            }
            opCtrlIndicator.setCode(operationControlIndicatorDto.getCode());
            opCtrlIndicator.setAttachment(operationControlIndicatorDto.getAttachment());
            opCtrlIndicator.setInput(operationControlIndicatorDto.getInput());
            opCtrlIndicator.setOutput(operationControlIndicatorDto.getOutput());
            opCtrlIndicator.setFormula(operationControlIndicatorDto.getFormula());
            opCtrlIndicator.setFormulaDescription(operationControlIndicatorDto.getFormulaDescription());
            operationControlIndicatorRespository.save(opCtrlIndicator);
        }
    }

    protected void saveControlAreas(List<OperationControlAreaDto> operationControlAreaDtos, String projectId) throws JsonProcessingException {
        for (OperationControlAreaDto operationControlAreaDto : operationControlAreaDtos) {
            OperationControlArea byNameAndProjectId =operationControlAreaRepository.findByNameAndProjectId(operationControlAreaDto.getName(), projectId);
            if (byNameAndProjectId == null) {
                OperationControlArea operationControlArea = new OperationControlArea();
                operationControlArea.setName(operationControlAreaDto.getName());
                operationControlArea.setProjectId(projectId);
                byNameAndProjectId = operationControlAreaRepository.save(operationControlArea);
            }
            Integer areaId = byNameAndProjectId.getId();
            for (OperationControlUnitDto operationControlUnitDto : operationControlAreaDto.getOperationControlUnits()) {
                OperationControlUnit byNameAndAreaId = operationControlUnitRepository.findByNameAndAreaId(operationControlUnitDto.getName(), areaId);
                if (byNameAndAreaId == null) {
                    OperationControlUnit operationControlUnit = new OperationControlUnit();
                    operationControlUnit.setName(operationControlUnitDto.getName());
                    operationControlUnit.setDescription(operationControlUnitDto.getDescription());
                    operationControlUnit.setActors(operationControlUnitDto.getActors());
                    operationControlUnit.setActionType(operationControlUnitDto.getActionType());
                    operationControlUnit.setArea(operationControlUnitDto.getArea());
                    operationControlUnit.setFormula(operationControlUnitDto.getFormula());
                    operationControlUnit.setIndexes(operationControlUnitDto.getIndexes());
                    operationControlUnit.setMainAction(operationControlUnitDto.getMainAction());
                    operationControlUnit.setInputObjects(objectMapper.writeValueAsString(operationControlUnitDto.getInputObjects()));
                    operationControlUnit.setOutputObjects(objectMapper.writeValueAsString(operationControlUnitDto.getOutputObjects()));
                    operationControlUnit.setInterfaces(objectMapper.writeValueAsString(operationControlUnitDto.getInterfaces()));
                    operationControlUnit.setAreaId(areaId);
                    operationControlUnitRepository.save(operationControlUnit);
                }
                else {
                    String unitId = String.valueOf(byNameAndAreaId.getId());
                    byNameAndAreaId.setDescription(operationControlUnitDto.getDescription());
                    byNameAndAreaId.setActors(operationControlUnitDto.getActors());
                    byNameAndAreaId.setActionType(operationControlUnitDto.getActionType());
                    byNameAndAreaId.setArea(operationControlUnitDto.getArea());
                    byNameAndAreaId.setFormula(operationControlUnitDto.getFormula());
                    byNameAndAreaId.setIndexes(operationControlUnitDto.getIndexes());
                    byNameAndAreaId.setMainAction(operationControlUnitDto.getMainAction());
                    byNameAndAreaId.setInputObjects(objectMapper.writeValueAsString(operationControlUnitDto.getInputObjects()));
                    byNameAndAreaId.setOutputObjects(objectMapper.writeValueAsString(operationControlUnitDto.getOutputObjects()));
                    byNameAndAreaId.setInterfaces(objectMapper.writeValueAsString(operationControlUnitDto.getInterfaces()));
                    byNameAndAreaId.setAreaId(areaId);
                    byNameAndAreaId.setId(Integer.valueOf(unitId));
                    operationControlUnitRepository.save(byNameAndAreaId);
                }
            }
        }
    }

    protected void saveControlViews(List<DiagramDto> operationControlViews, String projectId) throws JsonProcessingException {
        for (DiagramDto operationControlViewDto : operationControlViews) {
            OperationControlView byNameAndProjectId = operationControlViewRepository.findByNameAndProjectId(operationControlViewDto.getName(), projectId);
            if (byNameAndProjectId == null) {
                OperationControlView operationControlView = new OperationControlView();
                operationControlView.setName(operationControlViewDto.getName());
                operationControlView.setProjectId(projectId);
                operationControlView.setContent(objectMapper.writeValueAsString(operationControlViewDto));
                OperationControlView save = operationControlViewRepository.save(operationControlView);

                // 为 OperationControlView 创建一个相关的工厂视图
                try{
                    Restful restful = factoryViewService.create(save.getId().toString(), save.getName());
                }catch (Exception e){
                    log.error("创建相关的工厂视图失败",e);
                }

                // 解析视图单元并保存
                List<OperationControlViewUnit> operationControlViewUnits = operationControlUnitService.getNameAndCode(save.getContent());
                if (operationControlViewUnits!=null){
                    for (OperationControlViewUnit operationControlViewUnit : operationControlViewUnits){
                        operationControlViewUnit.setOperationControlViewId(save.getId());
                    }
                    operationControlViewUnitRepository.saveAll(operationControlViewUnits);
                }

            } else {
                byNameAndProjectId.setContent(objectMapper.writeValueAsString(operationControlViewDto));
                OperationControlView save = operationControlViewRepository.save(byNameAndProjectId);

                // 为 OperationControlView 创建一个相关的工厂视图
                try{
                    Restful restful = factoryViewService.create(save.getId().toString(), save.getName());
                }catch (Exception e){
                    log.error("创建相关的工厂视图失败",e);
                }
                // 解析视图单元并保存
                List<OperationControlViewUnit> operationControlViewUnits = operationControlUnitService.getNameAndCode(save.getContent());
                if (operationControlViewUnits!=null){
                    for (OperationControlViewUnit operationControlViewUnit : operationControlViewUnits){
                        operationControlViewUnit.setOperationControlViewId(save.getId());
                        OperationControlViewUnit operationControlViewUnit1 = operationControlViewUnitRepository.findByNameAndCodeAndOperationControlViewId(operationControlViewUnit.getName(), operationControlViewUnit.getCode(),save.getId());
                        if (operationControlViewUnit1!=null){
                            operationControlViewUnit.setId(operationControlViewUnit1.getId());
                            operationControlViewUnitRepository.save(operationControlViewUnit);
                        }else {
                            operationControlViewUnitRepository.save(operationControlViewUnit);
                        }
                    }
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    protected void saveRoles(List<RoleDto> roles, String projectId) {
        for (RoleDto roleDto : roles) {
            Role role = roleRepository.findByNameAndProjectId(roleDto.getRoleName(), projectId);
            if (role == null) {
                Role businessRole = new Role();
                businessRole.setName(roleDto.getRoleName());
                businessRole.setCode(roleDto.getRoleCode());
                businessRole.setDescription(roleDto.getRoleDescription());
                businessRole.setType(0);
                businessRole.setJobResponsibilities(roleDto.getJobResponsibilities());
                businessRole.setSkillRequirements(roleDto.getSkillRequirements());
                businessRole.setBusinessScope(roleDto.getBusinessScope());
                businessRole.setProjectId(projectId);
                roleRepository.save(businessRole);
            }
            else {
                role.setCode(roleDto.getRoleCode());
                role.setDescription(roleDto.getRoleDescription());
                role.setType(0);
                role.setJobResponsibilities(roleDto.getJobResponsibilities());
                role.setSkillRequirements(roleDto.getSkillRequirements());
                role.setBusinessScope(roleDto.getBusinessScope());
                roleRepository.save(role);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    protected void saveObjects(List<BusinessObjectDto> objectDtos, String projectId) {
        for (BusinessObjectDto objectDto : objectDtos) {
            BusinessObject saveedBusinessObject;
            BusinessObject byNameAndProjectName = businessObjectRepository.findByNameAndProjectId(objectDto.getName(), projectId);
            if (byNameAndProjectName == null) {
                BusinessObject businessObject = new BusinessObject();
                businessObject.setName(objectDto.getName());
                businessObject.setDescription(objectDto.getDescription());
                businessObject.setType(0);
                businessObject.setProjectId(projectId);
                saveedBusinessObject = businessObjectRepository.save(businessObject);
            }
            else {
                byNameAndProjectName.setDescription(objectDto.getDescription());
                saveedBusinessObject = businessObjectRepository.save(byNameAndProjectName);
            }
            for (DataItemDto dataItemDto : objectDto.getItems()) {
                BusinessObjectDataItem byNameAndBusinessObjectId = businessObjectDataItemRepository.findByNameAndBusinessObjectId(dataItemDto.getName(), saveedBusinessObject.getId());
                if (byNameAndBusinessObjectId == null) {
                    BusinessObjectDataItem businessObjectDataItem = new BusinessObjectDataItem();
                    businessObjectDataItem.setName(dataItemDto.getName());
                    businessObjectDataItem.setType(dataItemDto.getType());
                    businessObjectDataItem.setBusinessRules(dataItemDto.getMultiple());
                    businessObjectDataItem.setDataSources(dataItemDto.getFormat());
                    businessObjectDataItem.setRemark(dataItemDto.getComment());
                    businessObjectDataItem.setBusinessObjectId(saveedBusinessObject.getId());
                    businessObjectDataItemRepository.save(businessObjectDataItem);
                }
                else {
                    byNameAndBusinessObjectId.setType(dataItemDto.getType());
                    byNameAndBusinessObjectId.setBusinessRules(dataItemDto.getMultiple());
                    byNameAndBusinessObjectId.setDataSources(dataItemDto.getFormat());
                    byNameAndBusinessObjectId.setRemark(dataItemDto.getComment());
                    businessObjectDataItemRepository.save(byNameAndBusinessObjectId);
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    protected void saveSpeciality(List<SpecialityDto> specialityDtos, String projectId) throws JsonProcessingException {
        for (SpecialityDto specialityDto : specialityDtos) {
            String majorId = String.valueOf(saveMajorData(specialityDto.getName(), projectId));
            saveFactoryData(specialityDto.getFactories(), majorId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public int saveMajorData(String majorName, String projectId) {
        Major major = majorRepository.findByNameAndProjectId(majorName, projectId);
        if (major == null) {
            major = new Major();
            major.setName(majorName);
//            major.setCode("");
            major.setProjectId(projectId);
            major = majorRepository.save(major);
        }
        return major.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveFactoryData(List<FactoryDto> factoryDtos, String majorId) throws JsonProcessingException {
        for (FactoryDto factoryDto : factoryDtos) {
            // 名称 + majorId 查询工厂id
            Factory factory = factoryRepository.findByMajorIdAndName(majorId, factoryDto.getName());
            if (factory == null) {
                factory = new Factory();
                factory.setMajorId(majorId);
                factory.setCode(factoryDto.getCode());
                factory.setName(factoryDto.getName());
                factory.setDescription(factoryDto.getDescription());
                factory.setPhysicalModel(factoryDto.getPhysicalModel()); // 图片数据
                factory = factoryRepository.save(factory);
            }
            else {
                factory.setCode(factoryDto.getCode());
                factory.setDescription(factoryDto.getDescription());
                factory.setPhysicalModel(factoryDto.getPhysicalModel());
                factory = factoryRepository.save(factory);
            }
            String factoryId = factory.getId();
            // 保存物理模型
            FactoryPhysicsModel byFactoryId = factoryPhysicsModelRepository.findByFactoryId(factoryId);
            if (byFactoryId == null) {
                FactoryPhysicsModel physicsModel = new FactoryPhysicsModel();
                physicsModel.setFactoryId(factoryId);
                physicsModel.setRegion(objectMapper.writeValueAsString(factoryDto.getRegions()));
                physicsModel.setProductLine(objectMapper.writeValueAsString(factoryDto.getProductLines()));
                physicsModel.setStorage(objectMapper.writeValueAsString(factoryDto.getStorages()));
                physicsModel.setDevice(objectMapper.writeValueAsString(factoryDto.getDevices()));
                physicsModel.setRole(objectMapper.writeValueAsString(factoryDto.getRoles()));
                factoryPhysicsModelRepository.save(physicsModel);
            }
            else {
                byFactoryId.setRegion(objectMapper.writeValueAsString(factoryDto.getRegions()));
                byFactoryId.setProductLine(objectMapper.writeValueAsString(factoryDto.getProductLines()));
                byFactoryId.setStorage(objectMapper.writeValueAsString(factoryDto.getStorages()));
                byFactoryId.setDevice(objectMapper.writeValueAsString(factoryDto.getDevices()));
                byFactoryId.setRole(objectMapper.writeValueAsString(factoryDto.getRoles()));
                factoryPhysicsModelRepository.save(byFactoryId);
            }
            // 保存业务流程中的 数据流图和流程图
            for (BusinessProcessDto businessProcessDto : factoryDto.getBusinessProcesses()) {
                BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findByNameAndFactoryId(businessProcessDto.getName(), factoryId);
                if (businessProcessDiagram == null) {
                    businessProcessDiagram = new BusinessProcessDiagram();
                    businessProcessDiagram.setFactoryId(factoryId);
                    businessProcessDiagram.setName(businessProcessDto.getName());
                    businessProcessDiagram.setProcessDiagram(objectMapper.writeValueAsString(businessProcessDto.getProcessDiagram()));
                    businessProcessDiagram.setDataFlowDiagram(objectMapper.writeValueAsString(businessProcessDto.getDataFlowDiagram()));
                    businessProcessDiagramRepository.save(businessProcessDiagram);
                } else {
                    businessProcessDiagram.setProcessDiagram(objectMapper.writeValueAsString(businessProcessDto.getProcessDiagram()));
                    businessProcessDiagram.setDataFlowDiagram(objectMapper.writeValueAsString(businessProcessDto.getDataFlowDiagram()));
                    businessProcessDiagramRepository.save(businessProcessDiagram);
                }
            }
            // 保存业务的场景信息
            for (BusinessAreaDto businessAreaDto : factoryDto.getBusinessAreas()) {
                saveBusinessSceneData(businessAreaDto, factoryId);
            }
        }
    }

    public void saveBusinessSceneData(BusinessAreaDto businessAreaDto, String factoryId) throws JsonProcessingException {
        String businessAreaName = businessAreaDto.getName();
        for (BusinessSceneDto businessSceneDto : businessAreaDto.getBusinessScenes()) {
            Scene saveScene;
            Scene byNameScene = sceneRepository.findByNameAndBusinessAreaNameAndFactoryId(businessSceneDto.getSceneName(), businessAreaName, factoryId);
            if(byNameScene != null){
                byNameScene.setCode(businessSceneDto.getCode());
                byNameScene.setDescription(businessSceneDto.getDescribe());
                byNameScene.setMainObject(businessSceneDto.getMainBusinessObject());
                byNameScene.setOtherObjects(businessSceneDto.getOtherBusinessObject());
                byNameScene.setBusinessRules(getBusinessRules(businessSceneDto.getRules()));
                byNameScene.setStateDiagram(objectMapper.writeValueAsString(businessSceneDto.getStateDiagram()));
                byNameScene.setActivityDiagram(objectMapper.writeValueAsString(businessSceneDto.getActivityDiagram()));
                saveScene = sceneRepository.save(byNameScene);
            }
            else {
                Scene scene = new Scene();
                scene.setName(businessSceneDto.getSceneName());
                scene.setCode(businessSceneDto.getCode());
                scene.setDescription(businessSceneDto.getDescribe());
                scene.setBusinessAreaName(businessAreaName);
                scene.setMainObject(businessSceneDto.getMainBusinessObject());
                scene.setOtherObjects(businessSceneDto.getOtherBusinessObject());
                scene.setBusinessRules(getBusinessRules(businessSceneDto.getRules()));
                scene.setStateDiagram(objectMapper.writeValueAsString(businessSceneDto.getStateDiagram()));
                scene.setActivityDiagram(objectMapper.writeValueAsString(businessSceneDto.getActivityDiagram()));
                scene.setFactoryId(factoryId);
                saveScene = sceneRepository.save(scene);
            }
            if (businessSceneDto.getSceneUnitAreas() == null) continue;
            for (SceneUnitAreaDto sceneUnitAreaDto : businessSceneDto.getSceneUnitAreas()) {
                saveSceneUnitArea(sceneUnitAreaDto, saveScene.getId());
            }
        }
    }

    private String getBusinessRules(List<RuleDto> rules) {
        StringBuilder businessRule = new StringBuilder();
        for (RuleDto ruleDto : rules) {
            businessRule.append(ruleDto.getRule()).append("；");
        }
        return businessRule.toString();
    }

    public void saveSceneUnitArea(SceneUnitAreaDto sceneUnitAreaDto, String sceneId) throws JsonProcessingException {
        String categoryName = sceneUnitAreaDto.getName();
        for (SceneUnitDto sceneUnitDto : sceneUnitAreaDto.getSceneUnits()) {
            // 保存场景单元
            SceneUnit sceneUnit = new SceneUnit();
            SceneUnit byNameAndSceneId = sceneUnitRepository.findByNameAndSceneId(sceneUnitDto.getName(), sceneId);
            if (byNameAndSceneId != null) {
                sceneUnit.setId(byNameAndSceneId.getId());
                sceneUnit.setName(sceneUnitDto.getName());
                sceneUnit.setDescription(sceneUnitDto.getDescription());
                sceneUnit.setCategory(categoryName);
                sceneUnit.setDomain(sceneUnitDto.getArea());
                sceneUnit.setSceneUnitNumber(sceneUnitDto.getCode());
                sceneUnit.setStartState(sceneUnitDto.getStartState());
                sceneUnit.setEndState(sceneUnitDto.getEndState());
                sceneUnit.setUserRole(sceneUnitDto.getRole());
                sceneUnit.setUpstreamScene(sceneUnitDto.getUpScene());
                // 前后置场景单元
                sceneUnit.setPredecessorSceneUnit(sceneUnitDto.getFrontSceneUnit());
                sceneUnit.setSuccessorSceneUnit(sceneUnitDto.getAfterSceneUnit());
                sceneUnit.setRelatedBusinessScenes(sceneUnitDto.getRelateScene());
                sceneUnit.setExternalInterfaces(objectMapper.writeValueAsString(sceneUnitDto.getInterfaces()));
                sceneUnit.setInputOutput(objectMapper.writeValueAsString(sceneUnitDto.getObiects()));
//                sceneUnit.setSystemEquipment(objectMapper.writeValueAsString(sceneUnitDto.getSystemEquipment()));
                sceneUnit.setUsecaseDiagram(objectMapper.writeValueAsString(sceneUnitDto.getUsecaseDiagram()));
                sceneUnit.setSceneId(sceneId);
            } else {
                sceneUnit.setName(sceneUnitDto.getName());
                sceneUnit.setDescription(sceneUnitDto.getDescription());
                sceneUnit.setCategory(categoryName);
                sceneUnit.setDomain(sceneUnitDto.getArea());
                sceneUnit.setSceneUnitNumber(sceneUnitDto.getCode());
                sceneUnit.setStartState(sceneUnitDto.getStartState());
                sceneUnit.setEndState(sceneUnitDto.getEndState());
                sceneUnit.setUserRole(sceneUnitDto.getRole());
                sceneUnit.setUpstreamScene(sceneUnitDto.getUpScene());
                // 前后置场景单元
                sceneUnit.setPredecessorSceneUnit(sceneUnitDto.getFrontSceneUnit());
                sceneUnit.setSuccessorSceneUnit(sceneUnitDto.getAfterSceneUnit());
                sceneUnit.setRelatedBusinessScenes(sceneUnitDto.getRelateScene());
                sceneUnit.setExternalInterfaces(objectMapper.writeValueAsString(sceneUnitDto.getInterfaces()));
                sceneUnit.setInputOutput(objectMapper.writeValueAsString(sceneUnitDto.getObiects()));
//                sceneUnit.setSystemEquipment(objectMapper.writeValueAsString(sceneUnitDto.getSystemEquipment()));
                sceneUnit.setUsecaseDiagram(objectMapper.writeValueAsString(sceneUnitDto.getUsecaseDiagram()));
                sceneUnit.setSceneId(sceneId);
            }
            SceneUnit saveSceneUnit = sceneUnitRepository.save(sceneUnit);
            if (sceneUnitDto.getUsecaseDiagram() == null) continue;
            // 保存业务用例
            for (NodeDto nodeDto : sceneUnitDto.getUsecaseDiagram().getNodes()) {
                UsecaseInfoDto usecaseInfoDto = nodeDto.getUsecaseInfo();
                if (usecaseInfoDto == null) continue;
                BusinessUseCase businessUseCase = new BusinessUseCase();
                BusinessUseCase byNameAndSceneUnitId = businessUseCaseRepository.findByNameAndSceneUnitId(usecaseInfoDto.getName(), saveSceneUnit.getId());
                if (byNameAndSceneUnitId != null) {
                    BeanUtil.copyProperties(usecaseInfoDto, businessUseCase);
                    businessUseCase.setId(byNameAndSceneUnitId.getId());
                    businessUseCase.setSceneUnitId(saveSceneUnit.getId());
                    BusinessUseCase saveBusinessUseCase = businessUseCaseRepository.save(businessUseCase);
                    List<SystemUseCase> systemUseCases = parseSystemUseCase(businessUseCase.getMain(), saveBusinessUseCase.getId());
                    for (SystemUseCase systemUseCase : systemUseCases) {
                        SystemUseCase byNameAndBusinessUseCaseId = systemUseCaseRepository.findByNameAndBusinessUseCaseId(systemUseCase.getName(), systemUseCase.getBusinessUseCaseId());
                        if (byNameAndBusinessUseCaseId != null) {
                            systemUseCase.setId(byNameAndBusinessUseCaseId.getId());
                            systemUseCaseRepository.save(systemUseCase);
                        } else {
                            systemUseCaseRepository.save(systemUseCase);
                        }
                    }
                } else {
                    BeanUtil.copyProperties(usecaseInfoDto, businessUseCase);
                    businessUseCase.setSceneUnitId(saveSceneUnit.getId());
                    BusinessUseCase saveBusinessUseCase = businessUseCaseRepository.save(businessUseCase);
                    List<SystemUseCase> systemUseCases = parseSystemUseCase(businessUseCase.getMain(), saveBusinessUseCase.getId());
                    for (SystemUseCase systemUseCase : systemUseCases) {
                        systemUseCaseRepository.save(systemUseCase);
                    }
                }
            }
        }
    }

    public List<SystemUseCase> parseSystemUseCase(String main,String bId) {
        List<SystemUseCase> systemUseCases = new ArrayList<>();
        if (main == null) return systemUseCases;
        List<Role> all = roleRepository.findAll();
        List<String> roleNames = all.stream().map(Role::getName).collect(Collectors.toList());
        // 先按数字编号分割
        List<String> steps = new ArrayList<>();
        String[] splitByNumber = main.split("\\d+\\.");
        for (String step : splitByNumber) {
            if (!step.trim().isEmpty()) {
                steps.add(step.trim());
            }
        }
        // 若没有数字编号，按句号分割
        if (steps.isEmpty()) {
            String[] splitByPeriod = main.split("。");
            for (String step : splitByPeriod) {
                if (!step.trim().isEmpty()) {
                    steps.add(step.trim());
                }
            }
        }
        for (String step : steps) {
            // 找到第一个句号的位置
            int periodIndex = step.indexOf('。');
            String stepUntilPeriod = step;
            if (periodIndex > 0) {
                stepUntilPeriod = step.substring(0, periodIndex);
            }
            // 检查是否以角色开头，并去除角色名
            for (String roleName : roleNames) {
                if (stepUntilPeriod.startsWith(roleName)) {
                    String cleanedStep = stepUntilPeriod.substring(roleName.length()).trim();
                    // 若去除角色名后还有数字和点，继续去除
                    if (cleanedStep.matches("^\\d+\\.\\s*.*")) {
                        cleanedStep = cleanedStep.replaceFirst("^\\d+\\.\\s*", "");
                    }
                    // 去除可能的前导空格和标点
                    cleanedStep = cleanedStep.replaceAll("^[\\s、，,]+", "").trim();
                    SystemUseCase systemUseCase = new SystemUseCase();
                    systemUseCase.setName(cleanedStep);
                    systemUseCase.setBusinessUseCaseId(bId);
                    systemUseCases.add(systemUseCase);
                    break;
                }
            }
        }
        return systemUseCases;
    }
}
