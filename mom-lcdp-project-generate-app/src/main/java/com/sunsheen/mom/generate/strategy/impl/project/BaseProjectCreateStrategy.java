package com.sunsheen.mom.generate.strategy.impl.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.PROJECT_MODE_BASE)
public class BaseProjectCreateStrategy implements CreateProjectStrategy<BaseProjectCreateDto> {

    @Override
    public void createProject(BaseProjectCreateDto baseProjectCreateDto) {


    }
}
