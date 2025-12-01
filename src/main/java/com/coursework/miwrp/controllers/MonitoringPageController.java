package com.coursework.miwrp.controllers;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MonitoringPageController {

    @GetMapping("/monitoring")
    public String modeling(Model model) {
        return "monitoring";
    }

}
