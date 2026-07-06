package com.demo.ecommerce.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI ecommerceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("电商 ERP 数据自动化 API")
                .description("电商 ERP 数据自动化与飞书经营日报系统 Demo 接口文档")
                .version("0.1.0")
                .contact(new Contact().name("杨晓彬")));
    }
}
