package com.sunsheen.mom.generate.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.GenerateConstants;
import com.sunsheen.mom.generate.handler.JavaCodeHandler;
import com.sunsheen.mom.generate.service.EngineService;

import cn.hutool.core.text.CharSequenceUtil;

@RestController
@RequestMapping("/java")
public class EngineController {
	@Autowired
	private JavaCodeHandler javaCodeHandler;
	
	@Autowired
	private EngineService generateService;

	@PostMapping("/source")
	public Restful generateJavaSourceCode(@RequestBody Map<String, Object> data) {
		
			String projectName = data.getOrDefault(GenerateConstants.PROJECT_PATH, "").toString();
			if (CharSequenceUtil.isEmpty(projectName)) {
				return new Restful(1, "缺少工程名", 0, "");
			}
			
			return generateService.generateJavaFileToProjectDirectory(javaCodeHandler.dataToModel(data), projectName);
	}

}
