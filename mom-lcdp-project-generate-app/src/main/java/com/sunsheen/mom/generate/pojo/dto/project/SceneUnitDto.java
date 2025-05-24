package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDataDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneUnitDto {

    @Schema(title = "场景code")
    private String code;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "场景单元内容文件")
    private SceneUnitContent sceneUnit;

    @Schema(title = "中文名称")
    private String name;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SceneUnitContent {

        @Schema(title = "来源")
        private String original;

        @Schema(title = "物质编码")
        private String code;

        @Schema(title = "中文名称")
        private String name;

        @Schema(title = "场景单元描述")
        private String describe;

        @Schema(title = "结构图数据")
        private Flow flow;

        @Schema(title = "主业务对象")
        private Map<String, Object> mainBizObject;

        @Schema(title = "场景节点中节点（页面、逻辑流等）与其关联对象数据")
        private Map<String, ObjectDataDto> flowData;

        @Schema(title = "对象数据")
        private ObjectDataDto objectData;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Flow {

        private Map<String, Object> layoutOptions;

        private Integer $H;

        private List<FlowChildren> children;

        private List<Map<String, Object>> edges;

        private Integer x;

        private Integer width;

        private Integer y;

        private String id;

        private Integer height;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FlowChildren {

        private String asName;

        private String shape;

        private Integer $H;

        private Integer width;

        private Integer x;

        private Integer y;

        private String id;

        private String label;

        private Integer height;
    }
}
