package com.sunsheen.mom.generate.test;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.config.WebSocketConfig;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.service.SceneUnitService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.mvel2.MVEL;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@Slf4j
@SpringBootTest
@ImportAutoConfiguration(exclude = {WebSocketConfig.class})
public class SceneUnitServiceTest {

    @Resource
    private SceneUnitService sceneUnitService;
    @Resource
    private PmApi pmApi;

    private static final int MAX_SIZE = 100;

    /**
     * 调度规则核心处理延时单元测试
     */
    @Test
    public void xn18() {
        String expression = "(num > 5 && status.equals('active')) || count < 0 || count + num > 10 || num - count < 2 || (count > 8 && status.equals('inactive'))";
        double totalAvg = 0;
        for (int i = 0; i < 10; i++) {
            long totalTime = 0;
            int num = RandomUtil.randomInt(10);
            int count = RandomUtil.randomInt(20);
            String status = RandomUtil.randomEle(List.of("active", "inactive"));
            Map<String, Object> vars = Map.of("num", num, "status", status, "count", count);
            // 预期结果
            Boolean expected = (num > 5 && status.equals("active")) || count < 0 || count + num > 10 || num - count < 2 || (count > 8 && status.equals("inactive"));
            for (int j = 0; j < MAX_SIZE; j++) {
                long startTime = System.currentTimeMillis();
                Object ret = MVEL.eval(expression, vars);
                assert expected.equals(ret);
                long endTime = System.currentTimeMillis();
                totalTime += endTime - startTime;
            }
            System.out.println("第" + (i + 1) + "组平均耗时：" + (double)totalTime / MAX_SIZE + "ms");
            totalAvg += (double) totalTime / MAX_SIZE;
        }
        System.out.println("平均耗时：" + totalAvg / 10 + "ms");
    }

    /**
     * 调度规则核心处理延时单元测试
     */
    @Test
    public void xn19 () {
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
        long totalTime = 0;
        for (int i = 0; i < MAX_SIZE; i++) {
            long startTime = System.currentTimeMillis();
            Restful restful = sceneUnitService.save(dto);
            assert restful.isSuccess();
            long endTime = System.currentTimeMillis();
            totalTime += endTime - startTime;
        }
        System.out.println("平均耗时：" + (double)totalTime / MAX_SIZE + "ms");
    }

    /**
     * 并行任务分配延时单元测试
     */
    @Test
    public void xn20() {
        List<String> processIds = List.of("163189542512365568", "163453224416841728", "163453301579452416", "163453382735040512", "163453479522799616");
        double totalAvg = 0;
        for (int i = 0; i < 30; i++) {
            long totalTime = 0;
            for (String processId : processIds) {
                long startTime = System.currentTimeMillis();
                PmResponse response = pmApi.instance(Map.of("processId", processId));
                assert response.isSuccess();
                long endTime = System.currentTimeMillis();
                totalTime += endTime - startTime;
            }
            System.out.println("第" + (i + 1) + "组平均耗时：" + (double)totalTime / MAX_SIZE + "ms");
            totalAvg += (double) totalTime / MAX_SIZE;
        }
        System.out.println("平均耗时：" + totalAvg / 30 + "ms");
    }

}
