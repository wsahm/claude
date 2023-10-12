package com.sunsheen.mom.common.exception;

/**
 * 物质编码参数异常
 */
public class MaterialCodeException extends RuntimeException {

    public MaterialCodeException() {
        super();
    }

    public MaterialCodeException(String s) {
        super(s);
    }

    public MaterialCodeException(String message, Throwable cause) {
        super(message, cause);
    }

    public MaterialCodeException(Throwable cause) {
        super(cause);
    }
}
