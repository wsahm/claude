package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SwimmingLaneTitle {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width;
    private int height = 30;
    private String style = "rounded=0;whiteSpace=wrap;html=1;";
    private String type = "SwimmingLaneTitle";
    public SwimmingLaneTitle(String id, String name, int x, int y,int width) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
    }
}
