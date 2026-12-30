package com.example.demo.controller;

import com.example.demo.entity.ScenicSpot;
import com.example.demo.service.ScenicService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class HomeController {

    private final ScenicService scenicService;

    public HomeController(ScenicService scenicService) {
        this.scenicService = scenicService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("scenics", scenicService.listAll());
        return "index";
    }

    @GetMapping("/api/scenics")
    @ResponseBody
    public List<ScenicSpot> apiList() {
        return scenicService.listAll();
    }
}
