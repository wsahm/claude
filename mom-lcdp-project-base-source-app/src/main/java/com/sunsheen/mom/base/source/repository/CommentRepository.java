package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, String> {
    /**
     * 根据构件id和类型查询评论
     * @param libId
     * @param libType
     * @return
     */
    List<Comment> findByLibIdAndLibType(String libId, String libType);

}
