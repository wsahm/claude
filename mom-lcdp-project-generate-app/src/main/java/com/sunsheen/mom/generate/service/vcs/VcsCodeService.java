package com.sunsheen.mom.generate.service.vcs;

import com.sunsheen.mom.common.pojo.Restful;

public interface VcsCodeService {

    Restful push(String projectName, String commitMsg, String token);

}
