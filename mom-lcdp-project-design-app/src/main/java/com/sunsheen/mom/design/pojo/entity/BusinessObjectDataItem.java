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

    public String getUmlDataItemId() {
        return name + "_" + id;
    }
    public String getUmlDataItemCommentId() {
        return name + "_" + id + "_comment";
    }
}