package com.sunsheen.mom.base.source.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DownloadVo {

    private String fileName;

    private File file;
}
