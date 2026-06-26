package com.dv16888.www.controller;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.service.CustomerServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CustomerController {

    @Autowired
    private CustomerServiceService customerService;

    @Value("${url.customer}")
    private String customerUrl;

    @GetMapping("/customers")
    public String customerList(Model model){
        List<Customerservice> cusList = customerService.getAll();
        model.addAttribute("cusList", cusList);
        model.addAttribute("customerUrl", customerUrl);
        return "customer/customer_list";
    }

}
