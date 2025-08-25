package com.sunsheen.mom.generate.pojo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

/**
 * 操作日志记录
 * @author ws
 */
@Data
@Entity
@Table(name = "log")
public class LogEntity {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;
    /**
     * 操作信息
     */
    @Column(name = "msg", nullable = false, length = 255)
    private String msg;
    /**
     * 操作类型
     */
    @Column(name = "type", nullable = false, length = 2)
    private Integer type;
    /**
     * 项目名称
     */
    @Column(name = "project-name", nullable = false, length = 255)
    private String projectName;
    /**
     * 物质编码
     */
    @Column(name = "code", nullable = false, length = 255)
    private String code;
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    private Date createTime;
    /**
     * 操作人id
     */
    @Column(name = "operator_id", nullable = false, length = 32)
    private String operatorId;
    /**
     * 操作ip
     */
    @Column(name = "ip", nullable = false, length = 32)
    private String ip;
    /**
     * 扩展字段
     */
    @Column(name = "ext", nullable = false, length = 255)
    private String ext;
    /**
     * 请求参数
     */
    @Column(name = "params", nullable = false, length = 255)
    private String params;
}
