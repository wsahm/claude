package com.sunsheen.mom.tj.client.api;

import com.sunsheen.mom.tj.client.config.TjClientFeignConfig;
import com.sunsheen.mom.tj.client.pojo.PageResult;
import com.sunsheen.mom.tj.client.pojo.Result;
import com.sunsheen.mom.tj.client.pojo.dto.CreateScenarioResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.PageDto;
import com.sunsheen.mom.tj.client.pojo.dto.QuerySpecialResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.ScenarioDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 调用宁夏应急后端接口
 * @author ws
 */
@FeignClient(name = "tj", url = "${mom.tj.url:${mom.gateway.url}}", configuration = TjClientFeignConfig.class)
public interface TjApi {
    /**
     * 查询专题
     */
    @PostMapping("/ias/app/conf/query")
    ResponseEntity<Result<PageResult<List<QuerySpecialResultDto>>>> querySpecial(@RequestBody Map<String, Object> map);
    /**
     * 登出
     * @return
     */
    @PostMapping("/ias/system/logout")
    ResponseEntity<Result<String>> logout();
    /**
     * 创建场景
     * @return
     */
    @PostMapping("/ias/app/conf/service/insert")
    ResponseEntity<Result<CreateScenarioResultDto>> createScenario(@RequestBody ScenarioDto dto);
    /**
     * 删除场景
     * @return
     */
    @PostMapping("/ias/app/conf/service/delete")
    ResponseEntity<Result<String>> deleteScenario(@RequestBody ScenarioDto dto);
    /**
     * 修改场景
     * @return
     */
    @PostMapping("/ias/app/conf/service/update")
    ResponseEntity<Result<String>> updateScenario(@RequestBody ScenarioDto dto);
    /**
     * 查询场景
     * @return
     */
    @GetMapping("/ias/app/conf/service/getInfoById")
    ResponseEntity<Result<?>> queryScenarioById(@RequestParam("id") String id);
    /**
     * 修改页面
     */
    @PostMapping("/ias/page/update")
    ResponseEntity<Result<String>> updatePage(@RequestBody PageDto dto);
    /**
     * 查询页面
     */
    @GetMapping("ias/page/query")
    ResponseEntity<Result<List<PageDto>>> queryPage(@RequestParam("page_id") String pageId);

    /**
     * 获取登录用户信息
     */
    @GetMapping("/ias/system/user/getUserInfo")
    ResponseEntity<Result<?>> getUserInfo();
    /**
     * 校验session
     */
    @GetMapping("/ias/system/nonce/checkAuth")
    ResponseEntity<Result<?>> checkAuth();
}
