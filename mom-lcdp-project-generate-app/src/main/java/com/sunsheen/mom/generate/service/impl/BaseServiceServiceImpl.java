/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.BaseServiceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.service.BaseServiceService;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.beans.factory.annotation.Qualifier;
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

    private final String rootPath;

    public BaseServiceServiceImpl(@Nullable BaseServiceApi baseServiceApi, @Qualifier(ProjectConstants.ROOT_PATH) String rootPath) {
        this.baseServiceApi = baseServiceApi;
        this.rootPath = rootPath;
    }

    @Override
    public Restful dataIds(String projectName, String prefix) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        BaseProjectMetadata baseProjectMetadata = ProjectUtil.readDotProject(frontWork, frontName);
        String serviceUrl = baseProjectMetadata.getServiceUrl();
        if (!serviceUrl.endsWith("/")) {
            serviceUrl = serviceUrl.concat("/");
        }
        URI uri = URI.create(serviceUrl);
        String data = baseServiceApi.getDataIds(uri).getBody();
        Map<String, Object> map = JSONUtil.toMap(data);
        return Restful.builder().data(map.get("dataIds")).build();
    }

}
