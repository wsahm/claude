package com.sunsheen.mom.version.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.service.CodeService;
import org.springframework.stereotype.Service;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CodeServiceImpl
 */
@Service
public class CodeServiceImpl implements CodeService {

    private final RepositoryCodeService repositoryCodeService;

    public CodeServiceImpl(RepositoryCodeService repositoryCodeService) {
        this.repositoryCodeService = repositoryCodeService;
    }

    @Override
    public Restful pull(String account, String repository) {
        return repositoryCodeService.pull(account, repository);
    }

	@Override
	public Restful push(String account, String repository, String commitMsg) {
		return repositoryCodeService.push(account, repository, commitMsg);
	}
}
