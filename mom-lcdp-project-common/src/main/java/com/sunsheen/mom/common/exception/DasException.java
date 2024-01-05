package com.sunsheen.mom.common.exception;

public class DasException extends RuntimeException {

    public DasException() {
        super();
    }

    public DasException(String s) {
        super(s);
    }

    public DasException(String message, Throwable cause) {
        super(message, cause);
    }

    public DasException(Throwable cause) {
        super(cause);
    }
}
