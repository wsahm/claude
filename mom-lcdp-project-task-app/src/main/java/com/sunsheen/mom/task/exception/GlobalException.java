 package com.sunsheen.mom.task.exception;
import org.springframework.web.bind.annotation.RestControllerAdvice;
/**
 * 
 * @author xiangwei
 * @Type GlobalException
 */
 @SuppressWarnings("serial")
@RestControllerAdvice
 public class GlobalException extends RuntimeException {
     private String message;
     public GlobalException() {

     }
     public GlobalException(String message) {
         super(message);
         this.message=message;
     }

     @Override
     public String getMessage() {
         return message;
     }
 }
