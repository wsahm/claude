package com.sunsheen.mom.generate.service;

import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.common.pojo.Restful;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface FileServerService {
	/**
	 * 上传
	 * 
	 * @param file
	 * @return
	 * @throws IOException
	 */
	Map<String, Object> upload(MultipartFile file) throws IOException;

	/**
	 * 获取路径
	 * 
	 * @param fileKey
	 * @return
	 */
	Map<String, Object> getFileByFileKey(String fileKey, String context);

	/**
	 * 默认图标库地址
	 * 
	 * @return
	 */
	Restful<Map<String,Object>> getDefaultFiles(String context);
}
