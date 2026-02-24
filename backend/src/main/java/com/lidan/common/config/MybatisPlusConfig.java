package com.lidan.common.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.lidan.module.*.mapper")
public class MybatisPlusConfig {
    // 可以在这里添加分页插件等配置
}
