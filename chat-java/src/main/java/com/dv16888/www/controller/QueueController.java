
package com.dv16888.www.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.dto.RedirectDTO;
import com.dv16888.www.entity.CsClient;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.Roles;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.model.ReturnMessage;
import com.dv16888.www.repository.PushService;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.service.*;
import com.dv16888.www.util.IpUtil;
import com.dv16888.www.vo.Ip2location;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.vo.Visit;
import com.github.javafaker.Faker;

import redis.clients.jedis.Jedis;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@RestController
public class QueueController {
	static Logger logger = LogManager.getLogger(QueueController.class);
    @Autowired
    private VisitService visitService;
    @Autowired
    private QueueService queueService;
    @Autowired
    private Ip2LocationsService ip2LocationsService;
    @Autowired
    private PushService pushService;
    @Autowired
    private CustomerServiceService customerservice;

    @Autowired
    private CsClientService csClientService;
    
    @Autowired
    private Jedis jedisbean;
    
    @Autowired
    private SessionRepository sessionRepository;

    private static Long iptolong(String strip)
    //将127.0.0.1形式的ip地址转换成10进制整数，这里没有进行任何错误处理
    {
        int j=0;
        int i=0;
        long[] ip=new long[4];
        int position1=strip.indexOf(".");
        int position2=strip.indexOf(".",position1+1);
        int position3=strip.indexOf(".",position2+1);
        ip[0]=Long.parseLong(strip.substring(0,position1));
        ip[1]=Long.parseLong(strip.substring(position1+1,position2));
        ip[2]=Long.parseLong(strip.substring(position2+1,position3));
        ip[3]=Long.parseLong(strip.substring(position3+1));
        return(ip[0]<<24)+(ip[1]<<16)+(ip[2]<<8)+ip[3];//ip1*256*256*256+ip2*256*256+ip3*256+ip4
    }

    @CrossOrigin
    @PostMapping("/join")
    public String join(@RequestBody JSONObject jsonParam, HttpServletRequest request){
        String customerid = jsonParam.getString("user_id");   // 生成customerid
        //String customerName = jsonParam.getString("real_name");
        Faker faker = new Faker();

        String customerName = faker.name().fullName();
         customerid = UUID.randomUUID().toString();
//        if(customerid == null || customerid.equals("0")){
//            CsClient client = csClientService.getClientByName(customerName);
//            if(client == null) {
//                customerid = UUID.randomUUID().toString();
//            }else{
//                customerid = client.getCustomerId();
//            }
//        }else {
//            customerid = "cus_"+customerid;
//        }

        //保存customerid 到session
        //第一步：获取session
        HttpSession session = request.getSession();
        //第二步：将想要保存到数据存入session中
        session.setAttribute("customerid",customerid);

        Queue existQueue = queueService.findFirstByCustomerid(customerid);
        logger.info(existQueue);
        if(existQueue != null){
            existQueue.setActive((byte)0);
            existQueue.setStartChat((byte)0);
            queueService.updateQueue(existQueue);

            com.dv16888.www.vo.Queue qe = new com.dv16888.www.vo.Queue();
            Byte b = 0;
            qe.setActive(b);
            qe.setCustomerid(customerid);
            qe.setIp(existQueue.getIp());
            qe.setCsid(0);
            qe.setCountry(existQueue.getCountry());
            qe.setProvince(existQueue.getProvince());
            qe.setCity(existQueue.getCity());
            qe.setIsp(existQueue.getIsp());
            qe.setName(customerName);
            qe.setStartChat(existQueue.getStartChat());
            
//            queueService.increaseQueueListToCs(qe);

            ReturnMessage rm = new ReturnMessage();
            rm.setData(customerid);
            rm.setCode("1");
            rm.setMessage("已加入队列");
            String welcomeMessage = JSON.toJSONString(rm);
            return welcomeMessage;
        }
        logger.info("test");
        jsonParam.put("real_name", customerName);
        String content = jsonParam.toJSONString();     // 获得预先得知的信息
        //获得ip
        String ip = IpUtil.getIpAddr(request);
        if(ip.equals("0:0:0:0:0:0:0:1")){
            ip = "127.0.0.1";
        }
        logger.info(ip);
        //查询国家，省，市，运营商
        Long decimal_ip =  iptolong(ip);
        logger.info(decimal_ip);

        Ip2location ip2 = ip2LocationsService.getLocation(decimal_ip);

        //保存至 Visit
        Visit vt = new Visit();
        vt.setContent(content);
        vt.setCustomerid(customerid);
        visitService.save(vt);

        //保存至 Queue
        com.dv16888.www.vo.Queue qe = new com.dv16888.www.vo.Queue();
        Byte b = 0;
        qe.setActive(b);
        qe.setCustomerid(customerid);
        qe.setIp(ip);
        qe.setCsid(0);
        qe.setCountry(ip2.getCountry());
        qe.setProvince(ip2.getProvince());
        qe.setCity(ip2.getCity());
        qe.setIsp(ip2.getIsp());
        qe.setStartChat((byte)0);
        queueService.save(qe);

        // Send to backend wait queue list
        JSONObject jsonObject = JSON.parseObject(vt.getContent());
        for(String keySet:jsonObject.keySet()){
            if(keySet.equals("real_name")){
                qe.setName(jsonObject.get("real_name").toString());
            }

        }

//        queueService.increaseQueueListToCs(qe);

        ReturnMessage rm = new ReturnMessage();
        rm.setCode("1");
        rm.setData(customerid);
        rm.setMessage("已加入队列");
        String welcomeMessage = JSON.toJSONString(rm);

        return welcomeMessage;
    }

