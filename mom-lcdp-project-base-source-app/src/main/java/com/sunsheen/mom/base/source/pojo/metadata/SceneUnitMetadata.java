package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class SceneUnitMetadata extends BaseMetadata<BaseMetadata.Meta,SceneUnitMetadata.Reference, SceneUnitMetadata.Source> {

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 主对象的编码
         */
        private String mainBizObject;
        /**
         * 主页面的编码
         */
        private String primaryPage;
        /**
         * 场景单元关联的页面
         */
        private List<String> pages;
        /**
         * 场景单元关联的数据对象
         */
        private List<String> objDatas;
        /**
         * 场景单元关联的角色
         */
        private List<String> objRoles;
    }
    @Data
    public static class Source {

        private Map<String, Object> flow;
    }

}
