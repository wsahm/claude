package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface ExampleService {

    Restful getExample(String ip, String folderName);

    Restful createExample(String ip, String folderName);

    Restful readFile(String ip, String fullName);
}
