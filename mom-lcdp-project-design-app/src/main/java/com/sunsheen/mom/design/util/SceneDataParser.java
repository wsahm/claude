package com.sunsheen.mom.design.util;

import cn.hutool.core.bean.BeanUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.pojo.dto.parse.BusinessUseCaseParseDto;
import com.sunsheen.mom.design.pojo.dto.parse.SceneDataParseDto;
import com.sunsheen.mom.design.pojo.dto.parse.SceneParseDto;
import com.sunsheen.mom.design.pojo.dto.parse.SceneUnitParseDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SceneDataParser {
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

    @Transactional(rollbackFor = Exception.class)
    public SceneDataParseDto parseData(){
        List<SceneSource> all = sceneSourceRepository.findAll();
        for(SceneSource sceneSource : all){
            String content = sceneSource.getContent();
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                SceneDataParseDto sceneDataParseDto = objectMapper.readValue(content, new TypeReference<SceneDataParseDto>() {
                });
                saveData(sceneDataParseDto);
                return sceneDataParseDto;
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveData(SceneDataParseDto sceneDataParseDto) throws JsonProcessingException {
        String factory = sceneDataParseDto.getFactory();
        Factory byName = factoryRepository.findByName(factory);
        if (byName == null) throw new RuntimeException("不存在工厂，解析失败");
        String factoryId = byName.getId();
        // 保存场景
        List<SceneParseDto> scenes = sceneDataParseDto.getScene();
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

    public List<SystemUseCase> parseSystemUseCase(String main,String bId) {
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
}

