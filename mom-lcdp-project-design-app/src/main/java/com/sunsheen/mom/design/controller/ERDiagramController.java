package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import com.sunsheen.mom.design.service.ERDiagramService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/er-diagram")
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

    @GetMapping("/sql")
    public ResponseEntity<String> getSQL() {
        String sql = "-- 创建test1表\n" +
                "CREATE TABLE test1 (\n" +
                "    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',\n" +
                "    name VARCHAR(50) NOT NULL COMMENT '名称'\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '测试表1';\n\n" +
                "-- 创建test2表\n" +
                "CREATE TABLE test2 (\n" +
                "    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',\n" +
                "    name VARCHAR(50) NOT NULL COMMENT '名称'\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '测试表2';\n\n" +
                "-- 创建test3表\n" +
                "CREATE TABLE test3 (\n" +
                "    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',\n" +
                "    name VARCHAR(50) NOT NULL COMMENT '名称'\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '测试表3';";
        return ResponseEntity.ok(sql);
    }
}