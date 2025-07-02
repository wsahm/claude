package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "mom_comment")
public class Comment {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String commId;
    @Column(name = "comm_content", length = 1000)
    private String commContent;
    @Column(name = "lib_id", length = 32)
    private String libId;
    @Column(name = "lib_type", length = 32)
    private String libType;
    @Column(name = "created_by", length = 32)
    private String createdBy;
    @Column(name = "created_date", length = 24)
    private String creationDate;
    @Column(name = "creation_ip", length = 16)
    private String creationIp;
    @Column(name = "last_edit_by", length = 32)
    private String lastEditBy;
    @Column(name = "last_edit_date", length = 24)
    private String lastEditDate;
    @Column(name = "last_edit_ip", length = 16)
    private String lastEditIp;
}
