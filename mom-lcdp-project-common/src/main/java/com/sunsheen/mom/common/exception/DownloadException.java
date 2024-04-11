package com.sunsheen.mom.common.exception;

public class DownloadException extends DasException {

    public DownloadException() {
        super();
    }

    public DownloadException(String s) {
        super(s);
    }

    public DownloadException(String message, Throwable cause) {
        super(message, cause);
    }

    public DownloadException(Throwable cause) {
        super(cause);
    }
}
