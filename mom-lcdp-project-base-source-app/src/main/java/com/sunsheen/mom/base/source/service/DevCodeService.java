package com.sunsheen.mom.base.source.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.DevCodeMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.dao.UserMapper;
import com.sunsheen.mom.base.source.pojo.entity.DevCode;
import com.sunsheen.mom.base.source.pojo.entity.LibTdlDevCode;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResMgrStatus;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class DevCodeService {
    @Resource
    ObjectLibMapper objectLibMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    @Resource
    private UserMapper userMapper;
    @Resource
    private DevCodeMapper devCodeMapper;

    @PostConstruct
    public void init() {
        minIOUtils = new MinIOUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
    }

    /**
     * @return result || created at 2023/8/18 14:33
     * @author WZY
     * @describe 查询语言类型
     * @params
     */
    public Result selectLangType() {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<Map<String, Object>> list = devCodeMapper.selectLangType();
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(list);
        return result;
    }

    /**
     * @return result || created at 2023/8/18 14:11
     * @author WZY
     * @describe 查询代码库中有哪些公司
     * @params
     */
    public Result selectDevCodeCorp() {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> list = devCodeMapper.selectDevCodeCorp();
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(list);
        return result;
    }

    /**
     * @return result || created at 2023/8/18 17:13
     * @author WZY
     * @describe 对公司名称进行模糊查询
     * @params corpName
     */
    public Result searchDevCodeCrop(String corpName) {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> list = devCodeMapper.searchDevCodeCrop(corpName);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(list);
        return result;
    }

    /**
     * @return result || created at 2023/8/18 14:13
     * @author WZY
     * @describe 查询代码库
     * @params paramMap
     */
    public Result selectDevCode(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("isAsc") || paramMap.get("isAsc") == null || "".equals(paramMap.get("isAsc"))
                || !paramMap.containsKey("sortBy") || paramMap.get("sortBy") == null || "".equals(paramMap.get("sortBy"))) {
            result.setMsg("isAsc、sortBy不能为空");
            return result;
        }
        List<DevCode> list = devCodeMapper.selectDevCode(paramMap);
        // 加入语言类型信息与上传者信息
        List<JSONObject> devCodeList = new ArrayList<>();
        for (DevCode devCode : list) {
            JSONObject devCodeJson = (JSONObject) JSON.toJSON(devCode);
            String langTypeId = devCode.getLangTypeId();
            Map<String, Object> langType = devCodeMapper.selectLangTypeById(langTypeId);
            Map<String, Object> langTypeInfo = (Map<String, Object>) langType.get(langTypeId);
            devCodeJson.put("langTypeInfo", langTypeInfo);
            String createdBy = devCode.getCreatedBy();
            User createdByInfo = userMapper.findByUserID(createdBy);
            devCodeJson.put("createdByInfo", createdByInfo);
            devCodeList.add(devCodeJson);
        }
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(devCodeList);
        return result;
    }

    /**
     * @return result || created at 2023/8/21 9:47
     * @author WZY
     * @describe 编辑代码库
     * @params paramMap, request
     */
    public Result updateDevCode(Map<String, Object> paramMap, HttpServletRequest request) {
        Result result = new Result(500, "编辑失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (!paramMap.containsKey("codeId") || paramMap.get("codeId") == null ||
                !paramMap.containsKey("codeName") || paramMap.get("codeName") == null ||
                !paramMap.containsKey("codeDesc") || paramMap.get("codeDesc") == null) {
            result.setMsg("参数需要包含ID、名称、描述，且不能为空");
            return result;
        }
        paramMap.put("lastEditIp",request.getRemoteAddr());
        paramMap.put("lastEditBy", user.getUserid());
        if (devCodeMapper.updateDevCode(paramMap) > 0) {
            result.setCode(200);
            result.setMsg("编辑成功");
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 上传代码库
    * @params codeName, codeDesc, langTypeId, file
    * @return result || created at 2023/8/23 15:40
    */
    public Result uploadDevCode(String codeName, String codeDesc, String langTypeId, MultipartFile file, HttpServletRequest request) {
        Result result = new Result(500, "上传失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        if (file == null || file.isEmpty() || codeName == null || codeName.isEmpty() ||
                codeDesc == null || codeDesc.isEmpty() || langTypeId == null || langTypeId.isEmpty()) {
            result.setMsg("文件、名称、描述、语言类型不能为空");
            return result;
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            result.setMsg("文件名不能为空");
            return result;
        }
        // 判断是否上传过同名文件
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("orgFile", fileName);
        paramMap.put("createdBy", user.getUserid());
        LibTdlDevCode libTdlDevCodeExist = devCodeMapper.selectLibTdlDevCodeIsExist(paramMap);
        if (libTdlDevCodeExist != null) {
            result.setMsg("上传失败，同名文件已被上传过");
            return result;
        } else {
            // 修改文件名，在文件名后面加上上传者的账号
            String account = user.getAccount();
            String fileExtension = fileName.substring(fileName.lastIndexOf("."));
            String modifiedFilename = fileName.replace(fileExtension, account + fileExtension);
            try {
                LibTdlDevCode libTdlDevCode = new LibTdlDevCode();
                minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "coding/" + modifiedFilename, file.getInputStream());
                libTdlDevCode.setLibCode(BucketLibType.CODING_BUCKET.toString());
                libTdlDevCode.setStorePath(BucketLibType.TEMP_BUCKET + "/coding/" + modifiedFilename);
                libTdlDevCode.setId(IdUtil.getSnowflakeNextIdStr());
                libTdlDevCode.setCodeName(codeName);
                libTdlDevCode.setCodeDesc(codeDesc);
                libTdlDevCode.setLangTypeId(langTypeId);
                libTdlDevCode.setCorpName("根据user获取公司名称");
                libTdlDevCode.setOrgFile(fileName);
                libTdlDevCode.setIsDeal("N");
                libTdlDevCode.setStatus(ResMgrStatus.TO_BE_SUBMITTED.toString());
                libTdlDevCode.setCreationIp(request.getRemoteAddr());
                libTdlDevCode.setCreatedBy(user.getUserid());
                if (devCodeMapper.insertLibTdlDevCode(libTdlDevCode) > 0) {
                    result.setCode(200);
                    result.setMsg("上传成功");
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setMsg("上传时发生错误：" + e.getMessage());
            }
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 提交代码临时库
    * @params idMap, request
    * @return result || created at 2023/8/24 10:42
    */
    public Result submitLibTdlDevCode(Map<String, Object> idMap, HttpServletRequest request) {
        Result result = new Result(500, "提交失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) idMap.get("ids");
        for (String id : idList) {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("lastEditIp", request.getRemoteAddr());
            paramMap.put("lastEditBy", user.getUserid());
            paramMap.put("id", id);
            devCodeMapper.submitLibTdlDevCode(paramMap);
        }
        result.setCode(200);
        result.setMsg("提交成功");
        return result;
    }

    /**
    * @author WZY
    * @describe 删除代码临时库
    * @params idMap
    * @return result || created at 2023/8/24 11:26
    */
    public Result deleteLibTdlDevCode(Map<String, Object> idMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) idMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        for (String id : idList) {
            LibTdlDevCode libTdlDevCode = devCodeMapper.selectLibTdlDevCodeById(id);
            if (libTdlDevCode.getStatus().equals(ResMgrStatus.PENDING_APPROVAL.toString())
                    || libTdlDevCode.getStatus().equals(ResMgrStatus.PASSED.toString())) {
                result.setMsg("不能删除待审批和已通过状态的数据");
                return result;
            }
        }
        // 删除minio中的文件
        List<String> storePathList = devCodeMapper.selectLibTdlDevCodePathById(idList);
        if (storePathList == null) {
            result.setMsg("文件路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : storePathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.TEMP_BUCKET.toString(), objectNameList);
        // 删除数据库中的数据
        if (devCodeMapper.deleteLibTdlDevCodeById(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 删除代码库
    * @params idMap
    * @return result || created at 2023/8/24 15:23
    */
    public Result deleteDevCode(Map<String, Object> idMap) throws Exception {
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) idMap.get("ids");
        if (idList == null) {
            result.setMsg("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> storePathList = devCodeMapper.selectDevCodePathById(idList);
        if (storePathList == null) {
            result.setMsg("文件存储路径为空");
            return result;
        }
        // 将存储文件路径的List，转换成去掉开头的存储桶名称的List
        List<String> objectNameList = new ArrayList<>();
        for (String path : storePathList) {
            // 查找第一个斜杠的索引位置
            int firstIndex = path.indexOf('/');
            // 去掉第一个斜杠及之前的所有字符
            String objectName = path.substring(firstIndex + 1);
            objectNameList.add(objectName);
        }
        minIOUtils.removeFiles(BucketLibType.CODING_BUCKET.toString(), objectNameList);
        // 删除数据库中服务表、下载次数表的数据
        if (objectLibMapper.deleteDownCnt(idList) > 0 && devCodeMapper.deleteDevCode(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 下载代码库
    * @params paramJson, response
    * @return result || created at 2023/8/24 17:34
    */
    public Result downloadDevCode(JSONObject paramJson, HttpServletResponse response) {
        Result result = new Result(500, "下载失败", null);
        User user= TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        try {
            // 创建临时文件，用于存储压缩文件
            File tempFile = File.createTempFile("download", ".zip");
            // 创建Zip输出流
            ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(tempFile));
            List<String> storePathList = devCodeMapper.selectDevCodePathById((List<String>) paramJson.get("ids"));
            // 循环获取storePathList中的storePath，根据storePath获取代码文件名，根据文件名下载到本地
            for (String storePath : storePathList) {
                // 查找第一个斜杠的索引位置
                int firstIndex = storePath.indexOf('/');
                // 去掉第一个斜杠及之前的所有字符
                String objectName = storePath.substring(firstIndex + 1);
                // 获取文件流
                InputStream inputStream = minIOUtils.getObject(BucketLibType.CODING_BUCKET.toString(), objectName);
                BufferedInputStream bis = new BufferedInputStream(inputStream);
                // 创建Zip实体并添加到Zip输出流中
                ZipEntry zipEntry = new ZipEntry(objectName);
                zipOut.putNextEntry(zipEntry);
                // 将Minio文件写入Zip输出流
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    zipOut.write(buffer, 0, bytesRead);
                }
                // 关闭当前Zip实体的输入流
                zipOut.closeEntry();
                bis.close();
            }
            // 关闭Zip输出流
            zipOut.finish();
            zipOut.close();
            // 设置响应头，告诉浏览器下载的是一个压缩文件
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"download.zip\"");
            // 将临时文件的内容写入响应输出流
            InputStream fileInputStream = new FileInputStream(tempFile);
            OutputStream responseOutputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                responseOutputStream.write(buffer, 0, bytesRead);
            }
            responseOutputStream.flush();
            // 删除临时文件
            if (!tempFile.delete()) {
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 根据id，将相应的服务下载次数加一
        List<String> idList = (List<String>) paramJson.get("ids");
        for (String id : idList) {
            if (objectLibMapper.downCntPlusOne(id) < 0) {
                result.setMsg("下载次数更新失败");
                return result;
            }
        }
        result.setCode(200);
        result.setMsg("下载成功");
        return result;
    }

}
