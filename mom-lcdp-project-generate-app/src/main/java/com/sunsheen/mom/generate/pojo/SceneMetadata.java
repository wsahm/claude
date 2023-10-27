package com.sunsheen.mom.generate.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.sunsheen.mom.generate.pojo.base.BaseMetaMetadata;
import com.sunsheen.mom.generate.pojo.base.BaseSceneImportMetadata;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneMetadata extends BaseMetaMetadata {


    @Schema(title = "引用关系")
    private Import imports;

    @Schema(title = "主业务对象的属性")
    private Map<String, Object> arguments;

    @Schema(title = "前置场景")
    @JSONField(name = "pre_scene")
    private Map<String, Object> preScene;

    @Schema(title = "主业务域")
    @JSONField(name = "biz_domain")
    private Map<String, Object> bizDomain;

    @Schema(title = "业务对象")
    private Map<String, Object> object;

    @Schema(title = "关联业务域对象")
    @JSONField(name = "associate_domain")
    private List<Map<String, Object>> associateDomain;

    @Schema(title = "工作流数据")
    private Map<String, Object> flow;

    @Data
    public static class Import extends BaseSceneImportMetadata {

    }
}
