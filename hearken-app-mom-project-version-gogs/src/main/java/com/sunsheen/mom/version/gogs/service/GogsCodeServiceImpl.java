package com.sunsheen.mom.version.gogs.service;

import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import org.springframework.stereotype.Service;

@Service
public class GogsCodeServiceImpl implements RepositoryCodeService {
    @Override
    public Object pull() {
        System.out.println("执行了----gogs---pull");
        return null;
    }
}
