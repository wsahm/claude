package com.sunsheen.mom.lcdp.generate.java.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.lcdp.generate.java.GenerateConstants;
import com.sunsheen.mom.lcdp.generate.java.handler.JavaCodeHandler;
import com.sunsheen.mom.lcdp.generate.java.service.GenerateService;

import cn.hutool.core.text.CharSequenceUtil;

@RestController
@RequestMapping("/java")
@EnableConfigurationProperties
public class GenerateController {
	@Autowired
	private JavaCodeHandler javaCodeHandler;
	
	@Autowired
	private GenerateService generateService;

	@PostMapping("/source")
	public Restful generateJavaSourceCode(@RequestBody Map<String, Object> data) {
		
			String projectName = data.getOrDefault(GenerateConstants.PROJECT_PATH, "").toString();
			if (CharSequenceUtil.isEmpty(projectName)) {
				return new Restful(1, "缺少工程名", 0, "");
			}
			
			return generateService.generateJavaFileToProjectDirectory(javaCodeHandler.dataToModel(data), projectName);
	}

}
