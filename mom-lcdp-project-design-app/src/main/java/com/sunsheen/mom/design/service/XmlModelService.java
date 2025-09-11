package com.sunsheen.mom.design.service;

public interface XmlModelService {
    /**
     * 生成 XML 模型文件
     * @return 生成的 XML 内容
     */
    String generateXmlModel();

    // 生成UML模型文件
    String generateUmlModel(String sceneName);
}