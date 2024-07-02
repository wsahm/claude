/**
 *
 */
package com.sunsheen.mom.base.source.api;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author zhengfan
 * @date 2024年3月21日
 */
@FeignClient(name = "iam", url = "${mom.iam.url}")
public interface IamApi {


    @GetMapping(value = "/das-iam/account/find/{id}")
    ResponseEntity<Entity> findUserById(@PathVariable("id") String id);

}
