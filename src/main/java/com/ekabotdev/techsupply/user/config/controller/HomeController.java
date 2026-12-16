package com.ekabotdev.techsupply.user.config.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import io.swagger.v3.oas.annotations.Hidden;


@Controller
@Hidden // keep these out of the Swagger docs
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/swagger-ui/index.html";
    }

    @GetMapping("/health")
    @ResponseBody
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "techsupply-api",
                "timestamp", Instant.now().toString());
    }
}