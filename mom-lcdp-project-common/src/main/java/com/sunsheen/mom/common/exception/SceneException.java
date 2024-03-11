package com.sunsheen.mom.common.exception;

/**
 * 工程创建失败异常处理器
 */
public class SceneException extends DasException {

    public SceneException() {
        super();
    }

    public SceneException(String s) {
        super(s);
    }

    public SceneException(String message, Throwable cause) {
        super(message, cause);
    }

    public SceneException(Throwable cause) {
        super(cause);
    }
}
