package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SystemRoleModuleRelationRepository extends JpaRepository<SystemRoleModuleRelation, Integer> {
    @Query(value = "SELECT COUNT(*) > 0 FROM system_role_module_relation WHERE role_id = :roleId AND module_id = :moduleId", nativeQuery = true)
    boolean existsByRoleIdAndModuleId(@Param("roleId") Integer roleId, @Param("moduleId") String moduleId);

    List<SystemRoleModuleRelation> findByRoleId(Integer roleId);

    @Modifying
    int deleteByRoleId(Integer roleId); // 在调用处开启事务（@Transactional）

    List<SystemRoleModuleRelation> findByRoleIdAndModuleId(long roleId, String moduleId);

    List<SystemRoleModuleRelation> findByRoleIdIn(Collection<Long> roleIds);

    // 根据functionId查询关联的角色关系
    List<SystemRoleModuleRelation> findByFunctionId(String functionId);
}