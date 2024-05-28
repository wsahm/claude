package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.pojo.entity.StoryInfo;
import com.sunsheen.mom.task.service.StoryService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/story")
public class StoryController {
    private final StoryService storyService;

    public StoryController(StoryService storyService) {
        this.storyService = storyService;
    }

    @PostMapping("/getEpicAndStory")
    public Result getEpicAndStoryByCondition(@RequestBody Map<String, Object> param) {
        return storyService.getEpicAndStoryByCondition(param);
    }

    @PostMapping("/getStoryByCondition")
    public Result getStoryByCondition(@RequestBody Map<String, Object> param) {
        return storyService.getStoryByCondition(param);
    }

    @GetMapping("/getRelateByStoryId")
    public Result getRelateByStoryId(@RequestParam("storyId") String storyId) {
        return storyService.getRelateByStoryId(storyId);
    }

    @GetMapping("/getTaskByStoryId")
    public Result getTaskByStoryId(@RequestParam("storyId") String storyId) {
        return storyService.getTaskByStoryId(storyId);
    }

    @PostMapping("/addStory")
    public Result addStory(@RequestBody StoryInfo storyInfo) {
        return storyService.addStory(storyInfo);
    }

    @PutMapping("/updateStory")
    public Result updateStory(@RequestBody StoryInfo storyInfo) {
        return storyService.updateStory(storyInfo);
    }

    @DeleteMapping("/deleteStory")
    public Result deleteStory(@RequestParam("storyId") String storyId) {
        return storyService.deleteStory(storyId);
    }

    @GetMapping("/getPreStoryInfo")
    public Result getPreStoryInfo(@RequestParam("storyId") String storyId) {
        return storyService.getPreStoryInfo(storyId);
    }
}
