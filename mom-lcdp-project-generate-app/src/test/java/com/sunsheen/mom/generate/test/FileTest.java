package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        String a = "aaaa.scene_info";
        System.out.println(a.substring(a.indexOf("_")));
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
}
