package com.sunsheen.mom.${package-name};

//import com.sunsheen.jfids.das.spring.registry.client.annotation.EnableRegistryClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目启动类
 *
 * @author 自动化创建
 * @Date 2023年7月7日
 * @Type Bootstrap
 */
@SpringBootApplication
//@EnableRegistryClient
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}