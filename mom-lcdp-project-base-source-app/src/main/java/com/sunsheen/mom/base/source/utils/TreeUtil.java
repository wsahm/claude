package com.sunsheen.mom.base.source.utils;

import com.sunsheen.mom.base.source.pojo.entity.TreeData;

import java.util.Comparator;

/**
 * @author xiangwei
 */
public class TreeUtil {

    /**
     * @description: 方法注释
     * @param:
     * @return: java.util.Comparator<com.sunsheen.jfids.das.app.demo.frontend.pojo.TreeData>
     * @author xiangwei
     * @date: 2021/5/15 17:31
     */
    public static Comparator<TreeData> sequence() {
        return (o1, o2) -> {
            if (o1.getSequence() != null && o2.getSequence() != null && !o1.getSequence().equals(o2.getSequence())) {
                return o1.getSequence() - o2.getSequence();
            }
            return 0;
        };
    }

}
