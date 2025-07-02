package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class ProjectReferenceRecordVo {
    /**
     * 资源的信息
     */
    @Schema(title = "资源的信息")
    private Resource resource;
    /**
     * 引用的资源code
     */
    @Schema(title = "引用的资源code")
    private String refResourceCode;
    /**
     * 引用资源的名称
     */
    @Schema(title = "引用资源的名称")
    private String refResourceName;
    /**
     * 引用资源的code路径
     */
    @Schema(title = "引用资源的code路径")
    private String refResourceCodePath;
    /**
     * 引用资源的名称路径
     */
    @Schema(title = "引用资源的名称路径")
    private String refResourceNamePath;
    /**
     * 引用次数
     */
    private Long count = 0L;
    /**
     * 子节点
     */
    @Schema(title = "子节点")
    private List<ProjectReferenceRecordVo> children;
}
