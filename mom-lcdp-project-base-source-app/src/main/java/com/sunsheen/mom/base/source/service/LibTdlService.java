package com.sunsheen.mom.base.source.service;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.ConflictMapper;
import com.sunsheen.mom.base.source.dao.LibTdlMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.LibTdl;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResMgrStatus;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class LibTdlService {
    @Resource
    private ConflictMapper conflictMapper;
    @Resource
    private AnalysisResService  analysisResService;
    @Resource
    private MinIoClientConfig clientConfig;
    private MinIOUtils minIOUtils;
    @Resource
    private LibTdlMapper libTdlMapper;
    @Resource
    private CommonParameterCfg parameterCfg;

    @PostConstruct
    public void init() {
        minIOUtils = new MinIOUtils(this.clientConfig.getEndpoint(), this.clientConfig.getAccessKey(), this.clientConfig.getSecretKey());
    }

    /**
     * @return result || created at 2023/8/21 18:03
     * @author WZY
     * @describe 上传资源库到临时表
     * @params libCode, file, compImg, request
     */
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
        // 判断是否上传过同名文件
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("orgFile", fileName);
        paramMap.put("createdBy", user != null && CharSequenceUtil.isNotEmpty(user.getUserid())? user.getUserid() : "developer");
        LibTdl libTdlExist = libTdlMapper.selectLibTdlByFileNameAndCreate(paramMap);
        if (libTdlExist != null) {
            result.setMsg("上传失败，同名文件已被上传过");
            return result;
        } else {
            // 修改文件名，在文件名后面加上上传者的账号
            String account = user != null ? user.getAccount() : "developer";
            String fileExtension = fileName.substring(fileName.lastIndexOf("."));
            String modifiedFilename = fileName.replace(fileExtension, account + fileExtension);
            try {
                LibTdl libTdl = new LibTdl();
                // 判断上传到哪个库
                BucketLibType bucketLibType = BucketLibType.getByValue(libCode);
                if (bucketLibType != null) {
                    switch (bucketLibType) {
                        case ROLE_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "role/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.ROLE_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/role/" + modifiedFilename);
                            break;
                        case DEVICE_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "device/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.DEVICE_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/device/" + modifiedFilename);
                            break;
                        case MATERIAL_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "material/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.MATERIAL_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/material/" + modifiedFilename);
                            break;
                        case METHOD_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "method/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.METHOD_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/method/" + modifiedFilename);
                            break;
                        case ENVIRONMENT_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "environment/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.ENVIRONMENT_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/environment/" + modifiedFilename);
                            break;
                        case SERVICE_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "service/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.SERVICE_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/service/" + modifiedFilename);
                            break;
                        case SCENE_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "scene/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.SCENE_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/scene/" + modifiedFilename);
                            break;
                        case SCENEUNIT_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "sceneunit/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.SCENEUNIT_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/sceneunit/" + modifiedFilename);
                            break;
                        case DOMAIN_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "domain/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.DOMAIN_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/domain/" + modifiedFilename);
                            break;
                        case PAGECOMP_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "pagecomp/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.PAGECOMP_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/pagecomp/" + modifiedFilename);
                            break;
                        case PAGELOGICCOMP_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "pagelogiccomp/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.PAGELOGICCOMP_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/pagelogiccomp/" + modifiedFilename);
                            break;
                        case BUSILOGICCOMP_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "busilogiccomp/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.BUSILOGICCOMP_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/busilogiccomp/" + modifiedFilename);
                            break;
                        case SERVCOMP_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "servcomp/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.SERVCOMP_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/servcomp/" + modifiedFilename);
                            break;
                        case PAGE_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "page/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.PAGE_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/page/" + modifiedFilename);
                            break;
                        case PAGELOGIC_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "pagelogic/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.PAGELOGIC_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/pagelogic/" + modifiedFilename);
                            break;
                        case BUSILOGIC_BUCKET:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "busilogic/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.BUSILOGIC_BUCKET.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/busilogic/" + modifiedFilename);
                            break;
                        case DATA_MODEL:
                            minIOUtils.uploadFile(BucketLibType.TEMP_BUCKET.toString(), "datamodel/" + modifiedFilename, file.getInputStream());
                            libTdl.setLibCode(BucketLibType.DATA_MODEL.toString());
                            libTdl.setStorePath(BucketLibType.TEMP_BUCKET + "/datamodel/" + modifiedFilename);
                            break;
                        default:
                            result.setMsg("上传失败，库不存在");
                            return result;
                    }
                    
                    
                    // 构件库比其他临时库多一个预览图字段（排除页面组件）
//                    if (bucketLibType.equals(BucketLibType.PAGELOGICCOMP_BUCKET)
//                            || bucketLibType.equals(BucketLibType.BUSILOGICCOMP_BUCKET) || bucketLibType.equals(BucketLibType.SERVCOMP_BUCKET)) {
                        // 将上传的图片文件转换为字节数组
                    if (compImg != null) {
                    	byte[] imageBytes = compImg.getBytes();
                        // 将字节数组进行 Base64 编码
                        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                        String imgString = "data:image/png;base64," + base64Image;
                        libTdl.setCompImg(imgString);
                    }
                        
//                    }
                    libTdl.setId(IdUtil.getSnowflakeNextIdStr());
                    libTdl.setOrgFile(fileName);
                    libTdl.setIsDeal("N");
                    libTdl.setStatus(ResMgrStatus.TO_BE_SUBMITTED.toString());
                    libTdl.setCreationIp(request.getRemoteAddr());
                    libTdl.setCreatedBy(user != null && CharSequenceUtil.isNotEmpty(user.getUserid())? user.getUserid() : "developer");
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
        }
        return result;
    }

    /**
     * @return result || created at 2023/8/21 18:06
     * @author WZY
     * @describe 提交临时表的资源库
     * @params idMap, request
     */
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
            //去除带存储桶的文件路径
            String objectName = storePath.substring(storePath.indexOf("/") + 1);
            String targetFold = parameterCfg.getDownTmpPath() + System.currentTimeMillis();
            // 解压缩文件到配置的临时目录存储
            Map<String, Object> fileMap = analysisResService.decompressZipRes(BucketLibType.TEMP_BUCKET.toString(), objectName,targetFold);
            List<Conflict> conflictList = analysisResService.analysisConflict(fileMap, objectName,targetFold);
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

    /**
     * @return result || created at 2023/8/22 9:54
     * @author WZY
     * @describe 删除临时表的资源库
     * @params idMap
     */
    public Result deleteLibTdl(Map<String, Object> idMap) throws Exception {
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
            if (libTdl.getStatus().equals(ResMgrStatus.PENDING_APPROVAL.toString())
                    || libTdl.getStatus().equals(ResMgrStatus.PASSED.toString())) {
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
        minIOUtils.removeFiles(BucketLibType.TEMP_BUCKET.toString(), objectNameList);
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
