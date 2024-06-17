/**
 *
 */
package com.sunsheen.mom.navigation.controller;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.iam.client.model.PermissionGroup;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.navigation.api.IamApi;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengfan
 * @Date 2023年8月25日
 * @Type PortalResource
 */
@RestController
@RequestMapping("navagation")
public class NavagationController {

    @Value("${mom.navigation.menu-list}")
    private String typeCodes;

    @Autowired
    private IamApi iamApi;

    @Autowired
    private HttpServletRequest httpServletRequest;


    public Entity getNavagationData() {
        // 此处不用校验，因为已有方法做了校验
        String token = JWTUtil.getWebToken(httpServletRequest);
        JWTPayload payload = JWTUtil.parse(token);
        String account = payload.getAccount();

        String[] typeCodeAaary = typeCodes.split(",");
        List<PermissionGroup> result = new ArrayList<>();

        String sourceId = iamApi.getDefaultSourceId().getData().toString();

        for (String typeCode : typeCodeAaary) {
            Entity entity = iamApi.getNavigationData(account, typeCode, sourceId);
            List<PermissionGroup> item = JSONUtil.toList(entity.getData().toString(), PermissionGroup.class);
            if (CollUtil.isNotEmpty(item)) {
                result.addAll(item);
            }
        }
        return Entity.ok(result);
    }
}
