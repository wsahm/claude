package com.sunsheen.mom.design.util;

import cn.hutool.core.bean.BeanUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.pojo.dto.parse.*;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FactoryDataParser {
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
    private FactoryViewUnitRepository factoryViewUnitRepository;
    @Autowired
    private FactoryPhysicsModelRepository factoryPhysicsModelRepository;
    @Autowired
    private FactoryViewRepository factoryViewRepository;
    @Autowired
    private MajorRepository majorRepository;
    @Autowired
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;

    @Transactional(rollbackFor = Exception.class)
    public void parseData() {
        String path = this.getClass().getClassLoader().getResource("").getPath();
        path = path.replaceFirst("/", "");
        path += "jsondata/0529YS_data.json";
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            String content = new String(bytes, StandardCharsets.UTF_8);
            EnterpriseDto enterpriseDto = objectMapper.readValue(content, new TypeReference<EnterpriseDto>() {
            });
            for (ProjectDto projectDto : enterpriseDto.getProjects()) {
                String projectName = projectDto.getName();
                saveRoles(projectDto.getRoles(), projectName);
                saveObjects(projectDto.getObjects(), projectName);
                saveSpeciality(projectDto.getSpecialities(), projectName);
//            saveFactoryView(factoryDataParseDto.getFactoryView(), factoryId);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveSceneData(List<SceneParseDto> scenes, String factoryId) throws JsonProcessingException {
        // 保存场景
        if (scenes == null || scenes.isEmpty()) {
            return;
        }
        for (SceneParseDto sceneParseDto : scenes){
            Scene saveScene;
            Scene byNameScene = sceneRepository.findByName(sceneParseDto.getSceneName());
            if(byNameScene!=null){
                String id = byNameScene.getId();
                BeanUtil.copyProperties(sceneParseDto,byNameScene);
                byNameScene.setId(id);
                byNameScene.setFactoryId(factoryId);
                byNameScene.setName(sceneParseDto.getSceneName());
                byNameScene.setCode(sceneParseDto.getSceneNumber());
//                byNameScene.setFlowChart(sceneParseDto.getActivityDiagram());
                saveScene = sceneRepository.save(byNameScene);
            }else {
                Scene scene = new Scene();
                BeanUtil.copyProperties(sceneParseDto,scene);
                scene.setFactoryId(factoryId);
                scene.setName(sceneParseDto.getSceneName());
                scene.setCode(sceneParseDto.getSceneNumber());
                saveScene = sceneRepository.save(scene);
            }
            if (sceneParseDto.getSceneUnits() == null) continue;
            // 保存场景单元
            for (SceneUnitParseDto sceneUnitParseDto : sceneParseDto.getSceneUnits()){
                SceneUnit sceneUnit = new SceneUnit();
                SceneUnit byNameAndSceneId = sceneUnitRepository.findByNameAndSceneId(sceneUnitParseDto.getSceneUnit(), saveScene.getId());
                if (byNameAndSceneId != null) {
                    BeanUtil.copyProperties(sceneUnitParseDto,sceneUnit);
                    sceneUnit.setId(byNameAndSceneId.getId());
                    sceneUnit.setName(sceneUnitParseDto.getSceneUnit());
                    // 前后置场景单元
                    String collect = sceneUnitParseDto.getPredecessorSceneUnit().stream().collect(Collectors.joining(";"));
                    sceneUnit.setPredecessorSceneUnit(collect);
                    String collect1 = sceneUnitParseDto.getSuccessorSceneUnit().stream().collect(Collectors.joining(";"));
                    sceneUnit.setSuccessorSceneUnit(collect1);
                    sceneUnit.setInputOutput(objectMapper.writeValueAsString(sceneUnitParseDto.getInputOutput()));
                    sceneUnit.setSystemEquipment(objectMapper.writeValueAsString(sceneUnitParseDto.getSystemEquipment()));
                    sceneUnit.setSceneId(saveScene.getId());
                }else {
                    BeanUtil.copyProperties(sceneUnitParseDto,sceneUnit);
                    sceneUnit.setName(sceneUnitParseDto.getSceneUnit());
                    // 前后置场景单元
                    String collect = sceneUnitParseDto.getPredecessorSceneUnit().stream().collect(Collectors.joining(";"));
                    sceneUnit.setPredecessorSceneUnit(collect);
                    String collect1 = sceneUnitParseDto.getSuccessorSceneUnit().stream().collect(Collectors.joining(";"));
                    sceneUnit.setSuccessorSceneUnit(collect1);
                    sceneUnit.setInputOutput(objectMapper.writeValueAsString(sceneUnitParseDto.getInputOutput()));
                    sceneUnit.setSystemEquipment(objectMapper.writeValueAsString(sceneUnitParseDto.getSystemEquipment()));
                    sceneUnit.setSceneId(saveScene.getId());
                }
                SceneUnit saveSceneUnit = sceneUnitRepository.save(sceneUnit);
                if (sceneUnitParseDto.getBusinessUseCases() == null) continue;
                // 保存业务用例
                for(BusinessUseCaseParseDto businessUseCaseParseDto : sceneUnitParseDto.getBusinessUseCases()){
                    BusinessUseCase businessUseCase = new BusinessUseCase();
                    BusinessUseCase byNameAndSceneUnitId = businessUseCaseRepository.findByNameAndSceneUnitId(businessUseCaseParseDto.getName(), saveSceneUnit.getSceneId());
                    if (byNameAndSceneUnitId !=null){
                        BeanUtil.copyProperties(businessUseCaseParseDto,businessUseCase);
                        businessUseCase.setId(byNameAndSceneUnitId.getId());
                        businessUseCase.setSceneUnitId(saveSceneUnit.getId());
                        BusinessUseCase saveBusinessUseCase = businessUseCaseRepository.save(businessUseCase);
                        List<SystemUseCase> systemUseCases = parseSystemUseCase(businessUseCase.getMain(), saveBusinessUseCase.getId());
                        for (SystemUseCase systemUseCase : systemUseCases){
                            SystemUseCase byNameAndBusinessUseCaseId = systemUseCaseRepository.findByNameAndBusinessUseCaseId(systemUseCase.getName(), systemUseCase.getBusinessUseCaseId());
                            if (byNameAndBusinessUseCaseId != null){
                                systemUseCase.setId(byNameAndBusinessUseCaseId.getId());
                                systemUseCaseRepository.save(systemUseCase);
                            }else {
                                systemUseCaseRepository.save(systemUseCase);
                            }
                        }
                    }else {
                        BeanUtil.copyProperties(businessUseCaseParseDto,businessUseCase);
                        businessUseCase.setSceneUnitId(saveSceneUnit.getId());
                        BusinessUseCase saveBusinessUseCase = businessUseCaseRepository.save(businessUseCase);
                        List<SystemUseCase> systemUseCases = parseSystemUseCase(businessUseCase.getMain(), saveBusinessUseCase.getId());
                        for (SystemUseCase systemUseCase : systemUseCases){
                            systemUseCaseRepository.save(systemUseCase);
                        }
                    }
                }
            }
        }
    }

    protected List<SystemUseCase> parseSystemUseCase(String main,String bId) {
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
        List<SystemUseCase> systemUseCases = new ArrayList<>();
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

    protected void saveRoles(List<RoleDto> roles, String fId) {
        for (RoleDto roleDto : roles) {
            Role businessRole = new Role();
            businessRole.setName(roleDto.getRoleName());
            businessRole.setCode(roleDto.getRoleCode());
            businessRole.setType(0);
            businessRole.setJobResponsibilities(roleDto.getJobResponsibilities());
            businessRole.setSkillRequirements(roleDto.getSkillRequirements());
            businessRole.setBusinessScope(roleDto.getBusinessScope());
            roleRepository.save(businessRole);
        }
    }

    protected void saveObjects(List<BusinessObjectDto> objectDtos, String fId) {
        for (BusinessObjectDto objectDto : objectDtos) {
            BusinessObject businessObject = new BusinessObject();
            businessObject.setName(objectDto.getName());
            businessObject.setDescription(objectDto.getDescription());
            businessObject.setType(0);
            businessObjectRepository.save(businessObject);
            for (DataItemDto dataItemDto : objectDto.getItems()) {
                BusinessObjectDataItem businessObjectDataItem = new BusinessObjectDataItem();
                businessObjectDataItem.setName(dataItemDto.getName());
                businessObjectDataItem.setType(dataItemDto.getType());
                businessObjectDataItem.setBusinessRules(dataItemDto.getMultiple());
                businessObjectDataItem.setDataSources(dataItemDto.getFormat());
                businessObjectDataItem.setRemark(dataItemDto.getComment());
                businessObjectDataItem.setBusinessObjectId(businessObject.getId());
                businessObjectDataItemRepository.save(businessObjectDataItem);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    protected void saveSpeciality(List<SpecialityDto> specialityDtos, String projectName) {
        for (SpecialityDto specialityDto : specialityDtos) {
            String majorId = saveMajorData(specialityDto.getName(), projectName);
            saveFactoryData(specialityDto.getFactories(), majorId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public String saveMajorData(String majorName, String projectName) {
        Major major = majorRepository.findByNameAndProjectName(majorName, projectName);
        if (major == null) {
            major = new Major();
            major.setName(majorName);
            major.setProjectName(projectName);
            majorRepository.save(major);
        }
        return major.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveFactoryData(List<FactoryDto> factoryDtos, String majorId) {
        for (FactoryDto factoryDto : factoryDtos) {
            // 名称 + majorId 查询工厂id
            Factory factory = factoryRepository.findByMajorIdAndName(majorId, factoryDto.getName());
            if (factory == null) {
                factory = new Factory();
                factory.setMajorId(majorId);
                factory.setCode(factoryDto.getCode());
                factory.setName(factoryDto.getName());
                factory.setDescription(factoryDto.getDescription());
                factory.setPhysicalModel(factoryDto.getPhysicalModel());
                factory = factoryRepository.save(factory);
            }
            else {
                factory.setCode(factoryDto.getCode());
                factory.setDescription(factoryDto.getDescription());
                factory.setPhysicalModel(factoryDto.getPhysicalModel());
                factoryRepository.save(factory);
            }
            String factoryId = factory.getId();
            // 保存物理模型
            FactoryPhysicsModel physicsModel = new FactoryPhysicsModel();
            physicsModel.setFactoryId(factoryId);
            physicsModel.setRegion(factoryDto.getRegions().toString());
            physicsModel.setProductLine(factoryDto.getProductLines().toString());
            physicsModel.setStorage(factoryDto.getStorages().toString());
            physicsModel.setDevice(factoryDto.getDevices().toString());
            physicsModel.setRole(factoryDto.getRoles().toString());
            factoryPhysicsModelRepository.save(physicsModel);
            // 保存业务流程中的 数据流图和流程图
            for (BusinessProcessDto businessProcessDto : factoryDto.getBusinessProcesses()) {
                BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findByFactoryId(factoryId);
                if (businessProcessDiagram == null) {
                    businessProcessDiagram = new BusinessProcessDiagram();
                    businessProcessDiagram.setFactoryId(factoryId);
                    businessProcessDiagram.setName(businessProcessDto.getName());
                    businessProcessDiagram.setProcessDiagram(businessProcessDto.getProcessDiagram().toString());
                    businessProcessDiagram.setDataFlowDiagram(businessProcessDto.getDataFlowDiagram().toString());
                    businessProcessDiagramRepository.save(businessProcessDiagram);
                } else {
                    businessProcessDiagram.setName(businessProcessDto.getName());
                    businessProcessDiagram.setProcessDiagram(businessProcessDto.getProcessDiagram().toString());
                    businessProcessDiagram.setDataFlowDiagram(businessProcessDto.getDataFlowDiagram().toString());
                    businessProcessDiagramRepository.save(businessProcessDiagram);
                }
            }
            // 保存业务的场景信息
        }
    }
}
