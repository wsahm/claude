package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.pojo.entity.ERDiagramEnterprise;
import com.sunsheen.mom.design.repository.ERDiagramEnterpriseRespository;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import com.sunsheen.mom.design.service.ERDiagramService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 实体分析-接口类
 */
@RestController
@RequestMapping("/er-diagram")
public class ERDiagramController {

    @Resource
    private ERDiagramService erDiagramService;

    @Autowired
    private ERDiagramRepository erDiagramRepository;

    @Autowired
    private ERDiagramEnterpriseRespository erDiagramEnterpriseRespository;

    /**
     * 实体分析 - 保存数据
     *
     * @param factory_id     工厂id
     * @param factory_name   工厂name
     * @param json_data      表结构的JSON 数据
     * @param picture_base64 ER图片base64编码
     * @return true或false
     */
    @PostMapping("/save")
    @Log(value = "保存实体分析数据")
    public ResponseEntity<Map<String, Object>> saveERDiagram(
            @RequestParam(name = "factory_id") Long factory_id,
            @RequestParam(name = "factory_name") String factory_name,
            @RequestParam(name = "json_data") String json_data,
            @RequestParam(name = "picture_base64") String picture_base64) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            ERDiagram erDiagram = new ERDiagram();
            erDiagram.setId(factory_id);
            erDiagram.setName(factory_name);
            erDiagram.setContent(json_data);
            erDiagram.setPicture_base64(picture_base64);

            ERDiagram saved = erDiagramService.saveOrUpdateById(erDiagram);
            if (saved != null) {
                response.put("success", true);
                response.put("message", "保存成功");
            } else {
                response.put("success", false);
                response.put("message", "保存失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 实体分析 - 查询表数据
     *
     * @param factory_id 工厂id
     * @return 数据SQL或关系SQL
     */
    @GetMapping("/sql")
    public ResponseEntity<Map<String, Object>> getSQL(
        @RequestParam(value = "factory_id", required = false) Long factory_id,
        @RequestParam(value = "type", required = false) String type){
        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> retDataMap = new LinkedHashMap<>();
        try {
            String data = "";
            //System.out.println("factory_id:"+factory_id);
            // 根据请求参数动态处理
            if ("sql".equalsIgnoreCase(type)) {
                // type=sql时生成SQL
                data = erDiagramService.generateSql(factory_id);
                retDataMap.put("type", "sql");
            } else {
                // type=json或未指定时按原逻辑处理
                if (factory_id != null) {
                    Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findById(factory_id);
                    if (erDiagramOptional.isPresent()) {
                        data = erDiagramOptional.get().getContent();
                        retDataMap.put("type", "json");
                    } else {
                        data = getDefaultSQL(factory_id);
                    }
                } else {
                    data = getDefaultSQL(factory_id);
                }
                retDataMap.put("type", "json");
            }
            
            retDataMap.put("data", data);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", retDataMap);
            
            //System.out.println("data:"+data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/saveSceneErDiagram")
    @Log(value = "保存场景数据库设计ER数据")
    public ResponseEntity<Map<String, Object>> saveSceneErDiagram(
            @RequestParam(name = "factory_id") Long factory_id,
            @RequestParam(name = "factory_name") String factory_name,
            @RequestParam(name = "json_data") String json_data,
            @RequestParam(name = "picture_base64") String picture_base64,
            @RequestParam(name = "scene_id") String sceneId) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findBySceneId(sceneId);
            ERDiagram erDiagram = erDiagramOptional.orElseGet(ERDiagram::new);
            erDiagram.setName(factory_name);
            erDiagram.setContent(json_data);
            erDiagram.setPicture_base64(picture_base64);
            erDiagram.setSceneId(sceneId);
            erDiagramRepository.save(erDiagram);
            response.put("success", true);
            response.put("message", "保存成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/getSceneErDiagram")
    public ResponseEntity<Map<String, Object>> getSceneErDiagram(@RequestParam(value = "sceneId", required = false) String sceneId){
        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> retDataMap = new LinkedHashMap<>();
        try {
            String data = "";
            Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findBySceneId(sceneId);
            if (erDiagramOptional.isPresent()) {
                data = erDiagramOptional.get().getContent();
                retDataMap.put("type", "json");
            } else {
                data = erDiagramService.generateInitErDiagram(sceneId);
                retDataMap.put("type", "sql");
            }
            retDataMap.put("data", data);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", retDataMap);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 保存企业运营管控-管控视图的实体分析
    @PostMapping("/ViewSceneErDiagram")
    @Log(value = "保存管控视图的数据库设计ER数据")
    public ResponseEntity<Map<String, Object>> saveViewSceneErDiagram(
            @RequestParam(name = "factory_id") Long factory_id,
            @RequestParam(name = "factory_name") String factory_name,
            @RequestParam(name = "json_data") String json_data,
            @RequestParam(name = "picture_base64") String picture_base64,
            @RequestParam(name = "scene_id") String sceneId) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            Optional<ERDiagramEnterprise> erDiagramOptional = erDiagramEnterpriseRespository.findByAreaSceneId(sceneId);
            ERDiagramEnterprise erDiagram = erDiagramOptional.orElseGet(ERDiagramEnterprise::new);
            erDiagram.setName(factory_name);
            erDiagram.setContent(json_data);
            erDiagram.setPicture_base64(picture_base64);
            erDiagram.setAreaSceneId(sceneId);
            erDiagramEnterpriseRespository.save(erDiagram);
            response.put("success", true);
            response.put("message", "保存成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    // 获取企业运营管控-管控视图的ER图
    @GetMapping("/ViewSceneErDiagram")
    public ResponseEntity<Map<String, Object>> getViewSceneErDiagram(@RequestParam(value = "sceneId", required = false) String sceneId){
        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> retDataMap = new LinkedHashMap<>();
        try {
            String data = "";
            Optional<ERDiagramEnterprise> erDiagramOptional = erDiagramEnterpriseRespository.findByAreaSceneId(sceneId);
            if (erDiagramOptional.isPresent()) {
                data = erDiagramOptional.get().getContent();
                retDataMap.put("type", "json");
            } else {
                data = erDiagramService.generateInitViewAreaErDiagram(sceneId);
                retDataMap.put("type", "sql");
            }
            retDataMap.put("data", data);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", retDataMap);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 实体分析 - ER图片查询
     *
     * @param factory_id 工厂id
     * @return 图片Base64编码
     */
    @GetMapping("/erPictureQuery")
    public ResponseEntity<Map<String, Object>> erPictureQuery(@RequestParam(value = "factory_id") Long factory_id) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {

            String picture_base64 = "";
            // 去查询数据库有没有这个工程的JSON
            Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findById(factory_id);
            if (erDiagramOptional.isPresent()) {
                picture_base64 = erDiagramOptional.get().getPicture_base64();
            }

            // 返回数据
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", picture_base64);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 获取默认的SQL
    public String getDefaultSQL(Long factory_id) {
        return erDiagramService.generateSql(factory_id);
    }
}