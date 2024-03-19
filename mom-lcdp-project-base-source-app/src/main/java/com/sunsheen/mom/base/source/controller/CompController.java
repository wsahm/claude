package com.sunsheen.mom.base.source.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.service.CompService;
import com.sunsheen.mom.base.source.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/comp")
public class CompController {

    @Autowired
    private CompService compService;


    // 页面组件
    //@UserLoginToken
    @GetMapping("/getCompPageAll")
    public Result getCompPageAll() {
        return compService.getCompPageAll();
    }

    @UserLoginToken
    @GetMapping("/selectCompPageTree")
    public Result selectCompPageTree(@RequestParam(required = false, value = "condition") String condition) {
        return compService.selectCompPageTree(condition);
    }

    @UserLoginToken
    @PostMapping("/selectCompPageByType")
    public Result selectCompPageByType(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompPageByType(paramMap);
    }

    @UserLoginToken
    @PostMapping("/selectCompPageByCondition")
    public Result selectCompPageByCondition(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompPageByCondition(paramMap);
    }

    @UserLoginToken
    @GetMapping("/selectCompPageByPageCode")
    public Result selectCompPageByCode(@RequestParam("pageCode") String pageCode) {
        return compService.selectCompPageByCode(pageCode);
    }

    @UserLoginToken
    @DeleteMapping("/deleteCompPage")
    public Result deleteCompPage(@RequestBody JSONObject paramJson) {
        return compService.deleteCompPage(paramJson);
    }

    @UserLoginToken
    @PutMapping("/updateCompPage")
    public Result updateCompPage(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return compService.updateCompPage(paramMap, request);
    }

    @UserLoginToken
    @GetMapping("/getCompPageTopologyMap")
    public Result getCompPageTopologyMap(@RequestParam("compPageId") String compPageId) {
        return compService.getCompPageTopologyMap(compPageId);
    }

    // 页面逻辑流
    @UserLoginToken
    @GetMapping("/getCompPagelogicAll")
    public Result getCompPagelogicAll() {
        return compService.getCompPagelogicAll();
    }

    @UserLoginToken
    @GetMapping("/selectCompPagelogicTree")
    public Result selectCompPagelogicTree() {
        return compService.selectCompPagelogicTree();
    }

    @UserLoginToken
    @PostMapping("/selectCompPagelogicByType")
    public Result selectCompPagelogicByType(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompPagelogicByType(paramMap);
    }

    @UserLoginToken
    @PostMapping("/selectCompPagelogicByCondition")
    public Result selectCompPagelogicByCondition(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompPagelogicByCondition(paramMap);
    }

    @UserLoginToken
    @GetMapping("/selectCompPagelogicByCode")
    public Result selectCompPagelogicByCode(@RequestParam("pagelogicCode") String pagelogicCode) {
        return compService.selectCompPagelogicByCode(pagelogicCode);
    }

    @UserLoginToken
    @PostMapping("/insertCompPagelogicComment")
    public Result insertCompPagelogicComment(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return compService.insertCompPagelogicComment(paramJson, request);
    }

    @UserLoginToken
    @DeleteMapping("/deleteCompPagelogic")
    public Result deleteCompPagelogic(@RequestBody JSONObject paramJson) {
        return compService.deleteCompPagelogic(paramJson);
    }

    @UserLoginToken
    @PutMapping("/updateCompPagelogic")
    public Result updateCompPagelogic(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return compService.updateCompPagelogic(paramMap, request);
    }

    @UserLoginToken
    @GetMapping("/getCompPagelogicTopologyMap")
    public Result getCompPagelogicTopologyMap(@RequestParam("compPagelogicId") String compPagelogicId) {
        return compService.getCompPagelogicTopologyMap(compPagelogicId);
    }

    // 业务逻辑流
    @UserLoginToken
    @GetMapping("/selectCompBusilogicTree")
    public Result selectCompBusilogicTree() {
        return compService.selectCompBusilogicTree();
    }

    @UserLoginToken
    @PostMapping("/selectCompBusilogicByType")
    public Result selectCompBusilogicByType(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompBusilogicByType(paramMap);
    }

    @UserLoginToken
    @PostMapping("/selectCompBusilogicByCondition")
    public Result selectCompBusilogicByCondition(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompBusilogicByCondition(paramMap);
    }

    @UserLoginToken
    @GetMapping("/selectCompBusilogicByCode")
    public Result selectCompBusilogicByCode(@RequestParam("busilogicCode") String busilogicCode) {
        return compService.selectCompBusilogicByCode(busilogicCode);
    }

    @UserLoginToken
    @PostMapping("/insertCompBusilogicComment")
    public Result insertCompBusilogicComment(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return compService.insertCompBusilogicComment(paramJson, request);
    }

    @UserLoginToken
    @DeleteMapping("/deleteCompBusilogic")
    public Result deleteCompBusilogic(@RequestBody JSONObject paramJson) {
        return compService.deleteCompBusilogic(paramJson);
    }

    @UserLoginToken
    @PutMapping("/updateCompBusilogic")
    public Result updateCompBusilogic(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return compService.updateCompBusilogic(paramMap, request);
    }

    @UserLoginToken
    @GetMapping("/getCompBusilogicTopologyMap")
    public Result getCompBusilogicTopologyMap(@RequestParam("compBusilogicId") String compBusilogicId) {
        return compService.getCompBusilogicTopologyMap(compBusilogicId);
    }

    // 服务构件
    @UserLoginToken
    @GetMapping("/selectCompServTree")
    public Result selectCompServTree() {
        return compService.selectCompServTree();
    }

    @UserLoginToken
    @PostMapping("/selectCompServByType")
    public Result selectCompServByType(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompServByType(paramMap);
    }

    @UserLoginToken
    @PostMapping("/selectCompServByCondition")
    public Result selectCompServByCondition(@RequestBody Map<String, Object> paramMap) {
        return compService.selectCompServByCondition(paramMap);
    }

    @UserLoginToken
    @GetMapping("/selectCompServByCode")
    public Result selectCompServByCode(@RequestParam("servCode") String servCode) {
        return compService.selectCompServByCode(servCode);
    }

    @UserLoginToken
    @PostMapping("/insertCompServComment")
    public Result insertCompServComment(@RequestBody JSONObject paramJson, HttpServletRequest request) {
        return compService.insertCompServComment(paramJson, request);
    }

    @UserLoginToken
    @DeleteMapping("/deleteCompServ")
    public Result deleteCompServ(@RequestBody JSONObject paramJson) {
        try {
            return compService.deleteCompServ(paramJson);
        } catch (Exception e) {
            return new Result().setErr(e.getMessage());
        }

    }

    @UserLoginToken
    @PutMapping("/updateCompServ")
    public Result updateCompServ(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return compService.updateCompServ(paramMap, request);
    }

    @UserLoginToken
    @GetMapping("/getCompServTopologyMap")
    public Result getCompServTopologyMap(@RequestParam("compServId") String compServId) {
        return compService.getCompServTopologyMap(compServId);
    }

}
