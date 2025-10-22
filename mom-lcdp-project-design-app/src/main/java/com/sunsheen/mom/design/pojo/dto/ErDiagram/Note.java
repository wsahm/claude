package com.sunsheen.mom.design.pojo.dto.ErDiagram;

import lombok.Data;

@Data
public class Note {
    Integer id;
    String title;
    String content;
    String color;
    Integer height;
    Double x;
    Double y;
}
