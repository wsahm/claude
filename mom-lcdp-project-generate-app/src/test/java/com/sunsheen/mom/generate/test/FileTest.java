package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import com.alibaba.druid.sql.ast.SQLStructDataType.Field;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.utils.TmpUtil;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;

/**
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
    public void rename() {
        File file = new File("/Users/wu_tengda/work/mom_project_workspace/ceshigongcheng/src/main/biz/YW.S.0000.SCYX_1697386328599/ZY.S.0000.SCYX.DYGL_1697386328578/CJ.S.0000.SCYX.DYGL.X.XXXX.XXXX.X.XXXX.PHQI_1697386338590/object/role/aaaa.info");
        FileUtil.rename(file, "bbbb.info", true);
    }

    @Test
    public void subStr() {
//        String a = "aaaa.scene_info";
//        System.out.println(a.substring(a.indexOf("_")));


        String fileName = "PG.XXX.page.info";
        String suffix = fileName.substring(fileName.length() - 10);
        System.out.println(suffix);
    }

    @Test
    public void replaceAll() {
        String folder = "com.def.demo";
        System.out.println(folder.replace(Matcher.quoteReplacement("."), Matcher.quoteReplacement(File.separator)));

    }

    @Test
    public void getPath() {
        Path filePath = Paths.get("/Users/wu_tengda/Documents/project1/project");
        System.out.println(filePath.getParent().getFileName().toString());
    }

    @Test
    public void getCode() {
        String subDomainCode = "ZY.S.0000.JHYX.0000";
        subDomainCode = subDomainCode.substring(subDomainCode.indexOf(".") + 1);
        System.out.println(subDomainCode);

        String sceneCode = "CJ.S.0000.JHYX.0000.0.0000.0000.L.WLXQ.BZWL";
        sceneCode = sceneCode.substring(3, 19);
        System.out.println(sceneCode);
    }
    
    @Test 
    public void ls() {
    	String dstPath = "D:\\MOM-LowCodePlatform\\newtest";
    	System.out.println(getFiles(dstPath));
    }
    
    private List<File> getFiles(String dstPath) {
		File[] list = FileUtil.ls(dstPath);
		List<File> result = new ArrayList<>();
		for (File file : list) {
			if (file.isDirectory()) {
				result.addAll(getFiles(file.getAbsolutePath()));
			}
			result.add(file);
		}
		
		return result;
	}
    
    @Test
    public void testRefer() {
    	String path = "D:\\33.json";
    	List<PageCompMetadata> list = TmpUtil.buildPageCompMetadatas(FileUtil.readUtf8String(path));
    	System.out.println(list.size());
    	for (PageCompMetadata pageCompMetadata : list) {
			System.out.println(pageCompMetadata.getMeta().getCode() + "----" + pageCompMetadata.getReference().getPageFlow());
		}
    	//System.out.println(list);
    }
    
    @Test
    public void testPageFlowCompRefer() {
    	String path = "D:\\pageFlowComp1.json";
    	List<PageFlowCompMetadata> list = TmpUtil.buildPageFlowCompMetadatas(FileUtil.readUtf8String(path));
    	System.out.println(list.size());
    	for (PageFlowCompMetadata pageCompMetadata : list) {
			System.out.println(pageCompMetadata.getMeta().getCode()+"--"+pageCompMetadata.getMeta().getName() + "----" + pageCompMetadata.getReference().getService());
		}
    	//System.out.println(list);
    }
}
