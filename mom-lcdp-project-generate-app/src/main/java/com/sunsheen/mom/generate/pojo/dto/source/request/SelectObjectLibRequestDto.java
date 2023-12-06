package com.sunsheen.mom.generate.pojo.dto.source.request;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 基础资源库请求参数实体
 */
@Data
@NoArgsConstructor
public class SelectObjectLibRequestDto {

    private String objectLibType;

    private Info data;

    @Data
    public static class Info {

        private Integer pageIndex;

        private Integer pageSize;

        private Boolean isAsc;

        private String sortBy;

        public Info() {

            this.pageIndex = null;

            this.pageSize = null;

            this.isAsc = null;

            this.sortBy = null;
        }
    }
}
