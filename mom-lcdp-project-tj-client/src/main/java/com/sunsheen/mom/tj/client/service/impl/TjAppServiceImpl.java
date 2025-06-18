package com.sunsheen.mom.tj.client.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.tj.client.api.TjApi;
import com.sunsheen.mom.tj.client.pojo.PageResult;
import com.sunsheen.mom.tj.client.pojo.Result;
import com.sunsheen.mom.tj.client.pojo.dto.CreateScenarioResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.PageDto;
import com.sunsheen.mom.tj.client.pojo.dto.QuerySpecialResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.ScenarioDto;
import com.sunsheen.mom.tj.client.service.TjAppService;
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
        ResponseEntity<Result<PageResult<List<QuerySpecialResultDto>>>> response = tjApi.querySpecial(Map.of("app_code", code));
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("查询专题失败，请检查URL是否正确");
            return Restful.error("查询专题失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("查询专题失败，原因：{}", response.getBody().getMsg());
            return Restful.error("查询专题失败，原因：" + response.getBody().getMsg());
        }
        return Restful.okWithData(response.getBody().getData().getData().getFirst());
    }

    @Override
    public Restful<String> updatePage(PageDto dto) {
        ResponseEntity<Result<String>> response = tjApi.updatePage(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("修改页面配置失败，请检查URL是否正确");
            return Restful.error("修改页面配置失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("修改页面配置失败，原因：{}", response.getBody().getMsg());
            return Restful.error("修改页面配置失败，原因：" + response.getBody().getMsg());
        }
        return Restful.okWithData(response.getBody().getData());
    }

    @Override
    public Restful<List<PageDto>> queryPage(String pageId) {
        ResponseEntity<Result<List<PageDto>>> response = tjApi.queryPage(pageId);
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("查询页面配置失败，请检查URL是否正确");
            return Restful.error("查询页面配置失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("查询页面配置失败，原因：{}", response.getBody().getMsg());
            return Restful.error("查询页面配置失败，原因：" + response.getBody().getMsg());
        }
        return Restful.okWithData(response.getBody().getData());
    }
}
