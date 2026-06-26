package com.dv16888.www.controller;

import com.alibaba.fastjson.JSON;
import com.dv16888.www.entity.SystemTitle;
import com.dv16888.www.entity.Welcome;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.model.SendMessage;
import com.dv16888.www.repository.PushService;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.service.CustomerServiceService;
import com.dv16888.www.service.ManagerService;
import com.dv16888.www.service.QuestionsService;
import com.dv16888.www.service.QueueService;
import com.dv16888.www.service.SocketService;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.AllCsidRedis;
import com.dv16888.www.dto.AllNeturalClient;
import com.dv16888.www.dto.DeviceToAccount;
import com.dv16888.www.dto.NicknameDTO;
import com.dv16888.www.dto.ObjectDDT;
import com.dv16888.www.dto.SentListIdsDTO;
import com.dv16888.www.dto.SessionDTO;
import com.dv16888.www.dto.WelcomeDTO;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Session;
import com.dv16888.www.service.SystemTitleService;
import com.dv16888.www.util.ChangeUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;

import io.github.centrifugal.centrifuge.Client;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Controller
public class SocketController {
	static Logger logger = LogManager.getLogger(SocketController.class);
    @Autowired
    private QueueService queueService;

    @Autowired
    private PushService pushService;

    @Autowired
    private QuestionsService questionsService;

    @Autowired
    private CustomerServiceService customerService;

    @Autowired
    private SystemTitleService systemTitleService;

    @Autowired
    private ManagerService managerService;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private Jedis jedisbean;
    
    @Autowired
    private RedisConfig redisConfig;
    
    @Autowired
    private ChangeUtil changeUtil;
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${socket.url}")
    public String socketUrl;
    
    @Autowired
    private SocketService socketService;
    
    @Value("${servertwo.setchange.url}")
    public String api;
    
    @Value("${redis.host}")
    private String host;

    @Value("${redis.port}")
    private int port;

    @Value("${redis.password:}")
    private String password;

    @Value("${redis.database}")
    private int database;

    @Value("${redis.timeout}")
    private int timeout;
    
    
//    @GetMapping("/decide")
//    public RedirectView homedecide(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
//    	
//    }

//if(customUserDetails != null && customUserDetails.getRoleOfUser().getName().equalsIgnoreCase("总客服后台")) {
    @GetMapping("/checkstatus")
    @ResponseBody
    public Boolean checkStatus() {
    	return true;
    }
    //客服首页
    @GetMapping("/")
    public RedirectView home(@RequestParam(value = "url", required = false, defaultValue = "") String url,
                       @RequestParam(value = "username", required = false, defaultValue = "") String username,
                       @RequestParam(value = "user_id", required = false, defaultValue = "0") String userId,
                       Model model, HttpServletRequest request, @AuthenticationPrincipal CustomUserDetails customUserDetails) {
    	
//    	if(customUserDetails != null && customUserDetails.getRoleOfUser().getName().equalsIgnoreCase("总客服后台")) {
    	if(customUserDetails == null) {
    		return new RedirectView("/login");
    	}
    	if(customUserDetails.getRoleOfUser().getId() == 1) {
    	
//    		return "redirect:/manager/welcomepage";
    		return new RedirectView("/manager/welcomepage");
    	}
    	logger.info("tewstetettg");
        SystemTitle systemTitle = systemTitleService.getSystemTitle();
        HttpSession session = request.getSession();
        String stillAcustomer = (String) session.getAttribute("customerid");
        logger.info(stillAcustomer);
        
        int cs = 0;

        // if(stillAcustomer != null) {
        // 	cs = queueService.stayInQueue(stillAcustomer);
        // 	System.out.println(cs);
        // 	if(cs != 0) {
        // 		String mobilepage = url.equals("mobile")?"true":"false";
        //     	return "redirect:/client?isMobile="+ mobilepage + "&uid=" + stillAcustomer+ "&touid=" + cs;
        // 	}
        	
        // }
        
        if(!username.isEmpty()){
            session.setMaxInactiveInterval(600);
            session.setAttribute("user_name",username);
        }else {
            username = (String) session.getAttribute("user_name");
        }
        
        model.addAttribute("url", url);
        model.addAttribute("username", username);
        model.addAttribute("user_id", userId);
        model.addAttribute("questions", questionsService.listAll());
        model.addAttribute("title", systemTitle.getTitle());
        return new RedirectView("/backend");
//        return "helloworld";
//        if(url.equals("mobile")){
//            return "mobile_customer";
//        }else {
//            return "customer";
//        }
    }

   

