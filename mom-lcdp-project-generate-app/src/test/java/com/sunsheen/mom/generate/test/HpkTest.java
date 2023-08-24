package com.sunsheen.mom.generate.test;

import cn.hutool.core.util.ZipUtil;
import org.junit.jupiter.api.Test;

import java.io.File;

public class HpkTest {

    @Test
    public void unHkp() {
        File unzip = ZipUtil.unzip("/Users/wu_tengda/Desktop/20101.02.Scenexxx061.hpk",
                "/Users/wu_tengda/Desktop");
        System.out.println(unzip.getAbsolutePath());
    }
}
