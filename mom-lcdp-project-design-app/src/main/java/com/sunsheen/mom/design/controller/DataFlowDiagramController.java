package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据流图管理")
@RestController
@RequestMapping("/data-flow")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class DataFlowDiagramController {
    @GetMapping("/get/{sceneId}")
    public Restful getDataFlowDiagram(@PathVariable("sceneId")String sceneId){
        return null;
    }
}
