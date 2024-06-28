package com.sunsheen.mom.generate.pojo.dto.source.request;

import lombok.Data;

import java.io.File;

@Data
public class ResourceUploadDto {

    private String type;

    private File file;

    private String name;
}
