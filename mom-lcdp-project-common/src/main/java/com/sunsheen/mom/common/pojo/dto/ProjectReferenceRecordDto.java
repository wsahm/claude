package com.sunsheen.mom.common.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectReferenceRecordDto {
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 引用项
     */
    private List<RefItem> refItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefItem {
        /**
         * 引用了该资源的code
         */
        private String refCode;
        /**
         * 资源code
         */
        private String resourceCode;
        /**
         * 资源版本
         */
        private String resourceVersion;
    }
}
