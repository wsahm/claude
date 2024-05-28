/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.dao.RelMapper;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.constants.PrefixConstants;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata.FlowChildren;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

import static com.sunsheen.mom.base.source.interceptor.UserContext.UNKNOWN_USER;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@RequiredArgsConstructor
@Service(BaseSourceConstants.SCENE_UNIT)
public class SceneUnitStrategyImpl implements ComponentStrategy<SceneUnit> {
    private static final String BUCKET = BucketLibType.PAGE_BUCKET.toString();
    private final SceneUnitMapper sceneUnitMapper;
    private final StorageService storageService;
    private final RelMapper relMapper;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        SceneUnitMetadata metadata = objectMapper.readValue(conflict.getResContent(), SceneUnitMetadata.class);
        SceneUnit scene = ConvertUtil.convertSceneUnitMetadataToSceneUnit(metadata);
        String code = scene.getUnitCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> scene.getVersion();
            case HANDLE_TYPE_CREATE -> {
                String version = sceneUnitMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield scene.getVersion();
                } else {
                    double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                    yield actualVersion + "";
                }
            }
            case HANDLE_TYPE_NORMAL -> conflict.getConfVersion();
            default -> throw new IllegalStateException("Unexpected value: " + conflict.getHandleType());
        };
        return Map.of(code, newVersion);
    }

    @SneakyThrows
    @Override
    public SceneUnit storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        SceneUnitMetadata metadata = objectMapper.readValue(conflict.getResContent(), SceneUnitMetadata.class);
        SceneUnit unit = ConvertUtil.convertSceneUnitMetadataToSceneUnit(metadata);
        // 更新索引
        String code = unit.getUnitCode();
        String version = codeIdMapping.get(code);
        unit.setVersion(version);
        String sceneId = unit.getScenId();
        if (sceneId != null && !sceneId.isBlank() && codeIdMapping.containsKey(sceneId)) {
            sceneId += "_" + codeIdMapping.get(sceneId);
        }
        unit.setScenId(sceneId);
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        String ip = UserContext.currentIP().getHostAddress();
        Instant now = Instant.now();
        unit.setCreatedBy(userId);
        unit.setCreatedAt(now);
        unit.setCreationIp(ip);
        unit.setLastEditBy(userId);
        unit.setLastEditIp(ip);
        unit.setUpdatedAt(now);
        List<RelEntity> relEntities = calc(unit, metadata);
        storageService.uploadFile(BUCKET, unit.getUnitStorPath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        sceneUnitMapper.save(unit);
        if (!relEntities.isEmpty()) {
            relMapper.saveAllUnitAndLibRel(relEntities);
        }
        return unit;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<SceneUnit> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputSceneUnitLib(conflict, resType, minioStorPath, datas, versionMap, relsEntities);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {
        return CollUtil.toList(analysisSceneUnitConflict(relativePath, info, filePath));
    }

    private void inputSceneUnitLib(Conflict conflict, String resType, String minioStorPath, List<SceneUnit> sceneunits,
                                   Map<String, String> versionMap, List<RelEntity>... relsEntities) throws Exception {
        try {
            SceneUnitMetadata unitMetadata = JSONUtil.toBean(conflict.getResContent(), SceneUnitMetadata.class);
            SceneUnit sceneUnit = ConvertUtil.convertSceneUnitMetadataToSceneUnit(unitMetadata);
            String code = sceneUnit.getUnitCode();
            String originVersion = sceneUnit.getVersion();
            List<RelEntity> unitAndLibRels = relsEntities[0];
            switch (conflict.getHandleType()) {
                case HANDLE_TYPE_COVER: {
                    versionMap.put(code, originVersion);
                    // 修改数据库信息
                    sceneUnitMapper.updateSceneUnitMaxVersion(sceneUnit);
                    // 删除原来的对象
                    storageService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                    break;
                }
                case HANDLE_TYPE_CREATE: {
                    String version = sceneUnitMapper.getMaxVersionByCode(code);
                    if (CharSequenceUtil.isEmpty(version)) {
                        versionMap.put(code, originVersion);
                    } else {
                        double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                        versionMap.put(code, actualVersion + "");
                    }

                    sceneunits.add(sceneUnit);
                    break;
                }
                case HANDLE_TYPE_NORMAL: {
                    String version = conflict.getConfVersion();
                    versionMap.put(code, version);
                    return;
                }
                default:
                    return;
            }
            unitAndLibRels.addAll(calc(sceneUnit, unitMetadata));

            // 上传info文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(sceneUnit).getBytes()));
            // 上传iml文件内容
//			storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
//					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
//					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            // 上传src文件内容（源文件）
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            // transactionManager.rollback(transactionStatus);
            throw new TransactionalException("场景单元入库发生异常：" + e.getMessage());
        }
    }

    private List<RelEntity> calc(SceneUnit sceneUnit, SceneUnitMetadata unitMetadata) {
        List<RelEntity> unitAndLibRels = new ArrayList<>();
        String unitId = sceneUnit.getUnitId();
        String path = sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(),
                FileEndEnum.RELATIONSHIP.toString());
        List<RelEntity> rels = new ArrayList<>();
        if (sceneUnit.getPrimaryObj() != null && StrUtil.isNotEmpty(sceneUnit.getPrimaryObj().getPrimObjId())) {
            // 主对象
            List<RelEntity> mainObjEntities = getRelEntities(
                    CollUtil.toList(sceneUnit.getPrimaryObj().getPrimObjId()), unitId,
                    ResLibType.OBEJCT_DATA.toString(), path);
            unitAndLibRels.addAll(mainObjEntities);
            // rels.addAll(mainObjEntities);
        }
        ObjectDataMetadata objectData = unitMetadata.getReference().getObjectData();
        getObjectDataRel(sceneUnit, objectData, unitAndLibRels, rels);
        // 平级置关系 页面
        if (sceneUnit.getPrimaryPageId() != null && StringUtils.isNotEmpty(sceneUnit.getPrimaryPageId())) {
            // 主页面
            List<RelEntity> mainPageEntities = getRelEntities(CollUtil.toList(sceneUnit.getPrimaryPageId()), unitId,
                    ResLibType.PAGE.toString(), path);
            unitAndLibRels.addAll(mainPageEntities);
            // rels.addAll(mainPageEntities);
        }
        // 关联的页面与页面逻辑流
        List<FlowChildren> childrens = unitMetadata.getSource().getFlow().getChildren();
        if (CollUtil.isNotEmpty(childrens)) {
            List<String> pages = new ArrayList<>();
            List<String> pageLogics = new ArrayList<>();
            for (FlowChildren child : childrens) {
                String childId = child.getId();
                if (childId.startsWith(PrefixConstants.PAGE_CODE_PREFIX_PG)) {
                    pages.add(childId);
                } else if (childId.startsWith(PrefixConstants.PAGE_FLOW_CODE_PREFIX_PL)) {
                    pageLogics.add(childId);
                }
            }
            List<RelEntity> pageEntities = getRelEntities(pages, unitId, ResLibType.PAGE.toString(), path);
            List<RelEntity> pageLogicEntities = getRelEntities(pageLogics, unitId, ResLibType.PAGE_LOGIC.toString(),
                    path);
            unitAndLibRels.addAll(pageLogicEntities);
            unitAndLibRels.addAll(pageEntities);
        }
        return unitAndLibRels;
    }

    private void getObjectDataRel(SceneUnit sceneUnit, ObjectDataMetadata objectData, List<RelEntity> unitAndLibRels,
                                  List<RelEntity> rels) {
        if (objectData == null) {
            return;
        }
        String unitId = sceneUnit.getUnitId();
        // 平级置关系 数据对象
        List<String> objDatas = objectData.getData();
        String type = ResLibType.OBEJCT_DATA.toString();
        String path = sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(),
                FileEndEnum.RELATIONSHIP.toString());
        List<RelEntity> tmps = getRelEntities(objDatas, unitId, type, path);
        unitAndLibRels.addAll(tmps);
        rels.addAll(tmps);
        // 平级关系 角色
        List<String> roles = objectData.getRole();
        List<RelEntity> tmpRoless = getRelEntities(roles, unitId, ResLibType.OBJECT_ROLE.toString(), path);
        unitAndLibRels.addAll(tmpRoless);
        rels.addAll(tmpRoless);
        // 平级关系 内外部接口
        List<ObjectDataMetadata.Service> services = objectData.getService();
        if (CollUtil.isEmpty(services)) {
            return;
        }
        for (ObjectDataMetadata.Service service : services) {
            String code = service.getCode();
            String serviceType = ResLibType.SERVICE.toString(); //service.getType();

            RelEntity relEntity = new RelEntity();
            relEntity.setPreId(unitId);
            relEntity.setAfterId(code);
            relEntity.setIsUpdw("N");
            relEntity.setCompType(serviceType);
            relEntity.setRelStorePath(path);
            relEntity.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
            unitAndLibRels.add(relEntity);
            rels.add(relEntity);
        }
    }

    private List<RelEntity> getRelEntities(List<String> datas, String unitId, String type, String path) {
        List<RelEntity> result = new ArrayList<>();
        if (CollUtil.isEmpty(datas)) {
            return result;
        }
        for (String data : datas) {
            RelEntity preRel = new RelEntity();
            preRel.setPreId(unitId);
            preRel.setAfterId(data);
            preRel.setIsUpdw("N");
            preRel.setCompType(type);
            preRel.setRelStorePath(path);
            preRel.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
            result.add(preRel);
        }
        return result;
    }

    private Conflict analysisSceneUnitConflict(String relativePath, String info, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        SceneUnitMetadata sceneUnitMetadata = JSONUtil.toBean(info, SceneUnitMetadata.class);
        conflict.setResContent(info);
        conflict.setResIml(JSONUtil.toJsonStr(sceneUnitMetadata.getReference()));
        conflict.setId(UUID.randomUUID().toString());
        SceneUnit sceneUnit = ConvertUtil.convertSceneUnitMetadataToSceneUnit(sceneUnitMetadata);
        String minioStorPath = sceneUnit.getUnitStorPath();
        conflict.setResFilepath(minioStorPath);

        // 判断存储的对象是否存在
        if (storageService.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
            // 获取场景单元的内容比对
            InputStream is = storageService.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
            String content = IoUtil.read(is, StandardCharsets.UTF_8);
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                SceneUnit sceneUnitTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), SceneUnit.class, true,
                        CopyOptions.create());
                isEq = sceneUnit.equals(sceneUnitTarget);
            } else {
                isEq = false;
            }
            conflict.setConfType(
                    !isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
            conflict.setConfCause(
                    !isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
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

}
