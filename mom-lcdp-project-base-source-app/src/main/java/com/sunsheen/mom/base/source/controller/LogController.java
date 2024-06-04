package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.impl.LogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/log")
public class LogController {
    @Autowired
    private LogService logService;


    @UserLoginToken
    @GetMapping("/getLog")
    public Result getLogByLibIdAndType(@RequestParam("libId")  String libId, @RequestParam("libType") String libType) {
        return logService.getLogByLibIdAndType(libId, libType);
    }
}
