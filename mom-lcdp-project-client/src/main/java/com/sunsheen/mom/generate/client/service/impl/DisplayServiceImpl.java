package com.sunsheen.mom.generate.client.service.impl;

import com.sunsheen.mom.generate.client.properties.ProjectProperties;
import com.sunsheen.mom.generate.client.service.DisplayService;
import org.springframework.stereotype.Service;

@Service
public class DisplayServiceImpl implements DisplayService {


    private final ProjectProperties projectProperties;

    public DisplayServiceImpl(ProjectProperties projectProperties) {
        this.projectProperties = projectProperties;
    }


    @Override
    public String getRedirectUrl() {
        return projectProperties.getIam().getRedirect();
    }
}
