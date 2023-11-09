package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface TaskService {

    <T> Restful addTask(String projectPath, T s);
}
