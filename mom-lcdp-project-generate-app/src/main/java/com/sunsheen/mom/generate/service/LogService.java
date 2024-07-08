/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

import java.io.File;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
public interface LogService {

    Restful list(String projectName, int pageNum, int pageSize);

    Restful systemLog();

    Restful readLog(String fileName, Integer pageNum, Integer pageSize);

    Restful<File> download(String fileName);
}
