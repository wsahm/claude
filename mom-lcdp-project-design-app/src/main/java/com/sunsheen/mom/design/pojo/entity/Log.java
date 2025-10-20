package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sys_log")
public class Log {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    // 模块标题
    @Column(name = "title", length = 50)
    private String title;
    // 日志内容
    @Column(name="content")
    private String content;
    // 请求方法
    @Column(name="method", length = 100)
    private String method;
    // 请求方式
    @Column(name="request_method", length = 10)
    private String requestMethod;
    // 请求URL
    @Column(name = "request_url")
    private String requestlUrl;
    // 请求参数
    @Column(name = "request_param", length = 2000)
    private String requestParam;
    // 返回结果
    @Column(name = "response_result", length = 2000)
    private String responseResult;
    // 操作用户
    @Column(name = "oper_name", length = 50)
    private String operName;
    // ip地址
    @Column(name = "ip", length = 128)
    private String ip;
    // ip归属地
    @Column(name = "ip_location")
    private String ipLocation;
    // 操作状态
    @Column(name = "status")
    private Integer status;
    @Column(name = "error_msg", length = 2000)
    private String errorMsg;
    // 操作时间
    @Column(name = "oper_time")
    private LocalDateTime operTime;
    // 执行耗时
    @Column(name = "take_time")
    private String takeTime;
    // 联合id
    @Column(name="union_id", length = 64)
    private String unionId;
}
