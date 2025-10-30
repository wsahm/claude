package com.sunsheen.mom.design.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.FlowDiagram;
import com.sunsheen.mom.design.pojo.entity.FlowDiagramTotal;
import com.sunsheen.mom.design.service.impl.FlowDiagramServiceImpl;
import com.sunsheen.mom.design.util.DrawioParser;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 工作流-接口类
 */
@RestController
@RequestMapping("/WorkflowController")
@Tag(name = "工作流管理")
public class WorkflowController {

    @Autowired
    private FlowDiagramServiceImpl flowDiagramServiceImpl;
    @Autowired
    private DrawioParser drawioParser;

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

    @GetMapping("/workFlowDiagram/{sceneId}")
    public Restful getWorkFlowDiagram(@PathVariable("sceneId") String sceneId) throws JsonProcessingException {
        FlowDiagramTotal flowDiagramTotal = flowDiagramServiceImpl.getFlowDiagramTotal(sceneId);
        if (flowDiagramTotal != null){
            String flowDiagramString = flowDiagramTotal.getContent();
            String diagramJson = drawioParser.getWorkFlowDiagramJson(flowDiagramString);
            return Restful.ok("查询成功！", diagramJson);
        }
        return Restful.error("查询场景流程总图失败！");
    }
}
