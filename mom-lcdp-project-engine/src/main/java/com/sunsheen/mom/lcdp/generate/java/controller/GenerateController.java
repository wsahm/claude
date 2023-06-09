package com.sunsheen.mom.lcdp.generate.java.controller;

import java.io.FileNotFoundException;
import java.util.Map;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.lcdp.generate.java.handler.HearkenLowCodeHandler;
import com.sunsheen.mom.lcdp.generate.java.handler.JavaCodeHandler;
import com.sunsheen.mom.lcdp.generate.java.helper.GenerateHelper;
import com.sunsheen.mom.lcdp.generate.java.properties.GenerateProperties;

@RestController
@RequestMapping("/java")
@EnableConfigurationProperties
public class GenerateController {
	
	private JavaCodeHandler javaCodeHandler;
	public GenerateController(GenerateProperties generateProperties) {
		javaCodeHandler = new HearkenLowCodeHandler(generateProperties);
	}
	
	
	@PostMapping("/source")
	public Restful generateJavaSourceCode(@RequestBody Map<String, Object> data) {
		try {
			GenerateHelper.genarateJavaSourceCode(javaCodeHandler.dataToModel(data));
			return new Restful(0, "生成成功", 0, "");
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		
		return new Restful(0, "生成失败", 0, "");
	}

}
