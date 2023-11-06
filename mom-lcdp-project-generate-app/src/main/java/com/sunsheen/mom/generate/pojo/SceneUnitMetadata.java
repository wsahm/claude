package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import lombok.Data;

import java.util.Map;

@Data
public class SceneUnitMetadata extends BaseMetadata<BaseMetadata.Reference, SceneUnitMetadata.Source> {


    @Data
    public static class Source extends BaseMetadata.Source {

        private Map<String, Object> flow;
    }

}
