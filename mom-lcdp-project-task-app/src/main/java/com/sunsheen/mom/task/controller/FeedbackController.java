package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.pojo.entity.FeedbackInfo;
import com.sunsheen.mom.task.service.FeedbackService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/feedback")
public class FeedbackController {
    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/getByCondition")
    public Result getFeedbackByCondition(@RequestBody Map<String, Object> param) {
        return feedbackService.getFeedbackByCondition(param);
    }

    @PostMapping("/insert")
    public Result insertFeedback(@RequestBody Map<String, Object> param) {
        return feedbackService.insertFeedback(param);
    }

    @PutMapping("/update")
    public Result updateFeedback(@RequestBody FeedbackInfo feedbackInfo) {
        return feedbackService.updateFeedback(feedbackInfo);
    }

    @DeleteMapping("/delete")
    public Result deleteFeedback(@RequestParam("feedbackId") String feedbackId) {
        return feedbackService.deleteFeedback(feedbackId);
    }

    @GetMapping("/getRelateByFeedbackId")
    public Result getRelateByFeedbackId(@RequestParam("feedbackId") String feedbackId) {
        return feedbackService.getRelateByFeedbackId(feedbackId);
    }
}
