package com.sunsheen.mom.base.source.pojo.entity;

import java.util.List;

import lombok.Data;

/**
 * @author LQ
 */
@Data
public class TreeData {
    private String id;
    private String pid;
    private String ptype;
    private String pname;
    private String preId;
    private String code;
    private String cplx;
    private String name;
    private String desc;
    private String storePath;
    private String version;
    private String type;
    private String stype;
    private Integer sequence;
    private Integer count;
    
    private List<TreeData> children;

}



