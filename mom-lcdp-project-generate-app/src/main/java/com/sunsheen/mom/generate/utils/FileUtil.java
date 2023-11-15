package com.sunsheen.mom.generate.utils;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;

import java.nio.file.Path;

public class FileUtil extends cn.hutool.core.io.FileUtil {

    /**
     * 读取文件,并json反序列化
     *
     * @param path   文件的path
     * @param tClass 类
     * @param <T>
     * @return
     */
    public static <T> T readJsonToBean(Path path, Class<T> tClass) {
        String text = readString(path.toFile(), CharsetUtil.CHARSET_UTF_8);
        return JSON.parseObject(text, tClass);
    }
}
