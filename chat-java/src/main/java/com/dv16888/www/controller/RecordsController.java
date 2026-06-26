package com.dv16888.www.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.DemoApplication;
import com.dv16888.www.dto.ChatInputMessageDto;
import com.dv16888.www.dto.PollingSeenDTO;
import com.dv16888.www.dto.RedirectDTO;
import com.dv16888.www.dto.UnseenMessages;
import com.dv16888.www.dto.UnseenUntilClick;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Records;
import com.dv16888.www.entity.Visit;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.service.QueueService;
import com.dv16888.www.service.RecordsService;
import com.dv16888.www.service.VisitService;
import com.dv16888.www.util.AESUtil;
import com.dv16888.www.vo.CustomerInformation;
import com.dv16888.www.vo.MessageRecord;
import com.google.gson.Gson;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

@RestController
public class RecordsController {
	static Logger logger = LogManager.getLogger(RecordsController.class);
    @Autowired
    private RecordsService recordsService;

    @Autowired
    private QueueService queueService;

    @Autowired
    private VisitService visitService;
    
    @Autowired
    private AESUtil aesUtil;
    
    @GetMapping("/recordinformation")
    public String recordinformation(@RequestParam(name="customerid") String customerid) {
    	 String key = "0102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f20";
    	 String iv = "0102030405060708090a0b0c0d0e0f10";
//    	 String encryptedDataHex = "c473565ac0995eeff0feb3e7e5d26d78db45bbb93ff20dc66f42677ff2b48a242837c8d233e60930390b8581c47ac143f5c58120f2bd0cfb934dcb582628b345808a613afa72e9ce3a4d429fbb2e260d";

        
//     	String key = "0102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f20";
//    	String iv = "0102030405060708090a0b0c0d0e0f10";
     	
     	try {
     		logger.info("try");
 			String jsoncustomer = aesUtil.decrypt(key, iv, customerid);
 			
 			logger.info(jsoncustomer);
 			JSONObject jsonObject = JSON.parseObject(jsoncustomer);
 			logger.info(jsonObject);
 			logger.info(jsonObject.keySet());
 			if(jsonObject.get("username") != null) {
 				customerid = jsonObject.get("username").toString();
 			}else {
 				customerid = jsonObject.get("realname").toString();
 			}
 			
// 			logger.info("customer id 1 " + customerid);
// 			logger.info("class is " + customerid.getClass());
// 			if(customerid .equals("") || customerid == null) {
// 				customerid = jsonObject.get("realname").toString();
// 			}
 			logger.info("customer id changed " + customerid);
 			
 		} catch (Exception e) {
 			logger.info("error " + e);
 			// TODO Auto-generated catch block
 			e.printStackTrace();
 		}
     	logger.info(customerid);
     	String str = recordsService.findAllByCustomeridInRedis(customerid);
//        List<MessageRecord> reds = recordsService.findAllByCustomerid(customerid);
//        
//        String str = JSON.toJSONString(reds);

        return str;

    }
    @GetMapping("/recordinformationforbackend")
    public String recordinformationforbackend(@AuthenticationPrincipal CustomUserDetails customUserDetails, @RequestParam(name="customerid") String customerid) {
        if(customUserDetails == null){
            return JSON.toJSONString(new RedirectDTO("/backend"));
        }  
       

        ChatInputMessageDto dtoreds = recordsService.findAllByCustomeridForBackend(customerid);
        
        String str = JSON.toJSONString(dtoreds);

        return str;

    }
    
    @GetMapping("/recordcache")
    public String recordinformationforcustomer(@RequestParam String customerid) {
    	String result = recordsService.findAllByCustomeridInRedis(customerid);
    	return result != null? result: JSON.toJSONString(new ArrayList<MessageRecord>());
    }
    
