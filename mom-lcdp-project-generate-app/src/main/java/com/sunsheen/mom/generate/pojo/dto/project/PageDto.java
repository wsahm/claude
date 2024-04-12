package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.metadata.component.PageComponentsTreeMetadata;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageDto {

    @Schema(title = "页面code")
    private String code;

    @Schema(title = "复制页面的时候使用的属性")
    private CopyTarget copyTarget;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "页面内容文件")
    private PageContentDto pageDto;

    @Data
    public static class CopyTarget {

        @Schema(title = "复制到的目标场景的物质编码")
        private String sceneCode;

        @Schema(title = "复制到的目标场景单元的物质编码")
        private String unitCode;
    }

    @Data
    public static class PageContentDto {

        private String original;

        private String version;

        private List<Map<String, Object>> componentsMap;

        private List<PageComponentsTreeMetadata> componentsTree;

        private Map<String, Object> i18n;

    }

}
