package com.sunsheen.mom.${package-name}.pojo.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TableDataVo {
    /**
     * 启动了流程的数据
     */
    private List<TableDataItem> startedProcessData;
    /**
     * 没有启动流程的数据
     */
    private List<TableDataItem> noProcessData;

    @Data
    public static class TableDataItem {
        private String id;
        /**
         * 提交流程名称
         */
        private String name;
        /**
         * 创建时间
         */
        private Date createTime;

    }
}
