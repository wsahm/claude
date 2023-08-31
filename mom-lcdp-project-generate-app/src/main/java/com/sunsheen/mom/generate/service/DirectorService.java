package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectDirectorDto;

public interface DirectorService {

    Restful add(ProjectDirectorDto projectDirectorDto);

    Restful delete(ProjectDirectorDto projectDirectorDto);

    Restful update(ProjectDirectorDto projectDirectorDto);
}
