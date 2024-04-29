package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        return readJsonToBean(path.toFile(), tClass);
    }

    public static <T> T readJsonToBean(File file, Class<T> tClass) {
        String text = readString(file, CharsetUtil.CHARSET_UTF_8);
        return JSON.parseObject(text, tClass);
    }

    public static <T> List<T> readJsonToList(Path path, Class<T> tClass) {
        return readJsonToList(path.toFile(), tClass);
    }

    public static <T> List<T> readJsonToList(File file, Class<T> tClass) {
        String text = readString(file, CharsetUtil.CHARSET_UTF_8);
        // 空返回对象
        if (CharSequenceUtil.isEmpty(text)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(text, tClass);
    }

    /**
     * 读取文件,并json反序列化成map类型
     *
     * @param path   文件的path
     * @param tClass map的value实体类型
     * @param <T>
     * @return
     */
    public static <T> Map<String, T> readJsonToMap(Path path, Class<T> tClass) {
        return readJsonToMap(path.toFile(), tClass);
    }

    public static <T> Map<String, T> readJsonToMap(File file, Class<T> tClass) {
        String text = readString(file, CharsetUtil.CHARSET_UTF_8);
        Map<String, Object> map = JSONUtil.toBean(text, Map.class);
        Map<String, T> result = new HashMap<>();
        for (String key : map.keySet()) {
            T t = JSONUtil.toBean(map.get(key).toString(), tClass);
            result.put(key, t);
        }
        return result;
    }

    /**
     * 将实体以json序列化成String后写入文件，覆盖模式
     *
     * @param t    实体内容
     * @param path 文件地址
     * @param <T>
     * @return
     * @throws IORuntimeException
     */
    public static <T> File writeString(T t, Path path) throws IORuntimeException {
        String text = JSONUtil.toJsonStr(t);
        return writeString(text, path.toFile(), CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * 将实体以json序列化成String后写入文件，覆盖模式
     *
     * @param t    实体内容
     * @param path 文件地址
     * @param <T>
     * @return
     * @throws IORuntimeException
     */
    public static <T> File writeString(T t, String path) throws IORuntimeException {
        String text = JSONUtil.toJsonStr(t);
        return writeString(text, new File(path), CharsetUtil.CHARSET_UTF_8);
    }

    public static File[] ls(Path path) {
        return ls(path.toString());
    }

}
