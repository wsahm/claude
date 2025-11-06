package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "task")
public class Task {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "task_id", length = 64)
    private String taskId;
    @Column(name = "name")
    private String name;
    @Column(name = "description")
    private String description;
    @Column(name = "level", length = 32)
    private String level;
    @Column(name = "start_time")
    private LocalDateTime startTime;
    @Column(name = "end_time")
    private LocalDateTime endTime;
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    @Column(name = "version", length = 128)
    private String version;
    @Column(name = "project_id", length = 64)
    private String projectId;
    @Column(name = "exec_id", length = 64)
    private String execId;
    @Column(name = "exec_name")
    private String execName;
}
