package com.sunsheen.mom.common.exception;

/**
 * @Author: LQ
 * @Description: 自定义事务回滚的异常
 * @DateTime: 2022/6/29 16:00
 * @Params:
 * @return:
 **/
public class TransactionalException extends Exception {
    private static final long serialVersionUID = 1L;

    public TransactionalException() {
        super();
    }

    public TransactionalException(String msg) {
        super(msg);
    }

    public TransactionalException(String msg, Exception e) {
        super(msg, e);
    }
}
