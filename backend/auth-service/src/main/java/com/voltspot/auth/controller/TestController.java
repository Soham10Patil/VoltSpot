package com.voltspot.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.voltspot.user.entity.User;

import org.springframework.security.core.Authentication;

@RestController
public class TestController {

    @GetMapping("/api/test/protected")
    public String protectedApi(Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        return "Welcome " + user.getName()
                + "! JWT Authentication Successful. Your Role: "
                + user.getRole();
    }
}
