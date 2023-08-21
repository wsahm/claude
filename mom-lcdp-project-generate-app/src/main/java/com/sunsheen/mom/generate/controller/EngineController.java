package com.sunsheen.mom.generate.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.EngineConstants;
import com.sunsheen.mom.generate.handler.JavaCodeHandler;
import com.sunsheen.mom.generate.service.EngineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author zhengfan
 * @Date 2023年7月7日
 * @Type EngineController
 */
@RestController
@RequestMapping("/java")
public class EngineController {
    @Autowired
    private JavaCodeHandler javaCodeHandler;

    @Autowired
    private EngineService generateService;

    @PostMapping("/source")
    public Restful generateJavaSourceCode(@RequestBody Map<String, Object> data) {

        String projectName = data.getOrDefault(EngineConstants.PROJECT_NAME, "").toString();
        if (CharSequenceUtil.isEmpty(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("缺少工程名").build();
        }

        return generateService.generateJavaFileToProjectDirectory(javaCodeHandler.dataToMetadata(data));
    }

}
