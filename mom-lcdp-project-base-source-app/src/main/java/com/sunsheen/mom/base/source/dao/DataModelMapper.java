package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.*;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DataModelMapper {
    DataModelMain selectDataModelMainById(String dtmdId);

    int updateDataModelMaxVersion(DataModelMain dataModel);

    int editDataModelNameOrDesc(DataModelMain dataModelMain);

    int addDataModels(List<DataModelMain> dataModels);

    //获取数据模型列表
    List<DataModelMain> getDataModels(Map paramMap);

    List<Map> getDataModelType(Map param);

    List<Node> getDataModelTopologyNodes(String dtmdId);

    List<Edge> getDataModelTopologyEdges(String dtmdId);

    DataModelMain getDataModelInfo(String dtmdId);

    List<DataModelSource> getDataModelSources(String dtmdId);

    List<DataModelTable> getDataModelTables(String dtmdId);

    List<DataModelFile> getDataModelFiles(String dtmdId);

    List<Version> getDataModelVersions(String dtmdCode);
}
