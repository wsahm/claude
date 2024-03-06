package com.sunsheen.mom.generate.handler;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Restful> handleException(Exception e) {
        // 处理所有异常类型的方法
        e.printStackTrace();
        Restful restful = Restful.builder().status(HttpStatus.INTERNAL_SERVER_ERROR.value()).msg("服务错误").data(e.getMessage()).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(restful);
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Restful> handlerDasCustomException(RuntimeException e) {
        e.printStackTrace();
        Restful restful = Restful.builder().status(HttpStatus.INTERNAL_SERVER_ERROR.value()).msg("服务错误").data(e.getMessage()).build();
        // 处理自定义异常类型的方法
        return ResponseEntity.badRequest().body(restful);
    }
}
