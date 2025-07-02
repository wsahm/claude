package com.sunsheen.mom.common.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询物质信息返回值
 * @author ws
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryRefInfoVo {
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 编码
     */
    private String code;
    /**
     * 名称
     */
    private String name;
    /**
     * 到达该物质的code路径
     */
    private String codePath;
    /**
     * 到达该物质的名称路径
     */
    private String namePath;
    /**
     * 子节点
     */
    private List<QueryRefInfoVo> child;
}
