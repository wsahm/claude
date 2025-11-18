package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SwimmingLaneElement {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width = 100;
    private int height = 40;
    private String style = "rounded=1;whiteSpace=wrap;html=1;";
    private String type = "SwimmingLaneElement";
    public SwimmingLaneElement(String id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }
}
