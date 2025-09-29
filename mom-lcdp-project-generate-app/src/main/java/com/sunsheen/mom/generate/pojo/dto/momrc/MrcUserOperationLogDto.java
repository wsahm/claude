package com.sunsheen.mom.generate.pojo.dto.momrc;

import lombok.Data;

/**
 * 用户行为记录
 */
@Data
public class MrcUserOperationLogDto {
    /**
     * 用户名
     */
    private String userName;
    /**
     * 用户id
     */
    private String userId;
    /**
     * 操作时间
     */
    private String operationTime;
    /**
     * 操作的内容
     */
    private String operatingContent;
    private String platformId;
    /**
     * 任务id
     */
    private String taskId;
}
