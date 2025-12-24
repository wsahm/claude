/**
 * 
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;

import java.io.File;
import java.net.UnknownHostException;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsTagService
 */
public interface VcsTagService {

	/**
     * @param token
     * @param refreshToken
     * @param type
     * @return
     */
	Restful getManagerNodes(String token, String refreshToken, Integer type);

	/**
	 * @param managerNodeCreateDto
	 * @param token
	 * @param refreshToken
	 * @return
	 */
	Restful addManagerNode(ManagerNodeCreateDto managerNodeCreateDto, String token, String refreshToken);
	
	/**
     * 获取部署包列表
     *
     * @param projectName
     * @param type
     * @return
     */
	Restful getDeployPackage(String projectName, Integer type);

	/**
     * 删除部署包
     *
     * @param appId
     * @param repositoryName
     * @return
     */
	Restful deleteDeployPackage(String appId, String repositoryName);

	/**
     * @param appId
     * @param id
     * @param fileName
     * @param type
     * @return
     */
	Restful deploy(String appId, String id, String fileName, Integer type);

    /**
     * 下载部署包
     *
     * @param projectName
     * @param appId
     * @param type
     * @return
     */
    Restful<File> download(String projectName, String appId, Integer type);

    /**
     * 部署至工控网
     * @param appId
     * @param projectName
     * @param type
     * @return
     */
    Restful deployIndustrial(String appId, String projectName, Integer type) throws UnknownHostException;
}
