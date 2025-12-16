package com.sunsheen.mom.generate.repository;

import com.sunsheen.mom.generate.pojo.entity.EnterpriseProjectSetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 企业项目集数据访问接口
 */
@Repository
public interface EnterpriseProjectSetRepository extends JpaRepository<EnterpriseProjectSetEntity, String>, JpaSpecificationExecutor<EnterpriseProjectSetEntity> {

    /**
     * 根据父级ID查找项目集列表
     *
     * @param parent 父级ID
     * @return 项目集列表
     */
    List<EnterpriseProjectSetEntity> findByParent(String parent);

    /**
     * 根据名称查找项目集
     *
     * @param name 项目集名称
     * @return 项目集
     */
    EnterpriseProjectSetEntity findByName(String name);

    /**
     * 查找顶级项目集(parent为null或空字符串)
     *
     * @return 顶级项目集列表
     */
    List<EnterpriseProjectSetEntity> findByParentIsNull();

    /**
     * 根据父级ID和名称查找项目集
     *
     * @param parent 父级ID
     * @param name   项目集名称
     * @return 项目集列表
     */
    List<EnterpriseProjectSetEntity> findByParentAndName(String parent, String name);
}