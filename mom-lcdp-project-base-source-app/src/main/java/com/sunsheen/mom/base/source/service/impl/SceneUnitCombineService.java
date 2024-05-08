package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.service.CombineService;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 场景单元 压缩包组合
 *
 * @author wangning 2024/05/07
 */
@Component("sceneUnitCombineService")
public class SceneUnitCombineService implements CombineService {
    @Override
    public File combine(String id) {
        throw new UnsupportedOperationException("暂不支持");
    }
}
