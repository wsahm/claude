package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DataModelMapper {
    DataModelMain selectDataModelMainById(@Param("dtmdId") String dtmdId);

    int updateDataModelMaxVersion(DataModelMain dataModel);

    int editDataModelNameOrDesc(DataModelMain dataModelMain);

    int addDataModels(@Param("dataModels") List<DataModelMain> dataModels);

    //获取数据模型列表
    List<DataModelMain> getDataModels(Map paramMap);

    List<Map> getDataModelType(Map param);

    List<Node> getDataModelTopologyNodes(@Param("dtmdId") String dtmdId);

    List<Edge> getDataModelTopologyEdges(@Param("dtmdId") String dtmdId);

    DataModelMain getDataModelInfo(@Param("dtmdId") String dtmdId);

    List<DataModelSource> getDataModelSources(@Param("dtmdId") String dtmdId);

    List<DataModelTable> getDataModelTables(@Param("dtmdId") String dtmdId);

    List<DataModelFile> getDataModelFiles(@Param("dtmdId") String dtmdId);

    List<Version> getDataModelVersions(@Param("dtmdCode") String dtmdCode);
}
