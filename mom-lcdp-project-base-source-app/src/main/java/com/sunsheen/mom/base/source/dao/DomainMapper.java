package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.DomnType;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Mapper
public interface DomainMapper {

    List<TreeData> selectListByType(@Param("type") String type);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Domain> || created at 2023/8/21 9:37
     * @author LQ
     * @Describe 根据域名称查询获取数据集
     * @params [domainId]
     */
    List<TreeData> getListDomain(@Param("nodeId") String nodeId);

    Domain getMaxVersionDomainByCode(@Param("domnCode") String domnCode);

    /**
     * @return java.util.List<java.lang.String> || created at 2023/8/21 14:52
     * @author LQ
     * @Describe 根据条件获取所有满足条件的父级节点
     * @params [name]
     */
    List<TreeData> getNodeIdByCondition(@Param("condition") String condition, @Param("onlyDomain") String onlyDomain,
                                        @Param("domainType") String domainType, @Param("fromScene") String fromScene);

    /**
     * @return java.lang.String || created at 2023/8/21 18:06
     * @author LQ
     * @Describe根据ID获取文件的存储路径
     * @params [id]
     */
    String getStorePathById(@Param("id") String id);


    List<Domain> getDomainDatas();

    /**
     * @return int || created at 2023/8/25 17:09
     * @author LQ
     * @Describe 批量保存域信息
     * @params [domains]
     */
    int addDomains(@Param("domains") List<Domain> domains);

    /**
     * @return int || created at 2023/9/27 14:35
     * @author LQ
     * @Describe 添加单个域信息
     * @params [domain]
     */
    int addDomain(Domain domain);

    int updateSceneMaxVersion(Domain domain);

    String getMaxVersionByCode(@Param("domnCode") String domnCode);

    List<String> selectDomnCplx();

    List<String> selectDomnStyp(@Param("domnStyp") String domnStyp);

    String getMaxVersionDomnNodeIdByStyp(@Param("domnStyp") String domnStyp, @Param("condition") String condition);

    String getMaxVersionDomnNodeIdByName(Map<String, Object> paramMap);

    List<Domain> selectDomnTree(@Param("nodeId") String nodeId);

    int updateDomainName(Domain domain);

    int editDomain(Domain domain);

    List<String> selectDomainPathById(@Param("list") List<String> idLst);

    List<Domain> getSubDomainByDomain(@Param("domnId") String domnId);

    int deleteDomain(@Param("list") List<String> idLst);

    List<Map> getDomnTypeComb(@Param("pcode") String pcode);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.pojo.DomnType> || created at 2023/9/26 14:27
     * @author LQ
     * @Describe 查询域类型列表
     * @params []
     */
    List<DomnType> selectDomnType();

    /**
     * @return com.sunsheen.cn.mombr.entity.pojo.DomnType || created at 2023/9/27 9:22
     * @author LQ
     * @Describe 根据域类型的code获取当前域类型对象信息
     * @params [domnType]
     */
    DomnType selectDomnTypeByCode(@Param("code") String code);

    /**
     * @return int || created at 2023/9/27 10:29
     * @author LQ
     * @Describe 新增域类型
     * @params [domnType]
     */
    int addDomnType(DomnType domnType);

    /**
     * @return int || created at 2023/9/27 10:29
     * @author LQ
     * @Describe 修改域类型
     * @params [domnType]
     */
    int editDomnType(DomnType domnType);

    /**
     * @return int || created at 2023/9/27 10:29
     * @author LQ
     * @Describe 删除域类型
     * @params [code]
     */
    int delDomnType(@Param("code") String code);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Domain> || created at 2023/9/27 14:20
     * @author LQ
     * @Describe 根据业务域类型获取业务域列表
     * @params [nodeId]
     */
    List<TreeData> getDomanListByType(@Param("nodeId") String nodeId);

    Domain getDomainInfoById(@Param("domainId") String domainId);

    /**
     * @return com.sunsheen.cn.mombr.entity.Domain || created at 2023/11/20 15:23
     * @author LQ
     * @Describe 获取根节点
     * @params [domainId]
     */
    Domain getRootDomainInfoById(@Param("domainId") String domainId);

    /**
     * 根据业务域Id列表查询业务域列表
     *
     * @param domainIds 业务域Id列表
     * @return 业务域列表
     */
    List<Domain> findAllByIdIn(@Param("ids") Collection<String> domainIds);

}
