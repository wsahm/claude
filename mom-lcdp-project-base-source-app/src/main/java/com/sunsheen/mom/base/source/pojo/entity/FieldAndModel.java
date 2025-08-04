package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Entity
@Table(name = "field_and_model")
public class FieldAndModel {

    // mrc的模式id
    @Column(name = "model_id", length = 128)
    private String modelId;

    // mrc的领域id
    @Column(name = "field_id", length = 128)
    private String fieldId;

    @Id
    @Column(name = "id", length = 32)
    // 对于MySQL等支持自增的数据库
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_id", length = 32)
    private String dataId;

}
