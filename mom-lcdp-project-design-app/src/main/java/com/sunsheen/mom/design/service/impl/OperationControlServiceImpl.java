package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.OperationControlIndicator;
import com.sunsheen.mom.design.pojo.entity.SystemConfirmUseCaseEnterprise;
import com.sunsheen.mom.design.pojo.entity.SystemConfirmUseCaseEnterpriseObject;
import com.sunsheen.mom.design.pojo.entity.SystemInteractiveTimeDiagram;
import com.sunsheen.mom.design.pojo.vo.ViewInterfaceFeatureVo;
import com.sunsheen.mom.design.repository.OperationControlIndicatorRespository;
import com.sunsheen.mom.design.repository.SystemConfirmUseCaseEnterpriseObjectRepository;
import com.sunsheen.mom.design.repository.SystemConfirmUseCaseEnterpriseRepository;
import com.sunsheen.mom.design.repository.SystemInteractiveTimeDiagramRepository;
import com.sunsheen.mom.design.service.OperationControlService;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OperationControlServiceImpl implements OperationControlService {
    @Resource
    OperationControlIndicatorRespository operationControlIndicatorRespository;
    @Resource
    private SystemConfirmUseCaseEnterpriseRepository systemConfirmUseCaseEnterpriseRepository;
    @Resource
    private SystemConfirmUseCaseEnterpriseObjectRepository systemConfirmUseCaseEnterpriseObjectRepository;
    @Resource
    private SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository;
    @Resource
    private DrawioParser drawioParser;

    @Override
    public List<OperationControlIndicator> getIndicatorsInfo(String projectId) {
        List<OperationControlIndicator> byProjectId = operationControlIndicatorRespository.findByProjectId(projectId);
        return byProjectId;
    }

    @Override
    public Restful getViewInterfaceFeatureList(String operationControlViewId) {
        // 结果列表
        List<ViewInterfaceFeatureVo> viewInterfaceFeatureVos = new ArrayList<>();

        List<SystemConfirmUseCaseEnterprise> systemConfirmUseCaseEnterprises = systemConfirmUseCaseEnterpriseRepository.findByOperationControlViewId(Integer.valueOf(operationControlViewId));
        if (systemConfirmUseCaseEnterprises!=null && !systemConfirmUseCaseEnterprises.isEmpty()){
            systemConfirmUseCaseEnterprises.forEach(systemConfirmUseCaseEnterprise -> {
                // 填充name和description
                ViewInterfaceFeatureVo viewInterfaceFeatureVo = new ViewInterfaceFeatureVo();
                viewInterfaceFeatureVo.setId(systemConfirmUseCaseEnterprise.getId());
                viewInterfaceFeatureVo.setName(systemConfirmUseCaseEnterprise.getName());
                viewInterfaceFeatureVo.setDescription(systemConfirmUseCaseEnterprise.getDescription());
                SystemInteractiveTimeDiagram systemInteractiveTimeDiagram = systemInteractiveTimeDiagramRepository.findBySystemUseCaseId(systemConfirmUseCaseEnterprise.getId());
                if (systemInteractiveTimeDiagram != null) {
                    String interactiveDescription = drawioParser.getInteractiveDescriptBySITD(systemInteractiveTimeDiagram.getContent());
                    List<String> relateObjects = drawioParser.getInteractiveEntitysBySITD(systemInteractiveTimeDiagram.getContent());
                    viewInterfaceFeatureVo.setInteractiveDescription(interactiveDescription);
                    viewInterfaceFeatureVo.setMicroServiceName("中台服务-" + viewInterfaceFeatureVo.getName());
                    viewInterfaceFeatureVo.setBackendServiceName("后台服务-" + viewInterfaceFeatureVo.getName());
                    viewInterfaceFeatureVo.setEntityNames(String.join(",", relateObjects));
                }
                viewInterfaceFeatureVos.add(viewInterfaceFeatureVo);
            });
            return Restful.ok("查询成功！", viewInterfaceFeatureVos);
        }
        return Restful.error("未找到数据");
    }
}
