package com.dv16888.www.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.cassandra.ChatRecord;
import com.dv16888.www.cassandra.ChatRecordKey;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.ChannelOfCustomer;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.Records;
import com.dv16888.www.model.SendMessage;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.PushService;
import com.dv16888.www.service.ChatLogSenderDisplayService;
import com.dv16888.www.service.RecordsService;
import com.dv16888.www.util.ChatLogContent;
import com.dv16888.www.util.IpUtil;
import com.dv16888.www.util.Minio;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.primitives.Bytes;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.SetParams;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
public class ChatController {
	static Logger logger = LogManager.getLogger(ChatController.class);
	// Dedicated logger name used by log4j2.xml to write user chat payloads
	static Logger chatLogger = LogManager.getLogger("chat.user_message");
    @Autowired
    private RecordsService recordsService;

    @Autowired
    private PushService pushService;
    
    @Autowired
    private CustomerServiceRepository customerServiceRepository;
    
    
    
    @Autowired
    private Jedis jedis;
    
    @Autowired
    private Minio minioUtil;
    
    @Autowired
	private RedisConfig redisConfig;

    @Autowired
    private ChatLogSenderDisplayService chatLogSenderDisplayService;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/sendmessage")
    public String sendmessage(@RequestBody JSONObject jsonParam, HttpServletRequest request){
        SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        Byte receive = 1;
        String ip = IpUtil.getIpAddr(request);
        if(ip.equals("0:0:0:0:0:0:0:1")){
            ip = "127.0.0.1";
        }
        Boolean cs = false;
        SendMessage sm = new SendMessage();

        for(String str:jsonParam.keySet()){
            if(str.equals("touid")) {
                sm.setTouid(jsonParam.get(str).toString());
            }
            if(str.equals("content")) {
                sm.setContent(jsonParam.getString(str));
            }
            if(str.equals("receive")){
               
                receive = (byte) Integer.parseInt(jsonParam.get(str).toString());
            }
            if(str.equals("uid")) {
                sm.setUid(jsonParam.get(str).toString());
            }
            if(str.equals("type")){
                sm.setType(jsonParam.getString(str));
            }
        }

        // Write user chat payload to the dedicated chat log.
        // Keep content trimmed to avoid huge lines.
        try {
            String contentLog = sm.getContent();
            if (contentLog != null && contentLog.length() > 2000) {
                contentLog = contentLog.substring(0, 2000) + "...";
            }

            JSONObject chatLog = new JSONObject(true);
            chatLog.put("uid", sm.getUid());
            chatLog.put("touid", sm.getTouid());
            chatLog.put("type", sm.getType());
            chatLog.put("receive", receive);
            chatLog.put("ip", ip);
            chatLog.put("content", contentLog);
            String cidForName = "";
            int csidForName = 0;
            try {
                if (receive == 0) {
                    cidForName = sm.getTouid() != null ? sm.getTouid() : "";
                    csidForName = Integer.parseInt(sm.getUid());
                } else {
                    cidForName = sm.getUid() != null ? sm.getUid() : "";
                    csidForName =
                            (sm.getTouid() != null && !sm.getTouid().isEmpty())
                                    ? Integer.parseInt(sm.getTouid())
                                    : 0;
                }
            } catch (Exception ignored) {
                // keep defaults; senderName optional
            }
            chatLogSenderDisplayService
                    .resolve(receive.intValue(), cidForName, csidForName)
                    .ifPresent(s -> chatLog.put("senderName", s));
            chatLogger.info(chatLog.toJSONString());
        } catch (Exception e) {
            logger.debug("Failed to write chat.user_message log", e);
        }

        Records reds = new Records();
        Byte b = 0;
        if(receive == 0){
        	
            reds.setCustomerid(sm.getTouid());
            reds.setCsid(Integer.parseInt(sm.getUid()));
        }else{
        	cs = true;
            reds.setCustomerid(sm.getUid());
            reds.setCsid(Integer.parseInt(sm.getTouid()));
        }
        reds.setContent(sm.getContent().getBytes(StandardCharsets.UTF_8));
        reds.setSeen(b);
        reds.setIpaddress(ip);
        reds.setReceive(receive);
        reds.setType(sm.getType());
//        recordsService.save(reds);

        sm.setChattime(target.format(new Date()));
        String welcomeMessage = JSON.toJSONString(sm);
//        webSocketServer.sendInfo(sm.getTouid(), welcomeMessage);
      
        pushService.pushMsgToOne(sm.getTouid(),welcomeMessage, cs);
        //System.out.println("在线人数：" + webSocketServer.getOnlineNum());
        jsonParam.put("chattime", target.format(new Date()));
        return jsonParam.toJSONString();
    }
    @PostMapping("/savemessage")
    public String savemessage(@RequestBody JSONObject jsonParam, HttpServletRequest request) {
        // --- inputs -------------------------------------------------------------
        String touid    = jsonParam.getString("touid");
        String content  = jsonParam.getString("content");
        String uid      = jsonParam.getString("uid");
        String type     = jsonParam.getString("type");
        Byte receive    = jsonParam.containsKey("receive")
                ? (byte) Integer.parseInt(jsonParam.getString("receive"))
                : (byte) 1; // default same as before

        String ip = IpUtil.getIpAddr(request);
        if ("0:0:0:0:0:0:0:1".equals(ip)) ip = "127.0.0.1";

        // --- decide customerId / csid ------------------------------------------
        String customerId;
        Integer csid;
        if (receive == 0) { // staff side (same as proto / UI: receive 0): uid = csid; touid = channel — resolve customer via Redis
            String ch = "";
            try {
                String dtoJson = jedis.get("channelof" + touid);
                if (dtoJson != null) {
                    ChannelOfCustomer dto = objectMapper.readValue(dtoJson, ChannelOfCustomer.class);
                    ch = dto.getChannelId().stream().findFirst().orElse("");
                }
            } catch (Exception e) {
                logger.warn("Failed to read channelof from Redis", e);
            }
            customerId = ch;
            csid = Integer.parseInt(uid);
        } else {            // customer message (receive 1): uid = customerId
            customerId = uid;
            csid = 0;
        }

        // --- build record (Cassandra) ------------------------------------------
        UUID rid = com.datastax.oss.driver.api.core.uuid.Uuids.timeBased(); // TIMEUUID = ordered by time

        // Write user chat payload to the dedicated chat log.
        try {
            String contentLog = null;
            if (!"image".equals(type) && content != null) {
                contentLog = ChatLogContent.toReadableForLog(type, content);
                if (contentLog.length() > 2000) {
                    contentLog = contentLog.substring(0, 2000) + "...";
                }
            }

            JSONObject chatLog = new JSONObject(true);
            chatLog.put("uid", uid);
            chatLog.put("touid", touid);
            chatLog.put("type", type);
            chatLog.put("receive", receive);
            chatLog.put("ip", ip);
            chatLog.put("customerId", customerId);
            chatLog.put("csid", csid);
            chatLog.put("rid", rid.toString());
            if (contentLog != null) {
                chatLog.put("content", contentLog);
            }
            Optional<String> senderLabel =
                    chatLogSenderDisplayService.resolve(receive.intValue(), customerId, csid);
            senderLabel.ifPresent(s -> chatLog.put("senderName", s));
            chatLogger.info(chatLog.toJSONString());
        } catch (Exception e) {
            logger.debug("Failed to write chat.user_message log", e);
        }

        ChatRecord rec = new ChatRecord();
        rec.setKey(new ChatRecordKey(customerId, rid));
        rec.setChattime(Instant.now()); // normal column for display
        rec.setCsid(csid);

        if ("image".equals(type)) {
            rec.setContent("image".getBytes(StandardCharsets.UTF_8)); // sentinel
        } else {
            rec.setContent(content != null ? content.getBytes(StandardCharsets.UTF_8) : new byte[0]);
        }

        rec.setSeen((byte) 0);
        rec.setIpaddress(ip);
        rec.setReceive(receive);
        rec.setType(type);
        // rec.setIdentityId(...); // set if available

        // --- persist ------------------------------------------------------------
        recordsService.save(rec);

        // --- response payload ---------------------------------------------------
        String nowStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        jsonParam.put("chattime",  nowStr);
        jsonParam.put("messageid", rid.toString()); // UUID now, not int

        // --- optional: cache image record + store to MinIO ----------------------
        if ("image".equals(type)) {
            JedisPool pool = null;
            try {
                pool = redisConfig.initiateRedis();
                try (Jedis j = pool.getResource()) {
                    // keep same key & 10-min TTL
                    String cacheKey = customerId + "-records";
                    // append a minimal JSON entry (avoid old JPA class coupling)
                    JSONObject item = new JSONObject();
                    item.put("rid", rid.toString());
                    item.put("customerid", customerId);
                    item.put("chattime", nowStr);
                    item.put("type", type);
                    // store as simple JSON array
                    String existing = j.get(cacheKey);
                    com.alibaba.fastjson.JSONArray arr =
                        existing != null ? com.alibaba.fastjson.JSONArray.parseArray(existing)
                                         : new com.alibaba.fastjson.JSONArray();
                    arr.add(item);
                    j.set(cacheKey, arr.toJSONString(), SetParams.setParams().ex(600));
                }
            } catch (Exception ignore) {
                logger.warn("Image cache update failed", ignore);
            } finally {
                if (pool != null) pool.close();
            }
            // store binary to MinIO using rid string
            minioUtil.savingintominio(rid.toString(), content != null ? content.getBytes(StandardCharsets.UTF_8) : new byte[0]);
        }

        return jsonParam.toJSONString();
    }

//    @PostMapping("/presend")
//    public String presend(@RequestBody JSONObject jsonParam, HttpServletRequest request){
//        SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//        String ip = IpUtil.getIpAddr(request);
//        if(ip.equals("0:0:0:0:0:0:0:1")){
//            ip = "127.0.0.1";
//        }
//
//        SendMessage sm = new SendMessage();
//
//        for(String str:jsonParam.keySet()){
//            if(str.equals("touid")) {
//                sm.setTouid(jsonParam.get(str).toString());
//            }
//            if(str.equals("content")) {
//                sm.setContent(jsonParam.getString(str));
//            }
//            
//            if(str.equals("uid")) {
//                sm.setUid(jsonParam.get(str).toString());
//            }
//            if(str.equals("type")){
//                sm.setType(jsonParam.getString(str));
//            }
//        }
//
//        Records reds = new Records();
//        Byte b = 1;
//        Byte a = 1;
//        List<Customerservice> csids = customerServiceRepository.findCsidByActive(a);
//            reds.setCustomerid(sm.getUid());
////            reds.setCsid(Integer.parseInt(sm.getTouid()));
//        reds.setCsid(csids.get(0).getCsid());
//        reds.setContent(sm.getContent().getBytes(StandardCharsets.UTF_8));
//        reds.setSeen(b);
//        reds.setIpaddress(ip);
//        reds.setReceive(b);
////        reds.setReceive(receive);
//        reds.setType(sm.getType());
//        recordsService.save(reds);
//        sm.setChattime(target.format(new Date()));
//        
//        jsonParam.put("chattime", target.format(new Date()));
//        csids.stream().forEach(c -> pushService.pushMsgToOne(c.getCsid().toString(), JSON.toJSONString(sm), true));
//        return jsonParam.toJSONString();
//       
//    }
    @GetMapping("/getimage")
    public String getimage(@RequestParam(value = "msid") String msid) {
    	return new String (minioUtil.getimage(msid), StandardCharsets.UTF_8);
//    	Records r = recordsService.get(Integer.valueOf(msid));
//    	return  new String (r.getContent(), StandardCharsets.UTF_8);
    	
    	
    }
    @GetMapping("/getimagetest")
    public String getimagetest(@RequestParam(value = "msid") String msid) {
    	return new String (minioUtil.getimage(msid), StandardCharsets.UTF_8);
//    	Records r = recordsService.get(Integer.valueOf(msid));
//    	return  new String (r.getContent(), StandardCharsets.UTF_8);
    	
    	
    }
//    @PostMapping("/saveimagetest")
//    public String getimagetest(@RequestBody Imagesavedto image) {
//    	Minio minioTool = new Minio();
//    	minioTool.savingintominio(image.getMsid(), image.getContent().getBytes(StandardCharsets.UTF_8));
//    	return "success";
////    	Records r = recordsService.get(Integer.valueOf(msid));
////    	return  new String (r.getContent(), StandardCharsets.UTF_8);
//    	
//    	
//    }
}
