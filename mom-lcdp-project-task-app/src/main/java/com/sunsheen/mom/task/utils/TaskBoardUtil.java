package com.sunsheen.mom.task.utils;

import java.util.Calendar;
import java.util.Date;

import com.sunsheen.mom.task.pojo.enums.TaskStateEnum;
/**
 * 
 * @author zhengfan
 * @Date 2023年4月13日
 * @Type PortalUtil
 */
public class TaskBoardUtil {
	private static final Integer[] STATA_ARRAY = {
			TaskStateEnum.recevied.getCode(),
		    TaskStateEnum.running.getCode(),
		    TaskStateEnum.done.getCode(),
		    TaskStateEnum.error.getCode()
		    };
	/**
	 * 获取任务状态数组
	 * @return
	 */
	public static Integer[] getTaskStateArray() {
		
		return STATA_ARRAY;
	}
	/**
	 * 传入时间加7天
	 * @param now
	 * @return
	 */
	public static Date getTaskEndTime(Date now) {
		Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        // 添加7天
        calendar.add(Calendar.DATE,7);
        Date time = calendar.getTime();
        
        return time;
	}
	/**
	 * 获取HashMap初始值
	 * @param expectedSize
	 * @return
	 */
	public static int getMapInitCapacity(int expectedSize) {
		return (int) (expectedSize /0.75F + 1.0F);
	}
	
}
