package com.learn.docchat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DocchatApplication {
    public static void main(String[] args) {
        SpringApplication.run(DocchatApplication.class, args);
    }
}
