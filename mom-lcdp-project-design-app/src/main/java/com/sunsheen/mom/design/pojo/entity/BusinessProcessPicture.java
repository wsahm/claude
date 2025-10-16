package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "business_process_picture")
@Data
public class BusinessProcessPicture {

    /**
     * 工程ID（主键）
     */
    @Id
    @Column(name = "project_id", length = 512, nullable = false)
    private String projectId;

    /**
     * 图片 Base64 编码存储
     */
    @Column(name = "picture_base64", columnDefinition = "mediumtext")
    private String pictureBase64;
}
