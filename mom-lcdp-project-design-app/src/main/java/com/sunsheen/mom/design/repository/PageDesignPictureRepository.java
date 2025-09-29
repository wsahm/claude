package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.PageDesignPicture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PageDesignPictureRepository extends JpaRepository<PageDesignPicture, Long> {

    // JPQL：用“实体字段名”，这里就是 directory_id
    @Query("select p from PageDesignPicture p where p.type = :type and p.directory_id = :dirId")
    Optional<PageDesignPicture> findByTypeAndDirectoryId(@Param("type") String type,
                                                         @Param("dirId") String directoryId);

    // 如果上面 JPQL 因为字段名风格问题不稳，也可以用原生 SQL：
    // @Query(value = "select * from page_design_picture where type = :type and directory_id = :dirId limit 1",
    //        nativeQuery = true)
    // Optional<PageDesignPicture> findByTypeAndDirectoryId(@Param("type") String type,
    //                                                      @Param("dirId") String directoryId);
}
