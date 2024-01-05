package com.sunsheen.mom.devops.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConsoleLog {

    private String consoleLog;

    private Boolean hasMoreData;

    private Integer currentBufferSize;

}
