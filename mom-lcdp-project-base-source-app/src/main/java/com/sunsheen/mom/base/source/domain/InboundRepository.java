package com.sunsheen.mom.base.source.domain;

import com.sunsheen.mom.base.source.domain.id.PageId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface InboundRepository {
//    @Select("select * from pages where id = #{id.id}")
    Optional<Inbound> findById(@Param("id") PageId id);

//    @Select("select * from pages where code=#{code}")
    List<Inbound> findAllByCode(@Param("code") String code);
}
