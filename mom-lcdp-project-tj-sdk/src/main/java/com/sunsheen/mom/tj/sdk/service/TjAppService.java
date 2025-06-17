package com.sunsheen.mom.tj.sdk.service;


import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.tj.sdk.pojo.dto.CreateScenarioResultDto;
import com.sunsheen.mom.tj.sdk.pojo.dto.QuerySpecialResultDto;
import com.sunsheen.mom.tj.sdk.pojo.dto.ScenarioDto;

/**
 * 宁夏应急创建场景接口
 * @author ws
 */
public interface TjAppService {
    /**
     * 创建场景
     * @return
     */
    Restful<CreateScenarioResultDto> createScenario(ScenarioDto dto);
    /**
     * 查询场景
     * @return
     */
    Restful<?> getScenarioById(String id);
    /**
     * 删除场景
     * @return
     */
    Restful<?> deleteScenarioById(String id);
    /**
     * 重命名场景
     * @param id
     * @param name
     * @return
     */
    Restful<String> renameScenario(String id, String name);
    /**
     * 根据专题标识查询专题信息
     */
    Restful<QuerySpecialResultDto> querySpecialByCode(String code);
}
