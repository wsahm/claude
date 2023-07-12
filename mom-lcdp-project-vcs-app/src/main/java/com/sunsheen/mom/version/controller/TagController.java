/**
 * 
 */
package com.sunsheen.mom.version.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.service.TagService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type TagController
 */
@Tag(name = "版本发布")
@RestController
@RequestMapping("tag")
public class TagController {
	@Autowired
	private TagService tagService;

	@Operation(summary = "版本发布")
	@PostMapping("create")
	public Restful createRelease(String account, String repository, String tagName, String commitId,
			String tagMessage) {
		return tagService.createRelease(account, repository, tagName, commitId, tagMessage);
	}

	@Operation(summary = "版本列表")
	@PostMapping("all")
	public Restful getReleaseList(String account, String repository, String tagName) {
		return tagService.getReleaseList(account, repository, tagName);
	}

	@Operation(summary = "版本删除")
	@PostMapping("delete")
	public Restful deleteRelease(String account, String repository, String tagName) {
		return tagService.deleteRelease(account, repository, tagName);
	}

	@Operation(summary = "增强包导出")
	@PostMapping("export")
	public Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit,
			String newCommit) {
		return tagService.exportIncrementalPackage(account, repository, name, oldCommit, newCommit);
	}
}
