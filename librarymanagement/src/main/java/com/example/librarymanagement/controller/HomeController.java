package com.example.librarymanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping({"/", "/login", "/admin", "/admin/{page}", "/account"})
    public String home() {
        return "forward:/index.html";
    }
}
