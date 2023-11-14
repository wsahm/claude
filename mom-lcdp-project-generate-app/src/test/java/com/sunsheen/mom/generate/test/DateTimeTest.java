package com.sunsheen.mom.generate.test;

import cn.hutool.core.date.DateUtil;
import org.junit.jupiter.api.Test;

public class DateTimeTest {

    @Test
    public void transform() {
        String aaa = "2023-11-13T14:00:08+08:00";

        long bb = DateUtil.parse(aaa).getTime();
        System.out.println(bb);
    }
}
