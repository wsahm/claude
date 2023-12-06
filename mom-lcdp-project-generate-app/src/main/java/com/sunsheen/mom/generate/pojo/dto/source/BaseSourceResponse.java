package com.sunsheen.mom.generate.pojo.dto.source;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BaseSourceResponse<T> {

    private int code;

    private String msg;

    private T data;
}
