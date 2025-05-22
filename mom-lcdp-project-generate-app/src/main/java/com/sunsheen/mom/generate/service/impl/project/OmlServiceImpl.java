package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.OmlService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OmlServiceImpl implements OmlService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public OmlServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful belong(String projectName, String code) {
        String belong = OmlUtil.findBelong(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName), code);
        return Restful.builder().msg("获取父级物质编码成功").data(belong).build();
    }

    @Override
    public Restful pageAll(String projectName) {
        Map<ViewDto, List<ViewDto>> result = new HashMap<>();
        OmlMetadata omlMetadata = OmlUtil.readOml(PathFactory.getProjectWorkPath(rootPath, projectName), StringFactory.getProjectFrontName(projectName));
        Map<String, OmlMetadata.Reference> reference = omlMetadata.getReference();
        for (String key : reference.keySet()) {
            if (key.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
                OmlMetadata.Reference ref = reference.get(key);
                ViewDto viewDto = new ViewDto(ref.getCode(), ref.getName());
                ViewDto scene = getTopScene(omlMetadata, ref.getCode());
                result.computeIfAbsent(scene, k -> new ArrayList<>());
                result.get(scene).add(viewDto);
            }
        }
        return Restful.builder().msg("查询成功").data(result).build();
    }

    private ViewDto getTopScene(OmlMetadata omlMetadata, String code) {
        Map<String, OmlMetadata.Reference> reference = omlMetadata.getReference();
        OmlMetadata.Reference ref = reference.get(code);
        String belong = ref.getBelong();
        if (belong.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY) || belong.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
            return new ViewDto(ref.getCode(), ref.getName());
        } else {
            return getTopScene(omlMetadata, belong);
        }
    }

}
