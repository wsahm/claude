/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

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

	/**
	 * 将现在的服务装配中的所有文件都提到component下
	 * @param projectName
	 * @return
	 */
    Restful<?> updateSaDir(String projectName);

	/**
	 * 初始化页面模式
	 * @param projectName
	 * @return
	 */
    Restful<?> initPageMode(String projectName);

	/**
	 * 添加所有项目权限
	 * @return
	 */
    Restful<?> addAllProjectPermission();

    /**
     * 初始化页面权限
     * @param projectName
     * @return
     */
    Restful<?> initPageAuth(String projectName);

    /**
     * 初始化项目按钮权限
     * @return
     */
    Restful<?> initProjectBtnAuth();

    /**
     * 解决由于页面逻辑流meta属性被删除的问题
     * @return
     */
    Restful<?> settle(String projectName);

    /**
     * 通过场景单元目录名设置场景单元编码
     * @param projectName
     * @return
     */
    Restful<?> setCodeBySceneUnitDirName(String projectName);

    /**
     * 初始化场景在oml中的业务域
     * @param projectName
     * @return
     */
    Restful<?> initSceneDomain(String projectName);

    /**
     * 修改场景单元下的资源名称为场景单元-资源名称
     * @param projectName
     * @return
     */
    Restful<?> updateUnitResourceName(String projectName);

    /**
     * 导出全部项目中重复调用过的接口
     * @return
     */
    Restful<File> exportRepeatApi();

    /**
     * 为项目中全部逻辑流调用的组件加上SA，如果已经有的跳过
     * @param projectName
     * @return
     */
    Restful<?> addSaToLogicFlow(String projectName);

    /**
     * 根据excel文档中的数据增加构件使用
     * @param file
     * @return
     */
    Restful<?> addComponentUse(@RequestBody MultipartFile file) throws Exception;

    /**
     * 导出工程的代码行数详细信息
     * @param projectName
     * @return
     */
    Restful<File> exportProjectCodeLine(String projectName);

	/**
	 * 重命名页面逻辑流（场景单元名-页面名-页面逻辑流）
	 * @param projectName
	 * @return
	 */
	Restful<?> renamePageLogicFlow(String projectName);

	/**
	 * 重命名页面（场景单元名-页面名）
	 * @param projectName
	 * @return
	 */
	Restful<?> renamePage(String projectName);

    /**
     * 初始化项目按钮权限
     * @param projectName
     * @return
     */
    Restful<?> initProjectBtnAuth(String projectName);

    /**
     * 获取指定项目的oml
     * @param projects
     * @return
     */
    Restful<Map<String, OmlMetadata>> getOml(List<String> projects);
}
