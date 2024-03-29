package com.sunsheen.mom.base.source.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.sunsheen.mom.base.source.pojo.entity.TreeData;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author xiangwei
 */
public class TreeUtils {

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


    public static List<TreeData> findTree(List<TreeData> treeDataList) {
        try {//查询所有菜单
            //根节点
            List<TreeData> rootTreeData = new ArrayList<>();
            for (TreeData nav : treeDataList) {
                //父节点是null的，为根节点。
                if (CharSequenceUtil.isEmpty(nav.getPid())) {
                    rootTreeData.add(nav);
                }
            }
            /* 根据TreeData类的sequence排序 */
            rootTreeData.sort(sequence());
            //为根菜单设置子菜单，递归调用getClild
            for (TreeData nav : rootTreeData) {
                List<TreeData> childList = getChild(nav.getId(), nav.getCode(), treeDataList);
                //给根节点设置子节点
                nav.setChildren(childList);
            }


            return rootTreeData;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 获取子节点
     *
     * @param id          父节点id
     * @param allTreeData 所有菜单列表
     * @return 每个根节点下，所有子菜单列表
     */
    public static List<TreeData> getChild(String id, String code, List<TreeData> allTreeData) {
        //子菜单
        List<TreeData> childList = new ArrayList<>();
        for (TreeData nav : allTreeData) {
            // 遍历所有节点，将所有菜单的父id与传过来的根节点的id比较
            //相等说明：为该根节点的子节点。
            if (id.equals(nav.getPid()) || code.equals(nav.getPid())) {
                childList.add(nav);
            }

        }
        //递归
        for (TreeData nav : childList) {
            nav.setChildren(getChild(nav.getId(), nav.getCode(), allTreeData));
        }
        //排序
        childList.sort(sequence());
        //如果节点下没有子节点，返回一个空List（递归退出）
        if (childList.isEmpty()) {
            return new ArrayList<>();
        }
        return childList;
    }

}
