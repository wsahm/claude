package com.sunsheen.mom.version.svn.service;

import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import org.springframework.stereotype.Service;

@Service
public class SvnCodeServiceImpl implements RepositoryCodeService {
    @Override
    public Object pull() {
        System.out.println("执行了----svn---pull");
        return null;
    }
}
