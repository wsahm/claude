package com.sunsheen.mom.generate.test;

import cn.hutool.core.util.StrUtil;
import org.junit.jupiter.api.Test;

public class BooleanTest {

    @Test
    public void isTrue() {
        boolean flag = Boolean.parseBoolean("false");
        System.out.println(flag);
        System.out.println(StrUtil.uuid());
    }
}