	@RequestMapping("/index")
    public String index() {
        return "index";
    }

    //等待界面
    @RequestMapping("/waitqueue")
    public String waitqueue(@RequestParam(value = "isMobile", required = false, defaultValue = "false") boolean isMobile, HttpServletRequest request, Model model) {
        //从session里得到 customerid
        String customerid = (String) request.getSession().getAttribute("customerid");

        //如果customerid为空，则跳回 "/"
        if(customerid.equals("")) {
            return "redirect:/";
        }

        //否则查询当前用户在队列中的记录
        Queue oneQueue = queueService.findFirstByCustomerid(customerid);
        if(oneQueue==null) {
            // redirect to "/" 若查不到记录，也跳回 "/"
            return "redirect:/";
        }

        //查询 active=0 and created_at<自己时间的数量
        Long countWaiting = queueService.showCount(oneQueue.getCreatedat());
        int countCs = customerService.countOfActiveCustomer((byte)1);
//        int countCs = customerService.countAllLoginList();

        model.addAttribute("countCs", countCs);
        model.addAttribute("countWaiting", countWaiting);
        model.addAttribute("customerid", customerid);
        model.addAttribute("socketUrl", socketUrl);
        if(isMobile){
            return "mobile_waitqueue";
        }else {
            return "waitqueue";
        }
    }

    @GetMapping("/webSocket")
    public ModelAndView socket() {
        ModelAndView mav=new ModelAndView("/webSocket");
//        mav.addObject("userId", userId);
        return mav;
    }

    @GetMapping("/send")
    public String send(@RequestParam(value = "uid", defaultValue = "10") String uid, @RequestParam(value = "message") String message){
        //保存到数据库
        SendMessage sm = new SendMessage();
        sm.setUid("1");
        sm.setTouid(uid);
        sm.setContent(message);
        sm.setType("chat");

        String welcomeMessage = JSON.toJSONString(sm);

//        webSocketServer.sendInfo(uid, welcomeMessage);
        pushService.pushMsgToOne(uid, welcomeMessage, false);
        return "index";
    }

    @GetMapping("/client")
    public String client(@RequestParam(value = "isMobile", required = false, defaultValue = "false") boolean isMobile,
                         @RequestParam(name="uid") String uid, @RequestParam(name="touid") String touid, Model model) {
        model.addAttribute("uid", uid);
        model.addAttribute("touid", touid);
        model.addAttribute("socketUrl", socketUrl);
        if(isMobile){
            return "mobile_client";
        }else {
            return "client";
        }
    }


