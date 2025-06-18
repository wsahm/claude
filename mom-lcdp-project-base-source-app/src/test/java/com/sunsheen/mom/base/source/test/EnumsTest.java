package com.sunsheen.mom.base.source.test;

import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import org.junit.jupiter.api.Test;

public class EnumsTest {

    @Test
    public void getValue() {
        String value = BucketEnums.SCENE_BUCKET.toString();
        String name = BucketEnums.SCENE_BUCKET.name();
        System.out.println(value);
        System.out.println(name);
    }

}
