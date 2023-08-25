package com.sunsheen.mom.devops.exception;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

/**
 * @author xiangwei
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseBody
    @ExceptionHandler(value = Exception.class)
    public Restful handleException(HttpServletRequest request, Exception e) {
        e.printStackTrace();
        return Restful.builder().code(Restful.CODE_ERROR).msg(e.getMessage()).build();
    }
}
