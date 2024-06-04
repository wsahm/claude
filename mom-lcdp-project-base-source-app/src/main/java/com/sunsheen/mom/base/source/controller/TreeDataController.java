package com.sunsheen.mom.base.source.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.impl.TreeDataService;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/tree/from")
public class TreeDataController {
	@Autowired
	private TreeDataService dataService;

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/21
	 *         14:36
	 * @author LQ
	 * @Describe 获取域和场景所有的树层级节点
	 * @params [name]
	 */
	@GetMapping(value = "/domn")
	public Result getDomainSceneTree(@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "onlyDomain", required = false) String onlyDomain,
			@RequestParam(value = "domainType", required = false) String domainType,
			@RequestParam(value = "fromScene", required = false) String fromScene) {
		Result result = new Result();
		try {
			return result.setOk(dataService.getDomainSceneTreeData(condition, onlyDomain, domainType, fromScene));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getMessage());
		}
	}

}
