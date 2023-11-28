package com.sunsheen.mom.generate.pojo.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 场景单元内页面页面逻辑流的关系
 */
@Data
public class ReferenceVo {

    private List<View> page;

    private List<View> pageFlow;


    public ReferenceVo() {
        this.page = new ArrayList<>();
        this.pageFlow = new ArrayList<>();
    }

    @Data
    public static class View {

        private String code;

        private String name;

        public List<String> pageFlow;

        public View(String code, String name) {
            this.code = code;
            this.name = name;
            pageFlow = new ArrayList<>();
        }
    }
}


