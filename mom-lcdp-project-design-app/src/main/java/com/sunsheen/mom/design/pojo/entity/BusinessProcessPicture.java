package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "business_process_picture")
@Data
public class BusinessProcessPicture {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    /**
     * 图片 Base64 编码存储
     */
    @Column(name = "picture_base64", columnDefinition = "mediumtext")
    private String pictureBase64;

    /**
     * 工程ID
     */
    @Column(name = "project_id", length = 128, nullable = false)
    private String projectId;

    /**
     * 工程ID
     */
    @Column(name = "business_process_diagram_id", length = 128, nullable = false)
    private String businessProcessDiagramId;

}
