package com.example.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 应用入口。
 * 业务接口按模块放在 module 包下，启动类不再承载示例接口。
 * 只扫描各模块的 mapper 包。社区模块把 Mapper 放在 module.community.mapper 即可自动纳入。
 * 不能扫整个 module：ProfileUrlChecker 这类业务端口也是接口，会被误注册成 Mapper，和真正的 Bean 冲突。
 */
@SpringBootApplication
@MapperScan("com.example.demo.module.*.mapper")
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
