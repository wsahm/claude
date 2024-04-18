package com.sunsheen.mom.task.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sunsheen.mom.task.utils.Result;

import cn.hutool.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author xiangwei
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    @ResponseBody
    @ExceptionHandler(value = Exception.class)
    public Result handleException(HttpServletRequest request, Exception e) {
        e.printStackTrace();
        return new Result(HttpStatus.HTTP_INTERNAL_ERROR,e.getMessage(),null);
    }
}
