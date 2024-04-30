package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.sunsheen.mom.task.dao.RelateMapper;
import com.sunsheen.mom.task.pojo.entity.RelateInfo;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.RelateService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class RelateServiceImpl implements RelateService {
    @Resource
    private RelateMapper relateMapper;

    // 新增关联关系
    @Override
    public Result addRelate(Map<String, Object> param) {
        Result result = new Result(500, "新增失败", null);
        try {
            TableNameEnum relateTableName = TableNameEnum.valueOf((String) param.get("relateTableName"));
            try {
                TableNameEnum relatedTableName = TableNameEnum.valueOf((String) param.get("relatedTableName"));
                String relateDataId = (String) param.get("relateDataId");
                String relatedDataId = (String) param.get("relatedDataId");
                // 反馈必须是被关联的，如果用反馈主动关联就换参数位置
                if (relateTableName.getValue().equals("portal_feedback_info")) {
                    relateTableName = TableNameEnum.valueOf((String) param.get("relatedTableName"));
                    relatedTableName = TableNameEnum.valueOf((String) param.get("relateTableName"));
                    relateDataId = (String) param.get("relatedDataId");
                    relatedDataId = (String) param.get("relateDataId");
                }
                if (!relateTableName.getValue().equals("portal_feedback_info") &&
                        !relatedTableName.getValue().equals("portal_feedback_info")
                        && !relateTableName.equals(relatedTableName)) {
                    result.setMsg("只能与同类关联，或与反馈关联");
                    return result;
                }
                RelateInfo relateInfo = new RelateInfo();
                relateInfo.setRelateTableName(relateTableName.getValue());
                relateInfo.setRelatedTableName(relatedTableName.getValue());
                relateInfo.setRelateDataId(relateDataId);
                relateInfo.setRelatedDataId(relatedDataId);
                relateInfo.setRelateId(IdUtil.getSnowflakeNextIdStr());
                relateInfo.setCreateAccount(param.get("createAccount").toString());
                relateInfo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                relateInfo.setIsError(0);
                if (relateMapper.addRelate(relateInfo) > 0) {
                    result.setCode(200);
                    result.setMsg("新增成功");
                }
                return result;
            } catch (IllegalArgumentException e) {
                result.setMsg("被关联表名错误");
                return result;
            }
        } catch (IllegalArgumentException e) {
            result.setMsg("关联表名错误");
            return result;
        }
    }
}
