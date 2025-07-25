package com.sunsheen.mom.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    E1000(1000, "不允许修改");

    private Integer code;
    private String message;
}
