package com.sunsheen.mom.generate.utils;

import java.util.HashMap;
import java.util.Map;

public class YmlUtil {
    /**
     * 根据参数的路径获取yml配置的map
     *
     * @param dict
     * @param paramsPath yml配置的参数路径示例：spring.datasource.url
     * @return
     */
    public static Map<String, Object> getYmlConfigByParamsPath(Map<String, Object> dict, String paramsPath) {
        String[] keys = paramsPath.split("\\.");
        Map<String, Object> currentMap = dict;
        for (String key : keys) {
            if (!currentMap.containsKey(key)) {
                currentMap.put(key, new HashMap<>());
            }
            currentMap = (Map) currentMap.get(key);
        }
        return currentMap;
    }
}
