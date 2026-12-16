package com.project.reflash.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    // Explicit frontend routes keep missing assets and unknown API routes as real 404s.
    @GetMapping({"/", "/login", "/admin", "/register", "/dashboard", "/progress", "/profile", "/settings", "/help",
            "/browse", "/browse/{id}", "/class/{id}", "/study/{id}", "/export/{id}",
            "/teacher/dashboard", "/teacher/students", "/teacher/insights", "/teacher/quiz", "/teacher/quiz/export",
            "/teacher/class/{id}", "/teacher/deck/{id}", "/admin/dashboard", "/admin/courses/create", "/admin/courses/edit",
            "/admin/students/create", "/admin/teachers/create", "/admin/students/{id}", "/admin/teachers/{id}"})
    public String spa() { return "forward:/index.html"; }
}
