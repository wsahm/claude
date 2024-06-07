package com.sunsheen.mom.task.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.Objects;
/**
 * @author xiangwei
 **/
@Data
public class PortalTaskInfo {
    /**
     * 任务id
     */
	@TableId
    private String taskId;
    /**
     * 任务标题
     */
    private String taskTitle;
    /**
     * 状态（0 待接收 1 执行中，2 已完成 3异常）
     */
    private Integer taskState;
    /**
     * 进度条百分比
     */
    private Integer completionPer;
    /**
     * 任务类型id
     */

    private String taskTypeId;
    /**
     * 任务异常信息
     */
    private String taskErrorMsg;
    /**
     * 任务描述
     */
    private String taskDesc;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone="GMT+8")
    private Date createTime;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone="GMT+8")
    private Date updateTime;
    /**
     * 任务结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone="GMT+8")
    private Date taskEndTime;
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
    private String projectId;
    /**
     * 团队id
     */
    private String teamId;
    /**
     * 备注
     */
    private String taskContactId;
    private String taskNote;
    /**
     * 任务编码
     */
    private String taskCode;
    /**
     * 优先级
     */
    private Integer taskLevel;
    /**
     * 关联故事ID
     */
    private String storyId;
    /**
     * 任务开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone="GMT+8")
    private Date taskStartTime;
    /**
     * 创建人账号
     */
    private String createAccount;
    /**
     * 父任务ID
     */
    private String taskParentId;
    private String createName;
    private String taskAssignerName;
    private String taskExecName;
    /**
     * 头像
     */
    @TableField(exist = false)
    private String  avatar;
    /**
     * 
     */
    @TableField(exist = false)
    private String  nickname;
    @TableField(exist = false)
    private String  taskTypeName;
    
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		PortalTaskInfo other = (PortalTaskInfo) obj;
		return Objects.equals(taskId, other.taskId);
	}
	@Override
	public int hashCode() {
		return Objects.hash(taskId);
	}
    
}
