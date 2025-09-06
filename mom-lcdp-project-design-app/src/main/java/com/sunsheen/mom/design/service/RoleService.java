package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
}