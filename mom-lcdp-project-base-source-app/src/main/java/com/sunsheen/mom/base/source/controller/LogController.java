package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.service.LogService;
import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/log")
public class LogController {
    @Resource
    private LogService logService;

    @UserLoginToken
    @GetMapping("/getLog")
    public Result getLogByLibIdAndType(@RequestParam String libId, @RequestParam String libType) {
        return logService.getLogByLibIdAndType(libId, libType);
    }
}
