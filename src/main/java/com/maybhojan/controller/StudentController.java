package com.maybhojan.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @GetMapping("/dashboard")
    public String studentAccess() {
        return "Student Access Granted";
    }
}