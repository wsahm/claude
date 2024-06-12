package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.common.pojo.entity.Maven;
import com.sunsheen.mom.common.pojo.entity.Npm;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NpmMapper {

    int add(Npm npm);

    List<Npm> findAll();

    int modify(Npm npm);

    int deleteById(String id);
}
