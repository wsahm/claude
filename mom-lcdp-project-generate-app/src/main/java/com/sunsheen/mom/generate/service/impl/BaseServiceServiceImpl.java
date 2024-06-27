/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.BaseServiceApi;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.service.BaseServiceService;
import com.sunsheen.mom.generate.service.ProjectService;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2024年4月23日
 */
@Service
public class BaseServiceServiceImpl implements BaseServiceService {
    private final BaseServiceApi baseServiceApi;

    private final ProjectService projectService;

    public BaseServiceServiceImpl(@Nullable BaseServiceApi baseServiceApi,
                                  ProjectService projectService) {
        this.baseServiceApi = baseServiceApi;
        this.projectService = projectService;
    }

    @Override
    public Restful dataIds(String projectName, String prefix) {
        Restful<WebConfigDto> webRestful = projectService.web(projectName);
        if (!webRestful.isSuccess()) {
            return webRestful;
        }
        WebConfigDto webConfigDto = webRestful.getData();
        String serviceUrl = webConfigDto.getServiceUrl();
        if (!serviceUrl.endsWith("/")) {
            serviceUrl = serviceUrl.concat("/");
        }
        URI uri = URI.create(serviceUrl);
        String data = baseServiceApi.getDataIds(uri).getBody();
        Map<String, Object> map = com.sunsheen.jfids.das.spring.common.utils.JSONUtil.toMap(data);
        return Restful.builder().data(map.get("dataIds")).build();
    }

}
