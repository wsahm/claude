package com.sunsheen.mom.base.source.controller.todo;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.LibTdlService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/libTdl")
public class LibTdlController {
    private final LibTdlService libTdlService;

    public LibTdlController(LibTdlService libTdlService) {
        this.libTdlService = libTdlService;
    }

    // @UserLoginToken
    @PostMapping("/uploadLibTdl")
    public Result uploadLibTdl(@RequestParam("libCode") String libCode, @RequestParam("file") MultipartFile file,
                               @RequestParam(value = "compImg", required = false) MultipartFile compImg, HttpServletRequest request) {
        return libTdlService.uploadLibTdl(libCode, file, compImg, request);
    }

    @UserLoginToken
    @PutMapping("/submit")
    public Result submitLibTdl(@RequestBody Map<String, Object> idMap, HttpServletRequest request) throws Exception {
        return libTdlService.submitLibTdl(idMap, request);

    }

    @UserLoginToken
    @DeleteMapping("/delete")
    public Result deleteLibTdl(@RequestBody Map<String, Object> idMap) {
        return libTdlService.deleteLibTdl(idMap);
    }

    @UserLoginToken
    @GetMapping("/code")
    public Result selectLibCode() {
        return libTdlService.selectLibCode();
    }
}
