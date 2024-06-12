/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.PageLogicMapper;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompType;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.*;
import com.sunsheen.mom.base.source.pojo.metadata.NpmPageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.PageCompViewTool;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.constants.PrefixConstants;
import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.exception.TransactionalException;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.sunsheen.mom.base.source.interceptor.UserContext.UNKNOWN_USER;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@RequiredArgsConstructor
@Service(BaseSourceConstants.PAGE_COMP)
@Slf4j
public class PageCompStrategyImpl implements ComponentStrategy<CompPage> {
    private static final String BUCKET = BucketLibType.PAGECOMP_BUCKET.toString();
    @Value("${mom.tmp.down-path}")
    private String tempDir;
    private final CompMapper compMapper;
    private final StorageStrategy storageStrategy;
    private final PageLogicMapper pageLogicMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        PageCompViewTool compViewTool;
        try {
            compViewTool = objectMapper.readValue(conflict.getResContent(), PageCompViewTool.class);
        } catch (JsonProcessingException e) {
            log.error("页面构件数据解析错误：", e);
            throw new BusinessException(e);
        }
        String code = compViewTool.getCode();
        CompPage cp = compMapper.selectCompPageMaxVersionByCode(code);
        Double version = (cp != null && cp.getPageVersion() != null)
                ? ConvertUtil.getDoubleVersion(cp.getPageVersion().toString(), Double.NaN)
                : 1.00;
        return Map.of(code, version + "");
    }

    public CompPage storageWith(Conflict conflict, Map<String, String> codeVersionMapping) {
        PageCompViewTool compViewTool;
        try {
            compViewTool = objectMapper.readValue(conflict.getResContent(), PageCompViewTool.class);
        } catch (JsonProcessingException e) {
            log.error("页面构件数据解析错误：", e);
            throw new BusinessException(e);
        }
        // 创建待存放的页面构件对象
        CompPage compPage = new CompPage();
        // 路径为物资编码文件夹/物资编码+文件后缀（二级，如.domn.info）
        compPage.setPagePath(compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE
                + FileEndEnum.INFO);
        CompPage cp = compMapper.selectCompPageMaxVersionByCode(compViewTool.getComponentName());
        compPage.setPageVersion((cp != null && cp.getPageVersion() != null)
                ? ConvertUtil.getDoubleVersion(cp.getPageVersion().toString(), Double.NaN)
                : 1.00);
        compPage.setPageInfo(JSONUtil.parse(compViewTool).toString());
        String pageCode = compViewTool.getCode();
        if (CharSequenceUtil.isEmpty(pageCode)) {
            throw new RuntimeException("物资编码为空");
        }
        String version = compPage.getPageVersion() + "";
        compPage.setPageId(pageCode + "_" + version);
        compPage.setParentId(compViewTool.getParentId());
        // 这个实际传的是物资编码值，不会为空
        compPage.setPageCode(pageCode);
        compPage.setPageName(StringUtils.isNotEmpty(compViewTool.getName()) ? compViewTool.getName()
                : compViewTool.getComponentName());
        compPage.setPageType(
                JSONUtil.parseArray(compViewTool.getChildren()).size() > 0 ? "pageCompBusi" : "pageCompBasic");
        compPage.setCreatedBy(UserContext.currentUser().orElse(UNKNOWN_USER).getUserid());
        compPage.setPageDesc("解析：【" + conflict.getOrgFilepath() + "】中获得的页面组件【" + compPage.getPageName() + "】");
        compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        compPage.setCreationIp(UserContext.currentIP().getHostAddress());

        List<String> flows = new ArrayList<>();
        // 页面组件的依赖关系，和当前压缩包内所有页面逻辑流存在依赖关系
        for (String code : codeVersionMapping.keySet()) {
            if (code.startsWith(PrefixConstants.PAGE_FLOW_CODE_PREFIX_PL)) {
                String flowVersion = codeVersionMapping.get(code);
                String flowId = code + "_" + flowVersion;
                flows.add(flowId);
            }
        }
        compPage.setFlowIds(flows);
        // 更新审计信息
        String ip = UserContext.currentIP().getHostAddress();
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        Instant now = Instant.now();
        compPage.setCreatedBy(userId);
        compPage.setCreatedAt(now);
        compPage.setCreationIp(ip);
        compPage.setLastEditBy(userId);
        compPage.setLastEditIp(ip);
        compPage.setUpdatedAt(now);
        storageStrategy.uploadFile(BUCKET, compPage.getPagePath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        compMapper.saveCompPage(compPage);
        return compPage;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<CompPage> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        if (!conflict.getResContent().trim().contains("{\"meta\":")) {
            inputPageCompLib(conflict, resType, minioStorPath, datas, versionMap,
                    compImg, relsEntities);
        } else {
            inputPageCompLib(conflict, resType, minioStorPath, datas, versionMap,
                    relsEntities);
        }
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {
        if (info.contains("\"meta\"")) {
            return analysisPageCompConflict(relativePath, info, filePath);
        }
        // 参数：本地文件路径，解析出来的文件内容，文件系统中向导路径
        return analysisPageCompConflict(relativePath, info, replace, filePath);
    }

    private void inputPageCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPage> compPages,
                                  Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        try {
            List<RelEntity> busiBaseCompRels = relsEntities[0];
            // 将文件内容转化为可视化工具的的实例
            PageCompViewTool compViewTool = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
                    PageCompViewTool.class, true, CopyOptions.create());
            // 创建待存放的页面构件对象
            CompPage compPage = new CompPage();
            // 路径为物资编码文件夹/物资编码+文件后缀（二级，如.domn.info）
            compPage.setPagePath(compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE
                    + FileEndEnum.INFO);
            CompPage cp = compMapper.selectCompPageMaxVersionByCode(compViewTool.getComponentName());
            compPage.setPageVersion((cp != null && cp.getPageVersion() != null)
                    ? ConvertUtil.getDoubleVersion(cp.getPageVersion().toString(), Double.NaN)
                    : 1.00);
            compPage.setPageInfo(JSONUtil.parse(compViewTool).toString());
            String pageCode = compViewTool.getCode();
            if (CharSequenceUtil.isEmpty(pageCode)) {
                throw new RuntimeException("物资编码为空");
            }
//			compPage.setPageId(compViewTool.getId());
            String version = compPage.getPageVersion() + "";
            compPage.setPageId(pageCode + "_" + version);
            compPage.setParentId(compViewTool.getParentId());
            // 这个实际传的是物资编码值，不会为空

            compPage.setPageCode(pageCode);
            compPage.setPageName(StringUtils.isNotEmpty(compViewTool.getName()) ? compViewTool.getName()
                    : compViewTool.getComponentName());
            compPage.setPageType(
                    JSONUtil.parseArray(compViewTool.getChildren()).size() > 0 ? "pageCompBusi" : "pageCompBasic");
            compPage.setCreatedBy("system");
            compPage.setPageDesc("解析：【" + conflict.getOrgFilepath() + "】中获得的页面组件【" + compPage.getPageName() + "】");
            compPage.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            compPage.setCreationIp(Ipv4Util.LOCAL_IP);
            compPage.setPageView(compImg);

            // 覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                version = (cp != null && cp.getPageVersion() != null) ? cp.getPageVersion().toString()
                        : BaseSourceConstants.INIT_VERSION;
                versionMap.put(pageCode, version);
                // 修改数据库信息()
                compMapper.updateCompPageMaxVersion(compPage);
                // 删除原来的对象
                storageStrategy.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                // 创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compPages.add(compPage);
                versionMap.put(pageCode, version);
            }

            List<RelEntity> rels = new ArrayList<>();
            // 添加构件间的关联关系
            RelEntity rel = new RelEntity();
            if (compPage != null && StringUtils.isNotEmpty(compPage.getParentId())) {
                // 添加构件间的关联关系
                rel.setPreId(compPage.getParentId());
                rel.setAfterId(compPage.getPageId());
                rel.setCompType(ResLibType.PAGE_COMP.toString());
                rel.setIsUpdw("Y");
                rel.setRelStorePath(compPage.getPagePath());
                busiBaseCompRels.add(rel);
                rels.add(rel);
            }
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPage.getPagePath(),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(compPage).getBytes()));
            // 上传iml文件内容
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(rel).getBytes()));
            // 上传src文件内容（源文件）
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            throw new TransactionalException("页面组件入库异常：" + e.getMessage());
        }
    }

    private void inputPageCompLib(Conflict conflict, String resType, String minioStorPath, List<CompPage> compPages,
                                  Map<String, String> versionMap, List<RelEntity>... relsEntities) throws Exception {
        try {
            List<RelEntity> busiBaseCompRels = relsEntities[0];
            List<RelEntity> compPageAndFlowRels = relsEntities[1];
            // 将文件内容转化为可视化工具的的实例
            PageCompMetadata compMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
                    PageCompMetadata.class, true, CopyOptions.create());
            CompPage compPage = ConvertUtil.describeToCompPage(compMetadata);
            // 覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                // 修改数据库信息()
                compMapper.updateCompPageMaxVersion(compPage);
                // 删除原来的对象
                storageStrategy.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                // 创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                compPages.add(compPage);
            }
            List<RelEntity> rels = new ArrayList<>();
            RelEntity rel = new RelEntity();
            if (compPage != null && StringUtils.isNotEmpty(compPage.getParentId())) {
                // 添加构件间的关联关系
                rel.setPreId(compPage.getParentId());
                rel.setAfterId(compPage.getPageId());
                rel.setCompType(ResLibType.PAGE_COMP.toString());
                rel.setIsUpdw("Y");
                rel.setRelStorePath(compPage.getPagePath());
                busiBaseCompRels.add(rel);
                rels.add(rel);
            }
            // 添加页面组件与逻辑流关联关系
            List<PageCompMetadata.PageFlow> flows = compMetadata.getReference().getPageFlows() != null
                    ? compMetadata.getReference().getPageFlows()
                    : new ArrayList<>();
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
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(), compPage.getPagePath(),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(compPage).getBytes()));
            // 上传iml文件内容
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            // 上传src文件内容（源文件）
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            throw new TransactionalException("页面构件入库异常：" + e.getMessage(), e);
        }
    }

    private List<Conflict> analysisPageCompConflict(String relativePath, String info, String filePath)
            throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        // 把解析出来的文件内容转化为工具端的页面组件实例
        NpmPageCompMetadata npmPageCompMetadata = BeanUtil.mapToBean(
                (StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), NpmPageCompMetadata.class,
                true, CopyOptions.create());
        // 构件类型冲突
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
            // 原文件的大小和创建时间
            conflict.setOrgSize(
                    decimalFormat.parse((JSONUtil.toJsonStr(compType).getBytes().length / 1024d) + "").doubleValue());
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
        // 构件冲突
        if (npmPageCompMetadata.getChildren() != null) {
            // 遍历查看组件是否存储
            for (PageCompMetadata compMetadata : npmPageCompMetadata.getChildren()) {
                CompPage compPage = ConvertUtil.describeToCompPage(compMetadata);
                conflict = new Conflict();
                conflict.setResFilepath(compPage.getPagePath());
                conflict.setResFilename(compPage.getPageCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
                conflict.setOrgFilepath(filePath);
                conflict.setId(UUID.randomUUID().toString());
                compMetadata.getMeta().setOrgCodeAddr(filePath + "/" + compPage.getPageCode() + ".npmcode.zip");
                conflict.setResContent(JSONUtil.toJsonStr(compMetadata));
                // 把上级类型的code给下级的构件信息中
                compMetadata.getReference().setBelong(npmPageCompMetadata.getCode());
                /*********** 当前这个设置有问题，待调整 *********/
                conflict.setResIml(JSONUtil.toJsonStr(compMetadata.getReference()));
                String minioPath = compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
                        + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO;
                conflict.setResFilename(
                        compMetadata.getMeta().getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
                if (storageStrategy.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath)) {
                    // 获取页面组件的内容比对
                    InputStream is = storageStrategy.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath);
                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
                    // 获取存储在文件系统中的文件
                    CompPage compPageTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), CompPage.class, true,
                            CopyOptions.create());
                    // 判断当前组件是否冲突
                    boolean isEq = compPageTarget.equals(compPage);
                    conflict.setConfType(
                            !isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                    conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString()
                            : ConflictType.NORMAL_TEXT.toString());
                    conflict.setOrgSize(decimalFormat
                            .parse((JSONUtil.toJsonStr(compPageTarget).getBytes().length / 1024d) + "").doubleValue());
                    conflict.setOrgCtime(compPageTarget.getCreationDate());
                } else {
                    conflict.setConfType(ConflictType.NOT_FOUND.toString());
                    conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
                }
                conflict.setNpmCodeAddr(
                        BucketLibType.NPM_CODE_BUCKET + "/" + npmPageCompMetadata.getCode() + ".npmcode.zip");
                conflict.setNowSize(
                        decimalFormat.parse(JSONUtil.toJsonStr(compPage).getBytes().length / 1024d + "").doubleValue());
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

    private List<Conflict> analysisPageCompConflict(String relativePath, String info, String iml, String filePath)
            throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        // 把解析出来的文件内容转化为工具端的页面组件实例
        PageCompViewTool pageCompViewTool = BeanUtil.mapToBean(
                (StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), PageCompViewTool.class,
                true, CopyOptions.create());
        String code = relativePath.replace(BaseSourceConstants.PAGE_COMP_SUFFIX, "");
