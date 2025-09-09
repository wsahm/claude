package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SwimmingLane {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width = 120;
    private int height = 490;
    private String style = "rounded=0;whiteSpace=wrap;html=1;";
    private String type = "SwimmingLane";
    public SwimmingLane(String id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }
}
