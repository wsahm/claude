package com.sunsheen.mom.base.source.pojo.vo;

import lombok.Data;

import java.io.File;

@Data
public class DownloadVo {

    private String fileName;

    private File file;
}
