package com.sunsheen.mom.design.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.event.publisher.UseCaseDiagramUpdateEventPublisher;
import com.sunsheen.mom.design.pojo.dto.*;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.vo.BusinessUseCaseEnterpriseVo;
import com.sunsheen.mom.design.pojo.vo.UseCaseDiagramVo;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.FlowDiagramService;
import com.sunsheen.mom.design.service.PageDesignService;
import com.sunsheen.mom.design.service.UseCaseDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.jdom2.Element;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class UseCaseDiagramServiceImpl implements UseCaseDiagramService {
    @Resource
    DrawioBuilder drawioBuilder;
    @Resource
    SceneUnitRepository sceneUnitRepository;
    @Resource
    private BusinessUseCaseRepository businessUseCaseRepository;
    @Resource
    private SystemUseCaseRepository systemUseCaseRepository;
    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Resource
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    @Resource
    private FlowDiagramService flowDiagramService;
    @Resource
    private DrawioParser drawioParser;
    @Resource
    private UseCaseDiagramUpdateEventPublisher useCaseDiagramUpdateEventPublisher;
    @Resource
    private UseCaseDiagramEnterpriseRepository useCaseDiagramEnterpriseRepository;
    @Resource
    private OperationControlViewUnitRepository operationControlViewUnitRepository;
    @Resource
    private BusinessUseCaseEnterpriseRepository businessUseCaseEnterpriseRepository;
    @Resource
    private OperationControlViewRepository operationControlViewRepository;
    @Resource
    private OperationControlAreaRepository operationControlAreaRepository;
    @Resource
    private OperationControlUnitRepository operationControlUnitRepository;
    @Resource
    private SystemConfirmUseCaseEnterpriseRepository systemConfirmUseCaseEnterpriseRepository;
    @Resource
    private PageDesignService pageDesignService;
    @Resource
    private PageDesignPLRepository pageDesignPLRepository;
    @Resource
    private PageDesignSARepository pageDesignSARepository;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private SystemConfirmUseCaseEnterpriseObjectRepository systemConfirmUseCaseEnterpriseObjectRepository;

    @Transactional
    @Override
    public Restful addUseCaseDiagram(String sceneId, String name) {
        UseCaseDiagram useCaseDiagram = new UseCaseDiagram();
        useCaseDiagram.setSceneId(sceneId);
        useCaseDiagram.setName(name);
        UseCaseDiagram save = useCaseDiagramRepository.save(useCaseDiagram);
        // 删除流程总图，保持同步
        flowDiagramService.deleteFlowTotalDiagram(sceneId);
        return Restful.builder().data(save).build();
    }

    @Override
    @Transactional
    public Restful generateCandidateSystemUseCase(UseCaseDiagramCreateDto useCaseDiagramCreateDto) {
        // 场景单元列表
        List<SceneUnit> sceneUnitList = sceneUnitRepository.findByIdIn(useCaseDiagramCreateDto.getSceneUnitId());
        // 添加角色
        Set<String> roles = sceneUnitList.stream().map(SceneUnit::getUserRole).collect(Collectors.toSet());
        addActors(roles.stream().toList());
        // 添加业务用例，并与角色连接
        addBussinessUseCases(sceneUnitList);
        // 添加系统用例候选，与业务用例连接
        addSystemUseCases(sceneUnitList);
        String xml = drawioBuilder.generateXml();
        // 保存xml
        UseCaseDiagram useCaseDiagram1 = useCaseDiagramRepository.findById(useCaseDiagramCreateDto.getUseCaseDiagramId()).orElse(null);
        if (useCaseDiagram1!=null){
            useCaseDiagram1.setDiagramContent(xml);
            UseCaseDiagram save = useCaseDiagramRepository.save(useCaseDiagram1);
            // 发布事件，删除流程图，保持同步
            useCaseDiagramUpdateEventPublisher.onUseCaseDiagramUpdate(useCaseDiagramCreateDto.getSceneId(),useCaseDiagramCreateDto.getUseCaseDiagramId());
            UseCaseDiagramVo useCaseDiagramVo = new UseCaseDiagramVo(save.getId(), save.getDiagramContent());
            return Restful.builder().data(useCaseDiagramVo).build();
        }
        // 删除流程总图，保持同步
        useCaseDiagramUpdateEventPublisher.onUseCaseDiagramUpdate(useCaseDiagramCreateDto.getSceneId(),useCaseDiagramCreateDto.getUseCaseDiagramId());
        return Restful.builder().msg("创建失败").code(1).build();
    }

    @Override
    public Restful getList(String sceneId) {
        List<UseCaseDiagram> allBySceneId = useCaseDiagramRepository.findAllBySceneId(sceneId);
        allBySceneId.forEach(uc->{
            uc.setDiagramContent(null);
        });
        return Restful.builder().data(allBySceneId).build();
    }

    private void addSystemUseCases(List<SceneUnit> sceneUnitList) {
        List<String> sceneUnitIdList = sceneUnitList.stream().map(SceneUnit::getId).toList();
        List<BusinessUseCase> businessUseCaseList = businessUseCaseRepository.findBySceneUnitIdIn(sceneUnitIdList);
        // 如果场景单元下没有业务用例，使用场景单元替代
        if (businessUseCaseList.isEmpty()){
            sceneUnitList.forEach(su->{
                int index = sceneUnitList.indexOf(su);
                String id = DrawioConstants.SYSTEM_USE_CASE + su.getId();
                int yPosition = DrawioConstants.START_Y + index * (DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING);
                drawioBuilder.addUseCase(id, DrawioConstants.SYSTEM_USECASE_NAME_PREFIX+su.getName(), DrawioConstants.SECOND_COLUMN_X, yPosition,DrawioConstants.SYSTEM_USE_CASE_TYPE)
                        .addConnectionWithValue(generateId(),DrawioConstants.BUSINESS_USE_CASE+su.getId(),id,DrawioConstants.EDGE_SPLIT_2);
            });
        }else {
            List<String> bussinessUseCaseIdList = businessUseCaseList.stream().map(BusinessUseCase::getId).toList();
            List<SystemUseCase> systemUseCaseList = systemUseCaseRepository.findByBusinessUseCaseIdIn(bussinessUseCaseIdList);
            if(systemUseCaseList.isEmpty()){
                // 如果没有对应系统用例数据，复制业务用例，生成系统用例
                businessUseCaseList.forEach(bu->{
                    int index = businessUseCaseList.indexOf(bu);
                    String id = DrawioConstants.SYSTEM_USE_CASE + bu.getId();
                    int yPosition = DrawioConstants.START_Y + index * (DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING);
                    drawioBuilder.addUseCase(id, DrawioConstants.SYSTEM_USECASE_NAME_PREFIX+bu.getName(), DrawioConstants.SECOND_COLUMN_X, yPosition,DrawioConstants.SYSTEM_USE_CASE_TYPE)
                            .addConnectionWithValue(generateId(),DrawioConstants.BUSINESS_USE_CASE+bu.getId(),id,DrawioConstants.EDGE_SPLIT_2);
                });
            }else {
                // 有对应系统用例数据
                systemUseCaseList.forEach(systemUseCase->{
                    int index = systemUseCaseList.indexOf(systemUseCase);
                    String id = DrawioConstants.SYSTEM_USE_CASE+ systemUseCase.getId();
                    int yPosition = DrawioConstants.START_Y + index * (DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING);
                    drawioBuilder.addUseCase(id,DrawioConstants.SYSTEM_USECASE_NAME_PREFIX+systemUseCase.getName(),DrawioConstants.SECOND_COLUMN_X,yPosition,DrawioConstants.SYSTEM_USE_CASE_TYPE)
                            .addConnectionWithValue(generateId(),DrawioConstants.BUSINESS_USE_CASE+systemUseCase.getBusinessUseCaseId(),id,DrawioConstants.EDGE_SPLIT_2);
                });
            }
        }
    }

    /**
     * 添加角色并自动布局
     */
    private void addActors(List<String> actorNames) {
        for (int i = 0; i < actorNames.size(); i++) {
            String id = "Actor_" + actorNames.get(i);
            int yPosition = DrawioConstants.START_Y + i * (DrawioConstants.ACTOR_HEIGHT + DrawioConstants.VERTICAL_SPACING);
            drawioBuilder.addActor(id, actorNames.get(i), DrawioConstants.ACTOR_COLUMN_X, yPosition);
        }
    }

    /**
     * 添加业务用例并自动布局、连接角色
     */
    private List<String> addBussinessUseCases(List<SceneUnit> sceneUnitList) {
        List<String> sceneUnitIdList = sceneUnitList.stream().map(SceneUnit::getId).toList();
        List<BusinessUseCase> businessUseCaseList = businessUseCaseRepository.findBySceneUnitIdIn(sceneUnitIdList);

        if (businessUseCaseList.isEmpty()){
            // 添加角色-业务用例框
            drawioBuilder.addRectangle("BA–BUC","",DrawioConstants.ACTOR_COLUMN_X - 10,DrawioConstants.START_Y-10,DrawioConstants.BA_BUC_WIDTH,sceneUnitList.size()*(DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING)+20,false);

            // 如果没有对应业务用例，使用场景单元充当业务用例
            sceneUnitList.forEach(su->{
                int index = sceneUnitList.indexOf(su);
                String id = DrawioConstants.BUSINESS_USE_CASE + su.getId();
                int yPosition = DrawioConstants.START_Y + index * (DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING);
                drawioBuilder.addUseCase(id, DrawioConstants.BUSINESS_USECASE_NAME_PREFIX+su.getName(), DrawioConstants.FIRST_COLUMN_X, yPosition,DrawioConstants.BUSINESS_USE_CASE_TYPE)
                        .addConnection(generateId(),"Actor_"+su.getUserRole(),id);
            });
            return null;
        }else{
            // 添加角色-业务用例框
            drawioBuilder.addRectangle("BA–BUC","",DrawioConstants.ACTOR_COLUMN_X - 10,DrawioConstants.START_Y-10,DrawioConstants.BA_BUC_WIDTH,businessUseCaseList.size()*(DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING)+20,false);

            // 有对应业务用例
            return businessUseCaseList.stream()
                    .map(businessUseCase -> {
                        int index = businessUseCaseList.indexOf(businessUseCase);
                        String id = DrawioConstants.BUSINESS_USE_CASE + businessUseCase.getId();
                        int yPosition = DrawioConstants.START_Y + index * (DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING);
                        SceneUnit sceneUnit = sceneUnitList.stream().filter(su -> su.getId().equals(businessUseCase.getSceneUnitId())).findFirst().orElse(null);
                        drawioBuilder.addUseCase(id, DrawioConstants.BUSINESS_USECASE_NAME_PREFIX+businessUseCase.getName(), DrawioConstants.FIRST_COLUMN_X, yPosition,DrawioConstants.BUSINESS_USE_CASE_TYPE)
                                .addConnection(generateId(),"Actor_"+sceneUnit.getUserRole(),id);
                        return id;
                    })
                    .toList();
        }
    }

    @Override
    public Restful getContent(String useCaseDiagramId) {
        UseCaseDiagram useCaseDiagram = useCaseDiagramRepository.findById(useCaseDiagramId).get();
        if(useCaseDiagram == null){
            return Restful.builder().msg("没有用例图数据").code(1).build();
        }
        return Restful.builder().data(useCaseDiagram).build();
    }

    @Override
    @Transactional
    public Restful saveUseCaseDiagram(UseCaseDiagramSavaDto useCaseDiagramSavaDto) {
        UseCaseDiagram useCaseDiagram = useCaseDiagramRepository.findById(useCaseDiagramSavaDto.getUseCaseDiagramId()).orElse(null);
        if (useCaseDiagram != null){
            useCaseDiagram.setDiagramContent(useCaseDiagramSavaDto.getContent());
            UseCaseDiagram save = useCaseDiagramRepository.save(useCaseDiagram);
            // 解析确认系统用例
            parseSystemUseCaseConfirm(useCaseDiagramSavaDto.getContent(),useCaseDiagramSavaDto.getUseCaseDiagramId());
            // 删除流程图，保持同步
            useCaseDiagramUpdateEventPublisher.onUseCaseDiagramUpdate(save.getSceneId(),save.getId());
        }
        return Restful.builder().msg("保存成功").build();
    }

    private void parseSystemUseCaseConfirm(String content,String useCaseDiagramId) {
        List<Element> derivativeSystemUseCase2 = drawioParser.getDerivativeSystemUseCase(content);
        List<SystemUseCaseConfirm> systemUseCaseConfirms = new ArrayList<>();
        derivativeSystemUseCase2.forEach(duc->{
            // 存页面逻辑、业务逻辑
            PageDesignPL pageDesignPL = pageDesignPLRepository.findByItemId(duc.getAttributeValue("id"));
            if (pageDesignPL == null) pageDesignService.savePL(new PageDesignPL(null,null,duc.getAttributeValue("value"),duc.getAttributeValue("id"),useCaseDiagramId));

            PageDesignSA pageDesignSA = pageDesignSARepository.findByItemId(duc.getAttributeValue("id"));
            if (pageDesignSA == null) pageDesignService.saveSA(new PageDesignSA(null,null,duc.getAttributeValue("value"),duc.getAttributeValue("id"),useCaseDiagramId));

            // 存确认系统用例
            SystemUseCaseConfirm byItemId = systemUseCaseConfirmRepository.findByItemId(duc.getAttributeValue("id"));
            if (byItemId != null) {
                return;
            }
            SystemUseCaseConfirm systemUseCaseConfirm = new SystemUseCaseConfirm();
            systemUseCaseConfirm.setItemId(duc.getAttributeValue("id"));
            systemUseCaseConfirm.setName(duc.getAttributeValue("value"));
            String bid = drawioParser.getParentByLevel(duc, drawioParser.getelementMap(content), 2).getAttributeValue("id");
            systemUseCaseConfirm.setBusinessUseCaseId(bid.replaceFirst("^BusinessUseCases_", ""));
            systemUseCaseConfirms.add(systemUseCaseConfirm);
        });
        systemUseCaseConfirmRepository.saveAll(systemUseCaseConfirms);
    }

    @Override
    public Restful getBusinessUseCaseInfo(String id) {
        String bsId = id.replace(DrawioConstants.BUSINESS_USE_CASE, "");
        BusinessUseCase businessUseCase = businessUseCaseRepository.findById(bsId).orElse(null);
        if (businessUseCase != null){
            String object = generateObjectInfo(businessUseCase.getSceneUnitId());
            businessUseCase.setObject(object);
            return  Restful.builder().data(businessUseCase).build();
        }else {
            BusinessUseCase businessUseCase1 = new BusinessUseCase();
            SceneUnit sceneUnit = sceneUnitRepository.findById(bsId).orElse(null);
            if (sceneUnit==null){
                return  Restful.builder().data(businessUseCase1).build();
            }
            BeanUtil.copyProperties(sceneUnit,businessUseCase1);
            businessUseCase1.setRole(sceneUnit.getUserRole());
            String object = generateObjectInfo(sceneUnit.getId());
            businessUseCase1.setObject(object);
            return  Restful.builder().data(businessUseCase1).build();
        }
    }

    /**
     * 业务用例object设置为场景单元输入输出对象
     */
    private String generateObjectInfo(String sceneUnitId) {
        SceneUnit sceneUnit = sceneUnitRepository.findById(sceneUnitId).orElseThrow();
        String inputOutput = sceneUnit.getInputOutput();
        List<SceneUnitInputOutputDto> sceneUnitInputOutputDtos = JSONUtil.toBean(inputOutput, new TypeReference<>(){},false);
        StringBuilder objectbuilder = new StringBuilder();
        sceneUnitInputOutputDtos.forEach(sceneUnitInputOutputDto -> {
            objectbuilder.append(sceneUnitInputOutputDto.getInObject()).append(";").append(sceneUnitInputOutputDto.getOutObject()).append(";");
        });
        return objectbuilder.toString();
    }

    @Override
    public Restful addSystemUseCaseConfirm(List<SystemUseCaseConfirmAddDto> systemUseCaseConfirmDto) {
        systemUseCaseConfirmDto.forEach(suc->{
            SystemUseCaseConfirm byItemId = systemUseCaseConfirmRepository.findByItemId(suc.getItemId());
            if (byItemId!=null){
                // 如果有数据
                SystemUseCaseConfirm systemUseCaseConfirm = new SystemUseCaseConfirm();
                BeanUtil.copyProperties(suc,systemUseCaseConfirm);
                systemUseCaseConfirm.setId(byItemId.getId());
                systemUseCaseConfirm.setBusinessUseCaseId(systemUseCaseConfirm.getBusinessUseCaseId().replaceFirst("^BusinessUseCases_", ""));
                systemUseCaseConfirmRepository.save(systemUseCaseConfirm);
                return;
            }
            SystemUseCaseConfirm systemUseCaseConfirm = new SystemUseCaseConfirm();
            BeanUtil.copyProperties(suc,systemUseCaseConfirm);
            systemUseCaseConfirm.setBusinessUseCaseId(systemUseCaseConfirm.getBusinessUseCaseId().replaceFirst("^BusinessUseCases_", ""));
            systemUseCaseConfirmRepository.save(systemUseCaseConfirm);
        });
        return Restful.builder().msg("保存确认系统用例成功").build();
    }

    @Override
    @Transactional
    public Restful deleteUseCaseDiagram(String useCaseDiagramId) {
        UseCaseDiagram useCaseDiagram = useCaseDiagramRepository.findById(useCaseDiagramId).orElse(null);
        // 删除流程总图，保持同步
        if (useCaseDiagram != null) {
            useCaseDiagramUpdateEventPublisher.onUseCaseDiagramUpdate(useCaseDiagram.getSceneId(),useCaseDiagram.getId());
        }
        useCaseDiagramRepository.deleteById(useCaseDiagramId);
        return Restful.builder().msg("删除成功").build();
    }

    @Override
    public List<UseCaseDiagram> getCompleteList(String sceneId) {
        return useCaseDiagramRepository.findAllBySceneId(sceneId);
    }

    @Override
    public Restful getSystemUseCaseConfirm(String itemId) {
        SystemUseCaseConfirm byItemId = systemUseCaseConfirmRepository.findByItemId(itemId);
        return Restful.builder().data(byItemId).build();
    }

    @Override
    public Restful getSystemUseCaseinfo(String systemUseCaseId) {
        SystemUseCase systemUseCase = systemUseCaseRepository.findById(systemUseCaseId.replace(DrawioConstants.SYSTEM_USE_CASE, "")).orElse(null);
        if (systemUseCase == null){
            return Restful.error("未找到系统用例数据");
        }
        return Restful.builder().data(systemUseCase).build();
    }

    /**
     * 生成唯一ID
     */
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    /**
     * 保存XML到文件
     */
    public void saveToFile(String xmlContent, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(xmlContent);
        }
    }

    @Override
    public Restful getUseCaseDiagramEnterprise(String operationControlViewId) {
        UseCaseDiagramEnterprise useCaseDiagramEnterprise = useCaseDiagramEnterpriseRepository.findByOperationControlViewId(operationControlViewId);
        // 生成用例图
        if (useCaseDiagramEnterprise == null){
            Set<String> actorSet = new HashSet<>();
            String content = "";
            List<OperationControlViewUnit> operationControlViewUnits = operationControlViewUnitRepository.findByOperationControlViewId(Integer.valueOf(operationControlViewId));
            operationControlViewUnits.forEach(unit->{
                // 在同项目的域下找匹配的单元
                OperationControlView operationControlView = operationControlViewRepository.findById(operationControlViewId).orElse(null);
                String projectId = operationControlView.getProjectId();
                List<OperationControlArea> operationControlAreas = operationControlAreaRepository.findByProjectId(projectId);

                // 找出Name相同的operationControlUnit
                List<OperationControlUnit> ocUnits = new ArrayList<>();
                for (OperationControlArea area : operationControlAreas) {
                    ocUnits.addAll(operationControlUnitRepository.findByAreaId(area.getId()));
                }
                List<OperationControlUnit> list = ocUnits.stream().filter(ocUnit -> {
                    return ocUnit.getName().equals(unit.getName());
                }).toList();
                OperationControlUnit operationControlUnit = list.getFirst();


                if(operationControlUnit!=null){
                    // 构图
                    int index = operationControlViewUnits.indexOf(unit);
                    String id = DrawioConstants.BUSINESS_USE_CASE+unit.getId();
                    int yPosition = DrawioConstants.START_Y + index * (DrawioConstants.USE_CASE_HEIGHT + DrawioConstants.VERTICAL_SPACING);
                    List<String> actors = splitActors(operationControlUnit.getActors());
                    String firstActor = actors.isEmpty() ? "" : actors.getFirst();
                    drawioBuilder.addUseCase(id, unit.getName(), DrawioConstants.FIRST_COLUMN_X, yPosition, DrawioConstants.BUSINESS_USE_CASE_TYPE)
                            .addConnection(String.valueOf(unit.getId()), DrawioConstants.ACTOR_PREFIX+firstActor, id);

                    // 存一个企业运营业务用例，以待使用
                    BusinessUseCaseEnterprise businessUseCaseEnterprise = new BusinessUseCaseEnterprise();
                    BeanUtil.copyProperties(operationControlUnit,businessUseCaseEnterprise,"id");
                    businessUseCaseEnterprise.setName(unit.getName());
                    businessUseCaseEnterprise.setItemId(id);
                    businessUseCaseEnterprise.setOperationControlViewId(Long.valueOf(operationControlViewId));
                    BusinessUseCaseEnterprise oldBusinessUseCaseEnterprise = businessUseCaseEnterpriseRepository.findByItemId(id);
                    if (oldBusinessUseCaseEnterprise!=null){
                        businessUseCaseEnterprise.setId(oldBusinessUseCaseEnterprise.getId());
                        businessUseCaseEnterpriseRepository.save(businessUseCaseEnterprise);
                    }else {
                        businessUseCaseEnterpriseRepository.save(businessUseCaseEnterprise);
                    }

                    // 将actor加入set
                    List<String> strings = splitActors(operationControlUnit.getActors());
                    actorSet.addAll(strings);
                }
            });

            // 生成图中角色
            AtomicInteger index = new AtomicInteger(0);
            actorSet.forEach(actor->{
                drawioBuilder.addActor(DrawioConstants.ACTOR_PREFIX+actor,actor,DrawioConstants.ACTOR_COLUMN_X,DrawioConstants.START_Y+DrawioConstants.USE_CASE_WIDTH*index.get());
                index.getAndIncrement();
            });

            content = drawioBuilder.generateXml();
            UseCaseDiagramEnterprise useCaseDiagramEnterprise1 = new UseCaseDiagramEnterprise();
            useCaseDiagramEnterprise1.setDiagramContent(content);
            useCaseDiagramEnterprise1.setOperationControlViewId(operationControlViewId);
            return Restful.builder().data(useCaseDiagramEnterprise1).build();
        }

        return Restful.builder().data(useCaseDiagramEnterprise).build();
    }

    private List<String> splitActors(String actors){
        if (actors == null || actors.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(actors.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    @Override
    public Restful saveUseCaseDiagramEnterprise(UseCaseDiagramEnterprise useCaseDiagramEnterprise) {
        UseCaseDiagramEnterprise byOperationControlViewId = useCaseDiagramEnterpriseRepository.findByOperationControlViewId(useCaseDiagramEnterprise.getOperationControlViewId());
        if (byOperationControlViewId!=null){
            useCaseDiagramEnterprise.setId(byOperationControlViewId.getId());
            UseCaseDiagramEnterprise save = useCaseDiagramEnterpriseRepository.save(useCaseDiagramEnterprise);
            parseSystemUseCaseConfirmEnterprise(useCaseDiagramEnterprise.getDiagramContent());
            return  Restful.builder().data(save).msg("保存成功").build();
        }else {
            UseCaseDiagramEnterprise save = useCaseDiagramEnterpriseRepository.save(useCaseDiagramEnterprise);
            parseSystemUseCaseConfirmEnterprise(useCaseDiagramEnterprise.getDiagramContent());
            return  Restful.builder().data(save).msg("保存成功").build();
        }
    }

    private void parseSystemUseCaseConfirmEnterprise(String content) {
        List<Element> derivativeSystemUseCase = drawioParser.getDerivativeSystemUseCase(content);
        derivativeSystemUseCase.forEach(duc->{
            SystemConfirmUseCaseEnterprise systemConfirmUseCaseEnterprise = systemConfirmUseCaseEnterpriseRepository.findByItemId(duc.getAttributeValue("id"));
            if (systemConfirmUseCaseEnterprise == null) {
                SystemConfirmUseCaseEnterprise systemUseCaseConfirm = new SystemConfirmUseCaseEnterprise();
                systemUseCaseConfirm.setItemId(duc.getAttributeValue("id"));
                systemUseCaseConfirm.setName(duc.getAttributeValue("value"));
                String bid = drawioParser.getParentByLevel(duc, drawioParser.getelementMap(content), 1).getAttributeValue("id");
                systemUseCaseConfirm.setBusinessUseCaseEnterpriseItemId(bid);
                systemConfirmUseCaseEnterpriseRepository.save(systemUseCaseConfirm);
            }
        });
    }

    @Override
    public Restful getBusinessUseCaseEnterpriseInfo(String itemId) {
        BusinessUseCaseEnterprise byItemId = businessUseCaseEnterpriseRepository.findByItemId(itemId);
        BusinessUseCaseEnterpriseVo businessUseCaseEnterpriseVo = new BusinessUseCaseEnterpriseVo();
        BeanUtil.copyProperties(byItemId,businessUseCaseEnterpriseVo);

        // 将Input、output对象合并
        List<BusinessUseCaseEnterpriseInputDto> inputDtos = JSONUtil.toBean(byItemId.getInputObjects(),new TypeReference<>(){},false);
        List<BusinessUseCaseEnterpriseOutputDto> outputDtos = JSONUtil.toBean(byItemId.getOutputObjects(),new TypeReference<>(){},false);

        Set<String> set = new HashSet<>();
        inputDtos.forEach(inputDto-> set.add(inputDto.getInputObject()));
        outputDtos.forEach(outputDto-> set.add(outputDto.getOutObject()));

        businessUseCaseEnterpriseVo.setObjects(set.stream().toList());
        return Restful.builder().data(businessUseCaseEnterpriseVo).build();
    }

    @Override
    public Restful getSystemUseCaseConfirmEnterpriseInfo(String itemId) {
        SystemConfirmUseCaseEnterprise byItemId = systemConfirmUseCaseEnterpriseRepository.findByItemId(itemId);
        if (byItemId == null){
            SystemConfirmUseCaseEnterprise systemConfirmUseCaseEnterprise = new SystemConfirmUseCaseEnterprise();
            systemConfirmUseCaseEnterprise.setItemId(itemId);
            return Restful.builder().data(systemConfirmUseCaseEnterprise).build();
        }else {
            // 获取 object
            List<SystemConfirmUseCaseEnterpriseObject> systemConfirmUseCaseEnterpriseObjects = systemConfirmUseCaseEnterpriseObjectRepository.findBySystemUseCaseConfirmEnterpriseId(byItemId.getId());
            List<String> list = systemConfirmUseCaseEnterpriseObjects.stream().map(SystemConfirmUseCaseEnterpriseObject::getObject).toList();
            byItemId.setObjects(list);

            return Restful.builder().data(byItemId).build();
        }
    }

    @Override
    @Transactional
    public Restful addSystemUseCaseConfirmEnterprise(List<SystemConfirmUseCaseEnterprise> systemUseCaseConfirm) {
        systemUseCaseConfirm.forEach(systemConfirmUseCaseEnterprise -> {
            SystemConfirmUseCaseEnterprise byItemId = systemConfirmUseCaseEnterpriseRepository.findByItemId(systemConfirmUseCaseEnterprise.getItemId());
            if (byItemId == null){
                systemConfirmUseCaseEnterpriseRepository.save(systemConfirmUseCaseEnterprise);

                // 存 object
                List<String> objects = systemConfirmUseCaseEnterprise.getObjects();
                objects.forEach(object->{
                    systemConfirmUseCaseEnterpriseObjectRepository.save(new SystemConfirmUseCaseEnterpriseObject(null,object,systemConfirmUseCaseEnterprise.getId()));
                });

            }else {
                systemConfirmUseCaseEnterprise.setId(byItemId.getId());
                systemConfirmUseCaseEnterpriseRepository.save(systemConfirmUseCaseEnterprise);

                // 存 object
                List<SystemConfirmUseCaseEnterpriseObject> bySystemUseCaseConfirmEnterpriseId = systemConfirmUseCaseEnterpriseObjectRepository.findBySystemUseCaseConfirmEnterpriseId(systemConfirmUseCaseEnterprise.getId());
                Set<String> collect = bySystemUseCaseConfirmEnterpriseId.stream().map(SystemConfirmUseCaseEnterpriseObject::getObject).collect(Collectors.toSet());
                collect.addAll(systemConfirmUseCaseEnterprise.getObjects());
                systemConfirmUseCaseEnterpriseObjectRepository.deleteBySystemUseCaseConfirmEnterpriseId(systemConfirmUseCaseEnterprise.getId());
                collect.forEach(object->{
                    systemConfirmUseCaseEnterpriseObjectRepository.save(new SystemConfirmUseCaseEnterpriseObject(null,object,systemConfirmUseCaseEnterprise.getId()));
                });
            }
        });
        return Restful.builder().msg("保存成功").build();
    }

    @Override
    public Restful renameUseCaseDiagram(String useCaseDiagramId, String newName) {
        UseCaseDiagram useCaseDiagram = useCaseDiagramRepository.findById(useCaseDiagramId).orElse(null);
        useCaseDiagram.setName(newName);
        useCaseDiagramRepository.save(useCaseDiagram);
        return Restful.builder().msg("修改成功").build();
    }

}
