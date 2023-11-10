package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.vo.DomainVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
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
        File domain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH).toFile();
        String text = FileUtil.readString(domain, CharsetUtil.CHARSET_UTF_8);
        Map<String, DomainMetadata> map = JSON.parseObject(text, Map.class);
        List<DomainVo> domainVos = new ArrayList<>();
        for (String key : map.keySet()) {
            BaseMetadata.Meta meta = map.get(key).getMeta();
            DomainVo domainVo = BeanUtil.copyProperties(meta, DomainVo.class);
            if (key.startsWith(ProjectConstants.DOMAIN_CODE_PREFIX_YW)) {
                if (!domainVos.contains(domainVo)) {
                    domainVos.add(domainVo);
                }
            } else if (key.startsWith(ProjectConstants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
                String code = map.get(key).getReference().getBelong();
                DomainVo dv = CollUtil.findOneByField(domainVos, "code", code);
                if (dv == null) {
                    dv = BeanUtil.copyProperties(map.get(code).getMeta(), DomainVo.class);
                    domainVos.add(dv);
                }
                dv.addChild(domainVo);
            }
        }
        return Restful.builder().msg("查询成功").data(domainVos).build();
    }


}
