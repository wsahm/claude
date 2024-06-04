package com.sunsheen.mom.base.source.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.impl.FuncServService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/funcServ")
public class FuncServController {
    @Autowired
    private FuncServService funcServService;


    @UserLoginToken
    @GetMapping("/count")
    public Result selectFuncServCount() {
        return funcServService.selectFuncServCount();
    }

    @UserLoginToken
    @GetMapping("/typeCount")
    public Result selectFuncServTypeCount() {
        return funcServService.selectFuncServTypeCount();
    }

    @UserLoginToken
    @GetMapping("/tree")
    public Result selectFuncServTree() {
        return funcServService.selectFuncServTree();
    }

    //@UserLoginToken
    @PostMapping("/getByCondition")
    public Result selectFuncServByCondition(@RequestBody Map<String, Object> paramMap) {
        return funcServService.selectFuncServByCondition(paramMap);
    }

    @UserLoginToken
    @GetMapping("/detail")
    public Result selectFuncServById(@RequestParam("id") String id) {
        return funcServService.selectFuncServById(id);
    }

    @UserLoginToken
    @GetMapping("/compServ")
    public Result selectCompServByFuncServId(@RequestParam("id") String id) {
        return funcServService.selectCompServByFuncServId(id);
    }

    @UserLoginToken
    @GetMapping("/TopologyMap")
    public Result selectFuncServTopologyMap(@RequestParam("id") String id) {
        return funcServService.selectFuncServTopologyMap(id);
    }

    @UserLoginToken
    @PostMapping("/insertComment")
    public Result insertComment(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return funcServService.insertComment(paramJson, request);
    }

    @UserLoginToken
    @DeleteMapping("/deleteCommentById")
    public Result deleteCommentById(@RequestBody JSONObject paramJson) {
        return funcServService.deleteCommentById(paramJson);
    }

    @UserLoginToken
    @DeleteMapping("/deleteFuncServ")
    public Result deleteFuncServ(@RequestBody JSONObject paramJson) {
        try {
            return funcServService.deleteFuncServ(paramJson);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result().setErr(e.getMessage());
        }
    }

    @UserLoginToken
    @PutMapping("/updateFuncServ")
    public Result updateFuncServ(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return funcServService.updateFuncServ(paramMap, request);
    }

    @UserLoginToken
    @PutMapping("/updateFuncServPub")
    public Result updateFuncServPub(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return funcServService.updateFuncServPub(paramMap, request);
    }

    @UserLoginToken
    @PostMapping("/downloadFuncServ")
    public Result downloadFuncServ(@RequestBody JSONObject paramJson, HttpServletResponse response) {
        return funcServService.downloadFuncServ(paramJson, response);
    }

}
