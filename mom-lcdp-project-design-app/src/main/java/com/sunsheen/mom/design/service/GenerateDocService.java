package com.sunsheen.mom.design.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.util.Map;

/**
 * 文档生成服务接口
 */
public interface GenerateDocService {

    /**
     * 根据模板生成文档
     * @param templateName 模板名称
     * @param dataModel 数据模型
     * @param targetPath 目标文件路径
     * @return 生成的文件路径
     */
    String generateDoc(String templateName, Map<String, Object> dataModel, String targetPath);

    /**
     * 生成项目设计文档
     * @param projectId 项目ID
     * @param targetPath 目标文件路径
     * @return 生成的文件路径
     */
    String generateProjectDesignDoc(String projectId, String targetPath);

    /**
     * 生成项目设计文档 【返回文档对象】
     * @param projectId projectId 项目ID
     * @return
     */
    public XWPFDocument generateProjectDesignDocForDownload(String projectId);
}