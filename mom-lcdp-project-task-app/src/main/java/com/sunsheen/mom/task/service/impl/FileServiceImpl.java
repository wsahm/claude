package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.mom.task.dao.FileMapper;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.entity.FileInfo;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.FileService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FileServiceImpl implements FileService {
    @Resource
    private FileMapper fileMapper;
    @Resource
    private DasIamApi dasIamApi;

    @Override
    public Result addFile(MultipartFile file, String fileDesc, String fileType, String uploadAccount,
                          String relateTableName, String relateId, String projectId) throws Exception {
        Result result = new Result(500, "上传失败", null);
        TableNameEnum tableNameEnum;
        String relateTableName1;
        try {
            tableNameEnum = TableNameEnum.valueOf(relateTableName);
            relateTableName1 = tableNameEnum.getValue();
        } catch (IllegalArgumentException e) {
            result.setMsg("被关联表名错误");
            return result;
        }
        if (file == null || file.isEmpty()) {
            result.setMsg("文件为空");
            return result;
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            result.setMsg("文件名为空");
            return result;
        }
        // 判断是否上传过同名文件
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("fileName", fileName);
        paramMap.put("projectId", projectId);
        paramMap.put("relateTableName", relateTableName1);
        paramMap.put("relateId", relateId);
        FileInfo existFile = fileMapper.getFileByNameAndTable(paramMap);
        if (existFile != null) {
            result.setCode(200);
            result.setMsg("该资源中已存在同名文件，可以考虑修改文件名，或为该同名文件上传新版本");
            return result;
        }
        FileInfo fileInfo = new FileInfo();
        // 修改文件名，文件名后面加上版本号
//        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
//        String modifiedFilename = fileName.replace(fileExtension, "_v1.00" + fileExtension);
        String fileCode = IdUtil.getSnowflakeNextIdStr();
        String rootPath = System.getProperty("user.dir");
        String filePath;
        switch (tableNameEnum) {
            case TASK:
                filePath = rootPath + File.separator + "uploads" + File.separator + "taskbucket"
                        + File.separator + fileCode + File.separator + "v1.00" + File.separator + fileName;
                break;
            case STORY:
                filePath = rootPath + File.separator + "uploads" + File.separator + "storybucket"
                        + File.separator + fileCode + File.separator + "v1.00" + File.separator + fileName;
                break;
            case EPIC:
                filePath = rootPath + File.separator + "uploads" + File.separator + "epicbucket"
                        + File.separator + fileCode + File.separator + "v1.00" + File.separator + fileName;
                break;
            case FEEDBACK:
                filePath = rootPath + File.separator + "uploads" + File.separator + "feedbackbucket"
                        + File.separator + fileCode + File.separator + "v1.00" + File.separator + fileName;
                break;
            default:
                result.setMsg("上传失败，存储地址不存在");
                return result;
        }
        File file1 = new File(filePath);
        if (!file1.getParentFile().exists()) {
            boolean created = file1.getParentFile().mkdirs();
            if (!created) {
                result.setMsg("上传失败，存储时创建存储路径失败");
                return result;
            }
        }
        file.transferTo(new File(filePath));
        fileInfo.setFileAddr(filePath);
        fileInfo.setFileId(IdUtil.getSnowflakeNextIdStr());
        fileInfo.setFileName(fileName);
        fileInfo.setFileCode(fileCode);
        fileInfo.setFileDesc(fileDesc);
        fileInfo.setFileType(fileType);
        if (file.getSize() < 1024 * 1024) {
            fileInfo.setFileSize(file.getSize() / 1024 + "KB");
        } else {
            fileInfo.setFileSize(file.getSize() / (1024 * 1024) + "MB");
        }
        fileInfo.setFileVersion(1.00);
        String account = uploadAccount != null ? uploadAccount : "developer";
        fileInfo.setUploadAccount(account);
        fileInfo.setUploadTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        fileInfo.setRelateTableName(relateTableName1);
        fileInfo.setRelateId(relateId);
        fileInfo.setProjectId(projectId);
        fileInfo.setUploadName(getUserInfo(account).getName());
        if (fileMapper.addFile(fileInfo) > 0) {
            result.setCode(200);
            result.setMsg("上传成功");
        }
        return result;
    }

    public User getUserInfo(String userAccount) {
        ResponseEntity<String> responseEntity = dasIamApi.getUser(userAccount, "");
        if (responseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = responseEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        return JSONObject.toJavaObject(dataObject, User.class);
    }

    @Override
    public Result updateFile(String uploadAccount, String fileId, MultipartFile file, String fileDesc) throws IOException {
        Result result = new Result(500, "上传失败", null);
        if (file == null || file.isEmpty()) {
            result.setMsg("文件为空");
            return result;
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            result.setMsg("文件名为空");
            return result;
        }
        FileInfo fileInfo = fileMapper.getFileByFileId(fileId);
        fileInfo.setFileId(IdUtil.getSnowflakeNextIdStr());
        fileInfo.setFileName(fileName);
        fileInfo.setFileDesc(fileDesc);
        FileInfo existMaxVersionFile = fileMapper.getFileMaxVersionByFileCode(fileInfo.getFileCode());
        double maxVersion = existMaxVersionFile.getFileVersion();
        DecimalFormat decimalFormat = new DecimalFormat("#.00");
        String formattedValue = decimalFormat.format(maxVersion);
        String filePath = existMaxVersionFile.getFileAddr();
        int versionIndex = filePath.lastIndexOf(File.separator + "v" + formattedValue + File.separator);
        String filePathBeforeVersion = filePath.substring(0, versionIndex);
        String newFilePath = filePathBeforeVersion + File.separator + "v" + (maxVersion + 0.01) + File.separator + fileName;
        // 存储文件
        File file1 = new File(newFilePath);
        if (!file1.getParentFile().exists()) {
            boolean created = file1.getParentFile().mkdirs();
            if (!created) {
                result.setMsg("上传失败，存储时创建存储路径失败");
                return result;
            }
        }
        file.transferTo(new File(newFilePath));
        fileInfo.setFileAddr(newFilePath);
        fileInfo.setFileVersion(maxVersion + 0.01);
        if (file.getSize() < 1024 * 1024) {
            fileInfo.setFileSize(file.getSize() / 1024 + "KB");
        } else {
            fileInfo.setFileSize(file.getSize() / (1024 * 1024) + "MB");
        }
        fileInfo.setUploadAccount(uploadAccount != null ? uploadAccount : "developer");
        fileInfo.setUploadTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        fileInfo.setUploadName(getUserInfo(uploadAccount).getName());
        if (fileMapper.addFile(fileInfo) > 0) {
            result.setCode(200);
            result.setMsg("上传成功");
        }
        return result;
    }

    @Override
    public Result getFileByRelateId(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        try {
            TableNameEnum relateTableName = TableNameEnum.valueOf((String) param.get("relateTableName"));
            param.put("relateTableName", relateTableName.getValue());
            List<FileInfo> fileInfos = fileMapper.getFileByRelateId(param);
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(fileInfos);
            return result;
        } catch (IllegalArgumentException e) {
            result.setMsg("关联表名错误");
            return result;
        }
    }

    @Override
    public Result getFileByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        int offset = ((int) param.get("pageNum") - 1) * (int) param.get("pageSize");
        param.put("offset", offset);
        List<FileInfo> fileInfos = fileMapper.getFileByCondition(param);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(fileInfos);
        return result;
    }

    @Override
    public Result getFileByFileCode(String fileCode) {
        Result result = new Result(500, "查询失败", null);
        List<FileInfo> fileInfos = fileMapper.getFileByFileCode(fileCode);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(fileInfos);
        return result;
    }

    @Override
    public Result deleteFileById(String fileId) {
        Result result = new Result(500, "删除失败", null);
        FileInfo fileInfo = fileMapper.getFileByFileId(fileId);
        String filePath = fileInfo.getFileAddr();
        File file = new File(filePath);
        // 删除文件
        if (file.exists()) {
            boolean deleted = file.delete();
            if (!deleted) {
                result.setMsg("删除文件失败");
                return result;
            }
        } else {
            result.setMsg("文件不存在");
            return result;
        }
        // 删除文件所在的文件夹
        File parentDir = file.getParentFile();
        if (parentDir != null && parentDir.exists()) {
            boolean deleted = parentDir.delete();
            if (!deleted) {
                result.setMsg("删除版本空文件夹失败");
                return result;
            }
        }
        // 删除数据库记录
        if (fileMapper.deleteFileById(fileId) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    @Override
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(String fileId, HttpServletRequest request) {
        FileInfo fileInfo = fileMapper.getFileByFileId(fileId);
        String fileAddr = fileInfo.getFileAddr();
        // 获取文件路径
        Path filePath = Paths.get(fileAddr).toAbsolutePath().normalize();

        try {
            // 加载文件资源
            org.springframework.core.io.Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                // 获取文件名
                String fileName = StringUtils.cleanPath(resource.getFilename());

                // 设置文件下载响应
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + getEncodedFileName(request, fileName) + "\"");

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(MediaType.APPLICATION_OCTET_STREAM_VALUE))
                        .headers(headers)
                        .body(resource);
            } else {
                // 文件不存在
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            // 处理URL错误
            return ResponseEntity.notFound().build();
        }
    }

    // 获取编码后的文件名，用于处理中文文件名
    private String getEncodedFileName(HttpServletRequest request, String fileName) {
        String encodedFileName = null;
        String userAgent = request.getHeader("User-Agent");

        try {
            if (userAgent != null && userAgent.contains("MSIE") || userAgent.contains("Trident")) {
                // IE浏览器
                encodedFileName = java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
            } else if (userAgent != null && userAgent.contains("Mozilla")) {
                // 火狐,Chrome等浏览器
                encodedFileName = new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
                encodedFileName = URLDecoder.decode(encodedFileName, StandardCharsets.UTF_8.name());
            } else {
                // 其他浏览器
                encodedFileName = java.net.URLEncoder.encode(fileName, "UTF-8");
            }
        } catch (IOException e) {
            // 编码文件名出错
            e.printStackTrace();
        }

        return encodedFileName;
    }

}
