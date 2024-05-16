package com.sunsheen.mom.generate.test;

import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

public class PathTest {
    @Test
    public void getFileName() {
        String targetParentPath = "/Users/wu_tengda/Documents/凇幸科技/绩效";
        String fileName = Paths.get(targetParentPath).toFile().getName();
        System.out.println(fileName);
    }
}
