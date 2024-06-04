package com.sunsheen.mom.base.source.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.dao.LogMapper;
import com.sunsheen.mom.base.source.dao.system.UserMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Log;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LogService {
    @Resource
    private LogMapper logMapper;
    @Resource
    private UserMapper userMapper;

    /**
    * @author WZY
    * @describe 根据库ID和类型获取动态
    * @params libId, libType
    * @return result || created at 2023/10/9 10:30
    */
    public Result getLogByLibIdAndType(String libId, String libType) {
        Result result = new Result(500, "查询失败", null);
        User user= TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<Log> logList = logMapper.getLogByLibIdAndType(libId, libType);
        if (!logList.isEmpty()) {
            List<JSONObject> logJsonList = new ArrayList<>();
            for (Log log : logList) {
                User createdByInfo = userMapper.findByUserID(log.getLoggedBy());
                JSONObject logJson = (JSONObject) JSON.toJSON(log);
                logJson.put("createdByInfo", createdByInfo);
                logJsonList.add(logJson);
            }
            result.setData(logJsonList);
            result.setCode(200);
            result.setMsg("查询成功");
        } else {
            result.setCode(200);
            result.setMsg("没有动态");
        }
        return result;
    }
}
