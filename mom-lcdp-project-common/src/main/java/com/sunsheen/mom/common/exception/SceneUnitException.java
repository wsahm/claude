package com.sunsheen.mom.common.exception;

/**
 * 工程创建失败异常处理器
 */
public class SceneUnitException extends DasException {

    public SceneUnitException() {
        super();
    }

    public SceneUnitException(String s) {
        super(s);
    }

    public SceneUnitException(String message, Throwable cause) {
        super(message, cause);
    }

    public SceneUnitException(Throwable cause) {
        super(cause);
    }
}
