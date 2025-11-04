package com.sunsheen.mom.design.util;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * MapList工具类
 */
public class MapListConvertUtils {

    /**
     * List 转换成 Map<K, V> （一个 key 对应一个对象）
     *
     * @param list      被转换的列表
     * @param keyMapper key 的获取方式
     * @param <K>       Map 的 key 类型
     * @param <V>       Map 的 value 类型
     * @return Map<K, V>
     */
    public static <K, V> Map<K, V> toMap(List<V> list, Function<V, K> keyMapper) {
        if (list == null) {
            return Collections.emptyMap();
        }
        return list.stream()
                .collect(Collectors.toMap(
                        keyMapper,
                        v -> v,
                        (v1, v2) -> v1, // 遇到重复 key，保留第一个
                        LinkedHashMap::new
                ));
    }

    /**
     * List 转换成 Map<K, List<V>> （一个 key 对应多个对象）
     *
     * @param list      被转换的列表
     * @param keyMapper key 的获取方式
     * @param <K>       Map 的 key 类型
     * @param <V>       Map 的 value 类型
     * @return Map<K, List < V>>
     */
    public static <K, V> Map<K, List<V>> toMapList(List<V> list, Function<V, K> keyMapper) {
        if (list == null) {
            return Collections.emptyMap();
        }
        return list.stream()
                .filter(v -> keyMapper.apply(v) != null) // 过滤掉键为null的元素
                .collect(Collectors.groupingBy(
                        keyMapper,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }
}
