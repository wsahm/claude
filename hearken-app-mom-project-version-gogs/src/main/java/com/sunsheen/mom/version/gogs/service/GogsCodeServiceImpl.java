package com.sunsheen.mom.version.gogs.service;

import org.eclipse.jgit.api.Git;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GogsUtil;

import cn.hutool.core.text.CharSequenceUtil;

@Service
public class GogsCodeServiceImpl implements RepositoryCodeService {
	@Autowired
	private GogsProperties gogs;
	//@Autowired
	//private Git git;
	
    @Override
    public Object pull() {
    	String localPath = gogs.getLocal();
    	String remoteUrl = gogs.getRemote();
    	if (CharSequenceUtil.isEmpty(localPath) || CharSequenceUtil.isEmpty(remoteUrl)) {
    		return null;
    	}	
    	try {
            System.out.println("执行了----gogs---pull");
            //实际应为localpath+用户唯一标识+远程地址或localpath+远程地址+用户唯一标识
            Git git = GogsUtil.getGit(localPath, remoteUrl);
            //Git git = GogsUtil.getGit(localPath, "https://gitee.com/qianbieli/test");
            
			git.pull().call();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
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
