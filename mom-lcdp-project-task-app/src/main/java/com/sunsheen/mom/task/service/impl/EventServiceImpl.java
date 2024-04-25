package com.sunsheen.mom.task.service.impl;

import com.sunsheen.mom.task.dao.EventMapper;
import com.sunsheen.mom.task.pojo.entity.EventInfo;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.EventService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EventServiceImpl implements EventService {
    @Resource
    private EventMapper eventMapper;

    @Override
    public Result getEventByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        try {
            if (param.containsKey("relateTableName") && param.get("relateTableName") != null && !"".equals(param.get("relateTableName"))) {
                TableNameEnum relateTableName = TableNameEnum.valueOf((String) param.get("relateTableName"));
                param.put("relateTableName", relateTableName.getValue());
            }
            List<EventInfo> eventList = eventMapper.getEventByCondition(param);
            result.setData(eventList);
            result.setCode(200);
            result.setMsg("查询成功");
            return result;
        } catch (IllegalArgumentException e) {
            result.setMsg("关联表名错误");
            return result;
        }
    }
}
