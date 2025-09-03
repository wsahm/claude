package com.sunsheen.mom.design.pojo.entity;

import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.service.impl.NodeListJsonConverter;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import java.util.List;

@Entity
@Table(name = "navigation")
@Data
public class Navigation {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    @Convert(converter = NodeListJsonConverter.class)  // 自定义JSON转换器
    @Column(name = "content", columnDefinition = "JSON")
    private List<Node> content;
}
