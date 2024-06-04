package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.base.source.dao.PageLogicMapper;
import com.sunsheen.mom.base.source.dao.PageMapper;
import com.sunsheen.mom.base.source.dao.RelMapper;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.CombineService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static com.sunsheen.mom.base.source.pojo.enums.FileEndEnum.INFO;
import static com.sunsheen.mom.base.source.pojo.enums.FileEndEnum.SOURCE;
import static com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum.*;

/**
 * 场景单元 压缩包组合
 *
 * @author wangning 2024/05/07
 */
@Component("sceneUnitCombineService")
@RequiredArgsConstructor
@Slf4j
public class SceneUnitCombineService implements CombineService {
    private final StorageStrategy storageStrategy;
    private final SceneUnitMapper sceneUnitMapper;
    private final RelMapper relMapper;
    private final PageMapper pageMapper;
    private final PageLogicMapper pageLogicMapper;

    @Override
    public File combine(String id) {
        throw new UnsupportedOperationException("暂不支持");
    }

    void combineToDirectory(SceneUnit sceneUnit, Path unitDirectory) {
        Path unitFile = unitDirectory.resolve(sceneUnit.getUnitCode() + SCENE_UNIT + INFO);
        InputStream in = storageStrategy.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(),
                sceneUnit.getUnitStorPath().replace(INFO.toString(), SOURCE.toString()));
        log.info("场景单元[{}]写入文件：{}", sceneUnit.getUnitId(), unitFile);
        FileUtil.writeFromStream(in, unitFile.toFile());
        List<RelEntity> entities = relMapper.findUnitAndLibRelByUnitId(sceneUnit.getUnitId());
        for (RelEntity entity : entities) {
            switch (Objects.requireNonNull(ResLibType.getByValue(entity.getCompType()))) {
                case PAGE -> {
                    Page page = pageMapper.selectPageInfoById(entity.getAfterId());
                    InputStream pageIn = storageStrategy.getObject(BucketLibType.PAGE_BUCKET.toString(), page.getPageStorePath()
                            .replace(INFO.toString(), SOURCE.toString()));
                    Path pageFile = unitDirectory.resolve(page.getPageCode() + PAGE + INFO);
                    log.info("页面[{}]写入文件：{}", page.getPageId(), pageFile);
                    FileUtil.writeFromStream(pageIn, pageFile.toFile());
                }
                case PAGE_LOGIC -> {
                    PageLogic pageLogic = pageLogicMapper.selectPageLogicInfoById(entity.getAfterId());
                    InputStream pageLogicIn = storageStrategy.getObject(BucketLibType.PAGELOGIC_BUCKET.toString(), pageLogic.getLogiStorePath()
                            .replace(INFO.toString(), SOURCE.toString()));
                    Path logicFile = unitDirectory.resolve(pageLogic.getLogiCode() + PAGELOGIC + INFO);
                    log.info("页面逻辑流[{}]写入文件：{}", pageLogic.getLogiId(), logicFile);
                    FileUtil.writeFromStream(pageLogicIn, logicFile.toFile());
                }
            }
        }
    }
}
