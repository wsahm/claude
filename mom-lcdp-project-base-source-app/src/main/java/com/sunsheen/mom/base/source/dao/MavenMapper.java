package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.common.pojo.entity.Maven;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MavenMapper {

    int add(Maven maven);

    List<Maven> findAll();

    int modify(Maven maven);

    int deleteById(String id);
}
