package com.sunsheen.mom.base.source.utils;

import java.util.Random;

/**
 *
 * @author xiangwei
 */
public class RandomHexString {

    /**
     * 获取16进制随机数
     * @param len
     * @return
     */
    public static String randomHexString(int len)  {
        try {
            StringBuilder result = new StringBuilder();
            for(int i=0;i<len;i++) {
                result.append(Integer.toHexString(new Random().nextInt(16)));
            }
            return result.toString().toUpperCase();

        } catch (Exception e) {
            e.printStackTrace();

        }
        return null;

    }
}
