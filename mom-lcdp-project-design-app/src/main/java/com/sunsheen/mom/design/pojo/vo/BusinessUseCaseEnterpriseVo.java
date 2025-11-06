package com.sunsheen.mom.design.pojo.vo;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import java.util.List;

@Data
public class BusinessUseCaseEnterpriseVo {
    private String id;

    private String name;

    private String description;

    private String exception;

    private Long operationControlViewId;

    private String actors;

    private String area;

    private String actionType;

    private String formula;

    private String itemId;

    private List<String>  objects;
}
