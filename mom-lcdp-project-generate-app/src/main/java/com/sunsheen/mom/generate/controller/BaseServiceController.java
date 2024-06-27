/**
 *
 */
package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.BaseServiceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhengfan
 * @date 2024年4月23日
 */
@RequestMapping("/base-service")
@RestController
public class BaseServiceController {
    private final BaseServiceService baseServiceService;

    public BaseServiceController(BaseServiceService baseServiceService) {
        this.baseServiceService = baseServiceService;
    }

    @GetMapping("/data-ids")
    public Restful getRestful(@RequestParam("projectName") String projectName, @RequestParam(value = "prefix", required = false) String prefix) {
        return baseServiceService.dataIds(projectName, prefix);
    }

}
