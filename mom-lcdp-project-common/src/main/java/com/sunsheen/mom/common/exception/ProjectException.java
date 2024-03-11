package com.sunsheen.mom.common.exception;

/**
 * 工程创建失败异常处理器
 */
public class ProjectException extends DasException {

    public ProjectException() {
        super();
    }

    public ProjectException(String s) {
        super(s);
    }

    public ProjectException(String message, Throwable cause) {
        super(message, cause);
    }

    public ProjectException(Throwable cause) {
        super(cause);
    }
}
