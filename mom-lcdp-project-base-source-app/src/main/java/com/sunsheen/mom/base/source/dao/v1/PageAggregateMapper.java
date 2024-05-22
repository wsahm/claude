package com.sunsheen.mom.base.source.dao.v1;

import com.sunsheen.mom.base.source.ddd.page.Page;
import com.sunsheen.mom.base.source.ddd.page.PageId;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PageAggregateMapper {
    @Insert("insert into pages(id, code, name, description, storage_path," +
            " version, create_time, create_id, create_ip, update_time," +
            " update_id, update_ip)" +
            " values (#{page.id.id}, #{page.code}, #{page.name}, #{page.description}, #{page.storagePath}," +
            " #{page.version}, #{page.createdAt}, #{page.createdBy}, #{page.createdIP}, #{page.updatedAt}," +
            " #{page.updatedBy}, #{page.updatedIP}) " +
            " ON DUPLICATE KEY update name=values(name), description=values(description)," +
            " storage_path=values(storage_path), version=values(version)," +
            " update_time=values(update_time), update_id=values(update_id), update_ip=values(update_ip)")
    void save(@Param("page") Page page);

    Optional<Page> findById(@Param("id") PageId id);

    List<Page> findAllByCode(@Param("code") String code);
}
