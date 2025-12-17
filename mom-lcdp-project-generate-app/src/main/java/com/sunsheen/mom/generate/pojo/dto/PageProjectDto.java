package com.sunsheen.mom.generate.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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

    @Schema(description = "父工程")
    private List<String> parent;

    /**
     * 未来或许会改为团队
     */
    @Schema(description = "项目创建者")
    private String creator;

    /**
     * description:表示只读取工程基础信息
     * structure:表示读取工程信息后,也要读取出来其内部结构信息,并组装成一个树
     */
    @Schema(description = "视图类型,description或structure")
    private String view;

    /**
     * 非必填 所属项目集
     */
    @Schema(description = "非必填 所属项目集")
    private String enterpriseProjectSetId;

}
