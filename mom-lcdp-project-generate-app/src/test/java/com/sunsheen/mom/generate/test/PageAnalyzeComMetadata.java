package com.sunsheen.mom.generate.test;

import java.io.File;
import java.nio.charset.Charset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.strategy.impl.compile.PageCompileStrategy;

@SpringBootTest
public class PageAnalyzeComMetadata {

    @Autowired
    PageCompileStrategy pageCompileStrategy;

    @Test
    public void pageAnalyze() {
        File file = new File("E:\\Switch.unit.info");
        String json = FileUtil.readString(file, Charset.defaultCharset());
        
        PageMetadata pageMetadata = pageCompileStrategy.analyzeCompMetadata(json);
        System.out.println(JSON.toJSONString(pageMetadata));
    }
}
