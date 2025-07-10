package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import lombok.Data;

@Data
public class RecommendVo {
    private Resource resource;
    private Double score;
}
