package com.dv16888.www.controller;

import com.dv16888.www.entity.SystemTitle;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.service.SystemTitleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import javax.validation.Valid;

@Controller
public class SystemTitleController {
    @Autowired
    private SystemTitleService systemTitleService;

    @GetMapping("/system-title")
    public String systemTitle(Model model, @AuthenticationPrincipal CustomUserDetails customUserDetails){

        
        String langvalue = customUserDetails.getIdentity().getLang();
        if(langvalue == null || langvalue.equals("zh")) {
            model.addAttribute("quickreplytitle", "在线客服系统");
            model.addAttribute("quickreply", "快速回复");
            model.addAttribute("qrusername", "客服用户名");
            model.addAttribute("systemtitle", "系统标题");
            model.addAttribute("messageboard", "留言板");
            model.addAttribute("record", "记录");
            model.addAttribute("welcomemessage", "欢迎语");
            model.addAttribute("logout", "登出");
            String username = "在线客服系统 " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);

        }
    	else if(langvalue.equals("mm")) {
           
            model.addAttribute("quickreplytitle", "အွန်လိုင်းဝန်ဆောင်မှုစနစ်");
            model.addAttribute("quickreply", "စာတိုများမြန်ဆန်စွာပို့ရန်");
            model.addAttribute("qrusername", "ဝန်ဆောင်မှုပေးသူနာမည်");
            model.addAttribute("systemtitle", "ဝန်ဆောင်မှုစနစ်ခေါင်းစဉ်");
            model.addAttribute("messageboard", "မက်ဆေ့ချ်");
            model.addAttribute("record", "မှတ်တမ်း");
            model.addAttribute("welcomemessage", "ကြိုဆိုပါ၏ မက်ဆေ့ချ်");
            model.addAttribute("logout", "ထွက်မည်");
            String username = "အွန်လိုင်းဝန်ဆောင်မှုစနစ် " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);
       
              
            }else if(langvalue.equals("stzh")) {
                model.addAttribute("quickreplytitle", "在线客服系统");
                model.addAttribute("quickreply", "快速回复");
                model.addAttribute("qrusername", "客服用户名");
                model.addAttribute("systemtitle", "系统标题");
                model.addAttribute("messageboard", "留言板");
                model.addAttribute("record", "记录");
                model.addAttribute("welcomemessage", "欢迎语");
                model.addAttribute("logout", "登出");
                String username = "在线客服系统 " + customUserDetails.getUsername(); 
                model.addAttribute("username", username);
    
            	
            }else if(langvalue.equals("ssozh")) {
                model.addAttribute("quickreplytitle", "在线客服系统");
                model.addAttribute("quickreply", "快速回复");
                model.addAttribute("qrusername", "客服用户名");
                model.addAttribute("systemtitle", "系统标题");
                model.addAttribute("messageboard", "留言板");
                model.addAttribute("record", "记录");
                model.addAttribute("welcomemessage", "欢迎语");
                model.addAttribute("logout", "登出");
                String username = "在线客服系统 " + customUserDetails.getUsername(); 
                model.addAttribute("username", username);
            }
    	else  {
            model.addAttribute("quickreplytitle", "Online customer service system");
            model.addAttribute("quickreply", "Quick Reply");
            model.addAttribute("qrusername", "Customer Service Username");
            model.addAttribute("systemtitle", "System Title");
            model.addAttribute("messageboard", "Message Board");
            model.addAttribute("record", "Record");
            model.addAttribute("welcomemessage", "Welcome Message");
            model.addAttribute("signout", "Sign Out");
            String username = "Online customer service system " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);
            

        }

        String username = "在线客服系统 " + customUserDetails.getUsername(); 
        model.addAttribute("systemTitle", systemTitleService.getSystemTitle());
        model.addAttribute("username", username);
        return "systemtitle/sytemtitle";
    }

    @PostMapping("system-title")
    public String addTitle(@Valid SystemTitle title, BindingResult result, Model model){
        if(result.hasErrors()){
            return "redirect:/system-title";
        }
        systemTitleService.createAndUpdateTitle(title.getTitle());
        return "redirect:/system-title";
    }

}
