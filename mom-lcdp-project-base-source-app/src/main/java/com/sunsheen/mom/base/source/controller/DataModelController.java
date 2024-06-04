package com.sunsheen.mom.base.source.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.DataModelMain;
import com.sunsheen.mom.base.source.service.impl.DataModelService;

import cn.hutool.core.util.StrUtil;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/data/model")
public class DataModelController {
	private Result result;

	@Autowired
	private DataModelService dataModelService;

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型的接口
	 * @params [condition]
	 */
	@UserLoginToken
	@GetMapping("/type")
	public Result getDataModelType(@RequestParam(required = false, value = "condition") String condition) {
		result = new Result();
		try {
			Map param = new HashMap();
			param.put("condition", condition);
			return result.setOk(dataModelService.getDataModelType(param));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型的接口
	 * @params [condition]
	 */
	@UserLoginToken
	@GetMapping("/list")
	public Result getDataModelList(@RequestParam(required = false, value = "condition") String condition,
			@RequestParam("type") String type, @RequestParam("pageIndex") Integer pageIndex,
			@RequestParam("pageSize") Integer pageSize) {
		result = new Result();
		try {
			Map param = new HashMap();
			param.put("condition", condition);
			param.put("type", type);
			return result.setOk(dataModelService.getDataModelList(param, pageIndex, pageSize));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型拓扑图的接口
	 * @params [dtmdId]
	 */
	@UserLoginToken
	@GetMapping("/topo")
	public Result getDataModelList(@RequestParam(required = true) String dtmdId) {
		result = new Result();
		try {
			return result.setOk(dataModelService.getDataModelTopology(dtmdId));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型概述信息
	 * @params [dtmdId]
	 */
	@UserLoginToken
	@GetMapping("/info")
	public Result getDataModelInfo(@RequestParam(required = true) String dtmdId) {
		result = new Result();
		try {
			return result.setOk(dataModelService.getDataModelInfo(dtmdId));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型的数据源信息
	 * @params [dtmdId]
	 */
	@UserLoginToken
	@GetMapping("/sources")
	public Result getDataModelSources(@RequestParam(required = true) String dtmdId) {
		result = new Result();
		try {
			return result.setOk(dataModelService.getDataModelSources(dtmdId));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型的数据源信息
	 * @params [dtmdId]
	 */
	@UserLoginToken
	@GetMapping("/tables")
	public Result getDataModelTables(@RequestParam(required = true) String dtmdId) {
		result = new Result();
		try {
			return result.setOk(dataModelService.getDataModelTables(dtmdId));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型的数据源信息
	 * @params [dtmdId]
	 */
	@UserLoginToken
	@GetMapping("/files")
	public Result getDataModelFiles(@RequestParam(required = true) String dtmdId) {
		result = new Result();
		try {
			return result.setOk(dataModelService.getDataModelFiles(dtmdId));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 获取数据模型的数据源信息
	 * @params [dtmdId]
	 */
	@UserLoginToken
	@GetMapping("/versions")
	public Result getDataModelVersions(@RequestParam(required = true) String dtmdCode) {
		result = new Result();
		try {
			return result.setOk(dataModelService.getDataModelVersions(dtmdCode));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/10/20
	 *         16:34
	 * @author LQ
	 * @Describe 编辑数据模型的名称或者描述
	 * @params [dataModelMain]
	 */
	@UserLoginToken
	@PatchMapping("/edit")
	public Result editDataModelNameOrDesc(@RequestBody DataModelMain dataModelMain) {
		result = new Result();
		try {
			if (dataModelMain == null) {
				return result.setErr("待修改的对象为空，请检查");
			}
			if (StrUtil.isEmpty(dataModelMain.getDtmdName()) && StrUtil.isEmpty(dataModelMain.getDtmdDesc())) {
				return result.setErr("待修改对象的名称和描述都为空，请检查");
			}
			return result.setOk(dataModelService.editDataModelNameOrDesc(dataModelMain));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getCause());
		}
	}
}
