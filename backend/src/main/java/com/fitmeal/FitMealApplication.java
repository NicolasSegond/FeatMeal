package com.fitmeal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FitMealApplication {

    public static void main(String[] args) {
        SpringApplication.run(FitMealApplication.class, args);
    }
}
