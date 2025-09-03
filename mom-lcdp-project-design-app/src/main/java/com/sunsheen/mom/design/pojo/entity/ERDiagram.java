package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ER_diagram")
@Data
public class ERDiagram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "json")
    private String content;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}