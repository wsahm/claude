package com.sunsheen.mom.base.source.test;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CollTest {

    @Test
    public void isEmpty() {
        String aaa = "111";
        List<String> array = new ArrayList<>();
        if (array.contains(aaa)) {
            System.out.println("包含");
        }
    }
}
