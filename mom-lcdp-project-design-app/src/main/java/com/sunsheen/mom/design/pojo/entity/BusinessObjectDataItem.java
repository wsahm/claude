package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "business_object_data_item")
@Data
public class BusinessObjectDataItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "business_object_id")
    private Integer businessObjectId;

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private String type;

    @Column(name = "business_rules")
    private String businessRules;

    @Column(name = "data_sources")
    private String dataSources;

    @Column(name = "remark")
    private String remark;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    // public void setId(Integer id) {
    //     this.id = id;
    // }

    // public Integer getBusinessObjectId() {
    //     return businessObjectId;
    // }

    // public void setBusinessObjectId(Integer businessObjectId) {
    //     this.businessObjectId = businessObjectId;
    // }

    public String getName() {
        return name;
    }

    // public void setName(String name) {
    //     this.name = name;
    // }

    public String getType() {
        return type;
    }

    // public void setType(String type) {
    //     this.type = type;
    // }

    public String getBusinessRules() {
        return businessRules;
    }

    // public void setBusinessRules(String businessRules) {
    //     this.businessRules = businessRules;
    // }

    // public String getDataSources() {
    //     return dataSources;
    // }

    // public void setDataSources(String dataSources) {
    //     this.dataSources = dataSources;
    // }

    // public String getRemark() {
    //     return remark;
    // }

    // public void setRemark(String remark) {
    //     this.remark = remark;
    // }

    public String getUmlDataItemId() {
        return name + "_" + id;
    }
    public String getUmlDataItemCommentId() {
        return name + "_" + id + "_comment";
    }
}