package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {

    private final RepositoryCodeService repositoryCodeService;

    private final GlobalProperties globalProperties;

    public VcsCodeServiceImpl(RepositoryCodeService repositoryCodeService,
                              GlobalProperties globalProperties) {
        this.repositoryCodeService = repositoryCodeService;
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful push(String projectName, String commiitMsg) {
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        return repositoryCodeService.push(projectPath, projectName, commiitMsg);
    }

}
