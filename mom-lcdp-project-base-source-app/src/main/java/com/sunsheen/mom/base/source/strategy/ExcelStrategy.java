package com.sunsheen.mom.base.source.strategy;

import org.springframework.web.multipart.MultipartFile;

public interface ExcelStrategy {

	void analyze(MultipartFile file);

}