    @GetMapping("/recordinformationformanager")
    public String recordinformationformanager(@AuthenticationPrincipal CustomUserDetails customUserDetails, @RequestParam(name="customerid") String customerid) {
        if(customUserDetails == null){
            return JSON.toJSONString(new RedirectDTO("/backend"));
        }  
       

        ChatInputMessageDto dtoreds = recordsService.findAllByCustomeridForManager(customerid);
        
        String str = JSON.toJSONString(dtoreds);

        return str;

    }

    @GetMapping("/customerinformation")
    public Object customerinformation(@RequestParam(name="customerid") String customerid) {

        Queue que = queueService.findFirstByCustomerid(customerid);


        Visit vit = visitService.findFirstByCustomerid(customerid);

        JSONObject jsonObject = JSON.parseObject(vit.getContent());

        CustomerInformation cusinfo = new CustomerInformation();
        cusinfo.setCity(que.getCity());
        cusinfo.setProvince(que.getProvince());
        cusinfo.setCountry(que.getCountry());
        cusinfo.setIsp(que.getIsp());
        cusinfo.setIp(que.getIp());
        cusinfo.setCreatedat(que.getCreatedat());
        if(que.getCustomerdisconnect() == 1){
            cusinfo.setActive("Offline");
        }
        else {
            cusinfo.setActive("Online");
        }
        cusinfo.setCustomerid(que.getCustomerid());
        cusinfo.setCsid(2);
        cusinfo.setReason("");
        for(String keySet:jsonObject.keySet()){
            if(keySet.equals("real_name")){
                cusinfo.setName(jsonObject.get("real_name").toString());
            }else if(keySet.equals("url")){
                cusinfo.setUrl(jsonObject.getString(keySet));
            }else if(keySet.equals("charge")){
                if(jsonObject.getIntValue("charge") == 1){
                    cusinfo.setChargeName("上分/充值");
                    cusinfo.setChargeAmt(jsonObject.getFloatValue("amount1"));
                }else{
                    cusinfo.setChargeName("下分/提现");
                    cusinfo.setChargeAmt(jsonObject.getFloatValue("amount2"));
                }
            }else if (!keySet.contains("amount")){
                if (cusinfo.getReason() != null){
                    cusinfo.setReason(cusinfo.getReason() + "<br/>" + jsonObject.getString(keySet));
                }else {
                    cusinfo.setReason(jsonObject.getString(keySet));
                }
            }
        }

        return cusinfo;

    }

    @GetMapping("/set-all-seen")
    public String setAllSeen(@RequestParam(name="customerid") String customerid){
        recordsService.setAllSeenByCustomerId(customerid);
        return "Success";
    }
    
    @GetMapping("/getAllunseen")
    public PollingSeenDTO getAllUnseen(@RequestParam(name = "channelId") String channelId) {
//    	Set<String> unseen = recordsService.getAllUnseen(channelId).getUnseens();
//    	Gson gson = new Gson();
//        String json = gson.toJson(unseen);
        return recordsService.getAllUnseen(channelId);
        
    }
    
    @GetMapping("/getUnseenMessages")
    public UnseenMessages getUnseenMessages(@RequestParam(name = "channelId") String channelId) {
//    	Set<String> unseen = recordsService.getAllUnseen(channelId).getUnseens();
//    	Gson gson = new Gson();
//        String json = gson.toJson(unseen);
        return recordsService.getAllUnseenMessage(channelId);
        
    }
    
    @GetMapping("/getUnseenUntilClick")
    public UnseenUntilClick getUnseenUntilClick() {
//    	Set<String> unseen = recordsService.getAllUnseen(channelId).getUnseens();
//    	Gson gson = new Gson();
//        String json = gson.toJson(unseen);
        return recordsService.getAllUnseenMessageUntilClick();
        
    }
    @GetMapping("/deleteFromUnseen")
    public void deleteUnseenByClick(@RequestParam(name = "customerid") String customerid) {
//    	Set<String> unseen = recordsService.getAllUnseen(channelId).getUnseens();
//    	Gson gson = new Gson();
//        String json = gson.toJson(unseen);
        recordsService.deleteFromUnseenList(customerid);
        
    }
    
    


}