    /**
     * show page of backend of customer service
     * */
    @GetMapping("/backend")
    public String customerservice(@AuthenticationPrincipal CustomUserDetails customUserDetails, Model model, HttpServletRequest request) {
    	logger.info("backend page");
    	logger.info(customUserDetails.getDevice().getDeviceuuid());
    	 String deviceid = customUserDetails.getDevice().getDeviceuuid();
    	 logger.info(customUserDetails.getIdentity());
    	 ManagerIdentity mid = customUserDetails.getIdentity();
    	 String channelId = mid.getChannel();
    	 logger.info(channelId);
    	try (JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);
) {
    
    		try (Jedis jedis = pool.getResource()) {
    			//add possible client list
    			
    			String allcsid = jedis.get("allcsid");
                logger.info(allcsid);
                logger.info(allcsid == null);
    			
    			if(allcsid != null) {
                    logger.info("allcsid not null");
    				AllCsidRedis ardto =  objectMapper.readValue(allcsid, AllCsidRedis.class);
    				String accId = String.valueOf(customUserDetails.getId());
    				
    				Set<String> ids = ardto.getAllcsid().getOrDefault(String.valueOf(customUserDetails.getId()), new HashSet<>());
    				ids.add(channelId + ":" + deviceid);
    				ardto.getAllcsid().put(String.valueOf(customUserDetails.getId()), ids);
					String newallcsid = objectMapper.writeValueAsString(ardto);
					jedis.set("allcsid", newallcsid);
//    				if(!ardto.getAllcsid().contains(customUserDetails.getDevice().getDeviceuuid())) {
//    					ardto.getAllcsid().add(channelId + ":" + deviceid);
//    					String newallcsid = objectMapper.writeValueAsString(ardto);
//    					jedis.set("allcsid", newallcsid);
//    				}
    				
    				
    			}else {
                    logger.info("allcsid null");
					AllCsidRedis arredis = new AllCsidRedis();
					Set<String> ids = arredis.getAllcsid().getOrDefault(String.valueOf(customUserDetails.getId()), new HashSet<>());
    				ids.add(channelId + ":" + deviceid);
    				arredis.getAllcsid().put(String.valueOf(customUserDetails.getId()), ids);
//					arredis.getAllcsid().put(String.valueOf(customUserDetails.getId()), channelId + ":" + deviceid);
					String newallcsid = objectMapper.writeValueAsString(arredis);
					jedis.set("allcsid", newallcsid);
				}
//    			-------------------------------Device To Acc Map-----------------------------------------
    			String dtamap = jedis.get("devicetoacc");
    			if(dtamap != null) {
    				DeviceToAccount dta = objectMapper.readValue(dtamap, DeviceToAccount.class);
    				dta.getDtamap().put(deviceid, String.valueOf(customUserDetails.getId()));
    				dtamap = objectMapper.writeValueAsString(dta);
    				jedis.set("devicetoacc", dtamap);
    			
    				
    			}else {
    				DeviceToAccount dta = new DeviceToAccount();
    				dta.getDtamap().put(deviceid, String.valueOf(customUserDetails.getId()));
    				dtamap = objectMapper.writeValueAsString(dta);
    				jedis.set("devicetoacc", dtamap);
    			}
    			
    			
    			
//    			-------------------------------Device To Acc End-----------------------------------------
    			
    			
    			logger.info("changing to new");
    			
    			String previouschatId = jedis.get("previous" + customUserDetails.getId());
    			logger.info(previouschatId);
    			
    			if(previouschatId != null) {
    			String[] s = previouschatId.split(":");
    			String channel = s[0];
    			String previousdeviceid = s[1];
    			String dtostring = jedis.get("started"+previousdeviceid);
    			if(dtostring != null) {
    			logger.info(dtostring);
    			ObjectDDT dto =  objectMapper.readValue(dtostring, ObjectDDT.class);
    			dto.getClientList().stream().forEach(customerid -> {
    				String channelIdStarted = "isstart"+customerid;
    				String checksame = jedis.get(channelIdStarted);
    				logger.info(channelIdStarted);
    				logger.info(checksame);
    				if(checksame != null && !checksame.equals(deviceid)) {
    				logger.info("customerid " + customerid);
    				try {
    				String cstring = jedis.get(customerid);
    				SentListIdsDTO sdto;
    				String st = channel+ ":" + deviceid;
    				sdto = new SentListIdsDTO();
    				logger.info("new device id " + st);
    				sdto.getUuidtosent().add(st);
//    				if(cstring != null) {
//    					sdto = objectMapper.readValue(cstring, SentListIdsDTO.class);
//    					sdto.getUuidtosent().add(st);
//    				}else {
//    					sdto = new SentListIdsDTO();
//
//            			logger.info("new device id " + st);
//            			sdto.getUuidtosent().add(st);
//    				}
//    				
        			String newuuiddto;
        			
					
					
						newuuiddto = objectMapper.writeValueAsString(sdto);
						
						jedis.set(customerid, newuuiddto);
					} catch (JsonProcessingException e) {
                        logger.error(e);
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
    				}
    				
    			});
    			}
    			}
    			
    		} catch (JsonProcessingException e) {
                logger.error(e);
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
    	
    	}
        catch(Exception e) {
        	logger.error(e);
        }   
    	String jointConnection = String.valueOf(customUserDetails.getId());
        logger.info("jointconnection create in backend " + jointConnection);
        Client client = socketService.getSocketClient(jointConnection);
        if(client==null) {
        	socketService.createConnection(jointConnection);
        }else {
        	client.connect();
        }
        
    	HttpSession session =  request.getSession();
    	String langvalue = customUserDetails.getIdentity().getLang();
//    	String langvalue = (String) session.getAttribute("lang");
    	if(langvalue == null || langvalue.equals("zh")) {
            model.addAttribute("titleleft", "new_service");
            model.addAttribute("records", "记录");
            model.addAttribute("online", "在线用户");
            model.addAttribute("logout", "登出");
            model.addAttribute("reply", "zh");
            model.addAttribute("innertitle", "new_service");
            model.addAttribute("startchat", "开始聊天");
            model.addAttribute("endchat", "踢出");
            model.addAttribute("warningtext", "温馨提示：若在网吧等公共场所上网，请注意周围环境安全");
        }
    	else if(langvalue.equals("mm")) {
    		
                model.addAttribute("titleleft", "HL9999 ဝန်ဆောင်မှု");
                model.addAttribute("records", "မှတ်တမ်းများ");
                model.addAttribute("online", "အွန်လိုင်းအသုံးပြုသူ");
                model.addAttribute("logout", "ထွက်မည်");
                model.addAttribute("reply", "mm");
                model.addAttribute("innertitle", "HL9999 Group အွန်လိုင်း ဝန်ဆောင်မှုစနစ်");
                model.addAttribute("startchat", "စမည်");
                model.addAttribute("endchat", "ပြီးဆုံးမည်");
                model.addAttribute("warningtext", "သတိပေးချက်- အင်တာနက်ကဖေးကဲ့သို့သော အများသူငှာနေရာများတွင် အင်တာနက်အသုံးပြုပါက၊ ပတ်ဝန်းကျင်တွင် ဘေးကင်းမှုရှိ/မရှိ သေချာစွာ သတိပြုပါ။");

            }else if(langvalue.equals("stzh")) {
            	model.addAttribute("titleleft", "在线客服系统");
                model.addAttribute("records", "记录");
                model.addAttribute("online", "在线用户");
                model.addAttribute("logout", "登出");
                model.addAttribute("reply", "zh");
                model.addAttribute("innertitle", "在线客服系统");
                model.addAttribute("startchat", "开始聊天");
                model.addAttribute("endchat", "踢出");
                model.addAttribute("warningtext", "馨提示：若在网吧等公共场所上网，请注意周围环境安全");
            }
            else if(langvalue.equals("ssozh")) {
            	model.addAttribute("titleleft", "在线客服系统");
                model.addAttribute("records", "记录");
                model.addAttribute("online", "在线用户");
                model.addAttribute("logout", "登出");
                model.addAttribute("reply", "zh");
                model.addAttribute("innertitle", "在线客服系统");
                model.addAttribute("startchat", "开始聊天");
                model.addAttribute("endchat", "踢出");
                model.addAttribute("warningtext", "馨提示：若在网吧等公共场所上网，请注意周围环境安全");
            }
    	else  {
            model.addAttribute("titleleft", "Hualong customer service");
            model.addAttribute("records", "records");
            model.addAttribute("online", "online user");
            model.addAttribute("logout", "log out");
            model.addAttribute("reply", "en");
            model.addAttribute("innertitle", "Hualong Group Online Customer Service System");
            model.addAttribute("startchat", "Start");
            model.addAttribute("endchat", "End");
            model.addAttribute("warningtext", "Warning: If you surf the Internet in public places such as Internet cafes, please pay attention to the safety of the surrounding environment.");

        }
       
        int id = customUserDetails.getId();
        model.addAttribute("csid", id);
        model.addAttribute("deviceid", deviceid);
        model.addAttribute("socketUrl", socketUrl);
        model.addAttribute("userName", customUserDetails.getUsername());
        model.addAttribute("channel", customUserDetails.getIdentity().getChannel());        
        return "backend";
    }

    @GetMapping("/records")

    public String records(@AuthenticationPrincipal CustomUserDetails customUserDetails, Model model, HttpServletRequest request) {
        HttpSession session =  request.getSession();
        String langvalue = (String) session.getAttribute("lang");
        
        if(langvalue == null || langvalue.equals("zh")) {
            model.addAttribute("titleleft", "在线客服系统 华龙客服");
            model.addAttribute("records", "记录");
            model.addAttribute("online", "在线用户");
            model.addAttribute("logout", "登出");
            model.addAttribute("reply", "zh");
            model.addAttribute("innertitle", "华龙集团在线客服系统");
            model.addAttribute("startchat", "开始聊天");
            model.addAttribute("endchat", "踢出");
            model.addAttribute("warningtext", "馨提示：若在网吧等公共场所上网，请注意周围环境安全");
        }
    	else if(langvalue.equals("mm")) {
    		
                model.addAttribute("titleleft", "HL9999 ဝန်ဆောင်မှု");
                model.addAttribute("records", "မှတ်တမ်းများ");
                model.addAttribute("online", "အွန်လိုင်းအသုံးပြုသူ");
                model.addAttribute("logout", "ထွက်မည်");
                model.addAttribute("reply", "mm");
                model.addAttribute("innertitle", "HL9999 Group အွန်လိုင်း ဝန်ဆောင်မှုစနစ်");
                model.addAttribute("startchat", "စမည်");
                model.addAttribute("endchat", "ပြီးဆုံးမည်");
                model.addAttribute("warningtext", "သတိပေးချက်- အင်တာနက်ကဖေးကဲ့သို့သော အများသူငှာနေရာများတွင် အင်တာနက်အသုံးပြုပါက၊ ပတ်ဝန်းကျင်တွင် ဘေးကင်းမှုရှိ/မရှိ သေချာစွာ သတိပြုပါ။");

            }else if(langvalue.equals("stzh")) {
            	model.addAttribute("titleleft", "在线客服系统");
                model.addAttribute("records", "记录");
                model.addAttribute("online", "在线用户");
                model.addAttribute("logout", "登出");
                model.addAttribute("reply", "zh");
                model.addAttribute("innertitle", "在线客服系统");
                model.addAttribute("startchat", "开始聊天");
                model.addAttribute("endchat", "踢出");
                model.addAttribute("warningtext", "馨提示：若在网吧等公共场所上网，请注意周围环境安全");
            }
    	else  {
            model.addAttribute("titleleft", "Hualong customer service");
            model.addAttribute("records", "records");
            model.addAttribute("online", "online user");
            model.addAttribute("logout", "log out");
            model.addAttribute("reply", "en");
            model.addAttribute("innertitle", "Hualong Group Online Customer Service System");
            model.addAttribute("startchat", "Start");
            model.addAttribute("endchat", "End");
            model.addAttribute("warningtext", "Warning: If you surf the Internet in public places such as Internet cafes, please pay attention to the safety of the surrounding environment.");

        }


        int id = customUserDetails.getId();
        model.addAttribute("csid", id);
        model.addAttribute("userName", customUserDetails.getUsername());
        return "records";
    }
    @GetMapping("/welcome")
    @ResponseBody
     public WelcomeDTO welcome(@RequestParam("channel") String channel) {
        Welcome welcome = managerService.getWelcomeByChannel(channel);
        WelcomeDTO welcomeDTO = new WelcomeDTO();
        if(welcome != null) {
        logger.info("welcome");
        logger.info(welcome.getWelcomemessage());
        logger.info(welcome.getQuicks());
//        WelcomeDTO welcomeDTO = new WelcomeDTO();
        welcomeDTO.setWelcomemessage(welcome.getWelcomemessage());
        welcomeDTO.setQuicks( new ArrayList<String>(Arrays.asList(welcome.getQuicks().split("   "))));
        logger.info(welcomeDTO.getQuicks());
        welcomeDTO.setChannel(channel);
        if(channel.equals("ssochat")) {
        	 welcomeDTO.setCompanyname("SSO客服");
        }else {
        	welcomeDTO.setCompanyname("华龙客服");
        	
        }
       
        }
        return welcomeDTO;

    }
    @GetMapping("/sessions")
    @ResponseBody
    public SessionDTO getSession(@RequestParam("customerid") String customerid) {
    	SessionDTO sessionDTO = new SessionDTO();
    	sessionDTO.setCustomerid(customerid);
    	Map<String, String> mapaes = new HashMap<>();
    	List<Session> allsession = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
    	allsession.forEach(as -> {
    		mapaes.put(as.getChannelId(), as.getAeskeys());
    	});
    	Gson gson = new Gson();
        String json = gson.toJson(mapaes);
    	
    	sessionDTO.setAestoken(json);
    	return sessionDTO;
    }
    @GetMapping("/client/sessions")
    @ResponseBody
    public SessionDTO getClientSession(@RequestParam("channelId") String channelId) {
    	logger.info(channelId);
    	SessionDTO sessionDTO = new SessionDTO();
    	sessionDTO.setCustomerid(channelId);
//    	Map<String, String> mapaes = new HashMap<>();
    	Session sn = sessionRepository.findFirstByChannelId(channelId).orElse(null);
    	logger.info(sn);
    	
    	String aeskey = sn!=null?sn.getAeskeys():"";
    	sessionDTO.setAestoken(aeskey);
    	return sessionDTO;
    }
    @PostMapping("/saveAllnicknameAtStart")
    @ResponseBody
    public String saveAllNickname(@RequestBody NicknameDTO nicknameDTO) {
    	logger.info(nicknameDTO.getDeviceid());
    	try (JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);
) {
			try (Jedis jedis = pool.getResource()) {
				String nicknamejson = objectMapper.writeValueAsString(nicknameDTO);
            	jedis.set("Total" + nicknameDTO.getDeviceid(), nicknamejson);
            	jedis.set("countval"+nicknameDTO.getDeviceid(), nicknameDTO.getCountval().toString());
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
    }
    	return "success";
    }
    @PostMapping("/nickname")
    @ResponseBody
    
    public String savenickname(@RequestParam("id") String id, @RequestParam("nickname") String nickname, @RequestParam("countval") Integer countval, @RequestParam("deviceid") String deviceid) {
    	try (JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);
) {
			try (Jedis jedis = pool.getResource()) {
				
		
			jedis.set(id, nickname);
			jedis.set("countval"+deviceid, countval.toString());
			logger.info("/nickname post");
			logger.info(id + " " + nickname + " " + countval);
			
			 String nicknamejson = jedis.get("Total" + deviceid);
	            if (nicknamejson != null) {
	                try {
						NicknameDTO dto =  objectMapper.readValue(nicknamejson, NicknameDTO.class);
						dto.getNicknameMap().put(id, nickname);
						nicknamejson = objectMapper.writeValueAsString(dto);
			            jedis.set("Total" + deviceid, nicknamejson);
					} catch (JsonProcessingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
	            }else {
	            	NicknameDTO dto = new NicknameDTO();
	            	dto.getNicknameMap().put(id, nickname);
	            	nicknamejson = objectMapper.writeValueAsString(dto);
	            	jedis.set("Total" + deviceid, nicknamejson);
	            }
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
        return nickname;
    			
    }
   
    @GetMapping("/nickname")
    @ResponseBody
    public String getnickname(@RequestParam("id") String id) {
    	try (JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);
) {
			try (Jedis jedis = pool.getResource()) {
    	String nickname = jedisbean.get(id);
    	logger.info("nickname " + nickname);
    	return nickname != null? nickname: "";
	}}
    }
    @GetMapping("/allnickname")
    @ResponseBody
    public NicknameDTO getallnickname(@RequestParam("deviceid") String deviceid) {
      	try (JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);
) {
    		try (Jedis jedis = pool.getResource()) {
    			 String userJson = jedis.get("Total"+deviceid);
    	            if (userJson != null) {
    	                NicknameDTO dto = objectMapper.readValue(userJson, NicknameDTO.class);
    	                Gson gson = new Gson();
    	                String json = gson.toJson(dto.getNicknameMap());
    	                dto.setStrnickname(json);
    	                return dto;
    	            }
    } catch (JsonMappingException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	} catch (JsonProcessingException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}}	
    	
    	return new NicknameDTO();
    	
    	
    }
    @GetMapping("/countval")
    @ResponseBody
    public Integer getchangeval(@RequestParam("id") String id) {
    	logger.info("id in getcountval " + id);
    	String changeval = jedisbean.get(id);
    	logger.info("countval " + changeval);
    	return changeval != null? Integer.valueOf(changeval): 1;
    	
    	
    	
    }
    
    @PostMapping("/setchange")
//    @CrossOrigin(origins = changeurl)
    @ResponseBody
    public Integer setchange() {
//    	changeUtil.changeNow("stopped");
    	// changeUtil.changeServer(changeurl);
    	return 1;
//    	logger.info("id in getcountval " + id);
//    	String changeval = jedisbean.get(id);
//    	logger.info("countval " + changeval);
//    	return changeval != null? Integer.valueOf(changeval): 1;
    	
    	
    	
    }
    @GetMapping("/testhttps")
//  @CrossOrigin(origins = changeurl)
    @ResponseBody
  public Integer sethttps() {
//  	changeUtil.changeNow("stopped");
  	changeUtil.testhttps(api);
  	return 1;
//  	logger.info("id in getcountval " + id);
//  	String changeval = jedisbean.get(id);
//  	logger.info("countval " + changeval);
//  	return changeval != null? Integer.valueOf(changeval): 1;
  	
  	
  	
  }
    
    
    
    
    
    
    
//    public Map<String, String> retrieveAll(){
//    	
//    }
}
