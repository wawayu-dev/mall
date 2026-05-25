package com.mimile.mall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

// 暂时排除 DataSource 自动配置，因为尚未配置数据库连接信息，防止启动和测试报错
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class MallApplication {
    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
