package com.sunsheen.mom.base.source.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResourceReviewLimitDto extends BaseLimitDto {

    private String fileName;

    private List<String> state;
}
