package com.sunsheen.mom.base.source.strategy;

import org.springframework.web.multipart.MultipartFile;

import java.util.Random;

public interface ExcelStrategy {

	void analyze(MultipartFile file);

	default String getRandomCode() {
		StringBuilder res = new StringBuilder();
		Random random = new Random();
		for (int i = 0; i < 4; ++i) {
			res.append((char) (random.nextInt(26) + 'A'));
		}
		return res.toString();
	}

}
