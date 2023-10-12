package com.sunsheen.mom.generate.test;

import cn.hutool.core.util.EnumUtil;
import com.sunsheen.mom.generate.pojo.enums.DomainEnums;
import com.sunsheen.mom.generate.pojo.enums.ObjectEnums;
import org.junit.jupiter.api.Test;

public class EnumTest {

    @Test
    public void getValue() {
        System.out.println(EnumUtil.fromString(DomainEnums.class, "standard").getValue());

        System.out.println(DomainEnums.standard.getValue());

        System.out.println(EnumUtil.contains(DomainEnums.class, "s"));
    }
}
