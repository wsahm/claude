package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.sunsheen.jfids.das.spring.iam.client.model.Account;
import com.sunsheen.jfids.das.spring.iam.client.model.PermissionGroup;
import com.sunsheen.jfids.das.spring.iam.client.model.Role;
import com.sunsheen.mom.task.dao.TeamMapper;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.service.TeamService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TeamServiceImpl implements TeamService {
    @Resource
    private DasIamApi dasIamApi;
    @Resource
    private TeamMapper teamMapper;

    @Override
    public Result getProjectMembers(String projectId, Integer page, Integer limit) {
        Result result = new Result(500, "查询失败", null);
        List<String> userAccountList = teamMapper.getUserAccountByProjectId(projectId);
        List<Account> userList = new ArrayList<>();
        for (String userAccount : userAccountList) {
            ResponseEntity<String> responseEntity = dasIamApi.getUser(userAccount, "");
            if (responseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
                throw new RuntimeException("获取用户信息失败");
            }
            String body = responseEntity.getBody();
            JSONObject jsonObject = JSONObject.parseObject(body);
            JSONObject dataObject = jsonObject.getJSONObject("data");
            Account user = JSONObject.toJavaObject(dataObject, Account.class);
            userList.add(user);
        }
        List<Account> resultList = new ArrayList<>();
        int startIndex = (page - 1) * limit;
        int endIndex = Math.min(startIndex + limit, userList.size());
        if (startIndex < userList.size()) {
            resultList = userList.subList(startIndex, endIndex);
        }
        result.setData(resultList);
        result.setMsg("查询成功");
        result.setCode(200);
        return result;
    }

    @Override
    public Result getUserList(Integer page, Integer limit) {
        Result result = new Result(500, "查询失败", null);
        ResponseEntity<String> res = dasIamApi.getUserList(page, limit);
        if (res.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户列表失败");
        }
        String data = res.getBody();
        Map<String, Object> resData = JSONUtil.toBean(data, Map.class);
        Map<String, Object> resData1 = (Map<String, Object>) resData.get("data");
        List<Account> userList = JSONUtil.toList(resData1.getOrDefault("data", new ArrayList<>()).toString(), Account.class);
        result.setData(userList);
        result.setMsg("查询成功");
        result.setCode(200);
        return result;
    }

    @Override
    public Result getUserByAccount(String account) {
        Result result = new Result(500, "查询失败", null);
        ResponseEntity<String> responseEntity = dasIamApi.getUser(account, "");
        if (responseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = responseEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        Account user = JSONObject.toJavaObject(dataObject, Account.class);
        result.setData(user);
        result.setMsg("查询成功");
        result.setCode(200);
        return result;
    }

    @Override
    public Result getRoleList(Integer page, Integer limit) {
        Result result = new Result(500, "查询失败", null);
        ResponseEntity<String> res = dasIamApi.getRoleList(page, limit);
        if (res.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取角色列表失败");
        }
        String data = res.getBody();
        Map<String, Object> resData = JSONUtil.toBean(data, Map.class);
        Map<String, Object> resData1 = (Map<String, Object>) resData.get("data");
        List<Role> roleList = JSONUtil.toList(resData1.getOrDefault("data", new ArrayList<>()).toString(), Role.class);
        result.setData(roleList);
        result.setMsg("查询成功");
        result.setCode(200);
        return result;
    }

    @Override
    public Result getPermissionGroupList(Integer page, Integer limit) {
        Result result = new Result(500, "查询失败", null);
        ResponseEntity<String> res = dasIamApi.getPermissionGroupList(page, limit);
        if (res.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取权限组失败");
        }
        String data = res.getBody();
        Map<String, Object> resData = JSONUtil.toBean(data, Map.class);
        Map<String, Object> resData1 = (Map<String, Object>) resData.get("data");
        List<PermissionGroup> permissionGroupList = JSONUtil.toList(resData1.getOrDefault("data", new ArrayList<>()).toString(), PermissionGroup.class);
        result.setData(permissionGroupList);
        result.setMsg("查询成功");
        result.setCode(200);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addProjectMembers(Map<String, Object> paramMap) {
        Result result = new Result(500, "添加成员失败", null);
        String projectId = (String) paramMap.get("projectId");
        List<String> userAccountList = (List<String>) paramMap.get("userAccountList");
        if (CollectionUtils.isEmpty(userAccountList)) {
            throw new RuntimeException("请选择成员");
        }
        for (String userAccount : userAccountList) {
            String id = IdUtil.getSnowflakeNextIdStr();
            int i = teamMapper.addProjectMember(id, projectId, userAccount);
            if (i <= 0) {
                throw new RuntimeException("添加成员失败");
            }
        }
        result.setMsg("添加成员成功");
        result.setCode(200);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteProjectMemberById(String id) {
        Result result = new Result(500, "删除成员失败", null);
        int i = teamMapper.deleteProjectMemberById(id);
        if (i <= 0) {
            throw new RuntimeException("删除成员失败");
        }
        result.setMsg("删除成员成功");
        result.setCode(200);
        return result;
    }
}
