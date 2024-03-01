package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

//import javax.persistence.Entity;
//import javax.persistence.Id;
//import javax.persistence.Table;

@Data
//@Entity
//@Table(name = "mom_br_ts_role")
public class Role {
//    @Id
    private String id;
    private String code;
    private String text;
    private String type;
    private String memo;
}
