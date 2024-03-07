package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.*;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.*;
import com.sunsheen.mom.base.source.pojo.metadata.*;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DownLoadService {
    @Resource
    private DownloadCntMapper downloadCntMapper;
    @Resource
    private DomainMapper domainMapper;
    @Resource
    private SceneMapper sceneMapper;
    @Resource
    private SceneUnitMapper sceneUnitMapper;
    @Resource
    private CompMapper compMapper;
    @Resource
    private MinIoClientConfig minIoClientConfig;

    private MinIOUtils minIOUtils;
    private final static String ZIP_SUFFIX = ".hpk";

    /**
     * @return boolean || created at 2023/8/22 15:48
     * @author LQ
     * @Describe 根据下载的ID和类型记录
     * @params [libId, libType]
     */
    public boolean downLoadCnt(String libId, String libType) {
        if (downloadCntMapper.isExists(libId, libType) > 0) {
            return downloadCntMapper.editDownCntRecord(libId, libType) > 0;
        } else {
            return downloadCntMapper.addDownCntRecord(libId, libType) > 0;
        }
    }

    /**
     * @return java.lang.String || created at 2023/8/24 10:47
     * @author LQ
     * @Describe 根据ID获取存储路径和文件名
     * @params [libId, libType]
     */
    public String getNameByTypeAndId(String libId, String libType) throws Exception {
        ResLibType resLibType = ResLibType.getByValue(libType);
        switch (resLibType) {
            case DOAMIN:
                return domainMapper.getStorePathById(libId);
            case SCENE:
                return sceneMapper.getStorePathById(libId);
            case SCENE_UNIT:
                return sceneUnitMapper.getStorePathById(libId);
            case PAGE_COMP:
                return compMapper.selectPageCompInfoById(libId).getPagePath();
            default:
                throw new Exception("当前不支持该类型的资源下载");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at 2023/8/24 10:46
     * @author LQ
     * @Describe 往上递归查询父级数据
     * @params [libId, libType]
     */
    public List<TreeData> getTreeDataByTypeAndId(String libId, String libType) {
        ResLibType resLibType = ResLibType.getByValue(libType);
        switch (resLibType) {
            case DOAMIN:
                return domainMapper.getListDomain(libId);
            case SCENE:
                return domainMapper.getListDomain(libId);
            case SCENE_UNIT:
                return domainMapper.getListDomain(libId);
            case PAGE_COMP:
                return compMapper.getCompPageTreeData(libId);
            default:
                return null;
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at 2023/10/17 15:09
     * @author LQ
     * @Describe 根据场景ID获取其下所有的场景单元
     * @params [sceneId]
     */
    public List<TreeData> getUnitTreeDataBySceneId(String sceneId) throws Exception {
        try {
            return sceneUnitMapper.getUnitTreeDataBySceneId(sceneId);
        } catch (Exception e) {
            throw new Exception("获取当前场景下的场景单元时发生异常，请联系管理员");
        }

    }

    /**
     * @return java.io.File || created at 2023/8/24 10:47
     * @author LQ
     * @Describe 压缩文件
     * @params [fileName, libType]
     */
    public File getZipFis(String fileName, String libType) throws Exception {
        BucketLibType bucketLibType = BucketLibType.getByContainsValue(libType);
        String[] innerFiles = new String[FileEndEnum.values().length];
        InputStream[] fileInputStreams = new InputStream[FileEndEnum.values().length];
        InputStream in = null;
        minIOUtils = new MinIOUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(), minIoClientConfig.getSecretKey());
        int n = 0;
        String tempFileName = "";
        for (FileEndEnum endEnum : FileEndEnum.values()) {
            tempFileName = fileName.replace(FileEndEnum.INFO.toString(), endEnum.toString());
            in = minIOUtils.getObject(bucketLibType.toString(), tempFileName);
            if (in == null) {
                System.out.println(String.format("当前文件【%s】内容为空：", tempFileName));
            } else {
                innerFiles[n] = tempFileName;
                fileInputStreams[n] = in;
//                in.close();
            }
            n++;
        }
        String tempFilePath = ResourceUtils.getURL("target").getPath();
        File tempFile = File.createTempFile(fileName.substring(0, fileName.length() - 11), ZIP_SUFFIX, new File(tempFilePath));
        ZipUtil.zip(tempFile, innerFiles, fileInputStreams);
        return tempFile;
    }

    /**
     * @return java.io.File || created at 2023/8/24 10:47
     * @author LQ
     * @Describe 压缩文件
     * @params [fileName, libType]
     */
    public File getZipFilesFis(List<TreeData> treeDatas, Map millsToCodeMap, File file) {
        //初始化数组大小为每个文件夹下的个数乘以具体有多少个文件夹(树状文件夹+场景)
        List<String> innerFiles = new ArrayList<>();
        List<InputStream> fileInputStreams = new ArrayList<>();
        minIOUtils = new MinIOUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(), minIoClientConfig.getSecretKey());
        InputStream in = null;
//        String tempFileName = "";
        String fileName = "";
//        JSONObject jsonObject=new JSONObject();
        Map<String, BaseMetadata> domianInfo = new HashMap<>();
        List<ObjRole> roles = new ArrayList<>();
        List<BusiDocument> busiDocuments = new ArrayList<>();
        List<FuncServ> funcServs = new ArrayList<>();
        List<Page> pages = new ArrayList<>();
        List<PageLogic> pageLogics = new ArrayList<>();
        for (TreeData treeData : treeDatas) {
//            jsonObject.accumulate(treeData.getCode(),treeData.getName());
            BucketLibType bucketLibType = BucketLibType.getByContainsValue(treeData.getType());

            fileName = treeData.getCode().split("_")[0];
            String localScenePath = "";
            try {
                String miniopath = treeData.getStorePath().replaceAll(treeData.getCode(), fileName);
                in = minIOUtils.getObject(bucketLibType.toString(), miniopath.substring(StrUtil.lastIndexOf(miniopath, "/", 2, false) + 1));
                localScenePath = getParentPath(treeDatas, treeData, treeData.getCode());
                //如果是域则只需要拼接信息 不需要存储目录和文件，信息最后存储到最外层的domain.domn.info中
                if (bucketLibType.equals(BucketLibType.DOMAIN_BUCKET)) {
                    getInfoFileMetaData(bucketLibType, in, domianInfo);
                    continue;
                    //如果为场景单元
                } else if (bucketLibType.equals(BucketLibType.SCENEUNIT_BUCKET)) {
//                    ByteArrayOutputStream out=new ByteArrayOutputStream();
//                    IoUtil.copy(in,out);
                    SceneUnit unit = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))), SceneUnit.class, true, CopyOptions.create());
                    //添加与场景单元相关的角色对象
                    roles.addAll(sceneUnitMapper.getObjRoleByUnit(unit.getUnitId()));
                    //添加与场景单元相关的数据对象单据
                    busiDocuments.addAll(sceneUnitMapper.getObjDataByUnit(unit.getUnitId()));
                    //添加与场景单元相关的服务的数据信息
                    funcServs.addAll(sceneUnitMapper.getObjServByUnit(unit.getUnitId()));
                    //将页面信息放置在当前场景单元的目录下
                    for (Page page : sceneUnitMapper.getPageByUnit(unit.getUnitId())) {
                        BaseMetadata baseMetadata = new BaseMetadata();
                        try {
                            pageToInfoFileMeta(page, baseMetadata, unit.getUnitCode(), unit.getVersion());
                            innerFiles.add(localScenePath + page.getPageCode() + FileSuffixEnum.PAGE + FileEndEnum.INFO);
                            fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                    //将逻辑流信息放置在当前场景单元的目录下
                    for (PageLogic pageLogic : sceneUnitMapper.getPageLogicByUnit(unit.getUnitId())) {
                        BaseMetadata baseMetadata = new BaseMetadata();
                        try {
                            pageLogicToInfoFileMeta(pageLogic, baseMetadata, unit.getUnitCode(), unit.getVersion());
                            innerFiles.add(localScenePath + pageLogic.getLogiCode() + FileSuffixEnum.PAGELOGIC + FileEndEnum.INFO);
                            fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                    BaseMetadata baseMetadata = new BaseMetadata();
                    sceneUnitToInfoFileMeta(unit, baseMetadata);
                    in = new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes());
                } else {
                    in = getInfoFileMetaData(bucketLibType, in, domianInfo);
                }

            } catch (Exception e) {
                e.printStackTrace();
                if (e.getMessage().contains("The specified key does not exist")) {
                    in = new ByteArrayInputStream("{}".getBytes());
                }
            }
            if (in == null) {
                System.out.println(String.format("当前文件【%s】内容为空：", treeData.getStorePath()));
            } else {
                innerFiles.add(localScenePath + treeData.getStorePath().substring(treeData.getStorePath().lastIndexOf("/") + 1));
                fileInputStreams.add(in);
            }
        }
        if (domianInfo != null && !domianInfo.isEmpty()) {
            //将域的全集信息放置在最外层
            innerFiles.add("domain.domn.info");
            fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(domianInfo).getBytes()));
        }
        //将对象-角色信息放置在最外层的object目录下
        for (ObjRole objRole : roles) {
            BaseMetadata roleMetadata = new BaseMetadata();
            try {
                objRoleToInfoFileMeta(objRole, roleMetadata);
                innerFiles.add("object/" + objRole.getCode() + FileSuffixEnum.OBJ_ROLE + FileEndEnum.INFO);
                fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(roleMetadata).getBytes()));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        //将对象-数据信息放置在最外层的object目录下
        for (BusiDocument busiDocument : busiDocuments) {
            BaseMetadata baseMetadata = new BaseMetadata();
            try {
                objDocuToInfoFileMeta(busiDocument, baseMetadata);
                innerFiles.add("object/" + busiDocument.getDocuCode() + FileSuffixEnum.OBJ_DATA + FileEndEnum.INFO);
                fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        //将对象-服务信息放置在最外层的object目录下
        for (FuncServ funcServ : funcServs) {
            BaseMetadata baseMetadata = new BaseMetadata();
            try {
                objServToInfoFileMeta(funcServ, baseMetadata);
                innerFiles.add("object/" + funcServ.getCode() + FileSuffixEnum.SERVICE + FileEndEnum.INFO);
                fileInputStreams.add(new ByteArrayInputStream(JSONUtil.toJsonStr(baseMetadata).getBytes()));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }


        String[] filepaths = innerFiles.toArray(new String[innerFiles.size()]);
        InputStream[] fiss = fileInputStreams.stream().toArray(InputStream[]::new);

        ZipUtil.zip(file, filepaths, fiss);
        return file;
    }

    /**
     * @return java.io.InputStream || created at 2023/11/10 22:57
     * @author LQ
     * @Describe 复制流
     * @params [input]
     */
    private static InputStream cloneInputStream(InputStream input) {

        try {

            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            byte[] buffer = new byte[1024];

            int len;

            while ((len = input.read(buffer)) > -1) {

                baos.write(buffer, 0, len);

            }

            baos.flush();

            return new ByteArrayInputStream(baos.toByteArray());

        } catch (IOException e) {

            e.printStackTrace();

            return null;

        }

    }

    /**
     * @return java.io.InputStream || created at 2023/10/17 9:50
     * @author LQ
     * @Describe 获取iml文件中的数据
     * @params [in]
     */
    private InputStream getImlFileMetaData(InputStream in, Map millsToCodeMap) {
        ImlFileMetadata fileMetadata = new ImlFileMetadata();
        JSONObject jsonObject = JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8")));
//        ImlFileMetadata.Describe iml = BeanUtil.mapToBean(jsonObject, ImlFileMetadata.Describe.class, true, CopyOptions.create());
        ImlFileMetadata.Describe iml = new ImlFileMetadata.Describe();
        if (!jsonObject.isEmpty() && !jsonObject.getJSONObject("describe").isEmpty()) {
            JSONObject describe = jsonObject.getJSONObject("describe");
            if (millsToCodeMap.isEmpty()) {
                iml.setAfter(describe.get("after") != null ? describe.getString("after") + "" : "");
                iml.setParent(describe.get("parent") != null ? describe.getString("parent") + "" : "");
                iml.setBefore(describe.get("before") != null ? describe.getString("before") + "" : "");
                iml.setBelongTo(describe.get("belongTo") != null ? describe.getString("belongTo") + "" : "");
                iml.setPrimaryObj(describe.get("primaryObj") != null ? describe.getString("primaryObj") + "" : "");
                iml.setRole(describe.getObject("role", List.class));
            } else {
                iml.setAfter(describe.get("after") != null ? millsToCodeMap.get(describe.getString("after")) + "" : "");
                iml.setParent(describe.get("parent") != null ? millsToCodeMap.get(describe.getString("parent")) + "" : "");
                iml.setBefore(describe.get("before") != null ? millsToCodeMap.get(describe.getString("before")) + "" : "");
                iml.setBelongTo(describe.get("belongTo") != null ? describe.getString("belongTo") + "" : "");
                iml.setPrimaryObj(describe.get("primaryObj") != null ? describe.getString("primaryObj") + "" : "");
                List<String> roleCodes = describe.getObject("role", List.class);
                List<String> roleMills = new ArrayList<>();
                for (String code : roleCodes) {
                    //如果未有相应的角色的时间戳则放原来的角色code
                    roleMills.add(millsToCodeMap.get(code) != null ? millsToCodeMap.get(code).toString() : code);
                }
                iml.setRole(roleMills);
            }

        }
        fileMetadata.setDescribe(iml);
        return new ByteArrayInputStream(JSON.toJSONString(fileMetadata).getBytes());
    }

    /**
     * @return java.io.InputStream || created at 2023/10/16 16:33
     * @author LQ
     * @Describe 根据类型转化数据流为infoMeta信息
     * @params [bucketLibType, in]
     */
    private InputStream getInfoFileMetaData(BucketLibType bucketLibType, InputStream in, Map<String, BaseMetadata> domainInfo) throws ParseException {
        BaseMetadata fileMetadata = null;
        switch (bucketLibType) {
            case DOMAIN_BUCKET:
                Domain domain = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))), Domain.class, true, CopyOptions.create());
                if (domain != null) {
                    domainToInfoFileMeta(domain, domainInfo);
                }
                break;
            case SCENE_BUCKET:
                Scene scene = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))), Scene.class, true, CopyOptions.create());
                if (scene != null) {
                    fileMetadata = new SceneMetadata();
                    sceneToInfoFileMeta(scene, fileMetadata);
                }
                break;
            case SCENEUNIT_BUCKET:
                SceneUnit sceneUnit = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))), SceneUnit.class, true, CopyOptions.create());
                if (sceneUnit != null) {
                    fileMetadata = new SceneUnitMetadata();
                    sceneUnitToInfoFileMeta(sceneUnit, fileMetadata);
                }
                break;
            case PAGECOMP_BUCKET:
                CompPage compPage = BeanUtil.mapToBean(JSON.parseObject(IoUtil.read(in, Charset.forName("utf-8"))), CompPage.class, true, CopyOptions.create());
                if (compPage != null) {
                    fileMetadata = new PageCompMetadata();
                    compPageToInfoFileMeta(compPage, fileMetadata);
                }
                break;
        }
        return new ByteArrayInputStream(JSON.toJSONString(fileMetadata).getBytes());
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 页面逻辑流转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void pageLogicToInfoFileMeta(PageLogic pageLogic, BaseMetadata fileMetadata, String unitCode, String unitVersion) throws ParseException {
        PageFlowMetadata.Meta meta = new PageFlowMetadata.Meta();
        PageFlowMetadata.Reference reference = new PageFlowMetadata.Reference();
        meta.setCode(pageLogic.getLogiCode());
        meta.setName(pageLogic.getLogiName());
        meta.setVersion(pageLogic.getVersion() + "");
        meta.setDescribe(pageLogic.getLogiDesc());
        meta.setCreator(pageLogic.getCreatedBy());
        if (pageLogic.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(pageLogic.getCreationDate()).getTime());
        }
        if (pageLogic.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(pageLogic.getLastEditDate()).getTime());
        }
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 页面转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void compPageToInfoFileMeta(CompPage compPage, BaseMetadata fileMetadata) throws ParseException {
        PageCompMetadata.Meta meta = new PageCompMetadata.Meta();
        PageCompMetadata.Reference reference = new PageCompMetadata.Reference();
        meta.setCode(compPage.getPageCode());
        meta.setName(compPage.getPageName());
        meta.setVersion(compPage.getPageVersion() + "");
        meta.setDescribe(compPage.getPageDesc());
        meta.setCreator(compPage.getCreatedBy());
        meta.setCompView(compPage.getPageView());
        meta.setCompDemo(compPage.getPageDemo());
        List<PageCompMetadata> pageCompMetadataList = new ArrayList<>();
        if (compPage.getPageInfo().trim().startsWith("{\"meta\":")) {
            PageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(compPage.getPageInfo()), PageCompMetadata.class, true, CopyOptions.create());
            pageCompMetadataList = compMetadata.getMeta().getChildren();
        }
        meta.setChildren(pageCompMetadataList);
        if (compPage.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(compPage.getCreationDate()).getTime());
        }
        if (compPage.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(compPage.getLastEditDate()).getTime());
        }
        reference.setBelong(compPage.getParentId());
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 页面转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void pageToInfoFileMeta(Page page, BaseMetadata fileMetadata, String unitCode, String unitVersion) throws ParseException {
        PageMetadata.Meta meta = new PageMetadata.Meta();
        PageMetadata.Reference reference = new PageMetadata.Reference();
        meta.setCode(page.getPageCode());
        meta.setName(page.getPageName());
        meta.setVersion(page.getVersion() + "");
        meta.setDescribe(page.getPageDesc());
        meta.setCreator(page.getCreatedBy());
        if (page.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(page.getCreationDate()).getTime());
        }
        if (page.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(page.getLastEditDate()).getTime());
        }
        reference.setBelong(unitCode);
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 服务转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void objServToInfoFileMeta(FuncServ funcServ, BaseMetadata fileMetadata) throws ParseException {
        ServiceMetadata.Meta meta = new ServiceMetadata.Meta();
        ServiceMetadata.Reference reference = new ServiceMetadata.Reference();
        meta.setCode(funcServ.getCode());
        meta.setName(funcServ.getName());
        meta.setVersion(funcServ.getVersion() + "");
        meta.setDescribe(funcServ.getDesc());
        meta.setCreator(funcServ.getCreatedBy());
        if (funcServ.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(funcServ.getCreationDate()).getTime());
        }
        if (funcServ.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(funcServ.getLastEditDate()).getTime());
        }
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 数据对象转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void objDocuToInfoFileMeta(BusiDocument busiDocument, BaseMetadata fileMetadata) throws ParseException {
        DataMetadata.Meta meta = new DataMetadata.Meta();
        DataMetadata.Reference reference = new DataMetadata.Reference();
        meta.setCode(busiDocument.getDocuCode());
        meta.setName(busiDocument.getDocuName());
        meta.setVersion(busiDocument.getVersion() + "");
        meta.setDescribe(busiDocument.getDocuDesc());
        meta.setCreator(busiDocument.getCreatedBy());
        if (busiDocument.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(busiDocument.getCreationDate()).getTime());
        }
        if (busiDocument.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(busiDocument.getLastEditDate()).getTime());
        }
        reference.setBelong(busiDocument.getObjId());
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 场景转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void objRoleToInfoFileMeta(ObjRole objRole, BaseMetadata fileMetadata) throws ParseException {
        RoleMetadata.Meta meta = new RoleMetadata.Meta();
        RoleMetadata.Reference reference = new RoleMetadata.Reference();
        meta.setCode(objRole.getCode());
        meta.setName(objRole.getName());
        meta.setVersion(objRole.getVersion() + "");
        meta.setDescribe(objRole.getDesc());
        meta.setCreator(objRole.getCreatedBy());
        if (objRole.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(objRole.getCreationDate()).getTime());
        }
        if (objRole.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(objRole.getLastEditDate()).getTime());
        }
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 场景转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void sceneUnitToInfoFileMeta(SceneUnit sceneUnit, BaseMetadata fileMetadata) throws ParseException {
        SceneUnitMetadata.Meta meta = new SceneUnitMetadata.Meta();
        SceneUnitMetadata.Reference reference = new SceneUnitMetadata.Reference();
        meta.setCode(sceneUnit.getUnitCode());
        meta.setName(sceneUnit.getUnitName());
        meta.setVersion(sceneUnit.getVersion());
        meta.setDescribe(sceneUnit.getUnitDesc());
        meta.setCreator(sceneUnit.getCreatedBy());
        if (sceneUnit.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(sceneUnit.getCreationDate()).getTime());
        }
        if (sceneUnit.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(sceneUnit.getLastEditDate()).getTime());
        }
        reference.setMainBizObject(sceneUnit.getPrimaryObj() != null ? sceneUnit.getPrimaryObj().getPrimObjId() : "");
        reference.setPrimaryPage(sceneUnit.getPrimaryPageId());
        Scene scene = sceneMapper.getSceneInfoById(sceneUnit.getScenId());
        reference.setBelong(scene != null ? scene.getScenCode() : "");

        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 场景转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void sceneToInfoFileMeta(Scene scene, BaseMetadata fileMetadata) throws ParseException {
        SceneMetadata.Meta meta = new ServiceCompMetadata.Meta();
        SceneMetadata.Reference reference = new SceneMetadata.Reference();
        meta.setCode(scene.getScenCode());
        meta.setName(scene.getScenName());
        meta.setDescribe(scene.getScenDesc());
        meta.setVersion(scene.getVersion());
        meta.setCreator(scene.getCreatedBy());
        if (scene.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(scene.getCreationDate()).getTime());
        }
        if (scene.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(scene.getLastEditDate()).getTime());
        }
        Scene parScene = sceneMapper.getSceneInfoById(scene.getParScenId());
        Scene preScene = sceneMapper.getSceneInfoById(scene.getPreScenId());
        Domain domain = domainMapper.getDomainInfoById(scene.getDomnId());
        Domain rootDomain = domainMapper.getRootDomainInfoById(scene.getDomnId());
        reference.setBelong(parScene != null ? parScene.getScenCode() : domain.getDomnCode());
        reference.setPreScene(preScene != null ? preScene.getScenCode() : "");
        List<String> assdomains = new ArrayList<>();
        assdomains.add(domain.getDomnCode());
        reference.setAssociateDoamin(domain != null ? assdomains : new ArrayList<>());
        reference.setMainBizDomain(rootDomain != null ? rootDomain.getDomnCode() : "");
        reference.setMainBizObject(scene.getScenMobj());

        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
    }

    /**
     * @return void || created at 2023/10/16 16:28
     * @author LQ
     * @Describe 域转infoMeta实体
     * @params [domain, fileMetadata]
     */
    private void domainToInfoFileMeta(Domain domain, Map<String, BaseMetadata> retMetadata) throws ParseException {
        BaseMetadata fileMetadata = new BaseMetadata();
        DomainMetadata.Meta meta = new BaseMetadata.Meta();
        DomainMetadata.Reference reference = new BaseMetadata.Reference();
        meta.setCode(domain.getDomnCode());
        meta.setName(domain.getDomnName());
        meta.setDescribe(domain.getDomnDesc());
        meta.setVersion(domain.getVersion());
        meta.setCreator(domain.getCreatedBy());
        if (domain.getCreationDate() != null) {
            meta.setCreateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(domain.getCreationDate()).getTime());
        }
        if (domain.getLastEditDate() != null) {
            meta.setUpdateTime(new SimpleDateFormat("YYYY-MM-DD HH:mm:ss").parse(domain.getLastEditDate()).getTime());
        }
        Domain parDomain = domainMapper.getDomainInfoById(domain.getParDomnId());
        reference.setBelong(parDomain != null ? parDomain.getDomnCode() : "");
        fileMetadata.setMeta(meta);
        fileMetadata.setReference(reference);
        fileMetadata.setSource(new HashMap<>());
        retMetadata.put(domain.getDomnCode(), fileMetadata);
    }

    //将导出来的文件的内容改为本地的内容,并将映射的文件写入到对应的目录下
    private String getLocalPageAndLogicRels(InputStream in, String localScenePath, List<String> files, List<InputStream> inputStreams, MinIOUtils minIOUtils) {
        String fileContent = IoUtil.read(in, Charset.forName("UTF-8"));
        List<PageAndLogic> pageAndLogics = JSONUtil.toList(fileContent, PageAndLogic.class);
        List<PageAndLogic> retPageAndLogics = new ArrayList<>();
        for (PageAndLogic pageAndLogic : pageAndLogics) {
            InputStream is = null;
            if (pageAndLogic.getPagePath() != null && StringUtils.isNotEmpty(pageAndLogic.getPagePath())) {
                String localPagePath = localScenePath + SceneSubFold.SCENE_UNIT.toString() + "/" + pageAndLogic.getPagePath().substring(pageAndLogic.getPagePath().lastIndexOf("/") + 1);
                if (!files.contains(localPagePath)) {
                    try {
                        //获取引用文件中对应文件的流
                        is = minIOUtils.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), pageAndLogic.getPagePath());
                        pageAndLogic.setPagePath(localPagePath);
                    } catch (Exception e) {
                        e.printStackTrace();
                        is = new ByteArrayInputStream("{}".getBytes());
                    }
                    inputStreams.add(is);
                    //把文件流待写入的路径改为本地路径
                    files.add(pageAndLogic.getPagePath());
                }
            }
            if (pageAndLogic.getPageLogicPath() != null && StringUtils.isNotEmpty(pageAndLogic.getPageLogicPath())) {
                String localPageLogicPath = localScenePath + SceneSubFold.SCENE_UNIT.toString() + "/" + pageAndLogic.getPageLogicPath().substring(pageAndLogic.getPageLogicPath().lastIndexOf("/") + 1);
                if (!files.contains(pageAndLogic.getPageLogicPath())) {
                    //捕获获取逻辑流时出现异常的处理情况
                    try {
                        is = minIOUtils.getObject(BucketLibType.PAGELOGIC_BUCKET.toString(), pageAndLogic.getPageLogicPath());
                        pageAndLogic.setPageLogicPath(localPageLogicPath);
                    } catch (Exception e) {
                        is = new ByteArrayInputStream("{}".getBytes());
                        e.printStackTrace();
                    }
                    inputStreams.add(is);
                    files.add(pageAndLogic.getPageLogicPath());
                }
            }
            retPageAndLogics.add(pageAndLogic);
        }
        return JSONUtil.parseArray(retPageAndLogics).toString();
    }

    /**
     * @return java.lang.String || created at 2023/8/24 17:18
     * @author LQ
     * @Describe 递归查找父级路径
     * @params [list, node, path]
     */
    private String getParentPath(List<TreeData> list, TreeData node, String path) {
        if (null != node.getPid() && StringUtils.isNotEmpty(node.getPid()) && !node.getType().endsWith("domain")) {
            if (!node.getType().endsWith(ResLibType.SCENE.toString())) {
                //找到对应父级节点
                node = findNodeFormList(list, node.getPid());
                if (node == null) {
                    return path + "/";
                }
                path = node.getCode() + "/" + path;
                //递归拼接路径
                return getParentPath(list, node, path);
            } else {
                return path + "/";
            }
        } else {
            return path + "/";
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.TreeData || created at 2023/8/24 17:17
     * @author LQ
     * @Describe 查找列表中对应的节点数据
     * @params [list, pid]
     */
    private TreeData findNodeFormList(List<TreeData> list, String pid) {
        for (TreeData treeData : list) {
            if (treeData.getId().equals(pid) && !treeData.getType().endsWith("domain") && !treeData.getType().endsWith("unit")) {
                return treeData;
            }
        }
        return null;
    }

    /**
     * @return java.lang.String || created at 2023/8/24 17:20
     * @author LQ
     * @Describe genj
     * @params [fileName]
     */
    private String getPathByName(String fileName) {
        String[] strs = fileName.split("\\.");
        String path = "//";
        String tempPath = "";
        for (String str : strs) {
            tempPath = path.substring(StrUtil.lastIndexOf(path, "/", 2, false) + 1,
                    StrUtil.lastIndexOf(path, "/", 1, false));
            if (path.equals("//")) {
                path = str + "/";
            } else {
                path += tempPath + "." + str + "/";
            }
        }
        return path;
    }

    /**
     * @return void || created at 2023/10/16 15:10
     * @author LQ
     * @Describe 给code和存储路径中添加时间戳
     * @params [treeDataList]
     */
    public void addTimeMillsToCodeOrStorePath(List<TreeData> treeDataList, Map millsToCodeMap) {
        final long[] currTime = {System.currentTimeMillis()};
        treeDataList.forEach(treeData -> {
            currTime[0] += currTime[0] + 1;
            millsToCodeMap.put(treeData.getCode(), currTime[0]);
            String targetCode = treeData.getCode() + "_" + currTime[0];
            //替换路径中的目录
            treeData.setStorePath(treeData.getStorePath().replaceAll(treeData.getCode(), targetCode));
            //替换code
            treeData.setCode(targetCode);
        });
    }
}
