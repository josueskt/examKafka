package com.micros.eurecas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurecasApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurecasApplication.class, args);
    }
}
