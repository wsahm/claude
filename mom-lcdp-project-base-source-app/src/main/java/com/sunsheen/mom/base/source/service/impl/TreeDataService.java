package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class TreeDataService {
    @Resource
    private DomainMapper domainMapper;
    @Resource
    private SceneMapper sceneMapper;

    public Object getDomainSceneTreeData(String condition,String onlyDomain,String domainType,String fromScene){


        //获取所有根据条件查询出来满足的叶子节点的ID
        List<TreeData> ids = domainMapper.getNodeIdByCondition(condition,onlyDomain,domainType,fromScene);
        List<TreeData> treeDataList=new ArrayList<>(ids);
        //基于所有的叶子节点查询整条树的路径

        if (StringUtils.isNotEmpty(condition)&&ids.size()>0) {
            for (TreeData treeData : ids) {
                //获取满足条件的所有域和子域、场景、子场景
                treeDataList.addAll (domainMapper.getListDomain(treeData.getId()));
                //获取满足田间的所有场景和子场景
//                treeDataList.addAll(sceneMapper.getSceneListByDomain(treeData.getId()));
                //去除重复的节点
                treeDataList = new ArrayList<>(new LinkedHashSet<>(treeDataList));
            }
        }


        TreeNodeConfig config = new TreeNodeConfig ();
        //config可以配置属性字段名和排序等等
        config.setParentIdKey ("pid");
        config.setWeightKey ("id");
        //最大递归深度  默认无限制
        config.setDeep (10);
        List<Tree<String>> treeNodes = TreeUtil.build (treeDataList, null, config, (object, tree) -> {
            tree.setId (object.getId ());//必填属性
            tree.setParentId (object.getPid());//必填属性
            tree.setName (object.getName ());
            tree.put("version",object.getVersion());
            tree.put("cplx",object.getCplx());
            tree.put("enname",object.getStorePath().substring(object.getStorePath().lastIndexOf("/")+1));
            // 扩展属性 ...
            tree.putAll (BeanUtil.beanToMap (object));
        });
        return treeNodes!=null?treeNodes:new ArrayList<>();
    }
}
