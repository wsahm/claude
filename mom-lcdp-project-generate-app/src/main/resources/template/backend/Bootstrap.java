package com.sunsheen.momproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

//执行包就放开，依赖包就注释
@SpringBootApplication(scanBasePackages = { "com.sunsheen" })
@EnableTransactionManagement // 开始注解版事务
public class Bootstrap {

	public static void main(String[] args) {
		SpringApplication.run(Bootstrap.class, args);
	}

}
