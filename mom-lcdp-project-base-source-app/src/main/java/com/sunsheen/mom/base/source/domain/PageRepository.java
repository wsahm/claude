package com.sunsheen.mom.base.source.domain;

import com.sunsheen.mom.base.source.domain.id.PageId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PageRepository {
    @Select("select * from pages where id = #{id.id}")
    Optional<Page> findById(@Param("id") PageId id);

    @Select("select * from pages where code=#{code}")
    List<Page> findAllByCode(@Param("code") String code);
}
