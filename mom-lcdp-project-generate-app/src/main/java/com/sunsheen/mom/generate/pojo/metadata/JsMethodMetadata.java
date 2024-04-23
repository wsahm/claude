package com.sunsheen.mom.generate.pojo.metadata;

import lombok.Data;

@Data
public class JsMethodMetadata {

    private String source;

    private String type;

    private String value;

    public JsMethodMetadata() {
        this.source = "";
        this.value = "JSFunction";
        this.type = "";

    }
}
