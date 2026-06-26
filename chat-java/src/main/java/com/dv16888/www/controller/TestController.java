package com.dv16888.www.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.dv16888.www.dto.RedirectDTO;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.repository.ManagerIdentityRepository;
import com.dv16888.www.repository.QueueRepository;

@Controller
public class TestController {
	@Autowired
	private QueueRepository queueRepository;
	
	@Autowired
	ManagerIdentityRepository identityRepositpry;
	@GetMapping("/testqueue")
	@ResponseBody
	public List<Queue> gettestqueue(){
		Byte b = 0;
		ManagerIdentity m = identityRepositpry.findFirstByChannel("chat").orElse(null);
		return queueRepository.findAllByActiveAndCsidAndIdentityOrCsidAndIdentityOrderByCreatedatDesc(b, 10683, m, 0, m);
	}
	@GetMapping("/testlogin")
	public String testinglogin() {
		return "testlogin";
	}
	@GetMapping("/seecookie")
	@ResponseBody
	public String cookie(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
		if(customUserDetails == null){
            return JSON.toJSONString(new RedirectDTO("/backend"));
        }  
		return "cookie";
	}
//	 @GetMapping("/login")
//	    public String login(@RequestParam(value = "expired", required = false) String expired,
//	                        @RequestParam(value = "invalid", required = false) String invalid,
//	                        Model model) {
//	        if (expired != null) {
//	            model.addAttribute("message", "Your session has expired. Please log in again.");
//	        } else if (invalid != null) {
//	            model.addAttribute("message", "Your session is invalid. Please log in again.");
//	        }
//	        return "login";
//	    }
	

}
