package com.sunsheen.mom.generate.test;

import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class CodeTest {

    @Autowired
    @Qualifier("scene")
    MaterialCodeStrategy materialCodeStrategy;

    /**
     * 获取物质编码
     */
    @Test
    public void getCode() {
//        String code = materialCodeStrategy.getCode();
        String code = materialCodeStrategy.update("CJ.0.0000.0000.0000.0.0000.0000.0.0000.RIYC", "ZY.P.CDSX.SCYX.DYGL", "L.AOXX");
        System.out.println(code);
    }
}