//        String minioStorPath = conflict.getResFilepath().substring(StringUtils.lastOrdinalIndexOf(conflict.getResFilepath(), "/", 2) + 1);
//        String[] paths = SceneSubFold.SCENE_UNIT.toString().split("/");
        // 将page_flow目录替换为页面逻辑流的编码（文件夹）
//        minioStorPath = minioStorPath.replace(paths[paths.length - 1], conflict.getResFilename().split(FileSuffixEnum.COMPONENT_PAGE.toString())[0]);
        pageCompViewTool.setCode(code);
        List<PageCompViewTool> compViewTools = new ArrayList<>();
        // 获取组合组件下所以的基础组件
        getPageComps(pageCompViewTool, compViewTools);
        // 遍历查看组件是否存储
        for (PageCompViewTool compViewTool : compViewTools) {

            Conflict conflict = new Conflict();
            conflict.setResFilepath(relativePath);
            conflict.setOrgFilepath(filePath);
            conflict.setId(UUID.randomUUID().toString());
            conflict.setResContent(JSON.toJSONString(compViewTool));
            /*********** 当前这个设置有问题，待调整 *********/
            conflict.setResIml(iml);
            String minioPath = compViewTool.getCode() + "/" + compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE
                    + FileEndEnum.INFO;
            conflict.setResFilename(compViewTool.getCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
            if (storageStrategy.isObjectExist(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath)) {
                // 获取页面组件的内容比对
                InputStream is = storageStrategy.getObject(BucketLibType.PAGECOMP_BUCKET.toString(), minioPath);
                String content = IoUtil.read(is, Charset.forName("UTF-8"));
                // 获取存储在文件系统中的文件
                PageCompViewTool pageCompViewToolTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content),
                        PageCompViewTool.class, true, CopyOptions.create());
                // 判断当前组件是否冲突
                boolean isEq = compViewTool.equals(pageCompViewToolTarget);
                conflict.setConfType(
                        !isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString()
                        : ConflictType.NORMAL_TEXT.toString());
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

    private void getPageComps(PageCompViewTool pageCompViewTool, List<PageCompViewTool> retPageComps) {
        if (StringUtils.isEmpty(pageCompViewTool.getParentId())) {
            pageCompViewTool.setParentId("copComp");
        }
        retPageComps.add(pageCompViewTool);
        // 如果要解析下面的基础组件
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
     * 下载页面组件
     *
     * @param id       页面组件Id
     * @param fileName 文件名
     * @return 生成的压缩文件
     */
    public File downLoad(String id, String fileName) {
        Path rootDirectory = createCacheDirectory(fileName);
        CompPage page = compMapper.selectPageCompInfoById(id);
        Path pageFile = rootDirectory.resolve(page.getPageCode() + FileSuffixEnum.COMPONENT_PAGE + FileEndEnum.INFO);
        try (InputStream in = storageStrategy.getObject(BUCKET, page.getPagePath())) {
            FileUtil.writeFromStream(in, pageFile.toFile());
        } catch (IOException e) {
            log.error("页面组件[{}] 写入错误！", page.getPageId(), e);
            throw new BusinessException(e);
        }
        List<String> flowIds = page.getFlowIds();
        if (flowIds != null && !flowIds.isEmpty()) {
            List<PageLogic> flows = pageLogicMapper.getAllByIdIn(flowIds);
            for (PageLogic flow : flows) {
                Path flowFile = rootDirectory.resolve(flow.getLogiCode() + FileSuffixEnum.PAGELOGIC + FileEndEnum.INFO);
                try (InputStream in = storageStrategy.getObject(BucketLibType.PAGELOGIC_BUCKET.toString(), flow.getLogiStorePath())) {
                    FileUtil.writeFromStream(in, flowFile.toFile());
                } catch (IOException e) {
                    log.error("页面逻辑流[{}] 写入错误！", flow.getLogiId(), e);
                    throw new BusinessException(e);
                }
            }
        }
        File file = ZipUtil.zip(rootDirectory.toFile());
        return FileUtil.rename(file, "%s_v%s.zip".formatted(page.getPageCode(), page.getPageVersion()), true);
    }

    private Path createCacheDirectory(String fileName) {
        Path cacheDirectory = Paths.get(tempDir, "页面组件" + System.currentTimeMillis(), fileName);
        try {
            Files.createDirectories(cacheDirectory);
            return cacheDirectory;
        } catch (IOException e) {
            log.error("临时文件夹创建失败:", e);
            throw new IllegalStateException("临时文件夹创建失败:", e);
        }

    }
}
