package com.sunsheen.mom.generate.service.impl.project.object;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.pojo.dto.project.FactoryModelDto;
import com.sunsheen.mom.generate.service.FactoryModelService;

/**
 * @author wanfulin
 * @date 2024.11.28
 */
@Service
public class FactoryModelServiceImpl implements FactoryModelService {

	@Value("${mom.factory-model-path}")
	private String factoryPath;

	@Override
	public void add(FactoryModelDto factoryModelDto) {
		factoryModelDto.handleKey();
		File[] ls = FileUtil.ls(factoryPath);
		boolean flag = false;
		File file = null;
		for (File f : ls) {
			if (f.getName().equals(factoryModelDto.getKey())) {
				flag = true;
				file = f;
				break;
			}
		}
		if (flag) {
			FileUtil.del(file);
		}
		Path path = Paths.get(factoryPath, factoryModelDto.getKey());
		File touch = FileUtil.touch(path.toFile());
		FileUtil.appendUtf8String(factoryModelDto.getGraphData(), touch);
	}

	@Override
	public String find(String key) {
		String result = null;
		File file = Paths.get(factoryPath, key).toFile();
		if (!key.isBlank() && FileUtil.exist(file)) {
			result = FileUtil.readString(file, StandardCharsets.UTF_8);
		}
		return result;
	}

	@Override
	public void delete(String key) {
		File file = Paths.get(factoryPath, key).toFile();
		if (!key.isBlank() && FileUtil.exist(file)) {
			FileUtil.del(file);
		}
	}
}
