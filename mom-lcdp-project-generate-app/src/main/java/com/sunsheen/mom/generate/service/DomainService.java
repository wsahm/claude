package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 域服务接口
 */
public interface DomainService {
    Restful create(DomainCreateDto dto);

    Restful<List<ViewDto>> get(String projectName);

    Restful<String> findBelongDomain(String projectName, String code);

    Restful<String> findBelongSubDomain(String projectName, String code);

    Restful tree(String projectName) throws IOException;

    Restful<List<ViewDto>> list(String projectName);

    List<String> getProjectSceneSubDomainParentDomain(String projectName, Map<String, OmlMetadata.Reference> referenceMap);
}
