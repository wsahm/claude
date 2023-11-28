package com.sunsheen.mom.generate.test;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.generate.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.strategy.impl.compile.PageCompileStrategy;
import com.sunsheen.mom.generate.strategy.impl.compile.PageFlowCompileStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.nio.charset.Charset;

@SpringBootTest
public class PageAnalyzeComMetadata {

    @Autowired
    PageCompileStrategy pageCompileStrategy;

    @Test
    public void pageAnalyze() {
        File file = new File("/Users/wu_tengda/Desktop/FrontEndComponentsDemo/src/main/biz/10004/10004.SceneMate884001/scene_unit/page/Switch.unit.info");
        String json = FileUtil.readString(file, Charset.defaultCharset());
        PageMetadata pageMetadata = pageCompileStrategy.analyzeCompMetadata(json);
        System.out.println(JSON.toJSONString(pageMetadata));
    }
}
