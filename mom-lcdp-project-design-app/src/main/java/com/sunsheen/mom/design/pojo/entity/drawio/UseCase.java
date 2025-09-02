package com.sunsheen.mom.design.pojo.entity.drawio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用例图中的用例
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UseCase {
    private String id;
    private String name;
    private int x;
    private int y;
    private int width = 120;
    private int height = 80;
    private String style = "ellipse;whiteSpace=wrap;html=1;";
    private String type;
    public UseCase(String id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }
}
