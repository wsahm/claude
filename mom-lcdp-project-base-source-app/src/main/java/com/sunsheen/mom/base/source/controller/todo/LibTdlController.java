package com.sunsheen.mom.base.source.controller.todo;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.LibTdlService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/libTdl")
public class LibTdlController {
    @Autowired
    private LibTdlService libTdlService;


    //    @UserLoginToken
    @PostMapping("/uploadLibTdl")
    public Result uploadLibTdl(@RequestParam("libCode") String libCode, @RequestParam("file") MultipartFile file, @RequestParam(value = "compImg", required = false) MultipartFile compImg, HttpServletRequest request) {
        return libTdlService.uploadLibTdl(libCode, file, compImg, request);
    }

    @UserLoginToken
    @PutMapping("/submitLibTdl")
    public Result submitLibTdl(@RequestBody Map<String, Object> idMap, HttpServletRequest request) throws Exception {
        try {
            return libTdlService.submitLibTdl(idMap, request);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result().setErr(e.getMessage());
        }

    }

    @UserLoginToken
    @DeleteMapping("/deleteLibTdl")
    public Result deleteLibTdl(@RequestBody Map<String, Object> idMap) {
        try {
            return libTdlService.deleteLibTdl(idMap);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result().setErr(e.getMessage());
        }
    }

    @UserLoginToken
    @GetMapping("/selectLibCode")
    public Result selectLibCode() {
        return libTdlService.selectLibCode();
    }
}
