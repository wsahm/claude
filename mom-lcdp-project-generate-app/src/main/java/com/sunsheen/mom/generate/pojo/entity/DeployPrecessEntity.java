package com.sunsheen.mom.generate.pojo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 部署流程
 */
@Data
@Entity
@Table(name = "mom_deploy_precess")
public class DeployPrecessEntity {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;
    /**
     * 部署记录id
     */
    @Column(name = "deploy_record_id", nullable = false, length = 32)
    private String deployRecordId;
    /**
     * 名称
     */
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    /**
     * 第几阶段，1涉密网mom平台上传部署包，2两网交换平台交换部署包，3两网交换平台上传部署包至工控网部署，4接收部署包，5部署应用
     */
    @Column(name = "stage", nullable = false)
    private Integer stage;
    /**
     * 备注
     */
    @Column(name = "remark", length = 255)
    private String remark;
    /**
     * 状态，0未开始，1运行中，2成功，3失败
     */
    @Column(name = "status")
    private Integer status;
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    private Long createTime;
    /**
     * 节点启动时间
     */
    @Column(name = "start_time")
    private Long startTime;
    /**
     * 节点启动备注
     */
    @Column(name = "start_remark", length = 255)
    private String startRemark;
    /**
     * 节点完成时间
     */
    @Column(name = "finish_time")
    private Long finishTime;
    /**
     * 节点完成备注
     */
    @Column(name = "finish_remark", columnDefinition = "text")
    private String finishRemark;
    /**
     * 节点ip
     */
    @Column(name = "ip", length = 255)
    private String ip;
}
