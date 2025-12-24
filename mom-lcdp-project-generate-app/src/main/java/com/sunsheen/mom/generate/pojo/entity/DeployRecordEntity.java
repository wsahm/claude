package com.sunsheen.mom.generate.pojo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * 部署记录
 */
@Data
@Entity
@Table(name = "mom_deploy_record")
public class DeployRecordEntity {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;
    /**
     * 部署包id
     */
    @Column(name = "deploy_package_id", nullable = false, length = 32)
    private String deployPackageId;
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    private Long createTime;
    /**
     * 状态，1运行中，2成功，3失败
     */
    @Column(name = "status")
    private Integer status;
    /**
     * 备注
     */
    @Column(name = "remark", length = 255)
    private String remark;
    /**
     * 类型，1平台部署，2工控网部署
     */
    @Column(name = "type")
    private Integer type;
    /**
     * 项目名称
     */
    @Column(name = "project_name", length = 255)
    private String projectName;
}
