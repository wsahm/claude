package com.sunsheen.mom.task.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import java.util.Date;
/**
 * @author xiangwei
 **/
@Data
public class PortalTaskActivity {
    private String id;
    /**
     * 活动标题
     */
    private String taskTitle;
    /**
     * 所属人id
     */
    @TableField(exist = false)
    private String taskExecId;
    /**
	 * 操作者名称
	 */
	private String operatorName;
	/**
	 * 操作者账号
	 */
	private String operatorAccount;
    /**
     * 项目id
     */
    private String projectId;
    /**
     * 所属任务
     */
    private String taskId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone="GMT+8")
    private Date createTime;
    @TableField(exist = false)
    private String avatar;
}
