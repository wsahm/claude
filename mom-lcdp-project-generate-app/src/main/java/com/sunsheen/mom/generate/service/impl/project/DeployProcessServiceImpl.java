package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.cloudbeaver.Result;
import com.sunsheen.mom.generate.pojo.dto.project.DeployProcessDto;
import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import com.sunsheen.mom.generate.repository.DeployPrecessRepository;
import com.sunsheen.mom.generate.service.DeployProcessService;
import com.sunsheen.mom.generate.service.DeployRecordService;
import com.sunsheen.mom.generate.utils.IpUtil;
import dm.jdbc.util.StringUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class DeployProcessServiceImpl implements DeployProcessService {
    @Resource
    private DeployPrecessRepository deployPrecessRepository;
    @Resource
    private DeployRecordService deployRecordService;
    @Resource
    private HttpServletRequest request;
    @Override
    @Transactional
    public Restful<String> save(DeployProcessDto deployProcessDto) {
        DeployRecordEntity deployRecordEntity = deployRecordService.findById(deployProcessDto.getDeployRecordId());
        if (Objects.isNull(deployRecordEntity)) {
            return Restful.error("部署记录不存在");
        }
        if (!deployRecordEntity.getStatus().equals(1)) {
            return Restful.error("部署已结束");
        }
        // 查询该阶段数据
        DeployPrecessEntity precess = deployPrecessRepository.findByDeployRecordIdAndStage(deployProcessDto.getDeployRecordId(), deployProcessDto.getStage());
        if (Objects.isNull(precess)) {
            return Restful.error("该阶段数据不存在");
        }
        // 更新数据
        precess.setRemark(deployProcessDto.getRemark());
        precess.setStatus(deployProcessDto.getStatus());
        if (Objects.nonNull(deployProcessDto.getStartTime())) {
            precess.setStartTime(deployProcessDto.getStartTime());
        }
        if (Objects.nonNull(deployProcessDto.getFinishTime())) {
            precess.setFinishTime(deployProcessDto.getFinishTime());
        }
        if (StrUtil.isNotBlank(deployProcessDto.getStartRemark())) {
            precess.setStartRemark(deployProcessDto.getStartRemark());
        }
        if (StrUtil.isNotBlank(deployProcessDto.getFinishRemark())) {
            precess.setFinishRemark(deployProcessDto.getFinishRemark());
        }
        if (StrUtil.isNotBlank(deployProcessDto.getIp())) {
            precess.setIp(deployProcessDto.getIp());
        }
        deployPrecessRepository.save(precess);
        // 如果节点状态为失败则整个部署记录记录为失败
        if (deployProcessDto.getStatus().equals(3)) {
            deployRecordEntity.setStatus(3);
            deployRecordService.save(deployRecordEntity);
        }
        // 如果是最后一个节点并且状态为成功则更新部署记录状态为成功
        if (deployProcessDto.getStage().equals(5) && deployProcessDto.getStatus().equals(2)) {
            deployRecordEntity.setStatus(2);
            deployRecordService.save(deployRecordEntity);
        }
        return Restful.ok("保存成功");
    }

    @Override
    public Restful<List<DeployPrecessEntity>> queryByDeployRecordId(String deployRecordId) {
        List<DeployPrecessEntity> deployRecordEntities = deployPrecessRepository.findAllByDeployRecordIdOrderByStageAsc(deployRecordId);
        return Restful.okWithData(deployRecordEntities);
    }

    @Override
    public void save(DeployPrecessEntity precess) {
        deployPrecessRepository.save(precess);
    }

    @Override
    public void save(List<DeployPrecessEntity> list) {
        deployPrecessRepository.saveAll(list);
    }
}
