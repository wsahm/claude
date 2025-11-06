package com.sunsheen.mom.design.util;

import com.sunsheen.mom.design.pojo.entity.Log;
import com.sunsheen.mom.design.pojo.entity.Task;
import com.sunsheen.mom.design.repository.LogRepository;
import com.sunsheen.mom.design.repository.TaskRespository;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class LogUtil {
    @Autowired
    private LogRepository logRepository;
    @Autowired
    private TaskRespository taskRespository;
    @Setter
    private String task_u_id;

    public void log(String message) {
        Optional<Task> taskOptional = taskRespository.findById(task_u_id);
        if (taskOptional.isPresent()) {
            Task task = taskOptional.get();
            Log log = new Log();
            log.setOperName(task.getExecName());
            log.setOperTime(LocalDateTime.now());
            log.setContent(message);
            log.setUnionId(task_u_id);
            log.setStatus(0);
            logRepository.save(log);
        }
    }
}
