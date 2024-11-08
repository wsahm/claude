package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageFlowComponentRepository extends JpaRepository<PageFlowComponent, String> {

	List<PageFlowComponent> findByParentId(String pid);

	List<PageFlowComponent> findByTitleLike(String vagueName);
}
