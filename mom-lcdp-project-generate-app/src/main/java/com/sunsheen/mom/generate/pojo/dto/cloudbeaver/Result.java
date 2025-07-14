package com.sunsheen.mom.generate.pojo.dto.cloudbeaver;

import lombok.Data;

@Data
public class Result<T> {
    private T results;
    private String status;
    private String message;

    public boolean isSuccess() {
        return "success".equals(status);
    }

    @Data
    public static class TableInfoResult<E>  {
        private E tableInfo;
        private String status;
        private String message;
    }
}
