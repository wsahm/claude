package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Npm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NpmRepository extends JpaRepository<Npm, String> {

	List<Npm> findByResolvedLike(String resolved);

}
