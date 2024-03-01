package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.*;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.*;
import com.sunsheen.mom.base.source.pojo.metadata.*;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import io.micrometer.common.util.StringUtils;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class AnalysisResService {
    private MinIOUtils minIOUtils;
    private final static String ZIP_SUFFIX = ".hpk";
    private final static String HANDLE_TYPE_COVER = "cover";
    private final static String HANDLE_TYPE_CREATE = "create";
    private final static String NPM_CODE_SUFFIX = ".npmcode.zip";

    @Resource
    private MinIoClientConfig minIoClientConfig;
    @Resource
    private CommonParameterCfg parameterCfg;
    @Resource
    private ConflictMapper conflictMapper;
    @Resource
    private DomainMapper domainMapper;
    @Resource
    private SceneMapper sceneMapper;
    @Resource
    private CompMapper compMapper;
    @Resource
    private SceneUnitMapper sceneUnitMapper;
    @Resource
    private PageLogicMapper pageLogicMapper;
    @Resource
    private LibTdlMapper libTdlMapper;
    @Resource
    private DataModelMapper dataModelMapper;
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private FuncServMapper funcServMapper;
    @Resource
    private PageMapper pageMapper;
    @Resource
    private RelMapper relMapper;

    @Resource
    private DataSourceTransactionManager transactionManager;
    private DefaultTransactionDefinition transactionDefinition;
    private TransactionStatus transactionStatus;


    /**
     * @return java.util.Map || created at 2023/8/18 9:25 //返回文件名对应文件内容的Map
     * @author LQ
     * @Describe 拉取Minio中的压缩文件解压到本地并读取
     * @params [bucketName, filePath]
     */
    public Map<String, Object> decompressZipRes(String bucketName, String filePath, String targetFold) throws Exception {
        Map<String, Object> retMap = new ConcurrentHashMap<String, Object>();
        if (this.minIOUtils == null) {
            this.minIOUtils = new MinIOUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(), minIoClientConfig.getSecretKey());
        }
        InputStream is = minIOUtils.getObject(bucketName, filePath);
//        ZipInputStream zipInputStream=new ZipInputStream(is,Charset.forName("GBK"));
        ZipUtil.unzip(is, new File(targetFold), Charset.forName("GBK"));
        String unzipFoldName = (filePath.contains("/") ? filePath.substring(filePath.lastIndexOf("/") + 1) : filePath).replace(ZIP_SUFFIX, "");

        String unzipFold = targetFold + File.separator + (unzipFoldName.contains(".") ? unzipFoldName.substring(0, unzipFoldName.indexOf(".")) : unzipFoldName);
        if (!FileUtil.exist(unzipFold)) {
            unzipFold = targetFold;
        }
        List<File> files = FileUtil.loopFiles(unzipFold);
        if (files.size() == 0) {
            throw new Exception("压缩格式有误，请检查是否为zip压缩格式或者压缩包的中是否至少包含了一层目录");
        }
        for (File file : files) {
            if (file.getName().endsWith(".zip") || file.getName().endsWith(".hpk")) {
                retMap.put(file.getPath().replaceAll("\\\\", "/").split(targetFold)[1].substring(1), new FileInputStream(file));
            } else {
                retMap.put(file.getPath().replaceAll("\\\\", "/").split(targetFold)[1].substring(1), FileUtil.readUtf8String(file));
            }
        }
//        FileUtil.del(targetFold);

        return retMap;
    }
    /********************************************************************************根据上传的临时文件进行与现有库比对获取各对象的冲突信息*******************************************************************************/
    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/22 14:12
     * @author LQ
     * @Describe 分析冲突信息形成冲突列表
     * @params [fileMap]
     */
    public List<Conflict> analysisConflict(Map<String, Object> fileMap, String filePath, String targetPath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        for (String key : fileMap.keySet()) {
            int last2Index = StrUtil.lastIndexOf(key, ".", 2, false) >= 1 ? (StrUtil.lastIndexOf(key, ".", 2, false) - 1) : 0;
            FileSuffixEnum suffixEnum = FileSuffixEnum.getByContainsValue(key.substring(last2Index, StrUtil.lastIndexOf(key, ".", 1, false)));
            FileEndEnum fileEndEnum = FileEndEnum.getByValue(key.substring(key.lastIndexOf(".")));
            //suffixEnum不为空并且为info时
            if (suffixEnum != null && fileEndEnum != null && fileEndEnum.equals(FileEndEnum.INFO)) {
                String replace = key.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString());
                switch (suffixEnum) {
                    case DOMAIN:
                        conflicts.addAll(analysisDomainConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    case SCENE:
                        conflicts.add(analysisSceneConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    case SCENE_UNIT:
                        conflicts.add(analysisSceneUnitConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    case OBJ_ROLE:
                        conflicts.add(analysisObjRoleConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    case OBJ_DEVICE:
                        conflicts.add(analysisObjDeviceConflict(fileMap.get(key).toString(), filePath));
                        break;
                    case OBJ_METERIAL:
                        conflicts.add(analysisObjMeterialConflict(fileMap.get(key).toString(), filePath));
                        break;
                    case OBJ_METHOD:
                        conflicts.add(analysisObjMethodConflict(fileMap.get(key).toString(), filePath));
                        break;
                    case OBJ_DATA:
                        conflicts.add(analysisObjDataConflict(key, fileMap.get(key).toString(), fileMap.get(replace).toString(), filePath));
                        break;
                    case OBJ_ENVIRONMENT:
                        conflicts.add(analysisObjEnvirConflict(fileMap.get(key).toString(), filePath));
                        break;
                    case COMPONENT_PAGE:
                        if (fileMap.get(key).toString().trim().contains("\"meta\"")) {
                            conflicts.addAll(analysisPageCompConflict(key, fileMap.get(key).toString(), filePath));
                        } else {
                            //参数：本地文件路径，解析出来的文件内容，文件系统中向导路径
                            conflicts.addAll(analysisPageCompConflict(key, fileMap.get(key).toString(), fileMap.get(replace).toString(), filePath));
                        }
                        break;
                    case COMPONENT_PAGELOGIC:
                        conflicts.add(analysisLogicCompConflict(key, fileMap.get(key).toString(), fileMap.get(replace).toString(), filePath));
                        break;
                    case COMPONENT_SERVICE:
                        conflicts.add(analysisServiceCompConflict(fileMap.get(key).toString(), filePath));
                        break;
                    case COMPONENT_BUSLOGIC:
                        conflicts.add(analysisBusiLogicCompConflict(fileMap.get(key).toString(), filePath));
                        break;
                    case SERVICE:
                        conflicts.addAll(analysisServiceConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    case DATA_MODEL:
                        conflicts.add(analysisDataModelConflict(key, fileMap.get(key).toString(), fileMap.get(replace).toString(), filePath));
                        break;
                    case PAGE:
                        conflicts.addAll(analysisPageConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    case PAGELOGIC:
                        conflicts.addAll(analysisPageLogicConflict(key, fileMap.get(key).toString(), filePath));
                        break;
                    default:
                        throw new Exception("无法找到对应文件的解析方法");
                }
                //如果是npm的源码压缩包则直接上传导源码库中
            } else if (key.endsWith(NPM_CODE_SUFFIX)) {
                if (!minIOUtils.bucketExists(BucketLibType.NPM_CODE_BUCKET.toString())) {
                    minIOUtils.createBucket(BucketLibType.NPM_CODE_BUCKET.toString());
                    minIOUtils.setBucketVersioning(BucketLibType.NPM_CODE_BUCKET.toString());
                }
                FileInputStream is = (FileInputStream) fileMap.get(key);
                minIOUtils.uploadFile(BucketLibType.NPM_CODE_BUCKET.toString(), key.substring(key.lastIndexOf("/") + 1), is);
                is.close();
            }
        }
        FileUtil.del(targetPath);
        return conflicts;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/11/6 16:21
     * @author LQ
     * @Describe 解析页面获取冲突信息
     * @params [relativePath, info, filePath]
     */
    private List<Conflict> analysisPageConflict(String relativePath, String info, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        PageMetadata pageMetadata = BeanUtil.mapToBean(JSON.parseObject(info), PageMetadata.class, true, CopyOptions.create());
        conflict.setResIml(JSONUtil.toJsonStr(pageMetadata.getReference()));
        conflict.setResContent(info);
        conflict.setId(UUID.randomUUID().toString());
        Page page = describeToPage(pageMetadata);
        String minioStorPath = page.getPageStorePath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.PAGE_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.PAGE_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.PAGE_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    Page pageTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), Page.class, true, CopyOptions.create());
                    isEq = page.equals(pageTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(page.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.PAGE.toString());
        conflict.setResId(page.getPageId());
        conflicts.add(conflict);
        /****************************************获取页面组件列表的冲突信息*****************************************/
//        List<PageCompMetadata> pageCompMetadatas = pageMetadata.getComponent()!=null?pageMetadata.getComponent():new ArrayList<>();
//        for (PageCompMetadata compMetadata : pageCompMetadatas) {
//            CompPage compPage = describeToCompPage(compMetadata);
//            Conflict compConflict = new Conflict();
//            compConflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
//            compConflict.setOrgFilepath(filePath);
//            compConflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
//            compConflict.setResContent(JSONUtil.toJsonStr(compMetadata));
//            compConflict.setResFilepath(compPage.getPagePath());
//            compConflict.setId(UUID.randomUUID().toString());
//            //判断页面组件的存储桶是否存在
//            if (minIOUtils.bucketExists(BucketLibType.PAGECOMP_BUCKET.toString())) {
//                //判断存储的对象是否存在
//                if (minIOUtils.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioStorPath)) {
//                    //获取页面组件的内容比对
//                    InputStream is = minIOUtils.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioStorPath);
//                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
//                    boolean isEq = true;
//                    //如果获取的文件内容不为空
//                    if (StringUtils.isNotEmpty(content)) {
//                        PageCompMetadata pageCompTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), PageCompMetadata.class, true, CopyOptions.create());
//                        isEq = compPage.equals(pageCompTarget);
//                    } else {
//                        isEq = false;
//                    }
//                    compConflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
//                    compConflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
//                } else {
//                    compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                    compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//                }
//            } else {
//                compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//            }
//            compConflict.setConfVersion(compPage.getPageVersion() + "");
//            compConflict.setCreatedBy("system");
//            compConflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            compConflict.setCreationIp(Ipv4Util.LOCAL_IP);
//            compConflict.setResType(ResLibType.PAGE_COMP.toString());
//            compConflict.setResId(compPage.getPageId());
//            conflicts.add(compConflict);
//        }
        //不需要解析页面组件后只要关联关系
//        JSONObject resIml=JSONObject.fromObject(pageMetadata.getReference());
//        resIml.put("components", pageMetadata.getComponent()!=null?pageMetadata.getComponent():new ArrayList<>());
//        conflict.setResIml(JSONUtil.toJsonStr(resIml));
        return conflicts;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/11/6 16:21
     * @author LQ
     * @Describe 解析页面逻辑流获取冲突信息
     * @params [relativePath, info, filePath]
     */
    private List<Conflict> analysisPageLogicConflict(String relativePath, String info, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        PageFlowMetadata flowMetadata = BeanUtil.mapToBean(JSON.parseObject(info), PageFlowMetadata.class, true, CopyOptions.create());
        conflict.setResIml(JSONUtil.toJsonStr(flowMetadata.getReference()));
        conflict.setResContent(info);
        conflict.setId(UUID.randomUUID().toString());
        PageLogic pageLogic = describeToPageLogic(flowMetadata);
        String minioStorPath = pageLogic.getLogiStorePath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.PAGE_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.PAGE_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.PAGE_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    PageLogic pagelogicTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), PageLogic.class, true, CopyOptions.create());
                    isEq = pageLogic.equals(pagelogicTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(pageLogic.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.PAGE_LOGIC.toString());
        conflict.setResId(pageLogic.getLogiId());
        conflicts.add(conflict);
//        /****************************************获取页面组件列表的冲突信息*****************************************/
//        List<PageFlowCompMetadata> pageFlowCompMetadatas = flowMetadata.getComponent()!=null?flowMetadata.getComponent():new ArrayList<>();
//        for (PageFlowCompMetadata compMetadata : pageFlowCompMetadatas) {
//            CompPagelogic compPagelogic = describeToCompPageLogic(compMetadata);
//            Conflict compConflict = new Conflict();
//            compConflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
//            compConflict.setOrgFilepath(filePath);
//            compConflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
//            compConflict.setResContent(JSONUtil.toJsonStr(compMetadata));
//            compConflict.setResFilepath(compPagelogic.getPagelogicPath());
//            compConflict.setId(UUID.randomUUID().toString());
//            //判断逻辑流组件的存储桶是否存在
//            if (minIOUtils.bucketExists(BucketLibType.PAGELOGICCOMP_BUCKET.toString())) {
//                //判断存储的对象是否存在
//                if (minIOUtils.isObjectExist(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath)) {
//                    //获取逻辑流构件的内容比对
//                    InputStream is = minIOUtils.getObject(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath);
//                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
//                    boolean isEq = true;
//                    //如果获取的文件内容不为空
//                    if (StringUtils.isNotEmpty(content)) {
//                        CompPagelogic pageFlowCompTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), CompPagelogic.class, true, CopyOptions.create());
//                        isEq = compPagelogic.equals(pageFlowCompTarget);
//                    } else {
//                        isEq = false;
//                    }
//                    compConflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
//                    compConflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
//                } else {
//                    compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                    compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//                }
//            } else {
//                compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//            }
//            compConflict.setConfVersion(compPagelogic.getPagelogicVersion() + "");
//            compConflict.setCreatedBy("system");
//            compConflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            compConflict.setCreationIp(Ipv4Util.LOCAL_IP);
//            compConflict.setResType(ResLibType.PAGE_LOGIC_COMP.toString());
//            compConflict.setResId(compPagelogic.getPagelogicId());
//            conflicts.add(compConflict);
//        }
//        JSONObject resIml=JSONObject.fromObject(flowMetadata.getReference());
//        resIml.put("components",flowMetadata.getComponent()!=null?flowMetadata.getComponent():new ArrayList<>());
//        conflict.setResIml(JSONUtil.toJsonStr(resIml));
        return conflicts;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/10/20 13:46
     * @author LQ
     * @Describe 解析获取对象模型的冲突信息
     * @params [relativePath, info, iml, filePath]
     */
    private Conflict analysisObjDataConflict(String relativePath, String info, String iml, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        conflict.setResIml(iml);
        conflict.setResContent(info);
        DataMetadata dataBasedata = BeanUtil.mapToBean(JSON.parseObject(info), DataMetadata.class, true, CopyOptions.create());
        BusiDocument busiDocument = describeToBusiDocument(dataBasedata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = busiDocument.getDocuStorePath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.DATA_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.DATA_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.DATA_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    BusiDocument busiDocumentTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), BusiDocument.class, true, CopyOptions.create());
                    isEq = busiDocument.equals(busiDocumentTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(busiDocument.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.OBEJCT_DATA.toString());
        conflict.setResId(busiDocument.getDocuCode());
        return conflict;
    }


    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/10/20 11:02
     * @author LQ
     * @Describe 解析获取数据模型的冲突信息
     * @params [relativePath, info, iml, filePath]
     */
    private Conflict analysisDataModelConflict(String relativePath, String info, String iml, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        conflict.setResIml(iml);
        conflict.setResContent(info);
        InfoFileMetadata infoFileMetadata = BeanUtil.mapToBean((StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), InfoFileMetadata.class, true, CopyOptions.create());
        ImlFileMetadata imlFileMetadata = BeanUtil.mapToBean((StringUtils.isEmpty(iml) ? JSONUtil.createObj() : JSONUtil.parseObj(iml)), ImlFileMetadata.class, true, CopyOptions.create());
        DataModelMain dataModelMain = describeToDataModel(infoFileMetadata.getDescribe(), imlFileMetadata.getDescribe());
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = dataModelMain.getDtmdStorPath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.DATA_MODEL.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.DATA_MODEL.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.DATA_MODEL.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    DataModelMain dataModelTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), DataModelMain.class, true, CopyOptions.create());
                    isEq = dataModelMain.equals(dataModelTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(dataModelMain.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.DATA_MODEL.toString());
        conflict.setResId(dataModelMain.getDtmdCode());
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 14:13
     * @author LQ
     * @Describe 获取服务入库时的冲突信息
     * @params [s]
     */
    private List<Conflict> analysisServiceConflict(String relativePath, String info, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();

        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        ServiceMetadata serviceMetadata = BeanUtil.mapToBean(JSON.parseObject(info), ServiceMetadata.class, true, CopyOptions.create());
        conflict.setResIml(JSONUtil.toJsonStr(serviceMetadata.getReference()));
        conflict.setResContent(info);
        FuncServ funcServ = describeToService(serviceMetadata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = funcServ.getStorePath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.SERVICE_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    FuncServ servTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), FuncServ.class, true, CopyOptions.create());
                    isEq = funcServ.equals(servTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(funcServ.getVersion() + "");
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.SERVICE.toString());
        conflict.setResId(funcServ.getId());
        conflicts.add(conflict);
//        /****************************************获取服务构件列表的冲突信息*****************************************/
//        List<ServiceCompMetadata> serviceCompMetadatas = serviceMetadata.getComponent() != null ? serviceMetadata.getComponent() : new ArrayList<ServiceCompMetadata>();
//        for (ServiceCompMetadata compMetadata : serviceCompMetadatas) {
//            CompServ compServ = describeToCompSerivce(compMetadata);
//            Conflict compConflict = new Conflict();
//            compConflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
//            compConflict.setOrgFilepath(filePath);
//            compConflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
//            compConflict.setResContent(JSONUtil.toJsonStr(compMetadata));
//            compConflict.setResFilepath(compServ.getServPath());
//            compConflict.setId(UUID.randomUUID().toString());
//            //判断页面组件的存储桶是否存在
//            if (minIOUtils.bucketExists(BucketLibType.SERVCOMP_BUCKET.toString())) {
//                //判断存储的对象是否存在
//                if (minIOUtils.isObjectExist(BucketLibType.SERVCOMP_BUCKET.toString(), minioStorPath)) {
//                    //获取页面组件的内容比对
//                    InputStream is = minIOUtils.getObject(BucketLibType.SERVCOMP_BUCKET.toString(), minioStorPath);
//                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
//                    boolean isEq = true;
//                    //如果获取的文件内容不为空
//                    if (StringUtils.isNotEmpty(content)) {
//                        ServiceCompMetadata servCompTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), ServiceCompMetadata.class, true, CopyOptions.create());
//                        isEq = compServ.equals(servCompTarget);
//                    } else {
//                        isEq = false;
//                    }
//                    compConflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
//                    compConflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
//                } else {
//                    compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                    compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//                }
//            } else {
//                compConflict.setConfType(ConflictType.NOT_FOUND.toString());
//                compConflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
//            }
//            compConflict.setConfVersion(compServ.getServVersion() + "");
//            compConflict.setCreatedBy("system");
//            compConflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            compConflict.setCreationIp(Ipv4Util.LOCAL_IP);
//            compConflict.setResType(ResLibType.SERV_COMP.toString());
//            compConflict.setResId(compServ.getServId());
//            conflicts.add(compConflict);
//        }
        //不解析构件只要关联关系
//        JSONObject resIml=JSONObject.fromObject(serviceMetadata.getReference());
//        resIml.put("components",serviceMetadata.getComponent()!=null?serviceMetadata.getComponent():new ArrayList<>());
//        conflict.setResIml(JSONUtil.toJsonStr(resIml));
        return conflicts;
    }


    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装业务逻辑构件的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisBusiLogicCompConflict(String s, String filePath) {
        Conflict conflict = new Conflict();
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装服务构件的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisServiceCompConflict(String s, String filePath) {
        Conflict conflict = new Conflict();
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装页面逻辑流构件的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisLogicCompConflict(String relativePath, String info, String iml, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        conflict.setResIml(iml);
        conflict.setResContent(info);
        PageFlowCompMetadata pageFlowCompMetadata = BeanUtil.mapToBean(JSON.parseObject(info), PageFlowCompMetadata.class, true, CopyOptions.create());
        CompPagelogic compPagelogic = describeToCompPageLogic(pageFlowCompMetadata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = compPagelogic.getPagelogicPath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.PAGELOGIC_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.PAGELOGIC_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.PAGELOGIC_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    CompPagelogic compPagelogicTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), CompPagelogic.class, true, CopyOptions.create());
                    isEq = compPagelogic.equals(compPagelogicTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(compPagelogic.getPagelogicVersion() + "");
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.PAGE_LOGIC_COMP.toString());
        conflict.setResId(compPagelogic.getPagelogicCode());
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装页面组件的冲突信息，返回冲突实体
     * @params [relativePath, s, filepath]
     */
    private List<Conflict> analysisPageCompConflict(String relativePath, String info, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        //把解析出来的文件内容转化为工具端的页面组件实例
        NpmPageCompMetadata npmPageCompMetadata = BeanUtil.mapToBean((StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), NpmPageCompMetadata.class, true, CopyOptions.create());
        //构件类型冲突
        Conflict conflict = new Conflict();
        conflict.setResFilepath(relativePath);
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        conflict.setId(UUID.randomUUID().toString());
        conflict.setResContent(JSONUtil.toJsonStr(npmPageCompMetadata));
        CompType compType = compMapper.getCompTypeById(npmPageCompMetadata.getCode());
        DecimalFormat decimalFormat = new DecimalFormat("#.##");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowTime = sdf.format(new Date());
        if (compType != null) {
            conflict.setConfType(ConflictType.VERSION_INCONSISTENCY.toString());
            conflict.setConfCause(ConflictType.VERSION_INCONSISTENCY_TEXT.toString());
            //原文件的大小和创建时间
            conflict.setOrgSize(decimalFormat.parse((JSONUtil.toJsonStr(compType).getBytes().length / 1024d) + "").doubleValue());
            conflict.setOrgCtime(compType.getCreationDate());
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion("");
        conflict.setCreatedBy("system");
        conflict.setCreationDate(nowTime);
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.COMP_TYPE.toString());
        conflict.setResId(npmPageCompMetadata.getCode());
        conflict.setNpmCodeAddr(BucketLibType.NPM_CODE_BUCKET + "/" + npmPageCompMetadata.getCode() + ".npmcode.zip");
        conflict.setNowSize(decimalFormat.parse(info.getBytes().length / 1024d + "").doubleValue());
        conflict.setNowCtime(nowTime);
        conflicts.add(conflict);
        //构件冲突
        if (npmPageCompMetadata.getChildren() != null) {
            //遍历查看组件是否存储
            for (PageCompMetadata compMetadata : npmPageCompMetadata.getChildren()) {
                CompPage compPage = describeToCompPage(compMetadata);
                conflict = new Conflict();
                conflict.setResFilepath(compPage.getPagePath());
                conflict.setResFilename(compPage.getPageCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
                conflict.setOrgFilepath(filePath);
                conflict.setId(UUID.randomUUID().toString());
                compMetadata.getMeta().setOrgCodeAddr(filePath + "/" + compPage.getPageCode() + ".npmcode.zip");
                conflict.setResContent(JSONUtil.toJsonStr(compMetadata));
                //把上级类型的code给下级的构件信息中
                compMetadata.getReference().setBelong(npmPageCompMetadata.getCode());
                /***********当前这个设置有问题，待调整*********/
                conflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
                //判断页面构件的存储桶是否存在
                if (minIOUtils.bucketExists(BucketLibType.PAGECOMP_BUCKET.toString())) {
                    String minioPath = compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO;
                    conflict.setResFilename(compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
                    if (minIOUtils.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath)) {
                        //获取页面组件的内容比对
                        InputStream is = minIOUtils.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath);
                        String content = IoUtil.read(is, Charset.forName("UTF-8"));
                        //获取存储在文件系统中的文件
                        CompPage compPageTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), CompPage.class, true, CopyOptions.create());
                        //判断当前组件是否冲突
                        boolean isEq = compPageTarget.equals(compPage);
                        conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                        conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
                        conflict.setOrgSize(decimalFormat.parse((JSONUtil.toJsonStr(compPageTarget).getBytes().length / 1024d) + "").doubleValue());
                        conflict.setOrgCtime(compPageTarget.getCreationDate());
                    } else {
                        conflict.setConfType(ConflictType.NOT_FOUND.toString());
                        conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
                    }
                } else {
                    conflict.setConfType(ConflictType.NOT_FOUND.toString());
                    conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
                }
                conflict.setNpmCodeAddr(BucketLibType.NPM_CODE_BUCKET + "/" + npmPageCompMetadata.getCode() + ".npmcode.zip");
                conflict.setNowSize(decimalFormat.parse(JSONUtil.toJsonStr(compPage).getBytes().length / 1024d + "").doubleValue());
                conflict.setNowCtime(nowTime);
                conflict.setConfVersion("");
                conflict.setCreatedBy("system");
                conflict.setCreationDate(nowTime);
                conflict.setCreationIp(Ipv4Util.LOCAL_IP);
                conflict.setResType(ResLibType.PAGE_COMP.toString());
                conflict.setResId(compPage.getPageId());
                conflicts.add(conflict);
            }
        }
        return conflicts;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装页面组件的冲突信息，返回冲突实体
     * @params [relativePath, s, filepath]
     */
    private List<Conflict> analysisPageCompConflict(String relativePath, String info, String iml, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        //把解析出来的文件内容转化为工具端的页面组件实例
        PageCompViewTool pageCompViewTool = BeanUtil.mapToBean((StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), PageCompViewTool.class, true, CopyOptions.create());
//        String minioStorPath = conflict.getResFilepath().substring(StringUtils.lastOrdinalIndexOf(conflict.getResFilepath(), "/", 2) + 1);
//        String[] paths = SceneSubFold.SCENE_UNIT.toString().split("/");
        //将page_flow目录替换为页面逻辑流的编码（文件夹）
//        minioStorPath = minioStorPath.replace(paths[paths.length - 1], conflict.getResFilename().split(FileSuffixEnum.COMPONENT_PAGE.toString())[0]);
        List<PageCompViewTool> compViewTools = new ArrayList<>();
        //获取组合组件下所以的基础组件
        getPageComps(pageCompViewTool, compViewTools);
        //遍历查看组件是否存储
        for (PageCompViewTool compViewTool : compViewTools) {
            Conflict conflict = new Conflict();
            conflict.setResFilepath(relativePath);
            conflict.setOrgFilepath(filePath);
            conflict.setId(UUID.randomUUID().toString());
            conflict.setResContent(JSON.toJSONString(compViewTool));
            /***********当前这个设置有问题，待调整*********/
            conflict.setResIml(iml);
            //判断页面构件的存储桶是否存在
            if (minIOUtils.bucketExists(BucketLibType.PAGECOMP_BUCKET.toString())) {
                String minioPath = compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO;
                conflict.setResFilename(compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
                if (minIOUtils.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath)) {
                    //获取页面组件的内容比对
                    InputStream is = minIOUtils.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath);
                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
                    //获取存储在文件系统中的文件
                    PageCompViewTool pageCompViewToolTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), PageCompViewTool.class, true, CopyOptions.create());
                    //判断当前组件是否冲突
                    boolean isEq = compViewTool.equals(pageCompViewToolTarget);
                    conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                    conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
                } else {
                    conflict.setConfType(ConflictType.NOT_FOUND.toString());
                    conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
                }
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
            conflict.setConfVersion("");
            conflict.setCreatedBy("system");
            conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            conflict.setCreationIp(Ipv4Util.LOCAL_IP);
            conflict.setResType(ResLibType.PAGE_COMP.toString());
            conflict.setResId(compViewTool.getId());
            conflicts.add(conflict);
        }
        return conflicts;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装对象-环的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisObjEnvirConflict(String s, String filePath) {
        Conflict conflict = new Conflict();
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装对象-法的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisObjMethodConflict(String s, String filePath) {
        Conflict conflict = new Conflict();
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装对象-料的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisObjMeterialConflict(String s, String filePath) {
        Conflict conflict = new Conflict();
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装对象-机的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisObjDeviceConflict(String s, String filePath) {
        Conflict conflict = new Conflict();
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装对象-人的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisObjRoleConflict(String relativePath, String info, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        RoleMetadata roleMetadata = BeanUtil.mapToBean(JSON.parseObject(info), RoleMetadata.class, true, CopyOptions.create());
        conflict.setResIml(JSONUtil.toJsonStr(roleMetadata.getReference()));
        conflict.setResContent(JSONUtil.toJsonStr(roleMetadata));
        ObjRole role = describeToRole(roleMetadata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = role.getStorPath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.SCENEUNIT_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    ObjRole roleTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), ObjRole.class, true, CopyOptions.create());
                    isEq = role.equals(roleTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(role.getVersion() + "");
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.OBJECT_ROLE.toString());
        conflict.setResId(role.getCode());
        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装场景单元的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisSceneUnitConflict(String relativePath, String info, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        SceneUnitMetadata sceneUnitMetadata = BeanUtil.mapToBean(JSON.parseObject(info), SceneUnitMetadata.class, true, CopyOptions.create());
        conflict.setResIml(JSONUtil.toJsonStr(sceneUnitMetadata.getReference()));
        conflict.setResContent(JSONUtil.toJsonStr(sceneUnitMetadata));
        SceneUnit sceneUnit = describeToSceneUnit(sceneUnitMetadata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = sceneUnit.getUnitStorPath();
        conflict.setResFilepath(minioStorPath);
        //判断场景单元（页面）的存储桶是否存在
        if (minIOUtils.bucketExists(BucketLibType.SCENEUNIT_BUCKET.toString())) {
            //判断存储的对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
                //获取场景单元的内容比对
                InputStream is = minIOUtils.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    SceneUnit sceneUnitTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), SceneUnit.class, true, CopyOptions.create());
                    isEq = sceneUnit.equals(sceneUnitTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(sceneUnit.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.SCENE_UNIT.toString());
        conflict.setResId(sceneUnit.getUnitCode());

        return conflict;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:49
     * @author LQ
     * @Describe 解析组装域的冲突信息，返回冲突实体
     * @params [s]
     */
    private List<Conflict> analysisDomainConflict(String relativePath, String info, String filePath) throws Exception {

        List<Conflict> retConflicts = new ArrayList<>();
        if (StringUtils.isNotEmpty(info)) {

            Map domainJson = JSON.parseObject(info);
            //遍历domain.domn.info文件中的key
            for (Object domainCode : domainJson.keySet()) {
                //获取BaseMetaData对象
                BaseMetadata domainMetadata = BeanUtil.mapToBean(JSON.parseObject(domainCode.toString()), BaseMetadata.class, true, CopyOptions.create());
                //得到对象的描写信息和引用信息
                String tempInfo = domainMetadata.getMeta() != null ? domainMetadata.getMeta().toString() : "";
                String tempIml = domainMetadata.getReference() != null ? JSONUtil.toJsonStr(domainMetadata.getReference()) : "";

                Conflict conflict = new Conflict();
                conflict.setResFilepath(relativePath);
                conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
                conflict.setOrgFilepath(filePath);
                conflict.setResContent(JSONUtil.toJsonStr(domainMetadata));
                conflict.setResIml(tempIml);
                Domain domain = describeToDomain(domainMetadata);
                //冲突ID
                conflict.setId(UUID.randomUUID().toString());
                String minioStorPath = domain.getDomnStorPath();
                conflict.setResFilepath(minioStorPath);
                //判断值设置冲突类型，判断是域
//        if (null == domain.getParDomnId() || "".equals(domain.getParDomnId())) {
                //如果域已经存在
                if (minIOUtils.isFolderExist(BucketLibType.DOMAIN_BUCKET.toString(), domain.getDomnCode())) {
                    //获取域的内容比对
                    InputStream is = minIOUtils.getObject(BucketLibType.DOMAIN_BUCKET.toString(), minioStorPath);
                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
                    boolean isEq = true;
                    //如果获取的文件内容不为空
                    if (StringUtils.isNotEmpty(content)) {
                        Domain domainTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), Domain.class, true, CopyOptions.create());
                        isEq = domain.equals(domainTarget);
                    } else {
                        isEq = false;
                    }
                    conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                    conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
                } else {
                    conflict.setConfType(ConflictType.NOT_FOUND.toString());
                    conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
                }
                conflict.setResType(ResLibType.DOAMIN.toString());
//        }
                conflict.setConfVersion(domain.getVersion());
                conflict.setCreatedBy("system");
                conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                conflict.setCreationIp(Ipv4Util.LOCAL_IP);
                conflict.setResId(domain.getDomnId());
                retConflicts.add(conflict);
            }
        }
        return retConflicts;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/8/22 11:50
     * @author LQ
     * @Describe 解析组装场景的冲突信息，返回冲突实体
     * @params [s]
     */
    private Conflict analysisSceneConflict(String relativePath, String info, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);

        //获取上传的临时文件中的对应内容并转化为scene对象
        SceneMetadata sceneMetaData = BeanUtil.mapToBean(JSON.parseObject(info), SceneMetadata.class, true, CopyOptions.create());
        conflict.setResContent(JSONUtil.toJsonStr(sceneMetaData));
        conflict.setResIml(JSONUtil.toJsonStr(sceneMetaData.getReference()));
        Scene scene = describeToScene(sceneMetaData);
        //冲突ID
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = scene.getScenStorPath();
        conflict.setResFilepath(minioStorPath);
        //如果存储桶scenebucket是否已经存在
        if (minIOUtils.bucketExists(BucketLibType.SCENE_BUCKET.toString())) {
            //判断场景的存储对象是否存在
            if (minIOUtils.isObjectExist(BucketLibType.SCENE_BUCKET.toString(), minioStorPath)) {
                //获取库中已存在的场景的内容进行比对
                InputStream is = minIOUtils.getObject(BucketLibType.SCENE_BUCKET.toString(), minioStorPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                boolean isEq = true;
                //如果获取的文件内容不为空
                if (StringUtils.isNotEmpty(content)) {
                    Scene sceneTarget = BeanUtil.mapToBean((StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), Scene.class, true, CopyOptions.create());
                    isEq = scene.equals(sceneTarget);
                } else {
                    isEq = false;
                }
                conflict.setConfType(!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
            } else {
                conflict.setConfType(ConflictType.NOT_FOUND.toString());
                conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
            }
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setResType(ResLibType.SCENE.toString());
        conflict.setConfVersion(scene.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResId(scene.getScenId());
        return conflict;
    }

    /**
     * @return int || created at 2023/8/25 11:24
     * @author LQ
     * @Describe 保存冲突信息到数据库
     * @params [conflicts]
     */
    @Transactional(rollbackFor = TransactionalException.class)
    public int addConflicts(List<Conflict> conflicts, String templibId) throws TransactionalException {
        int n = 0;
        try {
            n = conflictMapper.addConflicts(conflicts, templibId);
        } catch (Exception e) {
            throw new TransactionalException("保存冲突信息异常");
        }
        return n;
    }
    /********************************************************************************根据冲突信息进行审批入库操作*******************************************************************************/
    /**
     * @return void || created at 2023/8/29 10:21
     * @author LQ
     * @Describe 根据处理的冲突ID进行资源入库操作
     * @params [ids]
     */
//    @Transactional(rollbackFor = TransactionalException.class)
    public void inputLibByTempFileId(String ids, String templibId) throws TransactionalException {
        //手动事务管理
        transactionDefinition = new DefaultTransactionDefinition();
        // 创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);

        this.minIOUtils = new MinIOUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(), minIoClientConfig.getSecretKey());
        List<Domain> domains = new ArrayList<>();
        List<Scene> scenes = new ArrayList<>();
        List<SceneUnit> sceneunits = new ArrayList<>();
        //组件类型
        List<CompType> compTypes = new ArrayList<>();

        //场景单元和数据对象、角色、页面的关联关系
        List<RelEntity> unitAndLibRels = new ArrayList<>();
        List<CompPagelogic> pagelogiccomps = new ArrayList<>();
        List<PageLogic> pagelogics = new ArrayList<>();
        //页面逻辑流与页面逻辑流构件
        List<RelEntity> flowAndCompRels = new ArrayList<>();
        //逻辑流构件内部关联关系
        List<RelEntity> flowCompInnerRels = new ArrayList<>();

        List<DataModelMain> dataModels = new ArrayList<>();
        List<ObjRole> roles = new ArrayList<>();
        List<BusiDocument> datas = new ArrayList<>();

        List<FuncServ> servs = new ArrayList<>();
        List<CompServ> compServs = new ArrayList<>();
        //服务构件和业务逻辑流的关联关系
        List<RelEntity> compServAndFlowRels = new ArrayList<>();
        //服务与服务构件
        List<RelEntity> servAndCompRels = new ArrayList<>();
        //服务与服务构件
        List<RelEntity> servCompInnerRels = new ArrayList<>();

        //页面、页面组件、页面和组件关系、
        List<Page> pages = new ArrayList<>();
        List<CompPage> compPages = new ArrayList<>();
        //页面和组件的关联关系
        List<RelEntity> pageAndCompRels = new ArrayList<>();
        //页面组件内部关联关系
        List<RelEntity> pageCompInnerRels = new ArrayList<>();
        //页面组件和逻辑流的关联关系
        List<RelEntity> compPageAndFlowRels = new ArrayList<>();

        //获取冲突的信息
        List<Conflict> conflicts = conflictMapper.getConflictByIds(ids);
        //获取本次上传中的场景
        List<Conflict> sceneConflicts = conflictMapper.getSceneConflictsByTempFileId(templibId);
        AtomicReference<List<PageAndLogic>> pageAndLogicList = new AtomicReference<>();
        //解压获取到目标文件的内容
//        Map<String, String> dataMap = decompressZipRes(BucketLibType.TEMP_BUCKET.toString(), conflicts.get(0).getOrgFilepath());
        // 获取临时库中构件的预览图
        LibTdl libTdl = libTdlMapper.selectLibTdlById(templibId);
        String compImg = libTdl != null ? libTdl.getCompImg() : "";

        //只当有需要处理的文件，才能继续
        if (conflicts.size() == 0) {
            return;
        }
        List<PageAndLogic> tmplist = new ArrayList<>();
        try {
            for (Conflict conflict : conflicts) {

                PageAndLogic pageAndLogic = new PageAndLogic();
                //以字节流的方式保存到正式库中去
                String resType = conflict.getResType().contains("_") ? conflict.getResType().substring(conflict.getResType().lastIndexOf("_")) : conflict.getResType();
                ResLibType resLibType = ResLibType.getByValue(conflict.getResType());
                //比对的文件则是一级目录/文件
                String minioStorPath = conflict.getResFilepath().substring(StrUtil.lastIndexOf(conflict.getResFilepath(), "/", 2, false) + 1);
                switch (resLibType) {
                    case DOAMIN:
                        inputDomainLib(conflict, resType, minioStorPath, domains, transactionStatus);
                        break;
                    case SCENE:
                        inputSceneLib(conflict, resType, minioStorPath, scenes, transactionStatus);
                        break;
                    case SCENE_UNIT:
                        inputSceneUnitLib(conflict, resType, minioStorPath, sceneunits, unitAndLibRels, transactionStatus);
                        break;
                    case DATA_MODEL:
                        inputDataModelLib(conflict, resType, minioStorPath, dataModels, transactionStatus);
                        break;
                    case OBJECT_ROLE:
                        inputObjRoleLib(conflict, resType, minioStorPath, roles, transactionStatus);
                        break;
                    case OBEJCT_DATA:
                        inputObjDataLib(conflict, resType, minioStorPath, datas, transactionStatus);
                        break;
                    case PAGE:
                        inputPageLib(conflict, resType, minioStorPath, pages, pageAndCompRels, unitAndLibRels, transactionStatus);
                        break;
                    case SERVICE:
                        inputServiceLib(conflict, resType, minioStorPath, servs, servAndCompRels, transactionStatus);
                        break;
                    case PAGE_LOGIC:
                        inputPageLogicLib(conflict, resType, minioStorPath, pagelogics, compImg, flowAndCompRels, transactionStatus);
                        break;
                    case PAGE_LOGIC_COMP:
                        if (!conflict.getResContent().trim().contains("{\"meta\":")) {
                            inputPageLogicCompLib(conflict, resType, minioStorPath, pagelogiccomps, compImg, flowCompInnerRels, transactionStatus);
                        } else {
                            inputPageLogicCompLib(conflict, resType, minioStorPath, pagelogiccomps, flowCompInnerRels, transactionStatus);
                        }
                        break;
                    case PAGE_COMP:
                        if (!conflict.getResContent().trim().contains("{\"meta\":")) {
                            inputPageCompLib(conflict, resType, minioStorPath, compPages, compImg, pageCompInnerRels, transactionStatus);
                        } else {
                            inputPageCompLib(conflict, resType, minioStorPath, compPages, pageCompInnerRels, compPageAndFlowRels, transactionStatus);
                        }
                        break;
                    case SERV_COMP:
                        inputServCompLib(conflict, resType, minioStorPath, compServs, servCompInnerRels, compServAndFlowRels, transactionStatus);
                        break;
                    case COMP_TYPE:
                        inputCompTypeLib(conflict, resType, minioStorPath, compTypes, transactionStatus);
                        break;
                    default:
                        throw new Exception("暂未找到对应的类");
                }
                tmplist.add(pageAndLogic);
            }
            //批量执行新增域
            saveDamian(domains);
            //批量执行新增场景
            saveScene(scenes);
            //批量执行新增场景单元
            saveSceneUnit(sceneunits, unitAndLibRels);
            //批量保存页面信息
            savePages(pages, pageAndCompRels);
            //批量保存页面逻辑流信息
            savePageLogics(pagelogics, flowAndCompRels);
            //批量保存服务信息
            saveFuncServs(servs, servAndCompRels);
            //保存构件类型
            saveCompTypes(compTypes);
            //批量执行新增页面组件
            savePageComp(compPages, pageCompInnerRels);
            //批量执行新增页面逻辑流构件
            savePageLogicComp(pagelogiccomps, flowCompInnerRels);
            //批量保存服务构件
            saveServComp(compServs, servCompInnerRels);
            //批量保存数据模型信息
            saveDataModel(dataModels);
            //批量保存角色信息
            saveObjRole(roles);
            //批量保存数据对象信息
            saveObjData(datas);
            //提交事务
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            //回滚事务
            transactionManager.rollback(transactionStatus);
            e.printStackTrace();
            throw new TransactionalException("资源入库异常：" + e.getMessage());
        }
        //临时库中的压缩包是按照 打包的文件夹存储的
//        sceneConflicts.forEach(conflict -> {
//            String minioStorPath = conflict.getResFilepath().substring(StringUtils.lastOrdinalIndexOf(conflict.getResFilepath(), "/", 2) + 1);
//            //在场景下增加页面和逻辑流的关联关系
////            String page_pageFlowPath = conflict.getResFilepath().substring(0, conflict.getResFilepath().lastIndexOf("/")) + "/" + SceneSubFold.SCENE_PAGE_LOGIC_BUSINESS + "/.page_pageflow.iml";
////            //当关联关系文件不为空时
////            if (dataMap.get(page_pageFlowPath) != null && StringUtils.isNotEmpty(dataMap.get(page_pageFlowPath)) && !"[]".equals(dataMap.get(page_pageFlowPath))) {
////                pageAndLogicList.set(JSONUtil.toList((dataMap.get(page_pageFlowPath)), PageAndLogic.class));
////            } else {
//            pageAndLogicList.set(tmplist);
////            }
//            try {
//                inputScenePageAndLogicRels(minioStorPath, pageAndLogicList.get());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });

    }

    /**
     * @return void || created at 2023/10/23 15:53
     * @author LQ
     * @Describe 服务数据入库
     * @params [conflict, resType, minioStorPath, datas]
     */
    private void inputCompTypeLib(Conflict conflict, String resType, String minioStorPath, List<CompType> compTypes, TransactionStatus transactionStatus) throws Exception {
        try {
            NpmPageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), NpmPageCompMetadata.class, true, CopyOptions.create());
            CompType compType = describeToCompType(compMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                compMapper.updateCompTypeMaxVersion(compType);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compTypes.add(compType);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(compType).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(conflict.getResIml().getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            //回滚事务
            transactionManager.rollback(transactionStatus);
            e.printStackTrace();
            throw new TransactionalException("构件类型入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/23 15:53
     * @author LQ
     * @Describe 服务数据入库
     * @params [conflict, resType, minioStorPath, datas]
     */
    private void inputServiceLib(Conflict conflict, String resType, String minioStorPath, List<FuncServ> datas, List<RelEntity> rels, TransactionStatus transactionStatus) throws Exception {
        try {
            ServiceMetadata serviceMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), ServiceMetadata.class, true, CopyOptions.create());
            FuncServ service = describeToService(serviceMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                funcServMapper.updateFuncServMaxVersion(service);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                datas.add(service);
            }
            /*************服务中组装关联关系***************/
            List<ServiceCompMetadata> compMetadataList = service.getCompServices() != null ? service.getCompServices() : new ArrayList<>();
            for (ServiceCompMetadata compMetadata : compMetadataList) {
                RelEntity rel = new RelEntity();
                CompServ compServ = describeToCompSerivce(compMetadata);
                //如果是服务和服务组件的关系
                if ((StringUtils.isNotEmpty(compMetadata.getReference().getBelong()) && compMetadata.getReference().getBelong().startsWith(service.getCode())) || StringUtils.isEmpty(compMetadata.getReference().getBelong())) {
                    rel.setPreId(service.getId());
                    rel.setAfterId(compServ.getServId());
                    rel.setRelStorePath(service.getStorePath());
                    rels.add(rel);
                }
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(service).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            //回滚事务
            transactionManager.rollback(transactionStatus);
            e.printStackTrace();
            throw new TransactionalException("服务入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/20 14:18
     * @author LQ
     * @Describe 数据对象入库
     * @params [conflict, resType, minioStorPath, datas]
     */
    private void inputObjDataLib(Conflict conflict, String resType, String minioStorPath, List<BusiDocument> datas, TransactionStatus transactionStatus) throws Exception {
        try {
            DataMetadata dataMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), DataMetadata.class, true, CopyOptions.create());
            BusiDocument busiDocument = describeToBusiDocument(dataMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                objectLibMapper.updateBusiDocuMaxVersion(busiDocument);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                datas.add(busiDocument);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(busiDocument).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(conflict.getResIml().getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            //回滚事务
            transactionManager.rollback(transactionStatus);
            e.printStackTrace();
            throw new TransactionalException("数据对象入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/20 11:35
     * @author LQ
     * @Describe 对象角色入库
     * @params [conflict, resType, minioStorPath, roles]
     */
    private void inputObjRoleLib(Conflict conflict, String resType, String minioStorPath, List<ObjRole> roles, TransactionStatus transactionStatus) throws Exception {
        try {
            RoleMetadata roleMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), RoleMetadata.class, true, CopyOptions.create());
            ObjRole role = describeToRole(roleMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                objectLibMapper.updateObjRoleMaxVersion(role);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                roles.add(role);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(role).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(conflict.getResIml().getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            //回滚事务
            transactionManager.rollback(transactionStatus);
            e.printStackTrace();
            throw new TransactionalException("对象角色入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/20 9:47
     * @author LQ
     * @Describe 数据模型入库
     * @params [conflict, resType, minioStorPath, dataModels]
     */
    private void inputDataModelLib(Conflict conflict, String resType, String minioStorPath, List<DataModelMain> dataModels, TransactionStatus transactionStatus) throws Exception {
        try {
            //根据文件内容获取Info中的Describe信息
            InfoFileMetadata.Describe infoDescribe = BeanUtil.mapToBean(JSONUtil.parseObj(conflict.getResContent()), InfoFileMetadata.class, true, CopyOptions.create()).getDescribe();
            //根据文件内容获取Iml中的Describe信息
            ImlFileMetadata.Describe imlDescribe = BeanUtil.mapToBean(JSONUtil.parseObj(conflict.getResIml()), ImlFileMetadata.class, true, CopyOptions.create()).getDescribe();
            DataModelMain dataModel = describeToDataModel(infoDescribe, imlDescribe);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                dataModelMapper.updateDataModelMaxVersion(dataModel);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                dataModels.add(dataModel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(dataModel).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(conflict.getResIml().getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            //回滚事务
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("数据模型入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/11 15:29
     * @author LQ
     * @Describe 页面组件入库
     * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
     */
    private void inputPageCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPage> compPages, List<RelEntity> busiBaseCompRels, List<RelEntity> compPageAndFlowRels, TransactionStatus transactionStatus) throws Exception {
        try {
            //将文件内容转化为可视化工具的的实例
            PageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), PageCompMetadata.class, true, CopyOptions.create());
            CompPage compPage = describeToCompPage(compMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息()
                compMapper.updateCompPageMaxVersion(compPage);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compPages.add(compPage);
            }
            List<RelEntity> rels = new ArrayList<>();
            RelEntity rel = new RelEntity();
            if (compPage != null && StringUtils.isNotEmpty(compPage.getParentId())) {
                //添加构件间的关联关系
                rel.setPreId(compPage.getParentId());
                rel.setAfterId(compPage.getPageId());
                rel.setCompType(ResLibType.PAGE_COMP.toString());
                rel.setIsUpdw("Y");
                rel.setRelStorePath(compPage.getPagePath());
                busiBaseCompRels.add(rel);
                rels.add(rel);
            }
            //添加页面组件与逻辑流关联关系
            List<PageCompMetadata.PageFlow> flows = compMetadata.getReference().getPageFlows() != null ? compMetadata.getReference().getPageFlows() : new ArrayList<>();
            for (PageCompMetadata.PageFlow pageFlow : flows) {
                rel = new RelEntity();
                rel.setPreId(compPage.getPageId());
                rel.setAfterId(pageFlow.getPageFlowCode());
                rel.setCompType(ResLibType.PAGE_COMP.toString());
                rel.setIsUpdw("N");
                rel.setRelStorePath(compPage.getPagePath());
                rels.add(rel);
                compPageAndFlowRels.add(rel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPage.getPagePath(), new ByteArrayInputStream(JSONUtil.toJsonStr(compPage).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            e.printStackTrace();
            //回滚事务
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("页面构件入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/11 15:29
     * @author LQ
     * @Describe 服务组件入库
     * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
     */
    private void inputServCompLib(Conflict conflict, String resType, String minioStorPath, List<CompServ> compServs, List<RelEntity> busiBaseCompRels, List<RelEntity> compServAndFlowRels, TransactionStatus transactionStatus) throws Exception {
        try {
            //将文件内容转化为可视化工具的的实例
            ServiceCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), ServiceCompMetadata.class, true, CopyOptions.create());
            CompServ compServ = describeToCompSerivce(compMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息()
                compMapper.updateCompServMaxVersion(compServ);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compServs.add(compServ);
            }
            List<RelEntity> rels = new ArrayList<>();
            //添加构件间的关联关系
            RelEntity rel = new RelEntity();
            rel.setPreId(compMetadata.getReference().getBelong());
            rel.setAfterId(compServ.getServId());
            rel.setCompType(ResLibType.SERV_COMP.toString());
            rel.setIsUpdw("Y");
            rel.setRelStorePath(compServ.getServPath());
            busiBaseCompRels.add(rel);
            rels.add(rel);
            //添加服务组件与业务逻辑流关联关系
            List<String> flows = compMetadata.getReference().getBusiFlow();
            if (null != flows) {
                for (String pageFlow : flows) {
                    rel = new RelEntity();
                    rel.setPreId(compServ.getServId());
                    rel.setAfterId(pageFlow);
                    rel.setCompType(ResLibType.SERV_COMP.toString());
                    rel.setIsUpdw("N");
                    rel.setRelStorePath(compServ.getServPath());
                    rels.add(rel);
                    compServAndFlowRels.add(rel);
                }
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compServ.getServPath(), new ByteArrayInputStream(JSONUtil.toJsonStr(compServ).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            e.printStackTrace();
            //回滚事务
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("服务构件入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/11 15:29
     * @author LQ
     * @Describe 页面组件入库
     * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
     */
    private void inputPageCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPage> compPages, String compImg, List<RelEntity> busiBaseCompRels, TransactionStatus transactionStatus) throws Exception {
        try {
            //将文件内容转化为可视化工具的的实例
            PageCompViewTool compViewTool = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), PageCompViewTool.class, true, CopyOptions.create());
            //创建待存放的页面构件对象
            CompPage compPage = new CompPage();
            //路径为物资编码文件夹/物资编码+文件后缀（二级，如.domn.info）
            compPage.setPagePath(compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
            CompPage cp = compMapper.selectCompPageMaxVersionByCode(compViewTool.getComponentName());
            compPage.setPageVersion((cp != null && cp.getPageVersion() != null) ? getDoubleVersion(cp.getPageVersion().toString(), Double.NaN) : 1.00);
            compPage.setPageInfo(JSONUtil.parse(compViewTool).toString());
            compPage.setPageId(compViewTool.getId());
            compPage.setParentId(compViewTool.getParentId());
            compPage.setPageCode(compViewTool.getCode());
            compPage.setPageName(StringUtils.isNotEmpty(compViewTool.getName()) ? compViewTool.getName() : compViewTool.getComponentName());
            compPage.setPageType(JSONUtil.parseArray(compViewTool.getChildren()).size() > 0 ? "pageCompBusi" : "pageCompBasic");
            compPage.setCreatedBy("system");
            compPage.setPageDesc("解析：【" + conflict.getOrgFilepath() + "】中获得的页面组件【" + compPage.getPageName() + "】");
            compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            compPage.setCreationIp(Ipv4Util.LOCAL_IP);
            compPage.setPageView(compImg);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息()
                compMapper.updateCompPageMaxVersion(compPage);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compPages.add(compPage);
            }

            List<RelEntity> rels = new ArrayList<>();
            //添加构件间的关联关系
            RelEntity rel = new RelEntity();
            if (compPage != null && StringUtils.isNotEmpty(compPage.getParentId())) {
                //添加构件间的关联关系
                rel.setPreId(compPage.getParentId());
                rel.setAfterId(compPage.getPageId());
                rel.setCompType(ResLibType.PAGE_COMP.toString());
                rel.setIsUpdw("Y");
                rel.setRelStorePath(compPage.getPagePath());
                busiBaseCompRels.add(rel);
                rels.add(rel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPage.getPagePath(), new ByteArrayInputStream(JSONUtil.toJsonStr(compPage).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rel).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            e.printStackTrace();
            //回滚事务
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("页面组件入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/11 15:29
     * @author LQ
     * @Describe 页面逻辑流组件入库
     * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
     */
    private void inputPageLogicCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPagelogic> compPagelogics, List<RelEntity> busiBaseCompRels, TransactionStatus transactionStatus) throws Exception {
        try {
            PageFlowCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), PageFlowCompMetadata.class, true, CopyOptions.create());
            CompPagelogic compPagelogic = describeToCompPageLogic(compMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息()
                compMapper.updateCompPagelogicMaxVersion(compPagelogic);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compPagelogics.add(compPagelogic);
            }

            //添加构件间的关联关系
            RelEntity rel = new RelEntity();
            if (compPagelogic != null && StringUtils.isNotEmpty(compPagelogic.getParentId())) {
                rel.setPreId(compPagelogic.getParentId());
                rel.setAfterId(compPagelogic.getPagelogicId());
                rel.setCompType(ResLibType.PAGE_LOGIC_COMP.toString());
                rel.setIsUpdw("Y");
                rel.setRelStorePath(compPagelogic.getPagelogicPath());
                busiBaseCompRels.add(rel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPagelogic.getPagelogicPath(), new ByteArrayInputStream(JSONUtil.toJsonStr(compPagelogic).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rel).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            e.printStackTrace();
            //回滚事务
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("页面逻辑流构件入库异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/10/11 15:29
     * @author LQ
     * @Describe 页面逻辑流组件入库
     * @params [conflict, dataMap, resType, minioStorPath, pagelogics, compImg]
     */
    private void inputPageLogicCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPagelogic> compPagelogics, String compImg, List<RelEntity> busiBaseCompRels, TransactionStatus transactionStatus) throws Exception {
        try {
            //将文件内容转化为可视化工具的的实例
            PageCompViewTool compViewTool = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), PageCompViewTool.class, true, CopyOptions.create());
            //创建待存放的页面构件对象
            CompPagelogic compPagelogic = new CompPagelogic();
            //路径为物资编码文件夹/物资编码+文件后缀（二级，如.domn.info）
            compPagelogic.setPagelogicPath(compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGELOGIC + FileEndEnum.INFO);
            CompPage cp = compMapper.selectCompPageMaxVersionByCode(compViewTool.getComponentName());
            compPagelogic.setPagelogicVersion((cp != null && cp.getPageVersion() != null) ? getDoubleVersion(cp.getPageVersion().toString(), Double.NaN) : 1.00);
            compPagelogic.setPagelogicInfo(JSONUtil.parse(compViewTool).toString());
            compPagelogic.setPagelogicId(compViewTool.getId());
            compPagelogic.setParentId(compViewTool.getParentId());
            compPagelogic.setPagelogicCode(compViewTool.getCode());
            compPagelogic.setPagelogicName(StringUtils.isNotEmpty(compViewTool.getName()) ? compViewTool.getName() : compViewTool.getComponentName());
            compPagelogic.setCreatedBy("system");
            compPagelogic.setPagelogicDesc("解析：【" + conflict.getOrgFilepath() + "】中获得的页面组件【" + compPagelogic.getPagelogicName() + "】");
            compPagelogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            compPagelogic.setCreationIp(Ipv4Util.LOCAL_IP);
            compPagelogic.setPagelogicView(compImg);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息()
                compMapper.updateCompPagelogicMaxVersion(compPagelogic);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compPagelogics.add(compPagelogic);
            }

            //添加构件间的关联关系
            RelEntity rel = new RelEntity();
            if (compPagelogic != null && StringUtils.isNotEmpty(compPagelogic.getParentId())) {
                rel.setPreId(compPagelogic.getParentId());
                rel.setAfterId(compPagelogic.getPagelogicId());
                rel.setCompType(ResLibType.PAGE_LOGIC_COMP.toString());
                rel.setIsUpdw("Y");
                rel.setRelStorePath(compPagelogic.getPagelogicPath());
                busiBaseCompRels.add(rel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPagelogic.getPagelogicPath(), new ByteArrayInputStream(JSONUtil.toJsonStr(compPagelogic).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rel).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            e.printStackTrace();
            //回滚事务
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("页面逻辑流构件入库异常：" + e.getMessage());
        }
    }

    private void getPageComps(PageCompViewTool pageCompViewTool, List<PageCompViewTool> retPageComps) {
        if (StringUtils.isEmpty(pageCompViewTool.getParentId())) {
            pageCompViewTool.setParentId("copComp");
        }
        retPageComps.add(pageCompViewTool);
        //如果要解析下面的基础组件
//        if (pageCompViewTool.getChildren() != null && StringUtils.isNotEmpty(pageCompViewTool.getChildren())) {
//            if(pageCompViewTool.getChildren().startsWith("[")&&pageCompViewTool.getChildren().endsWith("]")) {
//                net.sf.json.JSONArray jsonArray = net.sf.json.JSONArray.fromObject(pageCompViewTool.getChildren());
//                for (int i = 0; i < jsonArray.size(); i++) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(i);
//                    PageCompViewTool compViewTool = BeanUtil.mapToBean(jsonObject, PageCompViewTool.class, true, CopyOptions.create());
//                    compViewTool.setParentId(pageCompViewTool.getId());
//                    //递归获取页面组件对象
//                    getPageComps(compViewTool, retPageComps);
//                }
//            }
//        }
    }

    /**
     * @return void || created at 2023/8/29 9:39
     * @author LQ
     * @Describe 业务域入库操作
     * @params [conflict, dataMap, resType, minioStorPath, domains]
     */
    private void inputDomainLib(Conflict conflict, String resType, String minioStorPath, List<Domain> domains, TransactionStatus transactionStatus) throws Exception {
        Map domainJson = JSON.parseObject(conflict.getResContent());
        BaseMetadata domainMetadata = BeanUtil.mapToBean(domainJson, BaseMetadata.class, true, CopyOptions.create());
        Domain domain = describeToDomain(domainMetadata);
        try {
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                domainMapper.updateSceneMaxVersion(domain);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                domains.add(domain);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(domain).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(new RelEntity()).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("业务域入库发生异常：" + e.getMessage());
        }

    }

    /**
     * @return void || created at 2023/8/29 9:39
     * @author LQ
     * @Describe 场景入库操作
     * @params [conflict, dataMap, resType, minioStorPath, domains]
     */
    private void inputSceneLib(Conflict conflict, String resType, String minioStorPath, List<Scene> scenes, TransactionStatus transactionStatus) throws Exception {
        try {
            SceneMetadata sceneMetaData = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), SceneMetadata.class, true, CopyOptions.create());
            Scene scene = describeToScene(sceneMetaData);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                sceneMapper.updateSceneMaxVersion(scene);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                scenes.add(scene);
            }
            List<RelEntity> rels = new ArrayList<>();
            if (scene != null && StringUtils.isNotEmpty(scene.getPreScenId())) {
                //前后置关系
                RelEntity preRel = new RelEntity();
                preRel.setPreId(scene.getPreScenId());
                preRel.setAfterId(scene.getScenId());
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.SCENE.toString());
                preRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                rels.add(preRel);
            }
            if (scene != null && StringUtils.isNotEmpty(scene.getParScenId())) {
                //父子关系
                RelEntity parentRel = new RelEntity();
                parentRel.setPreId(scene.getParScenId());
                parentRel.setAfterId(scene.getScenId());
                parentRel.setIsUpdw("Y");
                parentRel.setCompType(ResLibType.SCENE.toString());
                parentRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                rels.add(parentRel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(scene).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("场景入库发生异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/8/29 9:39
     * @author LQ
     * @Describe 场景单元入库操作
     * @params [conflict, dataMap, resType, minioStorPath, domains]
     */
    private void inputSceneUnitLib(Conflict conflict, String resType, String minioStorPath, List<SceneUnit> sceneunits, List<RelEntity> unitAndLibRels, TransactionStatus transactionStatus) throws Exception {
        try {
            SceneUnitMetadata unitMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), SceneUnitMetadata.class, true, CopyOptions.create());
            SceneUnit sceneUnit = describeToSceneUnit(unitMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                sceneUnitMapper.updateSceneUnitMaxVersion(sceneUnit);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                sceneunits.add(sceneUnit);
            }
            List<RelEntity> rels = new ArrayList<>();
            RelEntity preRel = new RelEntity();
            //平级置关系 数据对象
            if (sceneUnit.getPrimaryObj() != null && StringUtils.isNotEmpty(sceneUnit.getPrimaryObj().getPrimObjId())) {
                //主对象
                preRel.setPreId(sceneUnit.getUnitId());
                preRel.setAfterId(sceneUnit.getPrimaryObj().getPrimObjId());
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.OBEJCT_DATA.toString());
                preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                unitAndLibRels.add(preRel);
                rels.add(preRel);
            }
            List<String> objDatas = unitMetadata.getReference().getObjDatas() != null ? unitMetadata.getReference().getObjDatas() : new ArrayList<>();
            for (String objData : objDatas) {
                preRel = new RelEntity();
                preRel.setPreId(sceneUnit.getUnitId());
                preRel.setAfterId(objData);
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.OBEJCT_DATA.toString());
                preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                unitAndLibRels.add(preRel);
                rels.add(preRel);
            }
            //平级置关系 页面
            if (sceneUnit.getPrimaryPageId() != null && StringUtils.isNotEmpty(sceneUnit.getPrimaryPageId())) {
                //主页面
                preRel = new RelEntity();
                preRel.setPreId(sceneUnit.getUnitId());
                preRel.setAfterId(sceneUnit.getPrimaryPageId());
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.PAGE.toString());
                preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                unitAndLibRels.add(preRel);
                rels.add(preRel);
            }
            //关联页面
            List<String> pages = unitMetadata.getReference().getPages() != null ? unitMetadata.getReference().getPages() : new ArrayList<>();
            for (String page : pages) {
                preRel = new RelEntity();
                preRel.setPreId(sceneUnit.getUnitId());
                preRel.setAfterId(page);
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.PAGE.toString());
                preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                unitAndLibRels.add(preRel);
                rels.add(preRel);
            }
            //平级关系 角色
            List<String> roles = unitMetadata.getReference().getObjRoles() != null ? unitMetadata.getReference().getObjRoles() : new ArrayList<>();
            for (String role : roles) {
                preRel = new RelEntity();
                preRel.setPreId(sceneUnit.getUnitId());
                preRel.setAfterId(role);
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.OBJECT_ROLE.toString());
                preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()));
                unitAndLibRels.add(preRel);
                rels.add(preRel);
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(sceneUnit).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("场景单元入库发生异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/8/29 9:39
     * @author LQ
     * @Describe 页面入库操作
     * @params [conflict, resType,  minioStorPath, pages,compPages,rels,compRels]
     */
    private void inputPageLib(Conflict conflict, String resType, String minioStorPath, List<Page> pages, List<RelEntity> rels, List<RelEntity> unitAndPageRels, TransactionStatus transactionStatus) throws Exception {
        try {
            PageMetadata pageMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), PageMetadata.class, true, CopyOptions.create());
            Page page = describeToPage(pageMetadata);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                pageMapper.updatePageMaxVersion(page);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                pages.add(page);
            }

            /*************页面中组装关联关系***************/
            RelEntity rel = null;
            List<PageCompMetadata> compMetadataList = page.getCompPages() != null ? page.getCompPages() : new ArrayList<>();
            for (PageCompMetadata compMetadata : compMetadataList) {
                rel = new RelEntity();
                CompPage compPage = describeToCompPage(compMetadata);
                //如果是页面和组件的关系
                if ((StringUtils.isNotEmpty(compMetadata.getReference().getBelong()) && compMetadata.getReference().getBelong().startsWith(page.getPageCode())) || StringUtils.isEmpty(compMetadata.getReference().getBelong())) {
                    rel.setPreId(page.getPageId());
                    rel.setAfterId(compPage.getPageId());
                    rel.setRelStorePath(page.getPageStorePath());
                    rels.add(rel);
                }
            }
            //去重
            rels = new ArrayList<>(new LinkedList<>(rels));
            /*************页面和场景单元的关联关系***************/
            if (pageMetadata.getReference().getBelong() != null && StringUtils.isNotEmpty(pageMetadata.getReference().getBelong())) {
                rel = new RelEntity();
                rel.setPreId(pageMetadata.getReference().getBelong());
                rel.setIsUpdw("N");
                rel.setAfterId(page.getPageId());
                rel.setRelStorePath(page.getPageStorePath());
                rel.setCompType(ResLibType.PAGE.toString());
                unitAndPageRels.add(rel);
            }
            //去重
            unitAndPageRels = new ArrayList<>(new LinkedHashSet<>(unitAndPageRels));
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(page).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("页面入库发生异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/8/29 9:39
     * @author LQ
     * @Describe 页面逻辑流入库操作
     * @params [conflict, dataMap, resType, minioStorPath, domains]
     */
    private void inputPageLogicLib(Conflict conflict, String resType, String minioStorPath, List<PageLogic> pagelogics, String compImg, List<RelEntity> rels, TransactionStatus transactionStatus) throws Exception {
        try {
            PageFlowMetadata logiMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()), PageFlowMetadata.class, true, CopyOptions.create());
            PageLogic pagelogic = describeToPageLogic(logiMetadata);
//        pagelogic.setLogiId(UUID.randomUUID().toString());
            // 预览图
            pagelogic.setLogiView(compImg);
            //覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                //修改数据库信息
                pageLogicMapper.updatePageLogicMaxVersion(pagelogic);
                //删除原来的对象
                minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                //创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                pagelogics.add(pagelogic);
            }
            /*************逻辑流中组装关联关系***************/
            List<PageFlowCompMetadata> compMetadataList = logiMetadata.getComponent() != null ? logiMetadata.getComponent() : new ArrayList<>();
            for (PageFlowCompMetadata compMetadata : compMetadataList) {
                RelEntity rel = new RelEntity();
                CompPagelogic compPagelogic = describeToCompPageLogic(compMetadata);
                //如果是页面和组件的关系
                if ((StringUtils.isNotEmpty(compMetadata.getReference().getBelong()) && compMetadata.getReference().getBelong().startsWith(pagelogic.getLogiCode())) || StringUtils.isEmpty(compMetadata.getReference().getBelong())) {
                    rel.setPreId(pagelogic.getLogiId());
                    rel.setAfterId(compPagelogic.getPagelogicId());
                    rel.setRelStorePath(pagelogic.getLogiStorePath());
                    rels.add(rel);
                }
            }
            if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
                minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
            }
            //上传info文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath, new ByteArrayInputStream(JSONUtil.toJsonStr(pagelogic).getBytes()));
            //上传iml文件内容
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()), new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            //上传src文件内容（源文件）
            minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            transactionManager.rollback(transactionStatus);
            throw new TransactionalException("页面逻辑流入库发生异常：" + e.getMessage());
        }
    }

    /**
     * @return void || created at 2023/8/29 11:04
     * @author LQ
     * @Describe 在每个场景目录下生成一个.business/.page_pageflow.iml的文件
     * @params [minioSceneStorPath, pageAndLogics]
     */
    private void inputScenePageAndLogicRels(String minioSceneStorPath, List<PageAndLogic> pageAndLogics) throws Exception {
//        String minioPageAndLogicPath = minioSceneStorPath.substring(0, minioSceneStorPath.lastIndexOf("/")) + "/" + SceneSubFold.SCENE_PAGE_LOGIC_BUSINESS + "/.page_pageflow.iml";
//        //上传关系文件到指定的场景下
//        minIOUtils.uploadFile(BucketLibType.SCENE_BUCKET.toString(), minioPageAndLogicPath, new ByteArrayInputStream(getMinioPageAndLogicRels(pageAndLogics, minioSceneStorPath).toString().getBytes()));
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.PageAndLogic> || created at 2023/8/29 10:41
     * @author LQ
     * @Describe 替换为存储库位置的引用关系
     * @params [pageAndLogics, resType, replaceContent]
     */
    private JSONArray getMinioPageAndLogicRels(List<PageAndLogic> pageAndLogics, String minioSceneStorPath) {
        List<PageAndLogic> retPageAndLogics = new ArrayList<>();
        for (PageAndLogic pageAndLogic : pageAndLogics) {
            //替换page的路径
            if (pageAndLogic.getPagePath() != null && StringUtils.isNotEmpty(pageAndLogic.getPagePath())) {
                String pageCode = pageAndLogic.getPagePath().substring(pageAndLogic.getPagePath().lastIndexOf("/") + 1, StrUtil.lastIndexOf(pageAndLogic.getPagePath(), ".", 2, false));
                pageAndLogic.setPagePath(pageCode + "/" + pageAndLogic.getPagePath().substring(pageAndLogic.getPagePath().lastIndexOf("/") + 1));
            }
            //替换逻辑流的路径
            if (pageAndLogic.getPageLogicPath() != null && StringUtils.isNotEmpty(pageAndLogic.getPageLogicPath())) {
                String logicCode = pageAndLogic.getPageLogicPath().substring(pageAndLogic.getPageLogicPath().lastIndexOf("/") + 1, StrUtil.lastIndexOf(pageAndLogic.getPageLogicPath(), ".", 2, false));
                pageAndLogic.setPageLogicPath(logicCode + "/" + pageAndLogic.getPageLogicPath().substring(pageAndLogic.getPageLogicPath().lastIndexOf("/") + 1));
            }
            retPageAndLogics.add(pageAndLogic);
        }
        return JSONUtil.parseArray(retPageAndLogics);
    }

    /********************************************************************************将工程传过来的info和iml文件内容转化为对象*******************************************************************************/

    /**
     * @return com.sunsheen.cn.mombr.entity.Domain || created at 2023/10/19 10:07
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成Domain对象
     * @params [domainDescribe, imlDescribe]
     */
    private Domain describeToDomain(BaseMetadata baseMetadata) {
        Domain domain = new Domain();
        domain.setDomnName(baseMetadata.getMeta().getName());
        domain.setDomnCode(baseMetadata.getMeta().getCode());
        domain.setDomnDesc(baseMetadata.getMeta().getDescribe());
        domain.setVersion(StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion() : "1.00");
        domain.setDomnId(baseMetadata.getMeta().getCode() + "_" + domain.getVersion());
        domain.setDomnStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode() + FileSuffixEnum.DOMAIN + FileEndEnum.INFO);
        domain.setDomnTypeCode("prof_custom");
        domain.setDomnCplx("专业");
        domain.setDomnStyp("自定义");
        domain.setParDomnId(baseMetadata.getReference().getBelong());
        domain.setCreatedBy(baseMetadata.getMeta().getCreator());
        if (baseMetadata.getMeta().getCreateTime() != 0) {
            domain.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(baseMetadata.getMeta().getCreateTime())));
        }
        if (baseMetadata.getMeta().getUpdateTime() != 0) {
            domain.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(baseMetadata.getMeta().getUpdateTime())));
        }
        return domain;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Scene || created at 2023/10/19 10:41
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成Scene对象
     * @params [sceneInfoDescribe, sceneImlDescribe]
     */
    private Scene describeToScene(SceneMetadata baseMetadata) {
        Scene scene = new Scene();
        scene.setScenName(baseMetadata.getMeta().getName());
        scene.setScenCode(baseMetadata.getMeta().getCode());
        scene.setScenDesc(baseMetadata.getMeta().getDescribe());
        scene.setVersion(StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion() : "1.00");
        scene.setScenId(baseMetadata.getMeta().getCode() + "_" + scene.getVersion());
        scene.setScenStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode() + FileSuffixEnum.SCENE + FileEndEnum.INFO);
        scene.setParScenId(baseMetadata.getReference().getBelong());
        scene.setPreScenId(baseMetadata.getReference().getPreScene());
        scene.setDomnId(baseMetadata.getReference().getBelongSubDomain());
        scene.setCreatedBy(baseMetadata.getMeta().getCreator());
        if (baseMetadata.getMeta().getCreateTime() != 0) {
            scene.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(baseMetadata.getMeta().getCreateTime())));
        }
        if (baseMetadata.getMeta().getUpdateTime() != 0) {
            scene.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(baseMetadata.getMeta().getUpdateTime())));
        }
        return scene;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.SceneUnit || created at 2023/10/19 10:51
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成Unit对象
     * @params [infoDescribe, imlDescribe]
     */
    private SceneUnit describeToSceneUnit(SceneUnitMetadata metadata) {
        SceneUnit unit = new SceneUnit();
        unit.setUnitName(metadata.getMeta().getName());
        unit.setUnitCode(metadata.getMeta().getCode());
        unit.setUnitDesc(metadata.getMeta().getDescribe());
        unit.setVersion(StringUtils.isNotEmpty(metadata.getMeta().getVersion()) ? metadata.getMeta().getVersion() : "1.00");
        unit.setUnitId(metadata.getMeta().getCode() + "_" + unit.getVersion());
        unit.setUnitStorPath(metadata.getMeta().getCode() + "/" + metadata.getMeta().getCode() + FileSuffixEnum.SCENE_UNIT + FileEndEnum.INFO);
        unit.setScenId(metadata.getReference().getBelong());
        unit.setPrimaryPageId(metadata.getReference().getPrimaryPage());
        PrimaryObj primaryObj = new PrimaryObj();
        primaryObj.setPrimObjId(metadata.getReference().getMainBizObject());
        unit.setPrimaryObj(primaryObj);
//        unit.set(metadata.getReference().getPrimaryObj());
        unit.setCreatedBy(metadata.getMeta().getCreator());
        if (metadata.getMeta().getCreateTime() != 0) {
            unit.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getCreateTime())));
        }
        if (metadata.getMeta().getUpdateTime() != 0) {
            unit.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getUpdateTime())));
        }
        return unit;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.ObjRole || created at 2023/10/20 11:33
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成ObjRole对象
     * @params [infoDescribe, imlDescribe]
     */
    private ObjRole describeToRole(RoleMetadata roleMetadata) {
        ObjRole role = new ObjRole();
        role.setName(roleMetadata.getMeta().getName());
        role.setCode(roleMetadata.getMeta().getCode());
        role.setDesc(roleMetadata.getMeta().getDescribe());
        role.setVersion(Double.parseDouble(StringUtils.isNotEmpty(roleMetadata.getMeta().getVersion()) ? roleMetadata.getMeta().getVersion() : "1.00"));
        role.setId(roleMetadata.getMeta().getCode() + "_" + role.getVersion());
        role.setStorPath(roleMetadata.getMeta().getCode() + "/" + roleMetadata.getMeta().getCode() + FileSuffixEnum.OBJ_ROLE + FileEndEnum.INFO);
        role.setCreatedBy(roleMetadata.getMeta().getCreator());
        if (roleMetadata.getMeta().getCreateTime() != 0) {
            role.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(roleMetadata.getMeta().getCreateTime())));
        }
        if (roleMetadata.getMeta().getUpdateTime() != 0) {
            role.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(roleMetadata.getMeta().getUpdateTime())));
        }
        return role;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.FuncServ || created at 2023/10/23 15:42
     * @author LQ
     * @Describe 将info和iml文件中的信息转化为FuncServ服务对象
     * @params [infoDescribe, imlDescribe]
     */
    private FuncServ describeToService(ServiceMetadata serviceMetadata) {
        FuncServ funcServ = new FuncServ();
        funcServ.setCode(serviceMetadata.getMeta().getCode());
        funcServ.setName(serviceMetadata.getMeta().getName());
        funcServ.setDesc(serviceMetadata.getMeta().getDescribe());
        funcServ.setStorePath(serviceMetadata.getMeta().getCode() + "/" + serviceMetadata.getMeta().getCode() + FileSuffixEnum.SERVICE + FileEndEnum.INFO);
        funcServ.setVersion(Double.parseDouble(StringUtils.isNotEmpty(serviceMetadata.getMeta().getVersion()) ? serviceMetadata.getMeta().getVersion() : "1.00"));
        funcServ.setId(serviceMetadata.getMeta().getCode() + "_" + funcServ.getVersion());
        funcServ.setUrl(serviceMetadata.getMeta().getAddr());
        funcServ.setArgs(JSONUtil.toJsonStr(serviceMetadata.getMeta().getArgs()));
        funcServ.setRet(serviceMetadata.getMeta().getRet());
        funcServ.setLibType(serviceMetadata.getMeta().getType());
        funcServ.setHkdasInfo(JSONUtil.toJsonStr(serviceMetadata));
        funcServ.setCreatedBy(serviceMetadata.getMeta().getCreator());
        funcServ.setCompServices(serviceMetadata.getComponent());
        if (serviceMetadata.getMeta().getCreateTime() != 0) {
            funcServ.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(serviceMetadata.getMeta().getCreateTime())));
        }
        if (serviceMetadata.getMeta().getUpdateTime() != 0) {
            funcServ.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(serviceMetadata.getMeta().getUpdateTime())));
        }
        return funcServ;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.FuncServ || created at 2023/10/23 15:42
     * @author LQ
     * @Describe 将info和iml文件中的信息转化为FuncServ服务对象
     * @params [infoDescribe, imlDescribe]
     */
    private CompServ describeToCompSerivce(ServiceCompMetadata compMetadata) {
        CompServ compServ = new CompServ();
        compServ.setServCode(compMetadata.getMeta().getCode());
        compServ.setServName(compMetadata.getMeta().getName());
        compServ.setServDesc(compMetadata.getMeta().getDescribe());
        compServ.setServPath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_SERVICE + FileEndEnum.INFO);
        compServ.setServVersion(Double.parseDouble(StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion() : "1.00"));
        compServ.setServId(compMetadata.getMeta().getCode() + "_" + compServ.getServVersion());
        compServ.setServView(compMetadata.getMeta().getCompView());
        compServ.setServArg(compMetadata.getMeta().getArgs());
        compServ.setServRet(compMetadata.getMeta().getRet());
        compServ.setServInfo(JSONUtil.toJsonStr(compMetadata));
        compServ.setCreatedBy(compMetadata.getMeta().getCreator());
        if (compMetadata.getMeta().getCreateTime() != 0) {
            compServ.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(compMetadata.getMeta().getCreateTime())));
        }
        if (compMetadata.getMeta().getUpdateTime() != 0) {
            compServ.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(compMetadata.getMeta().getUpdateTime())));
        }
        return compServ;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.BusiDocument || created at 2023/10/20 13:58
     * @author LQ
     * @Describe 将info和iml文件的信息转化为BusiDocument对象
     * @params [infoDescribe, imlDescrible]
     */
    private BusiDocument describeToBusiDocument(DataMetadata metadata) {
        BusiDocument busiDocument = new BusiDocument();
        busiDocument.setDocuName(metadata.getMeta().getName());
        busiDocument.setDocuCode(metadata.getMeta().getCode());
        busiDocument.setDocuDesc(metadata.getMeta().getDescribe());
        busiDocument.setVersion(StringUtils.isNotEmpty(metadata.getMeta().getVersion()) ? metadata.getMeta().getVersion() : "1.00");
        busiDocument.setDocuId(metadata.getMeta().getCode() + "_" + busiDocument.getVersion());
        busiDocument.setDocuStorePath(metadata.getMeta().getCode() + "/" + metadata.getMeta().getCode() + FileSuffixEnum.OBJ_DATA + FileEndEnum.INFO);
        busiDocument.setCreatedBy(metadata.getMeta().getCreator());
        busiDocument.setItems(metadata.getSource().getAttributes() != null ? getDocumentItems(metadata.getSource().getAttributes(), busiDocument.getDocuId()) : new ArrayList<BusiDocumentItem>());
        if (metadata.getMeta().getCreateTime() != 0) {
            busiDocument.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getCreateTime())));
        }
        if (metadata.getMeta().getUpdateTime() != 0) {
            busiDocument.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getUpdateTime())));
        }
        return busiDocument;
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.BusiDocumentItem> || created at 2023/11/6 17:38
     * @author LQ
     * @Describe 根据属性获取对象属性实体
     * @params [attributes, docuId]
     */
    private List<BusiDocumentItem> getDocumentItems(List<DataMetadata.Attribute> attributes, String docuId) {
        List<BusiDocumentItem> items = new ArrayList<>();
        for (DataMetadata.Attribute attribute : attributes) {
            BusiDocumentItem item = new BusiDocumentItem();
            item.setItemId(attribute.getId());
            item.setItemName(attribute.getName());
            item.setItemType(attribute.getType());
            item.setDocuId(docuId);
            items.add(item);
        }
        return items;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20 10:36
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成DataModelMain对象
     * @params [infoDescribe, imlDescribe]
     */
    private DataModelMain describeToDataModel(InfoFileMetadata.Describe infoDescribe, ImlFileMetadata.Describe imlDescribe) {
        DataModelMain dataModelMain = new DataModelMain();

        dataModelMain.setDtmdName(infoDescribe.getAsName());
        dataModelMain.setDtmdCode(infoDescribe.getName());
        dataModelMain.setDtmdDesc(infoDescribe.getDesc());
        dataModelMain.setVersion(StringUtils.isNotEmpty(infoDescribe.getVersion()) ? infoDescribe.getVersion() : "1.00");
        dataModelMain.setDtmdId(dataModelMain.getDtmdId());
        dataModelMain.setDtmdStorPath(infoDescribe.getName() + "/" + infoDescribe.getName() + FileSuffixEnum.DATA_MODEL + FileEndEnum.INFO);
        //设置数据模型是属于什么类型hkdas还是其他
        dataModelMain.setDtmdType("hkdas");
        dataModelMain.setDtmdRet(infoDescribe.getInfo());
        dataModelMain.setCreatedBy(infoDescribe.getCreateUserId());
        if (infoDescribe.getCreateTime() != 0) {
            dataModelMain.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(infoDescribe.getCreateTime())));
        }
        if (infoDescribe.getUpdateTime() != 0) {
            dataModelMain.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(infoDescribe.getUpdateTime())));
        }
        return dataModelMain;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20 10:36
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成CompPageLogic逻辑流构件对象
     * @params [infoDescribe, imlDescribe]
     */
    private CompPagelogic describeToCompPageLogic(PageFlowCompMetadata compMetadata) {
        CompPagelogic compPagelogic = new CompPagelogic();
        compPagelogic.setParentId(compMetadata.getReference().getBelong());
        compPagelogic.setPagelogicName(compMetadata.getMeta().getName());
        compPagelogic.setPagelogicCode(compMetadata.getMeta().getCode());
        compPagelogic.setPagelogicDesc(compMetadata.getMeta().getDescribe());
        compPagelogic.setPagelogicVersion(Double.parseDouble(StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion() : "1.00"));
        compPagelogic.setPagelogicId(compMetadata.getMeta().getCode() + "_" + compPagelogic.getPagelogicVersion());
        compPagelogic.setPagelogicPath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_PAGELOGIC + FileEndEnum.INFO);
        compPagelogic.setPagelogicInfo(JSONUtil.toJsonStr(compMetadata));
        compPagelogic.setCreatedBy(compMetadata.getMeta().getCreator());
        if (compMetadata.getMeta().getCreateTime() != 0) {
            compPagelogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(compMetadata.getMeta().getCreateTime())));
        }
        if (compMetadata.getMeta().getUpdateTime() != 0) {
            compPagelogic.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(compMetadata.getMeta().getUpdateTime())));
        }
        return compPagelogic;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20 10:36
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成Page页面对象
     * @params [infoDescribe, imlDescribe]
     */
    private Page describeToPage(PageMetadata pageMetadata) {
        Page page = new Page();
        page.setPageCode(pageMetadata.getMeta().getCode());
        page.setPageName(pageMetadata.getMeta().getName());
        page.setPageDesc(pageMetadata.getMeta().getDescribe());
        page.setPageInfo(JSONUtil.toJsonStr(pageMetadata));
        page.setVersion(StringUtils.isNotEmpty(pageMetadata.getMeta().getVersion()) ? pageMetadata.getMeta().getVersion() : "1.00");
        page.setPageId(pageMetadata.getMeta().getCode() + "_" + page.getVersion());
        page.setPageStorePath(pageMetadata.getMeta().getCode() + "/" + pageMetadata.getMeta().getCode() + FileSuffixEnum.PAGE + FileEndEnum.INFO);
        page.setCreatedBy(pageMetadata.getMeta().getCreator());
        page.setCompPages(pageMetadata.getComponent());
        if (pageMetadata.getMeta().getCreateTime() != 0) {
            page.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(pageMetadata.getMeta().getCreateTime())));
        }
        if (pageMetadata.getMeta().getUpdateTime() != 0) {
            page.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(pageMetadata.getMeta().getUpdateTime())));
        }
        return page;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20 10:36
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成CompPage页面对象
     * @params [compMetadata]
     */
    private CompPage describeToCompPage(PageCompMetadata compMetadata) {
        CompPage compPage = new CompPage();
        compPage.setPageType(compMetadata.getReference().getBelong());
        compPage.setPageCode(compMetadata.getMeta().getCode());
        compPage.setPageName(compMetadata.getMeta().getName());
        compPage.setPageDesc(compMetadata.getMeta().getDescribe());
        compPage.setPageInfo(JSONUtil.toJsonStr(compMetadata));
        compPage.setPageVersion(Double.parseDouble(StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion() : "1.00"));
        compPage.setPageId(compMetadata.getMeta().getCode() + "_" + compPage.getPageVersion());
        compPage.setPagePath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
        compPage.setCreatedBy(compMetadata.getMeta().getCreator());
        compPage.setPageView(compMetadata.getMeta().getCompView());
        compPage.setPageDemo(compMetadata.getMeta().getCompDemo());
        if (compMetadata.getMeta().getNpmAddr() != null && StringUtils.isNotEmpty(compMetadata.getMeta().getNpmAddr())) {
            compPage.setNpmAddr(compMetadata.getMeta().getNpmAddr());
        }
        if (compMetadata.getMeta().getCreateTime() != 0) {
            compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(compMetadata.getMeta().getCreateTime())));
        }
        if (compMetadata.getMeta().getUpdateTime() != 0) {
            compPage.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(compMetadata.getMeta().getUpdateTime())));
        }
        return compPage;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20 10:36
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成PageLogic页面逻辑流对象
     * @params [infoDescribe, imlDescribe]
     */
    private PageLogic describeToPageLogic(PageFlowMetadata flowMetadata) {
        PageLogic pageLogic = new PageLogic();
        pageLogic.setLogiCode(flowMetadata.getMeta().getCode());
        pageLogic.setLogiName(flowMetadata.getMeta().getName());
        pageLogic.setLogiDesc(flowMetadata.getMeta().getDescribe());
        pageLogic.setLogiInfo(JSONUtil.toJsonStr(flowMetadata));
        pageLogic.setVersion(StringUtils.isNotEmpty(flowMetadata.getMeta().getVersion()) ? flowMetadata.getMeta().getVersion() : "1.00");
        pageLogic.setLogiId(flowMetadata.getMeta().getCode() + "_" + pageLogic.getVersion());
        pageLogic.setLogiStorePath(flowMetadata.getMeta().getCode() + "/" + flowMetadata.getMeta().getCode() + FileSuffixEnum.PAGE + FileEndEnum.INFO);
        pageLogic.setCreatedBy(flowMetadata.getMeta().getCreator());
        if (flowMetadata.getMeta().getCreateTime() != 0) {
            pageLogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(flowMetadata.getMeta().getCreateTime())));
        }
        if (flowMetadata.getMeta().getUpdateTime() != 0) {
            pageLogic.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(flowMetadata.getMeta().getUpdateTime())));
        }
        return pageLogic;
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.DataModelMain || created at 2023/10/20 10:36
     * @author LQ
     * @Describe 根据info和iml文件内容将其组装成CompType组件类型对象
     * @params [infoDescribe, imlDescribe]
     */
    private CompType describeToCompType(NpmPageCompMetadata compMetadata) {
        CompType compType = new CompType();
        compType.setCompTypeId(compMetadata.getCode());
        compType.setCompTypeCode(compMetadata.getCode());
        compType.setCompTypeName(compMetadata.getName());
        compType.setCompGridName("mom_br_tb_comp_page");
        compType.setCreatedBy(TokenUtil.getTokenUserId());
        compType.setCreationIp(Ipv4Util.LOCAL_IP);
        return compType;
    }

    /********************************************************************************各库入库的方法*******************************************************************************/

    /**
     * @return double || created at 2023/8/29 9:43
     * @author LQ
     * @Describe 根据传入的最大版本字符串转化为下一个版本（默认+0.01）
     * @params [maxVersion]
     */
    private double getDoubleVersion(String maxVersion, double addValue) {
        //设置默认值
        if (Double.isNaN(addValue)) {
            addValue = 0.01d;
        }
        return Double.parseDouble(maxVersion != null ? maxVersion : "0.99") + addValue;
    }

    /**
     * @return int || created at 2023/8/25 17:37
     * @author LQ
     * @Describe 域批量入数据库
     * @params [domains]
     */
    private int saveDamian(List<Domain> domains) throws Exception {
        try {
            if (domains.size() > 0)
                return domainMapper.addDomains(domains);
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:37
     * @author LQ
     * @Describe 场景批量入数据库
     * @params [scenes]
     */
    private void saveScene(List<Scene> scenes) throws Exception {
        try {
            if (scenes.size() > 0) {
                sceneMapper.addScenes(scenes);
                //新增的场景都入临时库（其他）
//                sceneMapper.addSceneDomainRel(scenes);
            }
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
    }

    /**
     * @return int || created at 2023/8/25 17:38
     * @author LQ
     * @Describe 场景单元批量入数据库
     * @params [sceneUnits]
     */
    private int saveSceneUnit(List<SceneUnit> sceneUnits, List<RelEntity> unitAndLibRels) throws Exception {
        try {
            int n = 0;
            if (sceneUnits.size() > 0) {
                if ((n = sceneUnitMapper.addSceneUnits(sceneUnits)) > 0) {
                    //添加对象 数据对象、角色、页面
                    if (unitAndLibRels.size() > 0) {
                        n = relMapper.addUnitAndLibRels(unitAndLibRels);
                    }
                }
                return n;
            } else {
                //添加对象 数据对象、角色、页面
                if (unitAndLibRels.size() > 0) {
                    n = relMapper.addUnitAndLibRels(unitAndLibRels);
                }
            }
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 页面逻辑流批量入数据库
     * @params [compPagelogics]
     */
    private int savePageLogicComp(List<CompPagelogic> compPagelogics, List<RelEntity> flowCompInnerRels) throws Exception {
        try {
            if (compPagelogics.size() > 0) {
                int n = 0;
                if ((n = compMapper.addCompPagelogics(compPagelogics)) > 0) {
                    if (flowCompInnerRels.size() > 0) {
                        //添加逻辑流构件内部关联信息
                        return relMapper.addCompInnerRels(flowCompInnerRels);
                    }
                }
            } else {
                if (flowCompInnerRels.size() > 0) {
                    //添加逻辑流构件内部关联信息
                    return relMapper.addCompInnerRels(flowCompInnerRels);
                }
            }
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 页面构件批量入数据库
     * @params [compPagelogics]
     */
    private int savePageComp(List<CompPage> compPages, List<RelEntity> busiBaseComps) throws Exception {
        try {
            if (compPages.size() > 0) {
                //添加组件信息
                if (compMapper.addCompPages(compPages) > 0) {
                    if (busiBaseComps.size() > 0) {
                        //添加组件引用信息
                        return relMapper.addCompInnerRels(busiBaseComps);
                    }
                }
            } else {
                if (busiBaseComps.size() > 0) {
                    //添加组件引用信息
                    return relMapper.addCompInnerRels(busiBaseComps);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 服务构件批量入数据库
     * @params [compPagelogics]
     */
    private int saveServComp(List<CompServ> compServs, List<RelEntity> servCompInnerRels) throws Exception {
        try {
            if (compServs.size() > 0) {
                //添加组件信息
                if (compMapper.addCompServs(compServs) > 0) {
                    if (servCompInnerRels.size() > 0) {
                        //添加组件引用信息
                        return relMapper.addCompInnerRels(servCompInnerRels);
                    }
                }
            } else {
                if (servCompInnerRels.size() > 0) {
                    //添加组件引用信息
                    return relMapper.addCompInnerRels(servCompInnerRels);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 数据模型批量入数据库
     * @params [compPagelogics]
     */
    private int saveDataModel(List<DataModelMain> dataModels) throws Exception {
        try {
            if (dataModels.size() > 0) {
                //添加数据模型信息
                int n = 0;
                if ((n = dataModelMapper.addDataModels(dataModels)) > 0) {
                    //添加数据源信息

                    //添加模型与数据源关联信息

                    //添加数据源表及详情信息

                    //添加数据源文件信息
                    return n;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 对象角色批量入数据库
     * @params [compPagelogics]
     */
    private int saveObjRole(List<ObjRole> roles) throws Exception {
        try {
            if (roles.size() > 0) {
                //添加数据模型信息
                int n = 0;
                if ((n = objectLibMapper.addObjRoles(roles)) > 0) {
                    //添加数据源信息

                    //添加模型与数据源关联信息

                    //添加数据源表及详情信息

                    //添加数据源文件信息
                    return n;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 数据对象批量入数据库
     * @params [compPagelogics]
     */
    private int saveObjData(List<BusiDocument> datas) throws Exception {
        try {
            if (datas.size() > 0) {
                //添加数据模型信息
                int n = 0;
                if ((n = objectLibMapper.addBusiDocus(datas)) > 0) {
                    List<BusiDocumentItem> items = new ArrayList<>();
                    datas.forEach(data -> {
                        items.addAll(data.getItems());
                    });
                    //添加对象从表信息
                    if (items.size() > 0) {
                        n = objectLibMapper.addBusiDocuItems(items);
                    }
                    return n;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 服务批量入数据库
     * @params [servs]
     */
    private int saveFuncServs(List<FuncServ> servs, List<RelEntity> rels) throws Exception {
        try {
            if (servs.size() > 0) {
                //添加数据模型信息
                int n = 0;
                if ((n = funcServMapper.addFuncServs(servs)) > 0) {
                    if (rels.size() > 0) {
                        return relMapper.addServAndCompRels(rels);
                    }
                }
            } else {
                if (rels.size() > 0) {
                    return relMapper.addServAndCompRels(rels);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 页面批量入数据库
     * @params [pages, pageAndCompRels, busiBaseCompRels]
     */
    private int savePages(List<Page> pages, List<RelEntity> pageAndCompRels) throws Exception {
        try {
            if (pages.size() > 0) {
                //添加页面信息
                int n = 0;
                if ((n = pageMapper.addPages(pages)) > 0) {
                    /*添加页面和组件的关系*/
                    if (pageAndCompRels.size() > 0) {
                        n = relMapper.addPageAndCompRels(pageAndCompRels);
                    }
                }
                return n;
            } else {
                if (pageAndCompRels.size() > 0) {
                    return relMapper.addPageAndCompRels(pageAndCompRels);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 页面逻辑流批量入数据库
     * @params [pages]
     */
    private int savePageLogics(List<PageLogic> logics, List<RelEntity> flowAndCompRels) throws Exception {
        try {
            if (logics.size() > 0) {
                //添加数据模型信息
                int n = 0;
                if ((n = pageLogicMapper.addPageLogics(logics)) > 0) {
                    if (flowAndCompRels.size() > 0) {
                        return relMapper.addFlowAndCompRels(flowAndCompRels);
                    }
                }
            } else {
                if (flowAndCompRels.size() > 0) {
                    return relMapper.addFlowAndCompRels(flowAndCompRels);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }

    /**
     * @return int || created at 2023/8/25 17:59
     * @author LQ
     * @Describe 构件类型批量入数据库
     * @params [pages]
     */
    private int saveCompTypes(List<CompType> compTypes) throws Exception {
        try {
            if (compTypes.size() > 0) {
                //添加构件类型信息
                return compMapper.addCompTypes(compTypes);
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("其中有数据已存在，请考虑切换操作方式");
            } else {
                throw new Exception(e.getCause());
            }
        }
        return 0;
    }
}
