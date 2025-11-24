package com.sunsheen.mom.design.pojo.dto;

import com.sunsheen.mom.design.pojo.dto.parse.FlowDataDto;
import lombok.Data;

@Data
public class ProcessDiagramSavaDto {
    String businessFlowId;
    FlowDataDto flowDataDto;
}
