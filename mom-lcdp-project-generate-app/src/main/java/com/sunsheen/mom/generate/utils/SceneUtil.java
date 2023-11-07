package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDto;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class SceneUtil {


    /**
     * 数据转换
     */
    public static <T extends ObjectDto> List<T> readData(Class<T> clazz, FlowDataDto data, Path imlPath, String rooPath) {
        List<T> result = new ArrayList<>();
        for (T objectData : data.getFlowData(clazz)) {
            String id = objectData.getId();
            String fullPath = ProjectNodeUtil.findFileFullPathById(imlPath, id);
            File f1 = Paths.get(rooPath, fullPath).toFile();
            String s1 = FileUtil.readString(f1, CharsetUtil.CHARSET_UTF_8);
            result.add(JSON.parseObject(s1, clazz));
        }
        return result;
    }
}
