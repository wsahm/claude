package com.sunsheen.mom.design.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 工作流-接口类
 */
@RestController
@RequestMapping("/WorkflowController")
public class WorkflowController {

    /**
     * 工作流 - 查询工作流id
     *
     * @return 工作流id
     */
    @GetMapping("/queryId")
    public ResponseEntity<Map<String, Object>> queryId() {
        Map<String, Object> response = new LinkedHashMap<>();
        try {

            String id = "142880191658725376";

            // 返回数据
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }

    }
}
