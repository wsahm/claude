package com.sunsheen.mom.task.pojo.vo;
import lombok.Data;

import java.util.Date;

/**
 * @author xiangwei
 **/
@Data
public class TaskVO {
	
	private String id;
	
    /**
     * 任务标题
     */
    private String title;
    /**
     * 任务类型id
     */
    private String typeId;
    /**
     * 任务描述
     */
    private String description;

    /**
     * 任务分配人id
     */
    private String taskAssignerId;
    /**
     * 任务执行人id
     */
    private String taskExecId;
    /**
     * 项目id
     */
    private String projectName;
    /**
     * 任务开始时间
     */
    private Date taskStartTime;
    /**
     * 任务结束时间
     */
    private Date taskEndTime;
    private String note;
    private String taskContactId;
    /**
     * 优先级
     */
    private Integer taskLevel;
    /**
     * 父任务ID
     */
    private String taskParentId;
    /**
     * 故事ID
     */
    private String storyId;
}
