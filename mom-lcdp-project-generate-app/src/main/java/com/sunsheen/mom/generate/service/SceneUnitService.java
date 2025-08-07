package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.vo.RepeatBaseResourceVo;

import java.io.File;
import java.util.List;

public interface SceneUnitService {

    Restful create(AddDto addDto);

    Restful delete(String projectName, String code);

    Restful save(SceneUnitDto sceneUnitDto);

    Restful get(String projectName, String code);

    Restful getRef(String projectName, String code);

    Restful rename(String projectName, String code, String name);

    Restful<File> zipHpk(String filename, List<String> codes);

	/**
	 * 将选中的场景保存到基础资源库中
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful<?> saveToBaseSource(String projectName, String code);

	/**
	 * @param projectName
	 * @return
	 */
	Restful list(String projectName);

	/**
	 * @param projectName
	 * @param code
	 * @param type
	 * @return
	 */
	Restful findCodeByType(String projectName, String code, String type);

	/**
	 * 获取基础资源库中全部的场景单元
	 * @return
	 */
	Restful<?> listBaseSource();

	/**
	 * 下载场景单元
	 * @param projectName
	 * @param unitId
	 * @param parentCode
	 * @return
	 */
	Restful<RepeatBaseResourceVo> downloadBaseSourceUnit(String projectName, String unitId, String parentCode);

	/**
	 * 获取有自动生成表单页面的场景单元
	 * @param projectName
	 * @return
	 */
    Restful<?> listAutoFormPageUnit(String projectName);
}
