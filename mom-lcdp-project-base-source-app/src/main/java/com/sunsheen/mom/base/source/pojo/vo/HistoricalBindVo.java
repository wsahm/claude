package com.sunsheen.mom.base.source.pojo.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HistoricalBindVo {
    private List<String> id;
    private String modelId;
    private String fieldId;
}
