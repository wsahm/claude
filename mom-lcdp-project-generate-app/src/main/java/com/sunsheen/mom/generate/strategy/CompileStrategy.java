package com.sunsheen.mom.generate.strategy;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;

import java.util.List;

/**
 * 场景,场景单元,页面,页面逻辑流等相关文件编译接口
 */
public interface CompileStrategy<T extends BaseMetadata> {

    OmlMetadata.Reference compile(String path);

    default List<BaseSourceDownload> downBaseSource(List<BaseSourceDownload> baseSourceDownloads) {
        return null;
    }

    default BaseSourceDownload downBaseSource(BaseSourceDownload baseSourceDownload){return null;}

    default void loadScene(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
    }

    default void loadScene(BaseSourceDownload baseSourceDownload, String projectName, String newCode) {}

    default void buildMeta(List<BaseSourceDownload> baseSourceDownloads, String projectName, String newCode) {

    }


    default T getMetadata(String path, Class<T> clazz) {
        String content = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        T metadata = JSON.parseObject(content, clazz);
        return metadata;
    }

    default T analyzeCompMetadata(String json) {
        return null;
    }
}
