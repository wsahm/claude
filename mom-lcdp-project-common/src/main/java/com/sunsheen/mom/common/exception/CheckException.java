package com.sunsheen.mom.common.exception;

/**
 * 值校验异常处理器
 */
public class CheckException extends DasException {

    private static final long serialVersionUID = 3451086271702494866L;

	public CheckException() {
        super();
    }

    public CheckException(String s) {
        super(s);
    }

    public CheckException(String message, Throwable cause) {
        super(message, cause);
    }

    public CheckException(Throwable cause) {
        super(cause);
    }
}
