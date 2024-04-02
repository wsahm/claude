package com.sunsheen.mom.base.source.service;

import java.io.File;
import java.util.List;
import java.util.Map;

import com.sunsheen.mom.base.source.pojo.entity.TreeData;

public interface DownLoadService {

	String getNameByTypeAndId(String libId, String libType) throws Exception;
	
	List<TreeData> getTreeDataByTypeAndId(String libId, String libType);
	
	List<TreeData> getUnitTreeDataBySceneId(String sceneId) throws Exception;
	
	File getZipFilesFis(List<TreeData> treeDatas, Map<String, Object> millsToCodeMap, File file);
	
	boolean downLoadCnt(String libId, String libType);
	
}
