package com.ekabotdev.techsupply;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;


@EnableMethodSecurity
@SpringBootApplication
public class TechsupplyApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechsupplyApplication.class, args);
    }

}
