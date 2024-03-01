package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
//@Entity
//@Table(name = "mom_br_tb_file_user")
public class FileUser {
//    @Id
//    @GeneratedValue(generator ="jpa-uuid")
    private String id;
//    @Column(name = "file_id")
    private String fileId;
//    @Column(name = "file_name")
    private String fileName;
//    @Column(name = "file_path")
    private String filePath;
//    @Column(name = "user_id")
    private String userId;
//    @Column(name = "pull_time",columnDefinition="default now()")
    private String pullTime;
//    @Column(name = "pull_ip")
    private String pullIp;
}
