package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.service.CommentService;
import com.sunsheen.mom.task.service.EventService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/event")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/getEvent")
    public Result getEventByCondition(@RequestBody Map<String, Object> param) {
        return eventService.getEventByCondition(param);
    }
}
