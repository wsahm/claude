package com.sunsheen.mom.base.source.service;

import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.base.source.pojo.Result;

import jakarta.servlet.http.HttpServletRequest;

public interface LibTdlService {

    /**
     * @return result || created at 2023/8/21 18:03
     * @author WZY
     * @describe 上传资源库到临时表
     * @params libCode, file, compImg, request
     */
    public Result uploadLibTdl(String libCode, MultipartFile file, MultipartFile compImg, HttpServletRequest request);

    /**
     * @return result || created at 2023/8/21 18:06
     * @author WZY
     * @describe 提交临时表的资源库
     * @params idMap, request
     */
    public Result submitLibTdl(Map<String, Object> idMap, HttpServletRequest request) throws Exception;

    /**
     * @return result || created at 2023/8/22 9:54
     * @author WZY
     * @describe 删除临时表的资源库
     * @params idMap
     */
    Result deleteLibTdl(Map<String, Object> idMap);

    /**
     * @return || created at 2023/8/22 14:35
     * @author WZY
     * @describe 查询各库编码
     * @params
     */
    Result selectLibCode();
}
