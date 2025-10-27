package com.sunsheen.mom.generate.test;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.config.WebSocketConfig;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.service.SceneUnitService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
@ImportAutoConfiguration(exclude = {WebSocketConfig.class})
public class SceneUnitServiceTest {

    @Resource
    private SceneUnitService sceneUnitService;

    /**
     * 保存构件信息
     */
    @Test
    public void saveInfo() {
        String json = """
        {
          "projectName": "service_test_1",
          "code": "DY.0.0000.0000.0000.0.0000.0000.0.0000.AEEP.7d06ae3cfc5c4246b7e9f04363da04bb.KOJS",
          "sceneUnit": {
            "describe": "业务自动化流程服务装配",
            "arguments": {},
            "flow": {
              "layoutOptions": {
                "elk.algorithm": "layered"
              },
              "children": null,
              "edges": null,
              "x": 0,
              "width": 591,
              "y": 0,
              "id": null,
              "height": 1443
            },
            "mainDomain": null,
            "name": "业务自动化流程服务装配",
            "original": "create",
            "code": "DY.0.0000.0000.0000.0.0000.0000.0.0000.AEEP.7d06ae3cfc5c4246b7e9f04363da04bb.KOJS",
            "flowData": {},
            "objectData": {
              "service": [],
              "role": [
                {
                  "code": "DX.R.OYIQ",
                  "name": "角色",
                  "describe": "",
                  "creator": "",
                  "createTime": 1761120514237,
                  "updateTime": 1761120514237
                }
              ],
              "data": [
                {
                  "code": "DT.TCRO",
                  "name": "数据对象",
                  "describe": "",
                  "attributes": [],
                  "creator": ""
                }
              ]
            }
          }
        }""";
        SceneUnitDto dto = JSON.parseObject(json, SceneUnitDto.class);
        long start = System.currentTimeMillis();
        Restful restful = sceneUnitService.save(dto);
        long end = System.currentTimeMillis();
        log.info("保存结果：{}", restful);
        log.info("耗时{}ms", end - start);
    }
}
