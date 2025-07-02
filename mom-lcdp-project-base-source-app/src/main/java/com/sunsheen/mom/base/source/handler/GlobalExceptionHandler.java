package com.sunsheen.mom.base.source.handler;

import com.sunsheen.mom.common.exception.CheckException;
import com.sunsheen.mom.common.pojo.Restful;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@Order(2)
@ControllerAdvice
public class GlobalExceptionHandler {
	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	
	@ExceptionHandler(CheckException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ResponseEntity<Restful<?>> handlerCheckException(CheckException e) {
		Restful<?> restful = Restful.builder().code(Restful.CODE_ERROR).msg(e.getMessage()).build();
		// 处理自定义异常类型的方法
		return ResponseEntity.ok().body(restful);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Restful<?>> handleException(Exception e) {
		// 处理所有异常类型的方法
		logger.error(e.getMessage(), e);
		Restful<?> restful = Restful.builder().status(HttpStatus.INTERNAL_SERVER_ERROR.value()).code(Restful.CODE_ERROR)
				.msg("服务错误").data(e.getMessage()).build();
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(restful);
	}

	@ExceptionHandler(RuntimeException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ResponseEntity<Restful<?>> handlerDasCustomException(RuntimeException e) {
		logger.error(e.getMessage(), e);
		Restful<?> restful = Restful.builder().status(HttpStatus.INTERNAL_SERVER_ERROR.value()).code(Restful.CODE_ERROR)
				.msg("服务错误").data(e.getMessage()).build();
		// 处理自定义异常类型的方法
		return ResponseEntity.badRequest().body(restful);
	}
}
