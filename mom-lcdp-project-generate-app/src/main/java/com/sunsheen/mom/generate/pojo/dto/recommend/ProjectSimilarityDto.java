package com.sunsheen.mom.generate.pojo.dto.recommend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectSimilarityDto {
    /**
     * 工程名
     */
    private String name;
    /**
     * 工程名别名
     */
    private String nameAs;
    /**
     * 分数
     */
    private Double score;
}
