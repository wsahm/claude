package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.base.source.dao.PageMapper;
import com.sunsheen.mom.base.source.dao.RelMapper;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.CombineService;
import com.sunsheen.mom.base.source.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static com.sunsheen.mom.base.source.pojo.enums.FileEndEnum.INFO;
import static com.sunsheen.mom.base.source.pojo.enums.FileEndEnum.SOURCE;
import static com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum.SCENE_UNIT;

/**
 * 场景单元 压缩包组合
 *
 * @author wangning 2024/05/07
 */
@Component("sceneUnitCombineService")
@RequiredArgsConstructor
public class SceneUnitCombineService implements CombineService {
    private final StorageService storageService;
    private final SceneUnitMapper sceneUnitMapper;
    private final RelMapper relMapper;
    private final PageMapper pageMapper;

    @Override
    public File combine(String id) {
        throw new UnsupportedOperationException("暂不支持");
    }

    void combineToDirectory(SceneUnit sceneUnit, Path unitDirectory) {
        Path unitFile = unitDirectory.resolve(sceneUnit.getUnitCode() + SCENE_UNIT + INFO);
        InputStream in = storageService.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(),
                sceneUnit.getUnitStorPath().replace(INFO.toString(), SOURCE.toString()));
        FileUtil.writeFromStream(in, unitFile.toFile());
        List<RelEntity> entities = relMapper.findUnitAndLibRelByUnitId(sceneUnit.getUnitId());
        ;
        for (RelEntity entity : entities) {
            switch (Objects.requireNonNull(ResLibType.getByValue(entity.getCompType()))) {
                case PAGE -> {
                    //TODO page构件写入unitDirectory
                }
                case PAGE_LOGIC -> {
                    //TODO pageLogic写入unitDirectory
                }
            }
            storageService.getObject(BucketLibType.valueOf(entity.getCompType()).toString(), "");


        }

    }
}
