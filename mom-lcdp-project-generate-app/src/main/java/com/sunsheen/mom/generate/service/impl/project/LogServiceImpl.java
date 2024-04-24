/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.LogService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
@Service
public class LogServiceImpl implements LogService {

	private final String rootPath;

	public LogServiceImpl(GlobalProperties globalProperties) {
		rootPath = globalProperties.getProject().getRootPath();
	}

	@Override
	public Restful list(String projectName, Integer pageNum, Integer pageSize) {
		File file = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_LOG).toFile();
		List<String> data = FileUtil.readUtf8Lines(file);
		CollUtil.reverse(data);
		if (pageNum == null && pageSize == null) {
			return Restful.builder().data(data).build();
		}
		pageNum = Math.max((pageNum - 1), 0);
		List<String> result = CollUtil.page(pageNum, pageSize, data);
		return Restful.builder().data(result).build();
	}

}
