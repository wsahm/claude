//package com.sunsheen.mom.generate.controller.project;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import com.sunsheen.mom.generate.pojo.dto.story.StoryDto;
//import com.sunsheen.mom.generate.service.StoryService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.web.bind.annotation.*;
//
//@Tag(name = "故事地图")
//@RestController
//@RequestMapping("/story")
//@CheckHealth
//public class StoryController {
//
//    private final StoryService storyService;
//
//    public StoryController(StoryService storyService) {
//        this.storyService = storyService;
//    }
//
//    @Operation(summary = "上传故事地图")
//    @PostMapping("create")
//    public Restful create(@RequestBody StoryDto storyDto) {
//        return storyService.create(storyDto);
//    }
//
//    @Operation(summary = "获取故事地图")
//    @GetMapping("get")
//    public Restful get(@RequestParam("projectName") String projectName) {
//        return storyService.get(projectName);
//    }
//}
