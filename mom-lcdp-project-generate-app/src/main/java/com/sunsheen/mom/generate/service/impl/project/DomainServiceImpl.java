package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.vo.DomainVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DomainServiceImpl implements DomainService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public DomainServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful create(DomainCreateDto dto) {
        return Restful.builder().msg("域[" + dto.getName() + "]创建成功").build();
    }

    @Override
    public Restful get(String projectName) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File domain = Paths.get(frontWork, frontName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String text = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, Object> map = JSON.parseObject(text, Map.class);

        List<DomainVo> domainVos = new ArrayList<>();
        for (String key : map.keySet()) {
            DomainMetadata domainMetadata = JSON.parseObject(map.get(key).toString(), DomainMetadata.class);
            BaseMetadata.Meta meta = domainMetadata.getMeta();
            DomainVo domainVo = BeanUtil.copyProperties(meta, DomainVo.class);
            if (key.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
                if (!domainVos.contains(domainVo)) {
                    domainVos.add(domainVo);
                }
            } else if (key.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
                String code = domainMetadata.getReference().getBelong();
                DomainVo dv = CollUtil.findOneByField(domainVos, "code", code);
                if (dv == null) {
                    DomainMetadata dm = JSON.parseObject(map.get(code).toString(), DomainMetadata.class);
                    dv = BeanUtil.copyProperties(dm.meta, DomainVo.class);
                    domainVos.add(dv);
                }
                dv.addChild(domainVo);
            }
        }
        return Restful.builder().msg("查询成功").data(domainVos).build();
    }


    public Restful<String> findBelongDomain(String projectName, String code) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File domain = Paths.get(frontWork, frontName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String domainText = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, Object> domainMap = JSON.parseObject(domainText, Map.class);
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        Map<String, OmlMetadata.Reference> reference = omlMetadata.getReference();
        return Restful.<String>builder().data(findBelongDomain(domainMap, reference, code)).build();
    }

    public Restful<String> findBelongSubDomain(String projectName, String code) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);
        OmlMetadata omlMetadata = OmlUtil.readOml(frontWork, frontName);
        return Restful.<String>builder().data(findBelongSubDomain(omlMetadata, code)).build();
    }

    private String findBelongSubDomain(OmlMetadata omlMetadata, String code) {
        if (code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            return code;
        }
        if (null != omlMetadata.getReference().get(code)) {
            String belong = omlMetadata.getReference().get(code).getBelong();
            if (StrUtil.isEmpty(belong)) {
                return belong;
            }
            return findBelongSubDomain(omlMetadata, belong);
        } else {
            return "";
        }

    }


    private String findBelongDomain(Map<String, Object> domainMap, Map<String, OmlMetadata.Reference> reference, String code) {
        if (code.startsWith(Constants.DOMAIN_CODE_PREFIX_YW)) {
            return code;
        }
        if (code.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
            DomainMetadata domainMetadata = JSON.parseObject(domainMap.get(code).toString(), DomainMetadata.class);
            return domainMetadata.getReference().getBelong();
        }
        String belong = reference.get(code).getBelong();
        if (StrUtil.isEmpty(belong)) {
            return belong;
        }
        return findBelongDomain(domainMap, reference, belong);
    }

}
