package com.team.accountfinder.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class AdminController {

    @GetMapping("/admin/preview")
    public String adminPreview() {
        return "admin";
    }

    @GetMapping("/admin")
    public ModelAndView adminDashboard() {
        ModelAndView deniedPage =
                new ModelAndView("admin-access-denied");
        deniedPage.setStatus(HttpStatus.FORBIDDEN);
        return deniedPage;
    }
}
