package com.sunsheen.mom.generate.test;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.ImlFileMetadata;
import com.sunsheen.mom.generate.pojo.InfoFileMetadata;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class InfoFileMetadataTest {


    @Test
    public void toJSONString() {
        InfoFileMetadata infoFileMetadata = new InfoFileMetadata();
        InfoFileMetadata.Describe describe = new InfoFileMetadata.Describe();

        describe.setId(StrUtil.uuid().replace("-", ""));
        describe.setName("CJ.S.0000.SCYX.DYGL.X.XXXX.XXXX.X.XXXX.PHQI");
        describe.setAsName("新产品定义管理");
        describe.setVersion("1.0");
        describe.setDesc("描述信息示例");
        describe.setCreateUserId(StrUtil.uuid().replace("-", ""));
        describe.setCreateTime(1634124311000L);
        describe.setUpdateTime(1634124355000L);
        infoFileMetadata.setDescribe(describe);
        System.out.println(JSON.toJSONString(infoFileMetadata));
    }

    @Test
    public void toJSONString1() {
        ImlFileMetadata infoFileMetadata = new ImlFileMetadata();
        ImlFileMetadata.Describe describe = new ImlFileMetadata.Describe();
        describe.setParent("1634124311000");
        describe.setAfter("1634124311000");
        describe.setBefore("1634124311000");
        infoFileMetadata.setDescribe(describe);
        List<String> str = new ArrayList<>();
        str.add("1634124311000");
        str.add("1634124311000");
        describe.setRole(str);
        System.out.println(JSON.toJSONString(infoFileMetadata));
    }
}
