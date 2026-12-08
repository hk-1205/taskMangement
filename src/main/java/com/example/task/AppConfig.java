
package com.example.task;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "com.example.task")
@PropertySource("classpath:application.properties")

public class AppConfig {
    @Bean
    public TaskLogger taskLogger(){
        return new TaskLogger();
    }
}

