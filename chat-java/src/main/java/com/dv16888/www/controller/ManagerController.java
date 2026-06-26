package com.dv16888.www.controller;

import com.dv16888.www.DemoApplication;
import com.dv16888.www.dto.WelcomeDTO;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Welcome;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.repository.PushService;
import com.dv16888.www.repository.QueueRepository;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.service.CsClientService;
import com.dv16888.www.service.ManagerService;
import com.dv16888.www.service.QueueService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/manager")
public class ManagerController {
	static Logger logger = LogManager.getLogger(ManagerController.class);
    @Autowired
    public QueueService queueService;

    @Autowired
    private CsClientService csClientService;

    @Autowired
    private PushService pushService;

    @Autowired
    private ManagerService managerService;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private QueueRepository queueRepository;

   
   
   @PostMapping(value = "/welcome")
//   @ResponseBody
    public RedirectView postWelcome(@ModelAttribute WelcomeDTO welcomeDTO){
       managerService.saveWelcome(welcomeDTO);

//       return "redirect:/manager/welcome";
       return new RedirectView("/manager/welcomepage", true);
   }
   @GetMapping("/welcomepage")
   
    public String welcomepage(@AuthenticationPrincipal CustomUserDetails customUserDetails, Model model) {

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
            }
    	else  {
            model.addAttribute("quickreplytitle", "Online customer service system");
            model.addAttribute("quickreply", "Quick Reply");
            model.addAttribute("qrusername", "Customer Service Username");
            model.addAttribute("systemtitle", "System Title");
            model.addAttribute("messageboard", "Message Board");
            model.addAttribute("record", "Record");
            model.addAttribute("welcomemessage", "Welcome Message");
            model.addAttribute("logout", "Sign Out");
            String username = "Online customer service system " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);
            

        }

	   logger.info("1");
	   String channel = customUserDetails.getIdentity().getChannel();
	   String username = "在线客服系统 " + customUserDetails.getUsername(); 
	   Welcome welcome = managerService.getWelcomeByChannel(channel);
	   WelcomeDTO welcomeDTO = new WelcomeDTO();
	   if(welcome != null) {
		   logger.info("welcome not null");
		   logger.info(welcome.getWelcomemessage());
		   logger.info(welcome.getManagerIdentity());
		   welcomeDTO.setQuicks( new ArrayList<String>(Arrays.asList(welcome.getQuicks().split("   "))));
		   int i = 8;
	        int len = welcomeDTO.getQuicks().size();
	        int sizedif = i - len;
	       
	        List<String> ql = welcomeDTO.getQuicks();
	        
	      
		   logger.info("size " + welcomeDTO.getQuicks().size());
		   for(int j = sizedif; j > 0; j--) {
			   logger.info(j);
			   ql.add(" ");
	        	logger.info("test");
	        }
		   logger.info("after");
		   
		   
		   welcomeDTO.setChannel(channel);
		   welcomeDTO.setWelcomemessage(welcome.getWelcomemessage());
		   
	   }
	   model.addAttribute("welcome", welcomeDTO);
	   model.addAttribute("username", username);
	 
	   String deviceid = customUserDetails.getDevice().getDeviceuuid();
       int id = customUserDetails.getId();
//       model.addAttribute("csid", id);
//       model.addAttribute("deviceid", deviceid);
//       model.addAttribute("userName", customUserDetails.getUsername());
       model.addAttribute("channel", customUserDetails.getIdentity().getChannel()); 

       return "manager/welcome";

   }
   @DeleteMapping("/deletechat")	
   @ResponseBody
   public String deletechat(@RequestParam(value = "customerid") String customerid) {
	   queueRepository.updateManagershowByCustomerId(customerid);
	   sessionRepository.updateAccessFalseByCustomerId(customerid);
	   
	   return customerid;
   }



}
