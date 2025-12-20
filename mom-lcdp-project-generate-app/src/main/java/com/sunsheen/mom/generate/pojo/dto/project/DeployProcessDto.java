package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.Data;

@Data
public class DeployProcessDto {
    /**
     * 部署记录id
     */
    private String deployRecordId;
    /**
     * 项目名
     */
    private String projectName;
    /**
     * 所属阶段 1涉密网mom平台上传部署包，2两网交换平台交换部署包，3两网交换平台上传部署包至工控网部署，4接收部署包，5部署应用
     */
    private Integer stage;
    /**
     * 状态 0未开始，1运行中，2成功，3失败
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;
    /**
     * 节点开始时间
     */
    private Long startTime;
    /**
     * 节点开始备注
     */
    private String startRemark;
    /**
     * 节点完成时间
     */
    private Long finishTime;
    /**
     * 节点完成备注
     */
    private String finishRemark;

    private String ip;
}
