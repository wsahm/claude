package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rectangle {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width = 30;
    private int height = 60;
    private String style;

    private List<String> diagrams = new ArrayList<>();

    public Rectangle(String id, String name, int x, int y, int w, int h, boolean isRounded) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
        if (isRounded) {
            this.style = "rounded=1;whiteSpace=wrap;html=1;";
        }
        else {
            this.style = "rounded=0;whiteSpace=wrap;html=1;";
        }
    }

    public void addDiagrams(String name){
        this.diagrams.add(name);
    }
}
