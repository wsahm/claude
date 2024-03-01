package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.DomnType;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;

import java.util.List;
import java.util.Map;

public interface DomainMapper {

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Domain> || created at 2023/8/21 9:37
     * @author LQ
     * @Describe 根据域名称查询获取数据集
     * @params [domainId]
     */
    List<TreeData> getListDomain(String nodeId);

    Domain getMaxVersionDomainByCode(String domnCode);

    /**
     * @return java.util.List<java.lang.String> || created at 2023/8/21 14:52
     * @author LQ
     * @Describe 根据条件获取所有满足条件的父级节点
     * @params [name]
     */
    List<TreeData> getNodeIdByCondition(String condition,String onlyDomain,String domainType,String fromScene);

    /**
     * @return java.lang.String || created at 2023/8/21 18:06
     * @author LQ
     * @Describe根据ID获取文件的存储路径
     * @params [id]
     */
    String getStorePathById(String id);


    List<Domain> getDomainDatas();
    /**
    * 
    * @author LQ
    * @Describe 批量保存域信息
    * @params [domains]
    * @return int || created at 2023/8/25 17:09 
    *
    */
    int addDomains(List<Domain> domains);
    /**
    * 
    * @author LQ
    * @Describe 添加单个域信息
    * @params [domain]
    * @return int || created at 2023/9/27 14:35 
    *
    */
    int addDomain(Domain domain);

    int updateSceneMaxVersion(Domain domain);

    String getMaxVersionByCode(String domnCode);

    List<String> selectDomnCplx();

    List<String> selectDomnStyp(String domnStyp);

    String getMaxVersionDomnNodeIdByStyp(String domnStyp,String condition);

    String getMaxVersionDomnNodeIdByName(Map<String, Object> paramMap);

    List<Domain> selectDomnTree(String nodeId);

    int updateDomainName(Domain domain);

    int editDomain(Domain domain);

    List<String> selectDomainPathById(List<String> idLst);

    List<Domain> getSubDomainByDomain(String domnId);

    int deleteDomain(List<String> idLst);

    List<Map> getDomnTypeComb(String pcode);
    /**
    * 
    * @author LQ
    * @Describe 查询域类型列表
    * @params []
    * @return java.util.List<com.sunsheen.cn.mombr.entity.pojo.DomnType> || created at 2023/9/26 14:27 
    *
    */
    List<DomnType> selectDomnType();
    /**
    *
    * @author LQ
    * @Describe 根据域类型的code获取当前域类型对象信息
    * @params [domnType]
    * @return com.sunsheen.cn.mombr.entity.pojo.DomnType || created at 2023/9/27 9:22
    *
    */
    DomnType selectDomnTypeByCode(String code);
    /**
    * 
    * @author LQ
    * @Describe 新增域类型
    * @params [domnType]
    * @return int || created at 2023/9/27 10:29
    *
    */
    int addDomnType(DomnType domnType);
    /**
     *
     * @author LQ
     * @Describe 修改域类型
     * @params [domnType]
     * @return int || created at 2023/9/27 10:29
     *
     */
    int editDomnType(DomnType domnType);
    /**
     *
     * @author LQ
     * @Describe 删除域类型
     * @params [code]
     * @return int || created at 2023/9/27 10:29
     *
     */
    int delDomnType(String code);
    /**
    *
    * @author LQ
    * @Describe 根据业务域类型获取业务域列表
    * @params [nodeId]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.Domain> || created at 2023/9/27 14:20
    *
    */
    List<TreeData> getDomanListByType(String nodeId);

    Domain getDomainInfoById(String domainId);
    /**
    * 
    * @author LQ
    * @Describe 获取根节点
    * @params [domainId]
    * @return com.sunsheen.cn.mombr.entity.Domain || created at 2023/11/20 15:23
    *
    */
    Domain getRootDomainInfoById(String domainId);

  
}
