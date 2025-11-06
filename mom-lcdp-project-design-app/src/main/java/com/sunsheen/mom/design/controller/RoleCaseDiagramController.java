package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.TreeNodeDto;
import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.SystemRoleModuleRelationRepository;
import com.sunsheen.mom.design.repository.UseCaseDiagramRepository;
import com.sunsheen.mom.design.service.ERDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
import com.sunsheen.mom.design.util.MapListConvertUtils;
import lombok.Data;
import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 角色用例图模块绑定-接口
 */
@RestController
@RequestMapping("/RoleCaseDiagramController")
public class RoleCaseDiagramController {

    @Autowired
    private SceneRepository sceneRepository;

    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;

    @Autowired
    private SystemRoleModuleRelationRepository systemRoleModuleRelationRepository;
    @Autowired
    private DrawioParser drawioParser;

    /**
     * 角色用例图模块-查询
     *
     * @param factory_id 工程id
     * @param role_id    角色id
     * @return 角色用例图模块-树
     */
    @GetMapping("/roleCaseDiagramQuery")
    public ResponseEntity<Map<String, Object>> roleCaseDiagramQuery(
            @RequestParam(name = "factory_id") String factory_id,
            @RequestParam(name = "role_id") Integer role_id) {

        Map<String, Object> response = new LinkedHashMap<>();
        try {
            // 场景ids
            List<String> sceneIds = new ArrayList<>();

            // 根据工程id查询场景
            List<Scene> scenesList = sceneRepository.findByFactoryId(factory_id);
            if (scenesList == null || scenesList.isEmpty()) {
                response.put("success", false);
                response.put("message", "没有查询到相关场景");
                response.put("data", new ArrayList<>());
                return ResponseEntity.ok(response);
            }
            for (Scene scene : scenesList) {
                String id = scene.getId();
                sceneIds.add(id);
            }

            // 根据场景查询用例图
            List<UseCaseDiagram> UseCaseDiagramList = useCaseDiagramRepository.findBySceneIdIn(sceneIds);
            if (UseCaseDiagramList == null || UseCaseDiagramList.isEmpty()) {
                response.put("success", false);
                response.put("message", "没有查询到先管用例图");
                response.put("data", new ArrayList<>());
                return ResponseEntity.ok(response);
            }

            // 转换结构
            Map<String, List<UseCaseDiagram>> UseCaseDiagramListMap = MapListConvertUtils.toMapList(UseCaseDiagramList, UseCaseDiagram::getSceneId);
            Map<String, List<SystemRoleModuleRelation>> systemRoleModuleRelationListMap = new LinkedHashMap<>();
            // 查询角色对应的用例图id
            List<SystemRoleModuleRelation> systemRoleModuleRelationList = systemRoleModuleRelationRepository.findByRoleId(role_id);
            if (systemRoleModuleRelationList != null) {
                systemRoleModuleRelationListMap = MapListConvertUtils.toMapList(systemRoleModuleRelationList, SystemRoleModuleRelation::getModuleId);
            }

            // 生成树结构
            List<TreeNodeDto> scenesTreeList = new ArrayList<>();
            for (Scene scene : scenesList) {
                TreeNodeDto treeNode = new TreeNodeDto();
                treeNode.setId(scene.getId());
                treeNode.setName(scene.getName());
                treeNode.setType("场景");
                List<UseCaseDiagram> children_list = UseCaseDiagramListMap.get(scene.getId());
                List<TreeNodeDto> treeNodeList = new ArrayList<>();
                if (children_list != null) {
                    for (UseCaseDiagram useCaseDiagram : children_list) {
                        String id = useCaseDiagram.getId();
                        String name = useCaseDiagram.getName();
                        TreeNodeDto childrenTreeNodeDto = new TreeNodeDto();
                        childrenTreeNodeDto.setId(id);
                        childrenTreeNodeDto.setName(name);
                        childrenTreeNodeDto.setType("用例图");
                        List<TreeNodeDto> treeNodeDtoList = getFunctionPointNodeList(role_id, useCaseDiagram.getId(), useCaseDiagram.getDiagramContent());
                        childrenTreeNodeDto.setChildren_list(treeNodeDtoList);
                        childrenTreeNodeDto.setChecked(false);
                        treeNodeList.add(childrenTreeNodeDto);
                    }
                }
                treeNode.setChildren_list(treeNodeList);
                treeNode.setChecked(false);

                scenesTreeList.add(treeNode);
            }

            // 返回数据
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", scenesTreeList);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取系统确认用例（功能点）的权限
     * @param roleId 角色id
     * @param moduleId 用例图id（功能模块id）
     * @param useCaseContent 用例图
     * @return 功能点权限信息
     */
    private List<TreeNodeDto> getFunctionPointNodeList(Integer roleId, String moduleId, String useCaseContent) {
        List<TreeNodeDto> treeNodeDtoList = new ArrayList<>();
        List<SystemRoleModuleRelation> roleFunctionRelations = systemRoleModuleRelationRepository.findByRoleIdAndModuleId(roleId, moduleId);
        Map<String, List<SystemRoleModuleRelation>> roleFunctionRelationListMap = new LinkedHashMap<>();
        if (roleFunctionRelations != null) {
            roleFunctionRelationListMap = MapListConvertUtils.toMapList(roleFunctionRelations, SystemRoleModuleRelation::getFunctionId);
        }
        List<Element> funcPoints = drawioParser.getDerivativeSystemUseCase(useCaseContent);
        if (funcPoints == null || funcPoints.isEmpty()) {
            return treeNodeDtoList;
        }
        boolean isChecked = false; // 兼容之前第一版的勾选功能模块的设计
        if (roleFunctionRelations != null && roleFunctionRelations.size() == 1) {
            if (roleFunctionRelations.getFirst().getFunctionId() == null) {
                isChecked = true;
            }
        }
        for (Element funcPoint : funcPoints) {
            TreeNodeDto treeNodeDto = new TreeNodeDto();
            treeNodeDto.setId(funcPoint.getAttributeValue("id"));
            treeNodeDto.setName(funcPoint.getAttributeValue("value"));
            treeNodeDto.setType("确认用例");
            boolean funcIsChecked = false;
            if (isChecked) {
                funcIsChecked = true;
            }
            else {
                funcIsChecked = roleFunctionRelationListMap.get(treeNodeDto.getId()) != null;
            }
            treeNodeDto.setChecked(funcIsChecked);
            treeNodeDtoList.add(treeNodeDto);
        }
        return treeNodeDtoList;
    }

    @PostMapping("/roleCaseDiagramSave")
    @Transactional
    @Log(value = "保存角色与模块的权限关系")
    public ResponseEntity<Map<String, Object>> roleCaseDiagramSave(
            @RequestBody List<TreeNodeDto> scenesTreeList,
            @RequestParam(name = "role_id") Integer role_id) {

        Map<String, Object> response = new LinkedHashMap<>();
        try {
            List<SystemRoleModuleRelation> dataList = new ArrayList<>();
            for (TreeNodeDto scenesTreeNodeDto : scenesTreeList) {
                List<TreeNodeDto> childrenList = scenesTreeNodeDto.getChildren_list();
                if (childrenList != null) {
                    for (TreeNodeDto useCaseDiagramTreeNodeDto : childrenList) {
                        String useCaseDiagramTreeNodeDto_id = useCaseDiagramTreeNodeDto.getId(); // 图例id
                        List<TreeNodeDto> functionPointNodeList = useCaseDiagramTreeNodeDto.getChildren_list();
                        for (TreeNodeDto childrenTreeNodeDto : functionPointNodeList) {
                            Boolean checked = childrenTreeNodeDto.getChecked();
                            if (checked) {
                                SystemRoleModuleRelation systemRoleModuleRelation = new SystemRoleModuleRelation();
                                systemRoleModuleRelation.setRoleId(role_id);
                                systemRoleModuleRelation.setModuleId(useCaseDiagramTreeNodeDto_id);
                                systemRoleModuleRelation.setFunctionId(childrenTreeNodeDto.getId());
                                dataList.add(systemRoleModuleRelation);
                            }
                        }
                    }
                }
            }

            // 删除角色下所有绑定
            systemRoleModuleRelationRepository.deleteByRoleId(role_id);

            // 批量保存新的关系
            systemRoleModuleRelationRepository.saveAll(dataList);

            // 返回数据
            response.put("success", true);
            response.put("message", "保存成功");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
