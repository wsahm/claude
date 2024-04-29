package com.sunsheen.mom.base.source.controller.todo;

import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.LibTdlService;

import jakarta.servlet.http.HttpServletRequest;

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
		try {
			return libTdlService.submitLibTdl(idMap, request);
		} catch (Exception e) {
			e.printStackTrace();
			return new Result().setErr(e.getMessage());
		}

	}

	@UserLoginToken
	@DeleteMapping("/delete")
	public Result deleteLibTdl(@RequestBody Map<String, Object> idMap) {
		try {
			return libTdlService.deleteLibTdl(idMap);
		} catch (Exception e) {
			e.printStackTrace();
			return new Result().setErr(e.getMessage());
		}
	}

	@UserLoginToken
	@GetMapping("/code")
	public Result selectLibCode() {
		return libTdlService.selectLibCode();
	}
}
