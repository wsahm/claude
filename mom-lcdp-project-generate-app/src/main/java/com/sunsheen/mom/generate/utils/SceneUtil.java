package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.object.ObjectDto;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class SceneUtil {


    /**
     * 数据转换
     */
    public static <T extends ObjectDto> List<T> readData(Class<T> clazz, FlowDataDto data, String projectPath) {
        List<T> result = new ArrayList<>();
        for (T objectData : data.getFlowData(clazz)) {
            Path path = Paths.get(projectPath, ProjectManagerConstants.BASE_PARENT_FOLDER, objectData.getFullPath());
            File f1 = getFile(path);
            String s1 = FileUtil.readString(f1, CharsetUtil.CHARSET_UTF_8);
            result.add(JSON.parseObject(s1, clazz));
        }
        return result;
    }

    /**
     * 查找文件
     */
    public static File getFile(Path path) {
        File f1 = path.toFile();
        //文件不存在表示修改物质编码了,就采用后缀时间戳来查找文件.
        if (!f1.exists()) {
            String fileName = f1.getName();
            String suffix = fileName.substring(fileName.indexOf("_"));
            File[] files = FileUtil.ls(f1.getParent());
            for (File f2 : files) {
                if (f2.getName().endsWith(suffix)) {
                    f1 = f2;
                }
            }
        }
        return f1;
    }
}
