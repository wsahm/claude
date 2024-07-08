/**
 *
 */
package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.sunsheen.jfids.das.spring.iam.client.model.Account;
import com.sunsheen.jfids.das.spring.iam.client.model.Role;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.service.Userservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhengfan
 * @Date 2023年10月10日
 * @Type UserServiceImpl
 */
@Service("iamUserService")
@Description("调用IAM相关接口获取数据")
public class UserServiceImpl implements Userservice {
    @Autowired
    private DasIamApi dasIamApi;

    @Override
    public Restful getUserList(String projectId, String roleCode) {
        if (StrUtil.isEmpty(roleCode)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色编码不能为空").build();
        }

        ResponseEntity<String> res = dasIamApi.getRoleList(1, 100);
        if (res.getStatusCode().value() != HttpStatus.OK.value()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("获取可分配用户列表失败").build();
        }

        String[] roleCodes = roleCode.split(",");
        // 用hutool工具转换, roleCodes为空不会报空指针异常
        // List<String> roleCodeList = Arrays.asList(roleCodes);
        List<String> roleCodeList = CollUtil.toList(roleCodes);
        String data = res.getBody();
        Map<String, Object> resData = JSONUtil.toBean(data, Map.class);
        Map<String, Object> resData1 = (Map<String, Object>) resData.get("data");
        // resData内部为hutool的jsonObject，不能直接强转为实体
        List<Role> roleList = JSONUtil.toList(resData1.getOrDefault("data", new ArrayList<>()).toString(), Role.class);
        List<Role> optionRoleList = roleList.stream().filter((role) -> {
            return roleCodeList.contains(role.getCode());
        }).collect(Collectors.toList());
        if (CollUtil.isEmpty(optionRoleList)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色编码不存在").build();
        }
        Set<Account> result = new HashSet<>();
        for (Role role : optionRoleList) {
            ResponseEntity<String> userListResponseEntity = dasIamApi.getUserListByRoleCode(null, role.getId());
            if (userListResponseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("获取可分配用户列表失败").build();
            }
            String userResData = userListResponseEntity.getBody();
            Map<String, Object> userResDataMap = JSONUtil.toBean(userResData, Map.class);
            List<Account> userList = JSONUtil.toList(userResDataMap.getOrDefault("data", new ArrayList<>()).toString(), Account.class);
            result.addAll(userList);
        }

        return Restful.builder().code(Restful.CODE_OK).data(result).build();
    }

    @Override
    public Restful getRoleList(String userId) {
        ResponseEntity<String> responseEntity = dasIamApi.getRoleListByUserId(userId, null);
        if (responseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("获取角色信息失败").build();
        }
        String resData = responseEntity.getBody();
        Map<String, Object> resDataMap = JSONUtil.toBean(resData, Map.class);
        List<Role> roleList = JSONUtil.toList(resDataMap.getOrDefault("data", new ArrayList<>()).toString(), Role.class);
        return Restful.builder().code(Restful.CODE_OK).data(roleList).build();
    }

    @Override
    public Map<String, Object> getUserInfoById(String userId) {
        return null;
    }

}
