package com.dv16888.www.controller;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            
            
             if(statusCode == 401) {
            	 model.addAttribute("englishsamelogin", "!!!Please Make sure to sign out on a different device!!!");
                 model.addAttribute("zhsamelogin", "!!!请确认在其他设备上注销!!!");
                 return "samelogin403";
            }
        }
        return "samelogin403";
    }

    @Override
    public String getErrorPath() {
        return "/error";
    }
}
