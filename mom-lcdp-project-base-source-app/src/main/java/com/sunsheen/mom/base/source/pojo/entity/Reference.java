package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "reference", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"resource", "parent"})
})
public class Reference {

    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;

    @ManyToOne
    @JoinColumn(name = "resource", nullable = false)
    private Resource resource;

    @ManyToOne
    @JoinColumn(name = "parent")
    private Resource parent;
}
