package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.metadata.JsMethodMetadata;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageFlowDto {

    @Schema(title = "页面逻辑流的物资编码")
    private String code;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "中文名称")
    private String name;

    @Schema(title = "复制的时候使用的属性")
    private CopyTargetDto copyTarget;

    @Schema(title = "页面逻辑流内容文件")
    private PageFlowContentDto pageFlowDto;

    @Data
    public static class PageFlowContentDto {

        private String original;

        private String methodName;

        private Map<String, Object> graphData;

        private Map<String, Object> globalData;

        private Map<String, Object> flowArgumentsData;

        private Map<String, Object> nodesDescription;

        private Map<String, Object> returnJSON;

        private Map<String, Object> judgeIndex;

        private JsMethodMetadata jsMethod;

        private List<String> pageFlows;
    }

}
