package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "pre_outcome_data")
@AllArgsConstructor
@NoArgsConstructor
public class PreOutcomeData {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "task_id")
    private String taskId;

    @Column(name = "project_id")
    private String projectId;
}
