package com.cg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * ClassNome: Swagger
 * Description:
 *
 * @Author zeng
 * @Create 2024/11/20 20
 */
@Configuration
@EnableSwagger2//开启swagger
public class SwaggerConfig {
    //Swagger实例Bean是Docket,所以通过配置Docket实例来配置Swagger(创建Docket实例放进Spring容器中)
    @Bean
    public Docket docket(){
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())//设置api文档的基本信息
//                .groupName("group1")
                .select()
                //配置swagger扫描接口的方式是包，指定扫描的包
                .apis(RequestHandlerSelectors.basePackage("com.cg.controller"))
                //通过路径请求过滤swagger扫描的接口
//                .paths(PathSelectors.ant("/hello/**"))
                .build();
    }

    /**
     * 配置api文档的信息
     * @return ApiInfo
     */
    private ApiInfo apiInfo(){
        return new ApiInfoBuilder()
                .title("宠物寄养平台")
                .description("宠物寄养平台")
                .version("1.0")
                .contact(new Contact("zeng","http://baidu.com","123456@qq.com"))
                .build();
    }
}

