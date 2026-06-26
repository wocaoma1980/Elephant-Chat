package com.dv16888.www.controller;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Roles;
import com.dv16888.www.entity.UserRole;
import com.dv16888.www.exception.UserNotFoundException;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.repository.ManagerIdentityRepository;
import com.dv16888.www.repository.RolesRepository;
import com.dv16888.www.repository.UserRoleRepository;
import com.dv16888.www.service.CsClientService;
import com.dv16888.www.service.CustomerServiceService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.*;


@Controller
@RequestMapping("/user")
public class UserController {
    static Logger logger = LogManager.getLogger(UserController.class);
    @Autowired
    private CustomerServiceService serviceService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private RolesRepository rolesRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private CsClientService csClientService;
    
//    @Autowired
//    private ManagerIdentityRepository identityRepository;

    @GetMapping("/list")
    public String getAllUsers(Model model, @AuthenticationPrincipal CustomUserDetails customUserDetails){

        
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

    	String channel = customUserDetails.getIdentity().getChannel();
        String username = "在线客服系统 " + customUserDetails.getUsername(); 
    	List<Customerservice> list = serviceService.getAllCs(channel);
//        List<Customerservice> list = serviceService.getAll();
        model.addAttribute("users", list);
        model.addAttribute("username", username);
        return "user/list-user";
    }

    @RequestMapping(path = {"/edit/{csid}"}, method = RequestMethod.GET)
    public String editUserById( @AuthenticationPrincipal CustomUserDetails customUserDetails, Model model, @PathVariable("csid")Optional<Integer> csid) throws UserNotFoundException{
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
    	if (csid.isPresent()){
            Customerservice user = serviceService.getById(csid.get());
            List<Roles> list = new ArrayList<>(user.getRolesSet());
            user.setRole(list.get(0).getId());
            if(user.getActive() == 0) {
            	logger.info("active 0");
            	user.setChecked(false);
            }else {
            	logger.info("active 1");
            	user.setChecked(true);
            }
            model.addAttribute("user", user);
            model.addAttribute("client_lists", csClientService.getCsClientsByCsId(csid.get()));
        } else {
            model.addAttribute("user", new Customerservice());
        }
        model.addAttribute("roles", rolesRepository.findAll());
        return "user/add-edit-user";
    }

    @RequestMapping(path = "/delete/{csid}")
    public String deleteUserById(Model model, @PathVariable("csid") Integer csid) throws UserNotFoundException{
        serviceService.deleteById(csid);
        return "redirect:/user/list";
    }

    @RequestMapping(path = "/add-update",  method = RequestMethod.POST)
    public String createOrUpdate(Customerservice user, @AuthenticationPrincipal CustomUserDetails customUserDetails) throws UserNotFoundException {
        String channel = customUserDetails.getIdentity().getChannel();
        
    	if (user.getCsid()!= null){
            Customerservice cs = serviceService.getById(user.getCsid());
            user.setPassword(cs.getPassword());
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
//            user.setIdentity(identity);
        }
    	logger.info("checked value " + user.getChecked());
    	if(user.getChecked() == true) {
    		user.setActive((byte)1);
    	}else {
    		user.setActive((byte)0);
    	}

//        if(user.getActive() == null) user.setActive((byte)1);
        
        Customerservice cs = serviceService.createOrUpdate(user, channel);
        
        logger.info("after cs");
       
        // For Saving User Role
        Roles role = rolesRepository.getOne(user.getRole());
        UserRole userRole = new UserRole();
        userRole.setUser(cs);
        userRole.setRoles(role);
        
        userRoleRepository.save(userRole);
        return "redirect:/user/list";
    }

    @GetMapping("/new")
    public String newUser(Model model, @AuthenticationPrincipal CustomUserDetails customUserDetails){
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
        Customerservice user = new Customerservice();
        user.setChecked(true);
        model.addAttribute("user", user);
        model.addAttribute("roles", rolesRepository.findAll());
        return "user/add-edit-user";
    }
}
