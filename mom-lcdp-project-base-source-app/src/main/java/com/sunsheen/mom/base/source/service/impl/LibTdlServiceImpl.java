package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.dao.ConflictMapper;
import com.sunsheen.mom.base.source.dao.LibTdlMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.LibTdl;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResMgrStatus;
import com.sunsheen.mom.base.source.properties.MomBaseSourceProperties;
import com.sunsheen.mom.base.source.service.AnalysisResService;
import com.sunsheen.mom.base.source.service.LibTdlService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.BucketUtil;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class LibTdlServiceImpl implements LibTdlService {
    @Resource
    private ConflictMapper conflictMapper;

    @Resource
    private LibTdlMapper libTdlMapper;

    @Autowired
    private StorageStrategy memoryService;

    @Autowired
    private AnalysisResService analysisResService;

    @Autowired
    private MomBaseSourceProperties momBaseSourceProperties;

    @Override
    public Result uploadLibTdl(String libCode, MultipartFile file, MultipartFile compImg, HttpServletRequest request) {
        Result result = new Result(500, "上传失败", null);
        User user = TokenUtil.getTokenUser();
        if (file == null || file.isEmpty()) {
            result.setMsg("文件不能为空");
            return result;
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            result.setMsg("文件名不能为空");
            return result;
        }
        String userId = "developer";
        if (user != null && StrUtil.isNotEmpty(user.getUserid())) {
            userId = user.getUserid();
        }
        // 判断是否上传过同名文件
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("orgFile", fileName);
        paramMap.put("createdBy", userId);
        LibTdl libTdlExist = libTdlMapper.selectLibTdlByFileNameAndCreate(paramMap);
        if (libTdlExist != null) {
            result.setMsg("上传失败，同名文件已被上传过");
            return result;
        }
        String account = "developer";
        if (user != null) {
            account = user.getAccount();
        }
        // 修改文件名，在文件名后面加上上传者的账号
        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
        String modifiedFilename = fileName.replace(fileExtension, "_" + account + fileExtension);
        try {
            // 判断上传到哪个库
            BucketLibType bucketLibType = BucketLibType.getByValue(libCode);
            LibTdl libTdl = BucketUtil.store(memoryService, bucketLibType, modifiedFilename, file.getInputStream());
            if (libTdl != null) {
                // 将上传的图片文件转换为字节数组
                if (compImg != null) {
                    byte[] imageBytes = compImg.getBytes();
                    // 将字节数组进行 Base64 编码
                    String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                    String imgString = "data:image/png;base64," + base64Image;
                    libTdl.setCompImg(imgString);
                }
                libTdl.setId(IdUtil.getSnowflakeNextIdStr());
                libTdl.setOrgFile(fileName);
                libTdl.setIsDeal("N");
                libTdl.setStatus(ResMgrStatus.TO_BE_SUBMITTED.toString());
                libTdl.setCreationIp(request.getRemoteAddr());
                libTdl.setCreatedBy(user != null && CharSequenceUtil.isNotEmpty(user.getUserid()) ? user.getUserid() : "developer");
                if (libTdlMapper.insertLibTdl(libTdl) > 0) {
                    result.setCode(200);
                    result.setMsg("上传成功");
                }
            } else {
                result.setMsg("上传失败，库不存在");
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("上传时发生错误：" + e.getMessage());
        }
        return result;
    }

    @Override
    public Result submitLibTdl(Map<String, Object> idMap, HttpServletRequest request) throws Exception {
        Result result = new Result(500, "提交失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        List<String> idList = (List<String>) idMap.get("ids");
        for (String id : idList) {
            // 将冲突信息存入冲突表
            String storePath = libTdlMapper.selectLibTdlById(id).getStorePath();
            // 去除带存储桶的文件路径
            String objectName = storePath.substring(storePath.indexOf("/") + 1);
            String targetFold = momBaseSourceProperties.getTmp().getDownPath() + System.currentTimeMillis();
            // 解压缩文件到配置的临时目录存储
            Map<String, Object> fileMap = analysisResService.decompressZipRes(BucketLibType.TEMP_BUCKET.toString(), objectName, targetFold);
            List<Conflict> conflictList = analysisResService.analysisConflict(fileMap, objectName, targetFold);
            if (!conflictList.isEmpty()) {
                conflictMapper.addConflicts(conflictList, id);
            }
            // 修改临时库的状态为待审批
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("lastEditIp", request.getRemoteAddr());
            paramMap.put("lastEditBy", user.getUserid());
            paramMap.put("id", id);
            libTdlMapper.submitLibTdl(paramMap);
        }
        result.setCode(200);
        result.setMsg("提交成功");
        return result;
    }

    @Override
    public Result deleteLibTdl(Map<String, Object> idMap) {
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
            LibTdl libTdl = libTdlMapper.selectLibTdlById(id);
            if (libTdl.getStatus().equals(ResMgrStatus.PENDING_APPROVAL.toString()) || libTdl.getStatus().equals(ResMgrStatus.PASSED.toString())) {
                result.setMsg("不能删除待审批和已通过状态的数据");
                return result;
            }
        }
        // 删除minio中的文件
        List<String> storePathList = libTdlMapper.selectLibTdlPathById(idList);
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

        memoryService.removeFiles(BucketLibType.TEMP_BUCKET.toString(), objectNameList);
        // 删除数据库中的数据
        if (libTdlMapper.deleteLibTdlById(idList) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    /**
     * @return || created at 2023/8/22 14:35
     * @author WZY
     * @describe 查询各库编码
     * @params
     */
    @Override
    public Result selectLibCode() {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(libTdlMapper.selectLibCode());
        return result;
    }

}
