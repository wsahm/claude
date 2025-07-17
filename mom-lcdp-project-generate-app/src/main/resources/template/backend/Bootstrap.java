package com.sunsheen.mom.${package-name};

import com.sunsheen.mom.${package-name}.config.FeignConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.cloud.openfeign.EnableFeignClients;

//执行包就放开，依赖包就注释
@SpringBootApplication(scanBasePackages = { "com.sunsheen" })
@EnableTransactionManagement // 开始注解版事务
@EnableFeignClients(defaultConfiguration = FeignConfig.class)
public class Bootstrap {

	public static void main(String[] args) {
		SpringApplication.run(Bootstrap.class, args);
	}

}
