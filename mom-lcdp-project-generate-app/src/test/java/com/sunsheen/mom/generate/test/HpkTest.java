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

    @Test
    public void zip() {
        String srcPath = "/Users/wu_tengda/work/mom_project_workspace/test999/src/main/biz";
        String outDir = "/Users/wu_tengda/work/mom_project_workspace/test999/tmp/test999.hpk";
        File zipFile = ZipUtil.zip(srcPath, outDir);
        System.out.println(zipFile.getAbsolutePath());
    }
}
