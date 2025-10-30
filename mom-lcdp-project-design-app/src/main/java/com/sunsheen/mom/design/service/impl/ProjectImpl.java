package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.service.ProjectService;
import org.springframework.stereotype.Service;

@Service
public class ProjectImpl implements ProjectService {
    @Override
    public boolean clearProject(String projectId) {
        return true;
    }
}
