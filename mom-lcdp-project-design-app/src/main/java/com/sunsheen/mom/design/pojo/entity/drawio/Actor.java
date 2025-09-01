package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Actor {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width = 30;
    private int height = 60;
    private String style;

    public Actor(String id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }
}
