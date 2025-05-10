package com.sunsheen.mom.common.exception;

/**
 * 工程创建失败异常处理器
 */
public class DataModelException extends DasException {

    private static final long serialVersionUID = 3451086271702494866L;

	public DataModelException() {
        super();
    }

    public DataModelException(String s) {
        super(s);
    }

    public DataModelException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataModelException(Throwable cause) {
        super(cause);
    }
}
