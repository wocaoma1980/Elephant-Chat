package com.dv16888.www.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UnauthorizeController {
    @GetMapping("/403")
    public String unauthorizePage(){
        return "403";
    }
    @GetMapping("samelogin403")
    public String sameloginerror( Model model){
        model.addAttribute("englishsamelogin", "!!!Please Make sure to sign out on a different device!!!");
        model.addAttribute("zhsamelogin", "!!!请确认在其他设备上注销!!!");
        return "samelogin403";
    }
}
