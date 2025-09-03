package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.service.ERDiagramService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/er-diagram")
public class ERDiagramController {

    @Autowired
    private ERDiagramService erDiagramService;

    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveERDiagram(@RequestBody ERDiagram erDiagram) {
        // 2. 实际返回的是Map对象，与声明的类型完全匹配
        Map<String, Object> response = new HashMap<>(3); // 初始化容量提升性能
        try {
            ERDiagram saved = erDiagramService.saveOrUpdateERDiagram(erDiagram);
            response.put("success", true);
            response.put("message", "ER Diagram saved successfully");
            response.put("data", saved);
            return ResponseEntity.ok(response); // 3. 返回值类型与方法声明一致
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response); // 同样保持类型一致
        }
    }
}