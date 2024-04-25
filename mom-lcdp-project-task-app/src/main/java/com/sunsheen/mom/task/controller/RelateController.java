package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.service.RelateService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/relate")
public class RelateController {
    private final RelateService relateService;

    public RelateController(RelateService relateService) {
        this.relateService = relateService;
    }

    @PostMapping("/addRelate")
    public Result addRelate(@RequestBody Map<String, Object> param) {
        return relateService.addRelate(param);
    }
}
