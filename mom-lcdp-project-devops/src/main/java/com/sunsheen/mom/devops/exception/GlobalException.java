 package com.sunsheen.mom.devops.exception;
import org.springframework.web.bind.annotation.RestControllerAdvice;

 @RestControllerAdvice
 public class GlobalException extends RuntimeException{
     private String message;
     public GlobalException(){

     }
     public GlobalException(String message){
         super(message);
         this.message=message;
     }

     @Override
     public String getMessage() {
         return message;
     }
 }
