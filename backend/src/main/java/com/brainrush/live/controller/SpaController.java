package com.brainrush.live.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    @GetMapping({"/","/live","/admin","/leaderboard","/settings","/analytics","/demo","/content"})
    public String spa(){return "forward:/index.html";}
}
