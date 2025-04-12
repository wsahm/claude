package com.sunsheen.mom.generate.test;


import java.io.File;
import java.util.List;
import java.util.Map;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;

import cn.hutool.core.lang.TypeReference;

public class Test {

    @org.junit.jupiter.api.Test
    public void test1() {
        File file = new File("/Users/wu_tengda/Desktop/未命名.txt");
        TypeReference<List<Map<String, String>>> typeReference = new TypeReference<List<Map<String, String>>>() {
        };
        String text = FileUtil.readUtf8String(file);
        List<Map<String, String>> result = JSONUtil.toBean(text, typeReference, true);
        for (Map<String, String> map : result) {
            String parentCode = map.get("code");
            List<Map<String, String>> permissions = JSONUtil.toBean(map.get("permissions"), typeReference, true);
            int count = 0;
            for (Map<String, String> map1 : permissions) {
                String sql = "INSERT INTO component_das_db.permission (id, code, description, ext, href, name, sequence, parent, type) " +
                        "VALUES ('" + StrUtil.getPrimaryKey() + "', '" + map1.get("code") + "', '', '', '" + map1.get("code") + "', '" + map1.get("name") + "', " + (++count) + ", '" + parentCode + "', '885f8fc6d6cd4e5bbdd429d1712b5731');";
                System.out.println(sql);

            }
        }
    }
}
