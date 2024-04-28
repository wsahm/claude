package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDataDto;
import com.sunsheen.mom.generate.pojo.metadata.SceneFlowMetadata;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneDto {

    @Schema(title = "场景code")
    private String code;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "中文名称")
    private String name;

    @Schema(title = "场景单元内容文件")
    private SceneContent scene;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SceneContent {

        @Schema(title = "来源")
        private String original;

        @Schema(title = "物质编码")
        private String code;

        @Schema(title = "中文名称")
        private String name;

        @Schema(title = "场景描述")
        private String describe;

        @Schema(title = "主业务对象的属性")
        private Map<String, Object> arguments;

        @Schema(title = "关联业务域对象")
        private List<Map<String, Object>> associateDomain;

        @Schema(title = "前置场景")
        private Map<String, Object> preScene;

        @Schema(title = "数据对象", description = "key为具体的节点的物质编码")
        private Map<String, ObjectDataDto> flowData;

        @Schema(title = "主业务域")
        private Map<String, Object> mainBizDomain;

        @Schema(title = "业务活动图(新)")
        private SceneFlowMetadata bizFlow;

        @Schema(title = "业务活动图(旧)")
        private Map<String, Object> flow;

        @Schema(title = "主业务对象")
        private Map<String, Object> mainBizObject;

        @Schema(title = "对象数据")
        private ObjectDataDto objectData;
    }

}
