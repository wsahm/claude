package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.DeployProcessDto;
import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;

import java.util.List;

public interface DeployProcessService {
    /**
     * 保存部署流程
     * @param deployProcessDto
     * @return
     */
    Restful<String> save(DeployProcessDto deployProcessDto);

    /**
     * 根据部署记录id查询流程
     * @param deployRecordId
     * @return
     */
    Restful<List<DeployPrecessEntity>> queryByDeployRecordId(String deployRecordId);

    void save(DeployPrecessEntity precess);

    void save(List<DeployPrecessEntity> list);
}
