package com.sunsheen.mom.base.source.pojo.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class MomResourceComponentExcelDTO {
    /**
     * 序号
     */
    @ExcelProperty(value = "序号", index = 0)
    private Integer serialNumber;

    /**
     * 构件名称
     */
    @ExcelProperty(value = "构件名称", index = 1)
    private String componentName;

    /**
     * 构件分类
     */
    @ExcelProperty(value = "构件分类", index = 2)
    private String componentCategory;

    /**
     * 专业
     */
    @ExcelProperty(value = "专业", index = 3)
    private String businessDomain;

    /**
     * 功能模块
     */
    @ExcelProperty(value = "功能模块", index = 4)
    private String functionModule;

    /**
     * 结果
     */
    @ExcelProperty(value = "结果", index = 5)
    private String result;

    /**
     * 使用说明
     */
    @ExcelProperty(value = "使用说明", index = 13)
    private String instruction;
}
