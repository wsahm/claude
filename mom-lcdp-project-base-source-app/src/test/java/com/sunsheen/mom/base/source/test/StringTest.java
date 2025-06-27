package com.sunsheen.mom.base.source.test;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;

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
    @Test
    public void testJson() {
        String content = FileUtil.readString("D:\\mom-work\\mom_base_source\\workspace\\pageComponent\\CP.PGCP.COCP.AMJK\\1.00/CP.PGCP.COCP.AMJK.pcom.info");
        PageCombineComponentMetadata metadata1 = JSON.parseObject(content, PageCombineComponentMetadata.class);
        PageCombineComponentMetadata metadata = FileUtil.readJsonToBean(new File("D:\\mom-work\\mom_base_source\\workspace\\pageComponent\\CP.PGCP.COCP.AMJK\\1.00/CP.PGCP.COCP.AMJK.pcom.info"), PageCombineComponentMetadata.class);
        System.out.println( metadata);
    }
}
