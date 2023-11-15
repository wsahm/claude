package com.sunsheen.mom.generate.test;

import com.sunsheen.mom.generate.utils.ReUtil;
import org.junit.jupiter.api.Test;

public class RegexTest {


    @Test
    public void isMatch() {
        String STATELESS_SCENE_CODE_REGULAR = "CJ\\.0\\.0000\\.0000\\.0000\\.0\\.0000\\.0000\\.0\\.0000\\.[A-Z]{4}";
        boolean result = ReUtil.isMatch(STATELESS_SCENE_CODE_REGULAR, "CJ.0.0000.0000.0000.0.0000.0000.0.0000.PEKR");
        System.out.println(result);
    }
}