    /**
     * list queue of waiting
     * return json string
     */
    @GetMapping("/listqueue")
    public String listqueue(@RequestParam(value = "csid", defaultValue = "0") int csid, @AuthenticationPrincipal CustomUserDetails customUserDetails){

        Customerservice cusService = customerservice.getById(csid);
        List<Roles> rolesList = new ArrayList<>(cusService.getRolesSet());
        List<com.dv16888.www.vo.Queue> lists = new ArrayList<com.dv16888.www.vo.Queue>();

        if(rolesList.get(0).getName().equals("MANAGER")){
            lists = queueService.showListQueue(csid, false, customUserDetails.getIdentity());
        }else{
            lists = queueService.showListQueue(csid, false, customUserDetails.getIdentity());
        }

        String str = JSON.toJSONString(lists);

        return str;

    }

    @GetMapping("/setInactive")
    public String setInactive(HttpServletRequest request){
        String customerid = (String) request.getSession().getAttribute("customerid");
//        System.out.println("Customer Id Inactive Function "+ customerid);
        byte b = 1;
        Queue queue = queueService.findFirstByCustomerid(customerid);
        if(queue != null){
            // Update to queue table
            queue.setActive(b);
            queueService.update(queue);
            // Reduce from Backend list
            queueService.reduceQueueListFromAllCs(customerid, "");
        }
        return "redirect:/";
    }
    
    @GetMapping("/startChat")
    public String startChat(@AuthenticationPrincipal CustomUserDetails customUserDetails, @RequestParam("customerid") String customerid, @RequestParam("csid") int csid){
        if(customUserDetails == null){
            return JSON.toJSONString(new RedirectDTO("/backend"));
        } 
//        model.addAttribute("customerid", customerid);
//        model.addAttribute("csid", csid);
        Queue queue = queueService.findFirstByCustomerid(customerid);
        queue.setCsid(csid);
        queue.setStartChat((byte)1);
        queueService.update(queue);

        // For save data to Customer Client
        csClientService.saveWhenJoin(queue);

        // Send Start chat to customer
        pushService.pushMsgToOne(customerid, "{\"message\": \"start\", \"csid\":\""+csid+"\", \"customerid\":\""+customerid+"\"}", false);
        return "{\"message\": \"Success\"}";
    }

    @GetMapping("/kickCustomer")
    public String kickCustomer(@AuthenticationPrincipal CustomUserDetails customUserDetails, @RequestParam("customerid") String customerid, @RequestParam("csid") int csid, @RequestParam("cusId") String cusId){
        if(customUserDetails == null){
            return JSON.toJSONString(new RedirectDTO("/backend"));
        } 
        byte b = 1;
        Queue queue = queueService.findFirstByCustomerid(cusId);
        logger.info(cusId);
        logger.info(queue);
        logger.info(queue.getChannelId());
        logger.info(queue.getActive());
        if(queue != null){
        	sessionRepository.updateKickedByCustomerid(cusId);

            // Update to queue table
            queue.setActive(b);
            queue.setCsid(csid);
            queue.setStartChat((byte)0);
            queue.setManagershow(true);
            queueService.update(queue);

            // For save data to Customer Client
            csClientService.saveWhenJoin(queue);

            // Reduce from Backend list
            queueService.reduceQueueListFromAllCs(customerid, cusId);
            
            
            
            // Send kick message to customer
            pushService.pushMsgToOne(customerid, "{\"message\": \"kick\"}", false);
        }
        return "{\"message\": \"Success\"}";
    }

    @GetMapping("/remove-from-others")
    public String removeFromOthersCs( @AuthenticationPrincipal CustomUserDetails customUserDetails, @RequestParam("csid") int csid, @RequestParam("customerid") String customerid, @RequestParam("deviceid") String deviceid,  @RequestParam("cusId") String cusId){
        if(customUserDetails == null){
            return JSON.toJSONString(new RedirectDTO("/backend"));
        } 
        queueService.removeQueueListFromOtherCs(csid, customerid, deviceid, cusId);
        return "{\"message\": \"Success\"}";
    }

    @GetMapping("/checkqueue")
    public String checkQueue(@RequestParam("customerid") String customerid){
        Queue queue = queueService.findFirstByCustomerid(customerid);
        if(queue.getActive() == 0){
            return "{\"message\": \"Active\"}";
        }else{
            return "{\"message\": \"Inactive\"}";
        }
    }


    @GetMapping("/customerrecord")
    public String customerrecord(@RequestParam("csid") int csid,@RequestParam(value = "start", defaultValue = "0") int start,
                                 @RequestParam(value = "end", defaultValue = "20") int end, @RequestParam(value = "s", defaultValue = "", required = false) String s, @AuthenticationPrincipal CustomUserDetails customUserDetails){
        System.out.println("call customerrecord "+s);
        Customerservice cusService = customerservice.getById(csid);
        List<Roles> rolesList = new ArrayList<>(cusService.getRolesSet());
        List<com.dv16888.www.vo.Queue> lists;

        if(s.isEmpty()){
            if(rolesList.get(0).getName().equals("总客服后台")){
                lists = queueService.showCustomerHistoryList(start,end, csid, true, customUserDetails.getIdentity());
            }else{
                lists =queueService.showCustomerHistoryList(start, end, csid, false, customUserDetails.getIdentity());
            }
        }else {
            if(rolesList.get(0).getName().equals("总客服后台")){
                lists = queueService.getQueueBySearch(csid, true, s);
            }else{
                System.out.println("Herer queue search for csid "+csid);
                lists = queueService.getQueueBySearch(csid, false, s);
            }
        }
        String str = JSON.toJSONString(lists);

        return str;
    }

}
