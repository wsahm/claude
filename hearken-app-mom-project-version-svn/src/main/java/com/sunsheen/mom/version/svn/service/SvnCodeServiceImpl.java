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

	@Override
	public Object pull(String account, String password, String repositoryUrl) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object push() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object push(String account, String password, String repositoryUrl) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object commit() {
		// TODO Auto-generated method stub
		return null;
	}
}
