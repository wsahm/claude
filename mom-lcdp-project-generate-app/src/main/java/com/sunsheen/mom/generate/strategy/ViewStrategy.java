package com.sunsheen.mom.generate.strategy;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;

/**
 * 视图接口
 */
public interface ViewStrategy<T extends ViewBaseDto> {

    T view(String path);

    default OmlMetadata getOmlText(String path) {
        String content = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
        OmlMetadata oml = JSON.parseObject(content, OmlMetadata.class);
        return oml;
    }
}
