package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;
import com.sunsheen.mom.design.repository.SystemRoleModuleRelationRepository;
import com.sunsheen.mom.design.service.SystemRoleModuleRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SystemRoleModuleRelationServiceImpl implements SystemRoleModuleRelationService {

    @Autowired
    private SystemRoleModuleRelationRepository systemRoleModuleRelationRepository;

    @Override
    public List<SystemRoleModuleRelation> getAll() {
        return systemRoleModuleRelationRepository.findAll();
    }

    @Override
    public List<String> findModuleIdsByRoleId(Integer roleId) {
        return systemRoleModuleRelationRepository.findByRoleId(roleId)
                .stream()
                .map(SystemRoleModuleRelation::getModuleId)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByRoleIdAndModuleId(Integer roleId, String moduleId) {
        return systemRoleModuleRelationRepository.existsByRoleIdAndModuleId(roleId, moduleId);
    }

    // 获取角色id的数据列表
    @Override
    public List<Long> getRoleIds() {
        //System.out.println("SystemRoleModuleRelationServiceImpl::getRoleIds");
        return systemRoleModuleRelationRepository.findAll()
                .stream()
                .map(SystemRoleModuleRelation::getRoleId)
                .distinct()
                .collect(Collectors.toList());
    }   
}