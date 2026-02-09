package com.sunsheen.mom.base.source.pojo.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

@Data
public class AddCompDto implements Serializable {
    private static final long serialVersionUID = 1L;
    private String compId;
    private String type;
    private MultipartFile file;
}
