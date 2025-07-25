package com.sunsheen.mom.base.source.pojo.entity;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HistoricalClassification {

    private String name;
    private List<HistoricalClassification> children;

}
