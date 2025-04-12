package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageFlowCompMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type FileTest
 */
@SpringBootTest
public class FileTest {

    @Test
    public void moveContent() {
        File file = new File("/Users/wu_tengda/Documents/project/project");
        File file1 = new File("/Users/wu_tengda/Documents/project/react");
        FileUtil.copyContent(file, file1, true);


    }

    @Test
    public void findFiles() {
        String java = Paths.get("/Users/wu_tengda/work/mom_project_workspace/sssssss/src/main/java").toString();
        List<File> files = FileUtil.loopFiles(java, pathname -> {
            String fileName = pathname.getName();
            System.out.println(fileName);
            if (fileName.equals(ProjectConstants.BOOTSTRAP_JAVA)) {
                return true;
            }
            return false;
        });
        files.forEach(file -> {

        });
        System.out.println(files.size());
    }

    public static void main(String[] args) {

        File file = new File("/Users/wu_tengda/Desktop/bbbb/test222.txt");
        FileUtil.rename(file, "1111.txt", true);
        FileUtil.rename(file.getParentFile(), "cccc", true);

    }

    @Test
    public void rename() {
        File file = new File("/Users/wu_tengda/Desktop/test");
        FileUtil.rename(file, "bbbb", true);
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

    @Autowired
    CompileStrategy<PageFlowMetadata> compileStrategy;

    @Test
    public void testPageFlowCompRefer1() {
        String path = "/Users/wu_tengda/Downloads/pageFlowComp2.json";
        PageFlowMetadata pageFlowMetadata = compileStrategy.analyzeCompMetadata(FileUtil.readUtf8String(path));

//        System.out.println(pageFlowMetadata.getComponent().size());
//        for (PageFlowCompMetadata pageCompMetadata : pageFlowMetadata.getComponent()) {
//            System.out.println(pageCompMetadata.getMeta().getCode() + "--" + pageCompMetadata.getMeta().getName() + "----" + pageCompMetadata.getReference().getService());
//        }
        //System.out.println(list);
    }
}
