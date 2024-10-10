package com.sunsheen.mom.generate.test;

import org.junit.jupiter.api.Test;

import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;

import cn.hutool.core.util.StrUtil;

public class BooleanTest {
    @Test
    public void isTrue() {
        boolean flag = Boolean.parseBoolean("false");
        System.out.println(flag);
        System.out.println(StrUtil.uuid());
    }
    
    
    @Test
    void testDefault() {
    	BaseSourceDownload baseSourceDownload = new BaseSourceDownload();
    	System.out.println(baseSourceDownload.getIsDownSuccess());
    }
}
