package com.sunsheen.mom.generate.pojo.vo.project.enterprise;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 企业项目集树状结构 VO
 */
@Data
@Schema(description = "企业项目集树状结构展示对象")
public class EnterpriseProjectSetTreeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "项目集ID")
    private String id;

    @Schema(description = "项目集名称")
    private String name;

    @Schema(description = "父级项目集ID")
    private String parent;

    @Schema(description = "子项目集列表")
    private List<EnterpriseProjectSetTreeVo> children;
}