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
import com.sunsheen.mom.design.util.MapListConvertUtils;
import lombok.Data;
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
                boolean scenesChecked = false; // 默认没选中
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
                        boolean checked = false;
                        if (systemRoleModuleRelationListMap.get(id) != null) {
                            checked = true;
                            scenesChecked = true;
                        }
                        childrenTreeNodeDto.setChecked(checked);
                        treeNodeList.add(childrenTreeNodeDto);
                    }
                }
                treeNode.setChildren_list(treeNodeList);
                treeNode.setChecked(scenesChecked);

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
                        Boolean checked = useCaseDiagramTreeNodeDto.getChecked();
                        if (checked) {
                            SystemRoleModuleRelation systemRoleModuleRelation = new SystemRoleModuleRelation();
                            systemRoleModuleRelation.setRoleId(role_id);
                            systemRoleModuleRelation.setModuleId(useCaseDiagramTreeNodeDto_id);
                            dataList.add(systemRoleModuleRelation);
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
