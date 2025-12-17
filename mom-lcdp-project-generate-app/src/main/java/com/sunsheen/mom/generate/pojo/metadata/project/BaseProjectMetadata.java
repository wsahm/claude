package com.sunsheen.mom.generate.pojo.metadata.project;

import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class BaseProjectMetadata extends BaseMetadata {
    @Schema(description = "创建项目的任务id，从设计平台创建的项目有该标")
    private String taskId;

    @Schema(description = "项目id，从设计平台创建的项目有该标识，不作为项目的唯一标识")
    private String id;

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

    @Schema(description = "项目所依赖的网关地址,如果此处不单独配置,将会使用系统默认的地址")
    private String gatewayUrl;

    @Schema(description = "项目所依赖的IAM地址,如果此处不单独配置,将会使用网关地址转发")
    private String iamUrl;

    @Schema(description = "项目所依赖的后端地址,如果此处不单独配置,将会使用网关地址转发")
    private String serviceUrl;

    @Schema(description = "项目使用的低代码平台版本")
    private String lowCodePlatformVersion = "0.4";

    @Schema(description = "项目使用的数据源")
    private String dbName;

    @Schema(description = "项目类型")
    private String type = "separate";

    @Schema(description = "所属企业项目集")
    private String enterpriseProjectSetId;
}
