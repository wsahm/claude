/**
 *
 */
package com.sunsheen.mom.generate.test;

import org.junit.jupiter.api.Test;

/**
 * @author zhengfan
 * @date 2023年11月8日
 */
public class StrTest {

    @Test
    public void equals() {
        System.out.println("npm config set registry https://registry.npmmirror.com".equals("npm config set registry https://registry.npmmirror.com"));
        String str1 = " ";
        String str2 = " ";
        System.out.println(str1.equals(str2));
        System.out.println(str1.getBytes());
        System.out.println(str2.getBytes());
    }

    @Test
    public void sub() {
        String a = "11.11_22222";
        a = a.substring(3);
        System.out.println(a);
    }
    
    @Test 
    public void substring() {
    	String string = "CJ.S.0000.JHYX.ZYGL.0.0000.0000.D.MGLO.RTXP";
    	System.out.println(string.substring(32, 38));
    }

}
