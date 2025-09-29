package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.PageDesignPicture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PageDesignPictureRepository extends JpaRepository<PageDesignPicture, Long> {

    // JPQL：用“实体字段名”，这里就是 directory_id
    @Query("select p from PageDesignPicture p where p.type = :type and p.directory_id = :dirId")
    Optional<PageDesignPicture> findByTypeAndDirectoryId(@Param("type") String type,
                                                         @Param("dirId") String directoryId);


    @Query("select p from PageDesignPicture p where p.directory_id = :dirId")
    List<PageDesignPicture> findByDirectoryId(@Param("dirId") String directoryId);  // 新增这个方法
}
