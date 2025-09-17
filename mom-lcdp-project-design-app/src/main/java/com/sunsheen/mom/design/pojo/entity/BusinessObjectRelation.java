package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "business_object_relation")
public class BusinessObjectRelation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "source_business_object_id")
    private Integer sourceBusinessObjectId;

    @Column(name = "target_business_object_id")
    private Integer targetBusinessObjectId;

    @Column(name = "relation_type")
    private String relationType;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSourceBusinessObjectId() {
        return sourceBusinessObjectId;
    }

    public void setSourceBusinessObjectId(Integer sourceBusinessObjectId) {
        this.sourceBusinessObjectId = sourceBusinessObjectId;
    }

    public Integer getTargetBusinessObjectId() {
        return targetBusinessObjectId;
    }

    public void setTargetBusinessObjectId(Integer targetBusinessObjectId) {
        this.targetBusinessObjectId = targetBusinessObjectId;
    }

    public String getRelationType() {
        return relationType;
    }

    public void setRelationType(String relationType) {
        this.relationType = relationType;
    }
}