package com.sunsheen.mom.generate.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author wutengda
 * @Date 2023年8月18日
 * @Type ProjectDto
 */
@Data
@AllArgsConstructor
public class ProjectListDto {

    public static String ORDER_PROJECT_NAME_VALUE = "projectName";
    public static String ORDER_PROJECT_UPDATE_TIME_VALUE = "projectUpdateTime";
    //正序
    public static String SORT_ASC_VALUE = "asc";
    //倒序
    public static String SORT_DESC_VALUE = "desc";

    //项目名称
    private String projectName;

    //排序字段
    private String order;

    //正排,倒排
    private String sort;

    //当前页
    private int page;

    //页大小
    private int limit;


}
