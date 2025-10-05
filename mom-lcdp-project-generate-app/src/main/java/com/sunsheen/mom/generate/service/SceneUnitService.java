package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.pojo.dto.project.DownloadUnitDto;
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
     *
     * @param projectName
     * @param code
     * @param mainBizDomain
     * @return
     */
	Restful<?> saveToBaseSource(String projectName, String code, String mainBizDomain);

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
	 * @param dto
	 * @return
	 */
	Restful<RepeatBaseResourceVo> downloadBaseSourceUnit(DownloadUnitDto dto);

	/**
	 * 获取有自动生成表单页面的场景单元
	 * @param projectName
	 * @return
	 */
    Restful<?> listAutoFormPageUnit(String projectName);

    /**
     * 将选中的场景单元分为四个重构候选模板场景单元上传至基础资源库
     * @param projectName
     * @param code
     * @return
     */
    Restful<?> splitToBaseSource(String projectName, String code);

    /**
     * 复制场景单元
     * @param copyDto
     * @return
     */
    Restful<?> copy(CopyResourceDto copyDto);

    /**
     * 上传重构候选模板
     * @param projectName
     * @param code
     * @param mainBizDomain
     * @return
     */
    Restful<?> uploadReconTemplate(String projectName, String code, String mainBizDomain);

    /**
     * 设置场景单元所属父级
     * @param projectName
     * @param code
     * @param parentCode
     * @return
     */
    Restful<?> setParent(String projectName, String code, String parentCode);
}
