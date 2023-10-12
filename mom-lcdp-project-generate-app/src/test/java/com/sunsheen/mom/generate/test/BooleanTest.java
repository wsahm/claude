package com.sunsheen.mom.generate.test;

import org.junit.jupiter.api.Test;

public class BooleanTest {

    @Test
    public void isTrue() {
        boolean flag = Boolean.parseBoolean("false");
        System.out.println(flag);
    }
}
