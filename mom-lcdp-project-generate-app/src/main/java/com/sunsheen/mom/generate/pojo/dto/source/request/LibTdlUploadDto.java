package com.sunsheen.mom.generate.pojo.dto.source.request;

import lombok.Data;

import java.io.File;

@Data
public class LibTdlUploadDto {

    private String libCode;

    private File file;

    private File compImg;
}
