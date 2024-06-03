package com.sunsheen.mom.base.source.controller.todo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.enums.ResMgrStatus;
import com.sunsheen.mom.base.source.service.AnalysisResService;
import com.sunsheen.mom.base.source.service.ConflictService;
import com.sunsheen.mom.base.source.service.ToDoListService;

import cn.hutool.core.collection.CollUtil;
import lombok.SneakyThrows;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/conf/")
public class ConflictController {
	private Result result;

	@Autowired
	private ConflictService conflictService;

	@Autowired
	private AnalysisResService analysisResService;

	@Autowired
	private ToDoListService toDoListService;

	/**
	 * 根据临时库ID获取冲突信息列表
	 *
	 * @param conflict
	 * @return
	 */
	@RequestMapping(value = "/list", method = RequestMethod.POST)
	@SneakyThrows(Exception.class)
	public Result getConflictList(@RequestBody Conflict conflict) {
		result = new Result();
		try {
			return result.setOk(conflictService.getConflictsList(conflict));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getMessage());
		}
	}

	/**
	 * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/28
	 *         14:22
	 * @author LQ
	 * @Describe 确认入库接口（解析并同步入库）
	 * @params [conflicts]
	 */
	@RequestMapping(value = "/inlib", method = RequestMethod.POST)
	@SneakyThrows(Exception.class)
	@Transactional(rollbackFor = Exception.class)
	public Result getConflictList(@RequestBody List<Conflict> conflicts, @RequestParam("templibId") String templibId) {
		result = new Result();
		try {
			List<String> ids = new ArrayList<>();
			conflicts.forEach(conflict -> {
				ids.add(conflict.getId());
			});
			if (CollUtil.isEmpty(conflicts)) {
				return result.setErr("冲突信息为空");
			}
			// 解析上传的临时文件并读取信息，根据处理方式入正式库
			analysisResService.inputLibByTempFileId(conflicts, templibId);
			// 更新冲突信息
			conflictService.inputLibByConflicts(conflicts);
			// 更新待办事项列表中的状态
			return result.setOk(
					toDoListService.setStatusById(ResMgrStatus.PASSED.toString(), conflicts.get(0).getTemplibId()));
		} catch (Exception e) {
			e.printStackTrace();
			return result.setErr(e.getMessage());
		}
	}

}
