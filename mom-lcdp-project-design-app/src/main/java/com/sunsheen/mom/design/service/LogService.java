package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface LogService {
    Restful getSystemOperationLog(String taskId, String userId);
}
