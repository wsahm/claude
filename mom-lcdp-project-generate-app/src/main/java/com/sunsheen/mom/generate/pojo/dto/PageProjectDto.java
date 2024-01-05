package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wutengda
 * @Date 2023年8月18日
 * @Type ProjectDto
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageProjectDto extends BaseLimitDto {

    public static String ORDER_PROJECT_NAME_VALUE = "projectName";
    public static String ORDER_PROJECT_UPDATE_TIME_VALUE = "projectUpdateTime";

    //正序
    public static String SORT_ASC_VALUE = "asc";
    //倒序
    public static String SORT_DESC_VALUE = "desc";

    @Schema(description = "项目名称")
    private String projectName;

//    @Schema(description = "排序字段", allowableValues = {"projectName", "projectUpdateTime"})
//    private String order;
//
//    @Schema(description = "正序还是倒序", allowableValues = {"asc", "desc"})
//    private String sort;
//
//    @Schema(description = "当前页")
//    private int page;
//
//    @Schema(description = "页大小")
//    private int limit;


}
