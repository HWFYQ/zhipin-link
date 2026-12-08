package com.echoofmemories.project.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j配置类（OpenAPI 3规范）
 * 
 * @author Echo of Memories
 */
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Echo of Memories Project API")
                        .description("Echo of Memories 项目后端接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Echo of Memories")
                                .email("")
                                .url(""))
                );
    }
}
