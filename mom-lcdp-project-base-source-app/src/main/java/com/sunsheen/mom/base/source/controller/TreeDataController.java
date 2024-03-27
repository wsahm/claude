package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.annotation.PassToken;
import com.sunsheen.mom.base.source.service.TreeDataService;
import com.sunsheen.mom.base.source.utils.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/tree/from")
public class TreeDataController {
	@Autowired
	private TreeDataService dataService;
	private Result result;

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/21
	 *         14:36
	 * @author LQ
	 * @Describe 获取域和场景所有的树层级节点
	 * @params [name]
	 */
	@PassToken
	@GetMapping(value = "/domn")
	public Result getDomainSceneTree(@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "onlyDomain", required = false) String onlyDomain,
			@RequestParam(value = "domainType", required = false) String domainType,
			@RequestParam(value = "fromScene", required = false) String fromScene, HttpServletResponse response) {
		response.setCharacterEncoding("utf-8");
		result = new Result();
		try {
			return result.setOk(dataService.getDomainSceneTreeData(condition, onlyDomain, domainType, fromScene));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getMessage());
		}
	}

}
