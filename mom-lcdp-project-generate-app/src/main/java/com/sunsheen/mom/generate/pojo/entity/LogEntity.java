package com.sunsheen.mom.generate.pojo.entity;

import jakarta.persistence.*;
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
    @Column(name = "project_name", nullable = false, length = 255)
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
    @Column(name = "operator", nullable = false, length = 32)
    private String operator;
    /**
     * 操作ip
     */
    @Column(name = "ip", nullable = false, length = 32)
    private String ip;
    /**
     * 扩展字段
     */
    @Column(name = "ext", length = 255)
    private String ext;
    /**
     * 请求参数
     */
    @Column(name = "params", columnDefinition = "longtext")
    private String params;
    /**
     * 调用的方法
     */
    @Column(name = "method", nullable = false, length = 255)
    private String method;
    /**
     * 资源类型
     */
    @Column(name = "resource_type", nullable = false, length = 30)
    private String resourceType;
}
