package com.sunsheen.mom.common.exception;

/**
 * 工程创建失败异常处理器
 */
public class UploadException extends DasException {

    public UploadException() {
        super();
    }

    public UploadException(String s) {
        super(s);
    }

    public UploadException(String message, Throwable cause) {
        super(message, cause);
    }

    public UploadException(Throwable cause) {
        super(cause);
    }
}
