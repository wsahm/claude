package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Test;

import java.io.File;

public class FileTest {

    @Test
    public void moveContent() {
        File file = new File("/Users/wu_tengda/Documents/project/project");
        File file1 = new File("/Users/wu_tengda/Documents/project/react");
        FileUtil.copyContent(file, file1, true);
    }
}
