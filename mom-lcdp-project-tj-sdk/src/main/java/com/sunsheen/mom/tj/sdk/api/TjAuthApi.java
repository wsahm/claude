package com.sunsheen.mom.tj.sdk.api;

import com.sunsheen.mom.tj.sdk.pojo.Result;
import com.sunsheen.mom.tj.sdk.pojo.dto.LoginDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 调用宁夏应急后端权限相关接口
 * @author ws
 */
@FeignClient(name = "ias", url = "${mom.tj.url:${mom.gateway.url}}")
public interface TjAuthApi {
    /**
     * 登录
     * @param dto
     * @return
     */
    @PostMapping("/ias/system/login")
    ResponseEntity<Result<String>> login(@RequestBody LoginDto dto);

    /**
     * 获取加密公钥
     * @return
     */
    @GetMapping("/ias/system/nonce/get/sm2/publicKey")
    ResponseEntity<Result<String>> getPublicKey();
}
