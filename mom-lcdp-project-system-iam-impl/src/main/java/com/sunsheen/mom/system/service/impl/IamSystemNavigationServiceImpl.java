package com.sunsheen.mom.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.pojo.PermissionGroupDto;
import com.sunsheen.mom.system.service.SystemNavigationService;
import com.sunsheen.mom.common.utils.JWTPayload;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class IamSystemNavigationServiceImpl implements SystemNavigationService {
    @Resource
    private IamFeignClient iamFeignClient;
    @Value("${mom.navigation.menu-list:''}")
    private String typeCodes;
    @Value("${application.jwt.secret:''}")
    private String secret;
    @Override
    public Restful<?> list(String type, String token) {
        JWTPayload payload = TokenUtil.parse(token, secret);
        String account = payload.getAccount();
        List<String> menu = new ArrayList<>();
        if (StrUtil.isNotEmpty(type)) {
            menu.add(type);
        } else {
            String[] typeCodeArray = typeCodes.split(",");
            menu.addAll(Arrays.asList(typeCodeArray));
        }
        List<Object> result = new ArrayList<>();
        for (String typeCode : menu) {
            ResponseEntity<DasResponse> entity = iamFeignClient.getNavigationData(typeCode, account);
            if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
                return Restful.error("获取菜单信息失败");
            }
            if (!entity.getBody().getStatus()) {
                return Restful.error("获取菜单信息失败，" + entity.getBody().getMsg());
            }
            result.addAll((List<?>)entity.getBody().getData());
        }
        return Restful.ok("", result);
    }

    @Override
    public Restful<?> copyNavigation(String fromType, String toType, String toName) {
        DasResponse<Boolean> response = iamFeignClient.copyNavigation(fromType, toType, toName).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("复制导航失败");
        }
        return Restful.ok("复制导航成功");
    }
}
