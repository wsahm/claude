package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {

    private final RepositoryCodeService repositoryCodeService;

    private final DevopsService devopsService;

    private final GlobalProperties globalProperties;

    public VcsCodeServiceImpl(RepositoryCodeService repositoryCodeService,
                              GlobalProperties globalProperties,
                              DevopsService devopsService) {
        this.repositoryCodeService = repositoryCodeService;
        this.globalProperties = globalProperties;
        this.devopsService = devopsService;
    }

    @Override
    public Restful push(String projectName, String commiitMsg) {
        Restful r1 = devopsService.devopsState(projectName);
        if (r1.getCode() == Restful.CODE_ERROR) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("上一次发布还未完成").build();
        }
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        Restful restful = repositoryCodeService.push(projectPath, projectName, commiitMsg);
        if (restful.getCode() == Restful.CODE_OK) {
            return devopsService.addSignal(projectName);
        }
        return restful;
    }

}
