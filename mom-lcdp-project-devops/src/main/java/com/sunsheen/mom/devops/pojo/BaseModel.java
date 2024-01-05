package com.sunsheen.mom.devops.pojo;

import lombok.Data;

@Data
public class BaseModel {

    private String _class;

    public void set_class(String _class) {
        this._class = _class;
    }
}
