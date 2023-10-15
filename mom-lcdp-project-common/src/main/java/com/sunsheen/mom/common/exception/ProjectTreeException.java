package com.sunsheen.mom.common.exception;

/**
 * 工程树处理结构异常
 */
public class ProjectTreeException extends RuntimeException {

    public ProjectTreeException() {
        super();
    }

    public ProjectTreeException(String s) {
        super(s);
    }

    public ProjectTreeException(String message, Throwable cause) {
        super(message, cause);
    }

    public ProjectTreeException(Throwable cause) {
        super(cause);
    }
}
