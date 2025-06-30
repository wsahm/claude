package com.sunsheen.mom.generate.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
public class RepeatBaseResourceVo {
    /**
     * 重复的数据模型
     */
    @Schema(description = "重复的数据模型")
    private List<RepeatBaseResourceItem> dataModelRepeatList = new ArrayList<>();
    /**
     * 数据模型的命名空间重复的
     */
    @Schema(description = "数据模型的命名空间重复的")
    private List<RepeatBaseResourceItem> dataModelNamespaceRepeatList = new ArrayList<>();

    /**
     * 重复的服务装配
     */
    @Schema(description = "重复的服务装配")
    private List<RepeatBaseResourceItem> serviceRepeatList = new ArrayList<>();
    /**
     * 场景单元code
     */
    @Schema(description = "场景单元code")
    private String code;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepeatBaseResourceItem {
        private String code;
        private String name;
    }
}
