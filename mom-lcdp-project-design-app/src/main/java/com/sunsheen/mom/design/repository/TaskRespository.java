package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRespository extends JpaRepository<Task,String>, JpaSpecificationExecutor<Task> {
    List<Task> findByTaskIdAndProjectId(String taskId, String projectId);

    Task findByTaskIdAndExecId(String taskId, String execId);

    List<Task> findByProjectId(String projectId);
}
