package com.sunsheen.mom.common.exception;

/**
 * 工程创建失败异常处理器
 */
public class ProjectCreateException extends DasException {

    public ProjectCreateException() {
        super();
    }

    public ProjectCreateException(String s) {
        super(s);
    }

    public ProjectCreateException(String message, Throwable cause) {
        super(message, cause);
    }

    public ProjectCreateException(Throwable cause) {
        super(cause);
    }
}
