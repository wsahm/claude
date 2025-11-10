package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;


@Data
@Entity
@Table(name = "factory_view")
public class FactoryView {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    /**
     * 工厂视图名称
     */
    @Column(name = "name", length = 100)
    private String name;

    /**
     * 工厂视图分类id
     */
    @Column(name = "view_id", length = 32)
    private String viewId;
    /**
     * 对应的页面id
     */
    @Column(name = "page_id", length = 32)
    private String pageId;
    /**
     * 所属工厂id
     */
    @Column(name = "factory_id", length = 32)
    private String factoryId;
}
