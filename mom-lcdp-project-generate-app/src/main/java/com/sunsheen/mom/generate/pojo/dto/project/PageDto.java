package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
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

    @Schema(title = "复制的时候使用的属性,复制到的地方")
    private CopyTargetDto copyTarget;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "页面内容文件")
    private PageContentDto pageDto;

    @Schema(title = "中文名称")
    private String name;

    @Data
    public static class PageContentDto {

        private String original;

        private String version;

        private List<Map<String, Object>> componentsMap;

        private List<PageComponentsTreeMetadata> componentsTree;

        private Map<String, Object> i18n;

    }

}
