package com.zl.AiCode;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;


@EnableAspectJAutoProxy(exposeProxy = true)
@SpringBootApplication
@MapperScan("com.zl.AiCode.mapper")
public class ZlAiProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZlAiProjectApplication.class, args);
    }

}
