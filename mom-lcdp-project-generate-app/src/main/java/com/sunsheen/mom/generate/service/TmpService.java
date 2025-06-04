/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @date 2025年5月28日
 */
public interface TmpService {
	/**
	 * @param projectName
	 * @return
	 */
	Restful<?> changeScene(String projectName);

	/**
	 * @param type
	 * @param oldIamUrl
	 * @param newIamUrl
	 * @return
	 */
	Restful<?> copyIamData(String type, String oldIamUrl, String newIamUrl);

	/**
	 * @param projectName
	 * @return
	 */
	Restful<?> changeSceneUnit(String projectName);

    Restful<?> updateData(String projectName);
}
