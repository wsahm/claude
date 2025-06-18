package com.sunsheen.mom.base.source.test;

import org.junit.jupiter.api.Test;

public class StringTest {

    @Test
    public void suffix() {
        String fileName = "CJ.S.0000.ZYYX.ZYGL.0.0000.0000.D.CQJD.VGPB.scen.info";
        fileName = fileName.substring(0, fileName.length() - 10);
        System.out.println(fileName);
    }

    @Test
    public void isEmpty() {
        String aaa = null;
        String bbb = "1";
        if (bbb.equals(aaa)) {
            System.out.println(111);
        }
    }
}
