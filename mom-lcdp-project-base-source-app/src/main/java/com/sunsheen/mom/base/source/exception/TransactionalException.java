package com.sunsheen.mom.base.source.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



/**
* @Author: LQ
* @Description: 自定义事务回滚的异常
* @DateTime: 2022/6/29 16:00
* @Params: 
* @return: 
**/ 
public class TransactionalException extends Exception {
    private static final Logger log= LoggerFactory.getLogger (TransactionalException.class);
    public TransactionalException(){
        super();
    }
    public TransactionalException(String msg){
        super(msg);
        log.error ("在事务操作过程中出现异常：{}",msg);
    }
}
