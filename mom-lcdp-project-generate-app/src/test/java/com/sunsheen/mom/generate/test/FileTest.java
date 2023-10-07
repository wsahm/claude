package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Paths;
import java.util.regex.Matcher;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type FileTest
 */
public class FileTest {

    @Test
    public void moveContent() {
        File file = new File("/Users/wu_tengda/Documents/project/project");
        File file1 = new File("/Users/wu_tengda/Documents/project/react");
        FileUtil.copyContent(file, file1, true);


        
    }
    
    @Test
    public void replaceAll() {
    	String folder = "com.def.demo";
    	System.out.println(folder.replace(Matcher.quoteReplacement("."),Matcher.quoteReplacement(File.separator)));
    	
    }
}
