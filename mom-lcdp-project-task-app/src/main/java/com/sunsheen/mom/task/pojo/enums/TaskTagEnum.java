package com.sunsheen.mom.task.pojo.enums;
/**
 * @author xiangwei
 **/
public enum TaskTagEnum {
	/**
	 * 自己执行任务
	 */
    MYSELF(0, "任务执行人"),
    /**
     * 与自己关联的所有任务
     */
    ALL(1, "所有任务");
    TaskTagEnum(int code, String descp) {
        this.code = code;
        this.descp = descp;
    }
    
    private final int code;
    private String descp;

    public int getCode() {
        return code;
    }

    public String getDescp() {
        return descp;
    }

}
