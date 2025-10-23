package com.sunsheen.mom.design.pojo.dto.ErDiagram;

import lombok.Data;

import java.util.List;

@Data
public class Diagram {
    String title;
    String database;
    List<Table> tables;
    List<Relationship> relationships;
    List<Note> notes;
    List<SubjectArea> subjectAreas;
}
