package com.sunsheen.mom.system.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionsDto {

    private String id;

    /**
     * 页面编码
     */
    private String code;
    /**
     * 页面名字
     */
    private String name;


    private IamTypeDto type;

    private String description;

    /**
     * 页面地址
     */
    private String href;

    /**
     * 图标
     */
    private String ext;

    /**
     * 顺序，以此排序
     */
    private int sequence;

    private PermissionsDto parent;

    private List<PermissionsDto> children;

    // 附加参数
    private String attachmentsValue;

}
