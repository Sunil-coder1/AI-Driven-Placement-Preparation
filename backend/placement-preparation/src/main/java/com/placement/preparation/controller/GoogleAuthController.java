package com.placement.preparation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GoogleAuthController {

    @GetMapping("/oauth2/success")
    public String googleSuccess() {
        return "Google login successful";
    }
}