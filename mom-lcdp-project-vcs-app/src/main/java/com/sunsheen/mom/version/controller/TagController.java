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
    public Restful createRelease(String projectPath, String repositoryName, String tagName, String commitId,
                                 String tagMessage) {
        return tagService.createRelease(projectPath, repositoryName, tagName, commitId, tagMessage);
    }

    @Operation(summary = "版本删除")
    @PostMapping("delete")
    public Restful deleteRelease(String projectPath, String repositoryName, String tagName) {
        return tagService.deleteRelease(projectPath, repositoryName, tagName);
    }

    @Operation(summary = "版本列表")
    @PostMapping("all")
    public Restful getReleaseList(String projectPath, String repositoryName) {
        return tagService.getReleaseList(projectPath, repositoryName);
    }
}
