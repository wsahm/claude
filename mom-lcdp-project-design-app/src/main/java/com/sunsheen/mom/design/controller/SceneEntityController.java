package com.sunsheen.mom.design.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.repository.ERDiagramRepository;
import com.sunsheen.mom.design.service.ERDiagramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 场景汇总-数据实体-接口类
 */
@RestController
@RequestMapping("/SceneEntityController")
public class SceneEntityController {


    @Autowired
    private ERDiagramRepository erDiagramRepository;

    // 场景汇总-数据实体-查询数据表-表格列key名称
    static String[] fieldKeyNameArr = {"实体名称", "id", "name", "size", "type", "check", "unique", "comment", "default", "notNull", "primary", "increment"};

    /**
     * 场景汇总-数据实体-查询数据表-表格展示
     *
     * @param factory_id 工厂id
     * @return true或false
     */
    @GetMapping("/query")
    public ResponseEntity<Map<String, Object>> saveERDiagram(@RequestParam(name = "factory_id") Long factory_id) {
        Map<String, Object> response = new LinkedHashMap<>();
        List<Map<String, Object>> dataList = new ArrayList<>();
        try {

            Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findById(factory_id);
            if (erDiagramOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "查询失败：查询不到该工程数据");
                return ResponseEntity.badRequest().body(response);
            }
            ERDiagram erDiagram = erDiagramOptional.get();
            String content = erDiagram.getContent();
            if (content == null || content.isEmpty()) {
                response.put("success", false);
                response.put("message", "查询失败：工厂数据为空");
                return ResponseEntity.badRequest().body(response);
            }
            JSONObject contentJSONObject = JSON.parseObject(content);

            // 获取所有表数据
            JSONArray tablesJSONArray = contentJSONObject.getJSONArray("tables");
            for (int i = 0; i < tablesJSONArray.size(); i++) {
                JSONObject tableJSONObject = tablesJSONArray.getJSONObject(i);
                JSONArray fieldsJSONArray = tableJSONObject.getJSONArray("fields");
                for (int j = 0; j < fieldsJSONArray.size(); j++) {
                    // 表名
                    String table_name = "";
                    if (j == 0) {
                        table_name = tableJSONObject.getString("name") == null ? "" : tableJSONObject.getString("name");
                    }
                    Map<String, Object> dataMap = new LinkedHashMap<>();
                    dataMap.put(fieldKeyNameArr[0],table_name);
                    JSONObject fieldsJSONObject = fieldsJSONArray.getJSONObject(j);
                    for (int i1 = 1; i1 < fieldKeyNameArr.length; i1++) {
                        String key = fieldKeyNameArr[i1];
                        dataMap.put(key,fieldsJSONObject.get(key));
                    }
                    dataList.add(dataMap);
                }
            }

            // 组装数据
            Map<String,Object> retMap = new LinkedHashMap<>();
            retMap.put("column_key",fieldKeyNameArr);
            retMap.put("data",dataList);

            // 返回数据
            response.put("success", true);
            response.put("message", "获取数据成功！");
            response.put("data", retMap);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/querySceneDataEntity")
    public ResponseEntity<Map<String, Object>> querySceneDataEntity(@RequestParam(name = "scene_id") String sceneId) {
        Map<String, Object> response = new LinkedHashMap<>();
        List<Map<String, Object>> dataList = new ArrayList<>();
        try {
            Optional<ERDiagram> erDiagramOptional = erDiagramRepository.findBySceneId(sceneId);
            if (erDiagramOptional.isEmpty()) {
                response.put("success", false);
                response.put("message", "查询失败：查询不到该工程数据");
                return ResponseEntity.badRequest().body(response);
            }
            ERDiagram erDiagram = erDiagramOptional.get();
            String content = erDiagram.getContent();
            if (content == null || content.isEmpty()) {
                response.put("success", false);
                response.put("message", "查询失败：工厂数据为空");
                return ResponseEntity.badRequest().body(response);
            }
            JSONObject contentJSONObject = JSON.parseObject(content);

            // 获取所有表数据
            JSONArray tablesJSONArray = contentJSONObject.getJSONArray("tables");
            for (int i = 0; i < tablesJSONArray.size(); i++) {
                JSONObject tableJSONObject = tablesJSONArray.getJSONObject(i);
                JSONArray fieldsJSONArray = tableJSONObject.getJSONArray("fields");
                for (int j = 0; j < fieldsJSONArray.size(); j++) {
                    // 表名
                    String table_name = "";
                    if (j == 0) {
                        table_name = tableJSONObject.getString("name") == null ? "" : tableJSONObject.getString("name");
                    }
                    Map<String, Object> dataMap = new LinkedHashMap<>();
                    dataMap.put(fieldKeyNameArr[0], table_name);
                    JSONObject fieldsJSONObject = fieldsJSONArray.getJSONObject(j);
                    for (int i1 = 1; i1 < fieldKeyNameArr.length; i1++) {
                        String key = fieldKeyNameArr[i1];
                        dataMap.put(key, fieldsJSONObject.get(key));
                    }
                    dataList.add(dataMap);
                }
            }

            // 组装数据
            Map<String, Object> retMap = new LinkedHashMap<>();
            retMap.put("column_key", fieldKeyNameArr);
            retMap.put("data", dataList);

            // 返回数据
            response.put("success", true);
            response.put("message", "获取数据成功！");
            response.put("data", retMap);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}