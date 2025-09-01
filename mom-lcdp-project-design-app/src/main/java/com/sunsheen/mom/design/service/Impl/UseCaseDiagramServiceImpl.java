package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;
import com.sunsheen.mom.design.pojo.entity.SceneUnit;
import com.sunsheen.mom.design.repository.SceneUnitRepository;
import com.sunsheen.mom.design.service.UseCaseDiagramService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class UseCaseDiagramServiceImpl implements UseCaseDiagramService {
    @Resource
    DrawioBuilder drawioBuilder;
    @Resource
    SceneUnitRepository sceneUnitRepository;


    // 布局常量
    private static final int ACTOR_WIDTH = 30;
    private static final int ACTOR_HEIGHT = 60;
    private static final int USE_CASE_WIDTH = 120;
    private static final int USE_CASE_HEIGHT = 80;
    private static final int VERTICAL_SPACING = 60;
    private static final int ACTOR_COLUMN_X = 90;
    private static final int FIRST_COLUMN_X = 294;
    private static final int SECOND_COLUMN_X = 520;
    private static final int START_Y = 190;

    /**
     * 根据提供的角色和用例数据生成用例图XML
     */
    @Override
    public String generateUseCaseDiagram(List<String> actorNames, List<String> mainUseCases, List<String>... subUseCases) {
        // 添加角色
        addActors(actorNames);
        // 添加业务用例
        List<String> mainUseCaseIds = addUseCases(mainUseCases, FIRST_COLUMN_X);
        // 添加子用例并建立连接
        for (int i = 0; i < subUseCases.length && i < mainUseCaseIds.size(); i++) {
            List<String> subIds = addUseCases(subUseCases[i], SECOND_COLUMN_X,
                    START_Y + i * (mainUseCases.size() + subUseCases[i].size()) * (USE_CASE_HEIGHT + VERTICAL_SPACING / 2));
            // 连接主用例和子用例
            String mainId = mainUseCaseIds.get(i);
            for (String subId : subIds) {
                drawioBuilder.addConnection(generateId(), mainId, subId);
            }
        }
        // 连接角色和主用例
        for (int i = 0; i < Math.min(actorNames.size(), mainUseCaseIds.size()); i++) {
            drawioBuilder.addConnection(generateId(), "actor_" + i, mainUseCaseIds.get(i));
        }
        // 生成并返回XML
        return drawioBuilder.generateXml();
    }

    @Override
    public String generateCandidateSystemUseCase(UseCaseDiagramCreateDto useCaseDiagramCreateDto) {
        // 场景单元列表
        List<SceneUnit> sceneUnitList = sceneUnitRepository.findByIdIn(useCaseDiagramCreateDto.getSceneUnitId());
        // 添加角色
        Set<String> roles = sceneUnitList.stream().map(SceneUnit::getUserRole).collect(Collectors.toSet());
        addActors(roles.stream().toList());
        // 添加业务用例，并与角色连接
        addBussinessUseCases(sceneUnitList,DrawioConstants.FIRST_COLUMN_X,DrawioConstants.START_Y);
        return drawioBuilder.generateXml();
    }

    /**
     * 添加角色并自动布局
     */
    private void addActors(List<String> actorNames) {
        for (int i = 0; i < actorNames.size(); i++) {
            String id = "Actor_" + actorNames.get(i);
            int yPosition = START_Y + i * (ACTOR_HEIGHT + VERTICAL_SPACING);
            drawioBuilder.addActor(id, actorNames.get(i), ACTOR_COLUMN_X, yPosition);
        }
    }

    /**
     * 添加用例并自动布局
     */
    private List<String> addUseCases(List<String> useCaseNames, int columnX) {
        return addUseCases(useCaseNames, columnX, START_Y);
    }

    /**
     * 添加用例并自动布局，指定起始Y坐标
     */
    private List<String> addUseCases(List<String> useCaseNames, int columnX, int startY) {
        return useCaseNames.stream()
                .map(name -> {
                    int index = useCaseNames.indexOf(name);
                    String id = "usecase_" + columnX + "_" + startY + "_" + index;
                    int yPosition = startY + index * (USE_CASE_HEIGHT + VERTICAL_SPACING);
                    drawioBuilder.addUseCase(id, name, columnX, yPosition);
                    return id;
                })
                .toList();
    }

    /**
     * 添加业务用例并自动布局、连接角色
     */
    private List<String> addBussinessUseCases(List<SceneUnit> sceneUnitList, int columnX, int startY) {
        return sceneUnitList.stream()
                .map(sceneUnit -> {
                    int index = sceneUnitList.indexOf(sceneUnit);
                    String id = "BussinessUseCases_" + sceneUnit.getId();
                    int yPosition = startY + index * (USE_CASE_HEIGHT + VERTICAL_SPACING);
                    drawioBuilder.addUseCase(id, sceneUnit.getName(), columnX, yPosition)
                            .addConnection(generateId(),"Actor_"+sceneUnit.getUserRole(),"BussinessUseCases_" + sceneUnit.getId());
                    return id;
                })
                .toList();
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
}
