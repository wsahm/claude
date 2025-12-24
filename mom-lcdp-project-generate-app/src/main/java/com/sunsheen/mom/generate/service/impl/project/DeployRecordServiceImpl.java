package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import com.sunsheen.mom.generate.repository.DeployRecordRepository;
import com.sunsheen.mom.generate.service.DeployRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeployRecordServiceImpl implements DeployRecordService {
    @Resource
    private DeployRecordRepository deployRecordRepository;
    @Override
    public Restful<List<DeployRecordEntity>> queryByDeployPackageId(String deployPackageId) {
        return Restful.okWithData(deployRecordRepository.queryByDeployPackageIdOrderByCreateTimeDesc(deployPackageId));
    }

    @Override
    public DeployRecordEntity findById(String deployRecordId) {
        return deployRecordRepository.findById(deployRecordId).orElse(null);
    }

    @Override
    public void save(DeployRecordEntity deployRecordEntity) {
        deployRecordRepository.save(deployRecordEntity);
    }
}
