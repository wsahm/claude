package com.sunsheen.mom.generate.test;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.controller.project.factory.FactoryModelController;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryModelDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@AutoConfigureWebMvc
@SpringBootTest
public class FactoryModelControllerTest {
    @Autowired
    private FactoryModelController factoryModelController;

    private MockMvc mockMvc;
    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(factoryModelController).build();
    }
    @Test
    public void demo() throws Exception {
        FactoryModelDto dto = new FactoryModelDto();
        dto.setCode("PFM.QZYK");
        dto.setName("工厂模型");
        dto.setProjectName("demo");
        String s = FileUtil.readString("E:\\sx\\code\\mom-lcdp-project-management\\scene.json");
        String json = JSON.toJSONString(dto);
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/factory-model/save")
                        .accept(MediaType.APPLICATION_JSON_VALUE).content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andDo(MockMvcResultHandlers.print())
                .andReturn();
        System.out.println(mvcResult.getResponse().getContentAsString());
    }


}
