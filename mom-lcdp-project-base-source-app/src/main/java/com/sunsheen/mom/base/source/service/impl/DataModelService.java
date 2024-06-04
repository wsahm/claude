package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.base.source.dao.DataModelMapper;
import com.sunsheen.mom.base.source.pojo.entity.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DataModelService {
    @Resource
    private DataModelMapper dataModelMapper;

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/20 16:30
     * @author LQ
     * @Describe 获取数据模型类型
     * @params [param]
     */
    public List<Map> getDataModelType(Map param) throws Exception {
        try {
            return dataModelMapper.getDataModelType(param);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型类型异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/20 16:30
     * @author LQ
     * @Describe 获取数据模型列表
     * @params [condition]
     */
    public List<DataModelMain> getDataModelList(Map paramMap, Integer pageIndex, Integer pageSize) throws Exception {
        try {
            List<DataModelMain> dataModelMains = dataModelMapper.getDataModels(paramMap);
            return CollUtil.page(pageIndex - 1, pageSize, dataModelMains);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/20 16:30
     * @author LQ
     * @Describe 获取数据模型拓扑图
     * @params [dtmdId]
     */
    public TopologyMap getDataModelTopology(String dtmdId) throws Exception {
        TopologyMap topologyMap = new TopologyMap();
        try {
            topologyMap.setNodes(dataModelMapper.getDataModelTopologyNodes(dtmdId));
            topologyMap.setEdges(dataModelMapper.getDataModelTopologyEdges(dtmdId));
            return topologyMap;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型拓扑图异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/20 16:30
     * @author LQ
     * @Describe 获取数据模型详情
     * @params [dtmdId]
     */
    public DataModelMain getDataModelInfo(String dtmdId) throws Exception {
        try {
            return dataModelMapper.getDataModelInfo(dtmdId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型详情异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/20 16:30
     * @author LQ
     * @Describe 获取数据模型的数据源列表
     * @params [dtmdId]
     */
    public List<DataModelSource> getDataModelSources(String dtmdId) throws Exception {
        try {
            return dataModelMapper.getDataModelSources(dtmdId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型的数据源异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.DataModelTable> || created at 2023/10/23 9:43
     * @author LQ
     * @Describe 获取数据模型的数据源中的数据表信息
     * @params [dtmdId]
     */
    public List<DataModelTable> getDataModelTables(String dtmdId) throws Exception {
        try {
            return dataModelMapper.getDataModelTables(dtmdId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型的数据表异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.DataModelTable> || created at 2023/10/23 9:43
     * @author LQ
     * @Describe 获取数据模型的数据源中的数据文件信息
     * @params [dtmdId]
     */
    public List<DataModelFile> getDataModelFiles(String dtmdId) throws Exception {
        try {
            return dataModelMapper.getDataModelFiles(dtmdId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型的数据文件异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.DataModelTable> || created at 2023/10/23 9:43
     * @author LQ
     * @Describe 获取数据模型的版本信息
     * @params [dtmdId]
     */
    public List<Version> getDataModelVersions(String dtmdId) throws Exception {
        try {
            return dataModelMapper.getDataModelVersions(dtmdId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("查询数据模型的版本信息异常，请联系管理员");
        }
    }

    /**
     * @return boolean || created at 2023/10/23 10:28
     * @author LQ
     * @Describe 编辑数据模型
     * @params [dataModelMain]
     */
    public boolean editDataModelNameOrDesc(DataModelMain dataModelMain) throws Exception {
        try {
            return dataModelMapper.editDataModelNameOrDesc(dataModelMain) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("编辑数据模型异常，请联系管理员");
        }
    }
}
