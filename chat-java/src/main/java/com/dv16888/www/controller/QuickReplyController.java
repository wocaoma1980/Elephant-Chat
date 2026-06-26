package com.dv16888.www.controller;

import com.alibaba.fastjson.JSON;
import com.dv16888.www.DemoApplication;
import com.dv16888.www.entity.QuickReply;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.service.QuickReplyService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/quickreply")
public class QuickReplyController {
	static Logger logger = LogManager.getLogger(QuickReplyController.class);
    @Autowired
    private QuickReplyService service;

    @RequestMapping("/list_paging")
    public String getAllListByPaging(@AuthenticationPrincipal CustomUserDetails customUserDetails, @RequestParam(value = "start", defaultValue = "0") int start, @RequestParam(value = "end", defaultValue = "10") int end, @RequestParam(value = "lang", defaultValue="zh")String language){
    	logger.info("language " + language);
    	
    	List<QuickReply> quickReplyList = new ArrayList<>();
    	quickReplyList = service.getListZhByPaging(start, end, customUserDetails.getIdentity().getChannel());
//    	if(language.equals("zh")) {
//    		quickReplyList = service.getListZhByPaging(start, end);
//        }else {
//        	quickReplyList = service.getListEnByPaging(start, end);
//        }
        return JSON.toJSONString(quickReplyList);
    }
}
	