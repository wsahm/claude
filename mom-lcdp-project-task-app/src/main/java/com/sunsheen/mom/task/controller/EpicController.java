package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.pojo.entity.EpicInfo;
import com.sunsheen.mom.task.service.EpicService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/epic")
public class EpicController {
    private final EpicService epicService;

    public EpicController(EpicService epicService) {
        this.epicService = epicService;
    }

    @PostMapping("/getByCondition")
    public Result getEpicByCondition(@RequestBody Map<String, Object> param) {
        return epicService.getEpicByCondition(param);
    }

    @PostMapping("/add")
    public Result addEpic(@RequestBody EpicInfo epicInfo) {
        return epicService.addEpic(epicInfo);
    }

    @DeleteMapping("/delete")
    public Result deleteEpicById(@RequestParam("epicId") String epicId) {
        return epicService.deleteEpicById(epicId);
    }

    @PutMapping("/update")
    public Result updateEpic(@RequestBody EpicInfo epicInfo) {
        return epicService.updateEpic(epicInfo);
    }

    @GetMapping("/getPreEpicInfo")
    public Result getPreEpicInfo(@RequestParam("epicId") String epicId) {
        return epicService.getPreEpicInfo(epicId);
    }
}
