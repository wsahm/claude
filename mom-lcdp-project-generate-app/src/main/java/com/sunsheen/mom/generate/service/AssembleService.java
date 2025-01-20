package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.assemble.AssembleDto;

import java.util.List;

public interface AssembleService {
	Restful<?> upload(AssembleDto assembleDto);

	Restful<List<String>> listFileName(String projectName);

	Restful<String> find(String projectName, String fileName);

	Restful<?> delete(String projectName, String fileName);

	Restful<?> add(String projectName, String name);

    Restful<?> saveToBaseSource(String filename, String code,String projectName);
}
