package com.sunsheen.mom.base.source.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.impl.DevCodeService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/devCode")
public class DevCodeController {


    @Autowired
    private DevCodeService devCodeService;

    @UserLoginToken
    @GetMapping("/selectLangType")
    public Result selectLangType() {
        return devCodeService.selectLangType();
    }

    @UserLoginToken
    @GetMapping("/selectDevCodeCorp")
    public Result selectDevCodeCorp() {
        return devCodeService.selectDevCodeCorp();
    }

    @UserLoginToken
    @GetMapping("/searchDevCodeCrop")
    public Result searchDevCodeCrop(@RequestParam("corpName") String corpName) {
        return devCodeService.searchDevCodeCrop(corpName);
    }

    @UserLoginToken
    @PostMapping("/selectDevCode")
    public Result selectDevCode(@RequestBody Map<String, Object> paramMap) {
        return devCodeService.selectDevCode(paramMap);
    }

    @UserLoginToken
    @PutMapping("/updateDevCode")
    public Result updateDevCode(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        return devCodeService.updateDevCode(paramMap, request);
    }

    @UserLoginToken
    @PostMapping("/uploadDevCode")
    public Result uploadDevCode(@RequestParam("codeName") String codeName, @RequestParam("codeDesc") String codeDesc,
                                @RequestParam("langTypeId") String langTypeId, @RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return devCodeService.uploadDevCode(codeName, codeDesc, langTypeId, file, request);
    }

    @UserLoginToken
    @PutMapping("/submitLibTdlDevCode")
    public Result submitLibTdlDevCode(@RequestBody Map<String, Object> idMap, HttpServletRequest request) {
        return devCodeService.submitLibTdlDevCode(idMap, request);
    }

    @UserLoginToken
    @DeleteMapping("/deleteLibTdlDevCode")
    public Result deleteLibTdlDevCode(@RequestBody Map<String, Object> idMap) {
        try {
            return devCodeService.deleteLibTdlDevCode(idMap);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result().setErr(e.getMessage());
        }
    }

    @UserLoginToken
    @DeleteMapping("/deleteDevCode")
    public Result deleteDevCode(@RequestBody Map<String, Object> idMap) {
        try {
            return devCodeService.deleteDevCode(idMap);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result().setErr(e.getMessage());
        }
    }

    @UserLoginToken
    @PostMapping("/downloadDevCode")
    public Result downloadDevCode(@RequestBody JSONObject paramJson, HttpServletResponse response) {
        return devCodeService.downloadDevCode(paramJson, response);
    }

}
