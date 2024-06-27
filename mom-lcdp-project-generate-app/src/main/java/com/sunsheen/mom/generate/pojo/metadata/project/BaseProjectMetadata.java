package com.sunsheen.mom.generate.pojo.metadata.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class BaseProjectMetadata extends BaseMetadata {

    @Schema(description = "图标存放的文件地址")
    private String icon;

    @Schema(description = "领域")
    private String domain;

    @Schema(description = "关联用户信息")
    private String creator;

    @Schema(description = "创建时间-时间戳")
    private Long createTime;

    @Schema(description = "更新时间-时间戳")
    private Long updateTime;

    @Schema(description = "所属父工程")
    private String parent;

    @Schema(description = "绑定的项目地址")
    private String url;

}
