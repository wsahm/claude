package com.sunsheen.mom.generate.test;

import cn.hutool.core.util.ZipUtil;
import org.junit.jupiter.api.Test;

import java.io.File;

public class HpkTest {

    @Test
    public void unHkp() {
        File unzip = ZipUtil.unzip("/Users/wu_tengda/Desktop/CJ.S.0000.JHYX.ZXGL.X.XXXX.XXXX.X.XXXX.ICUP.hpk",
                "/Users/wu_tengda/Desktop");
        System.out.println(unzip.getAbsolutePath());
    }

    @Test
    public void zip() {
        String srcPath = "/Users/wu_tengda/Desktop/YW.S.0000.SCYX_1697386328578";
        String outDir = "/Users/wu_tengda/Desktop/YW.S.0000.SCYX_1697386328578.hpk";
        File zipFile = ZipUtil.zip(srcPath, outDir);
        System.out.println(zipFile.getAbsolutePath());
    }
}
