package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.SystemInteractiveTimeDiagramSaveDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.SystemInteractiveTimeService;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SystemInteractiveTimeDiagramServiceImpl implements SystemInteractiveTimeService {
    @Resource
    SystemInteractiveTimeDiagramRepository sitDiagramRepository;
    @Resource
    DrawioParser drawioParser;
    @Autowired
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    @Autowired
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    @Autowired
    private SystemConfirmUseCaseEnterpriseRepository systemConfirmUseCaseEnterpriseRepository;
    @Autowired
    private SystemConfirmUseCaseEnterpriseObjectRepository systemConfirmUseCaseEnterpriseObjectRepository;

    @Override
    public Restful getModuleRelateObjects(String sceneId, String moduleName) {
        List<String> objects = new ArrayList<>();
        DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(sceneId);
        if (dataFlowDiagram != null) {
            objects = drawioParser.getObjectsOfDataFlowDiagramByModuleName(dataFlowDiagram.getDfd1DrawioContent(), moduleName);
        }
        objects = objects.stream().distinct().collect(Collectors.toList());
        return Restful.builder().data(objects).build();
    }

    @Override
    public Restful getObjectsOfSitd(String confirmUseCaseId) {
        SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = sitDiagramRepository.findBySystemUseCaseId(confirmUseCaseId);
        Map<String, Object> resultMap = new HashMap<>();
        if (systemInteractiveTimeDiagram != null) {
            String content = systemInteractiveTimeDiagram.getContent();
            List<Element> mxCellElements = drawioParser.getMxCellElements(content);
            if (content != null && mxCellElements.size() != 2) {
                List<String> objects = drawioParser.getObjectsOfSitDiagram(content);
                objects = objects.stream().distinct().toList();
                resultMap.put("objects", objects);
                if (objects.isEmpty()) {
                    resultMap.put("isEmptyDiagram", true);
                }
                else {
                    resultMap.put("isEmptyDiagram", false);
                }
                return Restful.ok("查询成功！", resultMap);
            }
        }
        resultMap.put("objects", null);
        resultMap.put("isEmptyDiagram", true);
        return Restful.ok("未找到时序交互图！", resultMap);
    }

    @Override
    @Transactional
    public Restful getSITDiagram(String confirmUseCaseId, List<String> objects) {
        String resultData = "";
        SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = sitDiagramRepository.findBySystemUseCaseId(confirmUseCaseId);
        SystemInteractiveTimeDiagram returnSitd = new SystemInteractiveTimeDiagram();
        if (systemInteractiveTimeDiagram == null) {
            SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid(confirmUseCaseId);
            if (confirmSystemUseCase == null) {
                resultData = "sequenceDiagram" + System.lineSeparator();
            }
            else {
                resultData = generateInitilizedMermaidCode(confirmSystemUseCase.getName(),
                        confirmSystemUseCase.getRole(),
                        confirmSystemUseCase.getMain(), objects);
            }
            returnSitd.setType("MermaidCode");
        }
        else {
            List<Element> mxCellElements = drawioParser.getMxCellElements(systemInteractiveTimeDiagram.getContent());
            if (mxCellElements.size() == 2 || mxCellElements.isEmpty() || systemInteractiveTimeDiagram.getContent().isEmpty()) {
                SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid(confirmUseCaseId);
                if (confirmSystemUseCase == null) {
                    resultData = "sequenceDiagram" + System.lineSeparator();
                }
                else {
                    resultData = generateInitilizedMermaidCode(confirmSystemUseCase.getName(),
                            confirmSystemUseCase.getRole(),
                            confirmSystemUseCase.getMain(), objects);
                }
                returnSitd.setType("MermaidCode");
            }
            else {
                resultData = systemInteractiveTimeDiagram.getContent();
                returnSitd.setType("DrawioXml");
            }
        }

        returnSitd.setContent(resultData);
        return Restful.builder().data(returnSitd).build();
    }

    private String generateInitilizedMermaidCode(String systemUsecaseName, String role, String mainProcess, List<String> objects) {
        // 获取对象 角色-ui页面-中台服务（页面逻辑）-后台服务（服务装配）-实体
        // 获取角色
        if (role == null) {
            role = "null";
        }
        // 获取交互操作
        // 获取角色操作
        List<String> opSteps = new ArrayList<>();
        if (mainProcess != null) {
            String regex = "(?<=\\d+\\.).*?(?=。)";//正则表达式提取 1.xx。 2.0xxx。
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(mainProcess);
            while (matcher.find()) {
                String step = matcher.group();
                Pattern execParttern = Pattern.compile("执行[^，。]*");
                Matcher execPartternMatcher = execParttern.matcher(step);
                while (execPartternMatcher.find()) {
                    opSteps.add(execPartternMatcher.group());
                }
            }
        }
        // 生成mermaid代码
        String sdActor = role;
        String sdUiPage = "UI页面";
        String sdMiddleService = systemUsecaseName + "-中台服务";
        String sdBackService = systemUsecaseName + "-后台服务";
        List<String> sdObjects = new ArrayList<>();
        for (String objectStr : objects) {
            sdObjects.add(objectStr + "-实体");
        }
        // 声明
        String sitdMermaidCode = String.format(
                "sequenceDiagram" + System.lineSeparator() +
                        "autonumber" + System.lineSeparator() + // 显示箭头序号
                        "actor %s" + System.lineSeparator() +
                        "participant %s" + System.lineSeparator() +
                        "participant %s" + System.lineSeparator() +
                        "participant %s" + System.lineSeparator(), sdActor, sdUiPage, sdMiddleService, sdBackService);
        // 声明
        String subSitdMermaid = "";
        for (String entityStr : sdObjects) {
            subSitdMermaid += String.format("participant %s" + System.lineSeparator(), entityStr);
        }
        sitdMermaidCode += subSitdMermaid;

        sitdMermaidCode += String.format("activate %s" + System.lineSeparator(), sdActor);
        for (String opStep : opSteps) {
            sitdMermaidCode += String.format("%s->>%s:%s" + System.lineSeparator(), sdActor, sdUiPage, opStep);
        }
        sitdMermaidCode += String.format("activate %s" + System.lineSeparator(), sdUiPage);
        sitdMermaidCode += String.format("%s->>%s:调用“%s”页面逻辑", sdUiPage, sdMiddleService, systemUsecaseName);
        sitdMermaidCode += System.lineSeparator();
        sitdMermaidCode += String.format("activate %s" + System.lineSeparator(), sdMiddleService);
        sitdMermaidCode += String.format("%s->>%s:调用“%s”业务逻辑", sdMiddleService, sdBackService, systemUsecaseName);
        sitdMermaidCode += System.lineSeparator();
        sitdMermaidCode += String.format("activate %s" + System.lineSeparator(), sdBackService);
        for (String entityStr : sdObjects) {
            sitdMermaidCode += String.format("%s->>%s:调用“%s”", sdBackService, entityStr, entityStr.replace("-实体", ""));
            sitdMermaidCode += System.lineSeparator();
            sitdMermaidCode += String.format("activate %s" + System.lineSeparator(), entityStr);
            sitdMermaidCode += String.format("%s-->>%s:返回“%s”数据", entityStr, sdBackService, entityStr.replace("-实体", ""));
            sitdMermaidCode += System.lineSeparator();
            sitdMermaidCode += String.format("deactivate %s" + System.lineSeparator(), entityStr);
        }
        sitdMermaidCode += String.format("%s-->>%s:返回“%s”数据", sdBackService, sdMiddleService, String.join(",", objects.toString()));
        sitdMermaidCode += System.lineSeparator();
        sitdMermaidCode += String.format("deactivate %s" + System.lineSeparator(), sdBackService);
        sitdMermaidCode += String.format("%s-->>%s:返回“%s”数据", sdMiddleService, sdUiPage, String.join(",", objects.toString()));
        sitdMermaidCode += System.lineSeparator();
        sitdMermaidCode += String.format("deactivate %s" + System.lineSeparator(), sdMiddleService);
        sitdMermaidCode += String.format("%s->>%s:显示“%s”信息", sdUiPage, sdUiPage, String.join(",", objects.toString()));
        sitdMermaidCode += System.lineSeparator();
        sitdMermaidCode += String.format("deactivate %s" + System.lineSeparator(), sdUiPage);
        sitdMermaidCode += String.format("deactivate %s" + System.lineSeparator(), sdActor);

        return sitdMermaidCode;
    }

    @Override
    public Restful saveSITDiagram(SystemInteractiveTimeDiagramSaveDto sitDiagramSaveDto) {
        SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = sitDiagramRepository.findBySystemUseCaseId(sitDiagramSaveDto.getSystemUseCaseId());
        if (systemInteractiveTimeDiagram == null) {
            SystemInteractiveTimeDiagram sitDiagram = new SystemInteractiveTimeDiagram(
                    generateId(),
                    sitDiagramSaveDto.getContent(),
                    sitDiagramSaveDto.getType(),
                    sitDiagramSaveDto.getSystemUseCaseId());
            sitDiagramRepository.save(sitDiagram);
            return  Restful.builder().msg("保存成功").build();
        }
        else {
            SystemInteractiveTimeDiagram sitDiagram = new SystemInteractiveTimeDiagram(
                    systemInteractiveTimeDiagram.getId(),
                    sitDiagramSaveDto.getContent(),
                    sitDiagramSaveDto.getType(),
                    sitDiagramSaveDto.getSystemUseCaseId()
            );
            sitDiagramRepository.save(sitDiagram);
            return  Restful.builder().msg("更新成功").build();
        }
    }

    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    @Override
    public Restful getConfirmSystemUseCaseData(String confirmUseCaseDiagramId) {
        SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid(confirmUseCaseDiagramId);
        return Restful.builder().data(confirmSystemUseCase).build();
    }

    @Override
    public Restful deleteSitDiagram(String useCaseDiagramId){
        sitDiagramRepository.deleteSystemInteractiveTimeDiagramBySystemUseCaseId(useCaseDiagramId);
        return null;
    }

    @Override
    public Restful getSystemInteractiveInfomation(String useCaseItemId) {
        FunctionViewInfo functionViewInfo = new FunctionViewInfo();
        // 1、查询系统用例确认表
        SystemUseCaseConfirm systemUseCaseConfirm = systemUseCaseConfirmRepository.findByItemId(useCaseItemId);
        String confirmUseCaseId = systemUseCaseConfirm.getId();
        // 2、通过system_use_case_id，查询 系统时序交互图表
        SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = sitDiagramRepository.findBySystemUseCaseId(confirmUseCaseId);
        if (systemInteractiveTimeDiagram == null) {
            functionViewInfo.setFunctionDescript("");
            functionViewInfo.setInteractiveDescript("");
            functionViewInfo.setMicroServiceName("");
            functionViewInfo.setBackServiceName("");
            functionViewInfo.setEntityNames("");
            return Restful.builder().data(functionViewInfo).build();
        }
        // 功能描述
        String funcDescript = systemUseCaseConfirm.getMain();
        // 交互描述
        String interactiveDescript = drawioParser.getInteractiveDescriptBySITD(systemInteractiveTimeDiagram.getContent());
        // 微服务、后端
        String serviceName = systemUseCaseConfirm.getName();
        // 实体
        List<String> objectList = drawioParser.getInteractiveEntitysBySITD(systemInteractiveTimeDiagram.getContent());
        functionViewInfo.setFunctionDescript(funcDescript);
        functionViewInfo.setInteractiveDescript(interactiveDescript);
        functionViewInfo.setMicroServiceName("中台服务-" + serviceName);
        functionViewInfo.setBackServiceName("后台服务-" + serviceName);
        functionViewInfo.setEntityNames(String.join(",", objectList));
        return Restful.builder().data(functionViewInfo).build();
    }

    @Override
    // 获取所有的交互图中的id数据
    public List<String> getAllSITDiagramIds() {
        List<SystemInteractiveTimeDiagram> sitDiagramList = sitDiagramRepository.findAll();
        List<String> sitDiagramIdList = new ArrayList<>();
        for (SystemInteractiveTimeDiagram sitDiagram : sitDiagramList) {
            sitDiagramIdList.add(sitDiagram.getId());
        }
        return sitDiagramIdList;
    }

    @Override
    public Restful getEnterpriseUseCaseInfo(String useCaseItemId) {
        Optional<SystemConfirmUseCaseEnterprise> systemConfirmUseCaseEnterpriseOptional = systemConfirmUseCaseEnterpriseRepository.findById(useCaseItemId);
        if (systemConfirmUseCaseEnterpriseOptional.isPresent()) {
            return Restful.ok("查询成功！", systemConfirmUseCaseEnterpriseOptional.get());
        }
        return Restful.error("查询失败！");
    }
    @Override
    public Restful getEnterpriseRelateObjects(String useCaseItemId) {
        List<Object> resultList = new ArrayList<>();
        Optional<SystemConfirmUseCaseEnterprise> systemConfirmUseCaseEnterpriseOptional = systemConfirmUseCaseEnterpriseRepository.findById(useCaseItemId);
        if (systemConfirmUseCaseEnterpriseOptional.isPresent()) {
            SystemConfirmUseCaseEnterprise systemConfirmUseCaseEnterprise = systemConfirmUseCaseEnterpriseOptional.get();
            List<SystemConfirmUseCaseEnterpriseObject> objects = systemConfirmUseCaseEnterpriseObjectRepository.findBySystemUseCaseConfirmEnterpriseId(systemConfirmUseCaseEnterprise.getId());
            if (objects != null) {
                for (SystemConfirmUseCaseEnterpriseObject object : objects) {
                    resultList.add(object.getObject());
                }
            }
            return Restful.ok("查询成功！", resultList);
        }
        return Restful.error("查询失败");
    }

    @Override
    public Restful getEnterpriseInteractiveTimeDiagram(String confirmSystemUseCaseId, List<String> objects) {
        String resultData = "";
        SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = sitDiagramRepository.findBySystemUseCaseId(confirmSystemUseCaseId);
        SystemInteractiveTimeDiagram returnSitd = new SystemInteractiveTimeDiagram();
        if (systemInteractiveTimeDiagram == null) {
            Optional<SystemConfirmUseCaseEnterprise> confirmSystemUseCaseOptinal = systemConfirmUseCaseEnterpriseRepository.findById(confirmSystemUseCaseId);
            if (confirmSystemUseCaseOptinal.isPresent()) {
                SystemConfirmUseCaseEnterprise systemConfirmUseCaseEnterprise = confirmSystemUseCaseOptinal.get();
                resultData = generateInitilizedMermaidCode(systemConfirmUseCaseEnterprise.getName(),
                        systemConfirmUseCaseEnterprise.getActors(),
                        systemConfirmUseCaseEnterprise.getDescription(), objects);
            }
            else {
                resultData = "sequenceDiagram" + System.lineSeparator();
            }
            returnSitd.setType("MermaidCode");
        }
        else {
            List<Element> mxCellElements = drawioParser.getMxCellElements(systemInteractiveTimeDiagram.getContent());
            if (mxCellElements.size() == 2 || mxCellElements.isEmpty() || systemInteractiveTimeDiagram.getContent().isEmpty()) {
                Optional<SystemConfirmUseCaseEnterprise> confirmSystemUseCaseOptinal = systemConfirmUseCaseEnterpriseRepository.findById(confirmSystemUseCaseId);
                if (confirmSystemUseCaseOptinal.isPresent()) {
                    SystemConfirmUseCaseEnterprise systemConfirmUseCaseEnterprise = confirmSystemUseCaseOptinal.get();
                    resultData = generateInitilizedMermaidCode(systemConfirmUseCaseEnterprise.getName(),
                            systemConfirmUseCaseEnterprise.getActors(),
                            systemConfirmUseCaseEnterprise.getDescription(), objects);
                }
                else {
                    resultData = "sequenceDiagram" + System.lineSeparator();
                }
                returnSitd.setType("MermaidCode");
            }
            else {
                resultData = systemInteractiveTimeDiagram.getContent();
                returnSitd.setType("DrawioXml");
            }
        }
        returnSitd.setContent(resultData);
        return Restful.builder().data(returnSitd).build();
    }
}
