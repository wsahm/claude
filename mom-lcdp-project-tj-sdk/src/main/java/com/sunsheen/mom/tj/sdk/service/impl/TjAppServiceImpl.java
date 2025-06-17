package com.sunsheen.mom.tj.sdk.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.tj.sdk.api.TjApi;
import com.sunsheen.mom.tj.sdk.pojo.Result;
import com.sunsheen.mom.tj.sdk.pojo.dto.CreateScenarioResultDto;
import com.sunsheen.mom.tj.sdk.pojo.dto.QuerySpecialResultDto;
import com.sunsheen.mom.tj.sdk.pojo.dto.ScenarioDto;
import com.sunsheen.mom.tj.sdk.service.TjAppService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author ws
 */
@Slf4j
@Service
public class TjAppServiceImpl implements TjAppService {
    @Resource
    private TjApi tjApi;

    @Override
    public Restful<CreateScenarioResultDto> createScenario(ScenarioDto dto) {
        ResponseEntity<Result<CreateScenarioResultDto>> response = tjApi.createScenario(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("创建场景失败，请检查URL是否正确");
            return Restful.error("创建场景失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("创建场景失败，原因：{}", response.getBody().getMsg());
            return Restful.error("创建场景失败，原因：" + response.getBody().getMsg());
        }
        return Restful.okWithData(response.getBody().getData());
    }

    @Override
    public Restful<?> getScenarioById(String id) {
        ResponseEntity<Result<?>> response = tjApi.queryScenarioById(id);
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("获取场景失败，请检查URL是否正确");
            return Restful.error("获取场景失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("获取场景失败，原因：{}", response.getBody().getMsg());
            return Restful.error("获取场景失败，原因：" + response.getBody().getMsg());
        }
        return Restful.okWithData(response.getBody().getData());
    }

    @Override
    public Restful<?> deleteScenarioById(String id) {
        ResponseEntity<Result<String>> response = tjApi.deleteScenario(ScenarioDto.builder().id(id).build());
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("删除场景失败，请检查URL是否正确");
            return Restful.error("删除场景失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("删除场景失败，原因：{}", response.getBody().getMsg());
            return Restful.error("删除场景失败，原因：" + response.getBody().getMsg());
        }
        return Restful.ok("删除成功");
    }

    @Override
    public Restful<String> renameScenario(String id, String name) {
        ScenarioDto dto = ScenarioDto.builder().id(id).service_name(name).build();
        ResponseEntity<Result<String>> response = tjApi.updateScenario(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("重命名场景失败，请检查URL是否正确");
            return Restful.error("重命名场景失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("重命名场景失败，原因：{}", response.getBody().getMsg());
            return Restful.error("重命名场景失败，原因：" + response.getBody().getMsg());
        }
        return Restful.ok("重命名成功");
    }

    @Override
    public Restful<QuerySpecialResultDto> querySpecialByCode(String code) {
        ResponseEntity<Result<List<QuerySpecialResultDto>>> response = tjApi.querySpecial(Map.of("app_code", code));
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("查询专题失败，请检查URL是否正确");
            return Restful.error("查询专题失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("查询专题失败，原因：{}", response.getBody().getMsg());
            return Restful.error("查询专题失败，原因：" + response.getBody().getMsg());
        }
        return Restful.okWithData(response.getBody().getData().getFirst());
    }
}
