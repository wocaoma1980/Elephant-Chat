package com.dv16888.www.controller;

import com.dv16888.www.entity.QuickReply;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.service.QuickReplyService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/quickreply_view")
public class QuickReplyViewController {
    static Logger logger = LogManager.getLogger(QuickReplyViewController.class);
    @Autowired
    private QuickReplyService service;

    @GetMapping("/list")
    public String viewHomePage(@AuthenticationPrincipal CustomUserDetails customUserDetails, Model model){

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
            logger.info("mm");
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

      
        String channel = customUserDetails.getIdentity().getChannel();
      
                List<QuickReply> replyList = service.listAllByChannel(channel);
        model.addAttribute("replyList", replyList);
        logger.info("before return");
        return "quickreply/list_quickreply";
    }

    @GetMapping("/new")
    public String add(Model model, @AuthenticationPrincipal CustomUserDetails customUserDetails){
    	String langvalue = customUserDetails.getIdentity().getLang();
        if(langvalue == null || langvalue.equals("zh")) {
            model.addAttribute("quickreplytitle", "在线客服系统");
            model.addAttribute("quickreplyname", "快速回复");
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
            logger.info("mm");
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

        model.addAttribute("quickreply", new QuickReply());
        return "quickreply/add-edit-quickreply";
    }

    @RequestMapping(value = "/save")
    public String saveQuickReply(@ModelAttribute("quickreply") QuickReply reply, @AuthenticationPrincipal CustomUserDetails customUserDetails) throws Exception{
        String channel = customUserDetails.getIdentity().getChannel();
    	service.save(reply, channel);
        return "redirect:/quickreply_view/list";
    }

    @RequestMapping(value = "/edit/{qid}", method = RequestMethod.GET)
    public ModelAndView editQuickReply(@PathVariable(name = "qid") Integer qid, @AuthenticationPrincipal CustomUserDetails customUserDetails, Model model){
    	String langvalue = customUserDetails.getIdentity().getLang();
        if(langvalue == null || langvalue.equals("zh")) {
            model.addAttribute("quickreplytitle", "在线客服系统");
            model.addAttribute("quickreplyname", "快速回复");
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
            logger.info("mm");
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
    	ModelAndView mav = new ModelAndView("quickreply/add-edit-quickreply");
        QuickReply reply = service.getById(qid);
        mav.addObject("quickreply", reply);
        return mav;
    }

    @RequestMapping(value = "/delete/{qid}")
    public String deleteQuickReply(@PathVariable(name = "qid") Integer qid){
        service.delete(qid);
        return "redirect:/quickreply_view/list";
    }

}
