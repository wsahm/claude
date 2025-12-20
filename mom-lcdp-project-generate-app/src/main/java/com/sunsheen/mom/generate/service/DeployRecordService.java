package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;

import java.util.List;

public interface DeployRecordService {
    /**
     * 根据部署包id查询部署记录
     * @param deployPackageId
     * @return
     */
    Restful<List<DeployRecordEntity>> queryByDeployPackageId(String deployPackageId);

    DeployRecordEntity findById(String deployRecordId);

    void save(DeployRecordEntity deployRecordEntity);
}
