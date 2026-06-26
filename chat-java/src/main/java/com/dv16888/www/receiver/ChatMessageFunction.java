package com.dv16888.www.receiver;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.datastax.oss.driver.api.core.uuid.Uuids;
import com.dv16888.www.RocketMQSubscriber;
import com.dv16888.www.cassandra.ChatRecord;
import com.dv16888.www.cassandra.ChatRecordKey;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.AllCsidRedis;
import com.dv16888.www.dto.ChannelOfCustomer;
import com.dv16888.www.dto.ChatDTO;
import com.dv16888.www.dto.ListRecords;
import com.dv16888.www.dto.UnseenMessages;
import com.dv16888.www.entity.Records;
import com.dv16888.www.model.SendMessage;
import com.dv16888.www.proto.ChatProto;
import com.dv16888.www.repository.ChatRepository;
import com.dv16888.www.service.ChatLogSenderDisplayService;
import com.dv16888.www.service.ChatService;
import com.dv16888.www.service.RecordsService;
import com.dv16888.www.util.ChatLogContent;
import com.dv16888.www.util.IpUtil;
import com.dv16888.www.vo.MessageRecord;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.SetParams;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Service(value = "chatFunction")
@Scope("prototype")
public class ChatMessageFunction {
    static Logger logger = LogManager.getLogger(ChatMessageFunction.class);
    // Dedicated logger name used by log4j2.xml to write user chat payloads
    private static final Logger chatLogger = LogManager.getLogger("chat.user_message");
    private ChatProto.ChatDTOProto sm;
    // Correlation id propagated from RocketMQ message property "traceId"
    private String traceId;
    @Autowired
    private RecordsService recordsService;
 
    
    private ChatService chatService;
    
    @Autowired
    private Jedis jedisbean;
    
    @Autowired
	private RedisConfig redisConfig;

    @Autowired
    private ChatLogSenderDisplayService chatLogSenderDisplayService;
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    public void sendmessage() {
    	SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        Byte receive = 1;
//        String ip = IpUtil.getIpAddr(request);
//        if(ip.equals("0:0:0:0:0:0:0:1")){
//            ip = "127.0.0.1";
//        }
        String ip = "127.0.0.1";
        Boolean cs = false;
        UUID rid = Uuids.timeBased();                // time-ordered id
        ChatRecord rec = new ChatRecord();
        String customerId;
        Integer csid;

        // Logged receive matches proto receive. In production traffic: 0 = staff (uid is csid, touid is chat:customerId), 1 = customer (uid is customerId).
        if (sm.getReceive() == 0) {
            String touid = sm.getTouid();
            // expected format: "channel:customerId"
            if (touid == null || !touid.contains(":")) {
                throw new IllegalArgumentException("touid must be 'channel:customerId', got: " + touid);
            }
            String[] parts = touid.split(":", 2);
            String channel = parts[0];               // not used here, keep if you need it
            customerId = parts[1];

            csid = Integer.parseInt(sm.getUid());
            rec.setReceive((byte) 0);
        } else {
            customerId = sm.getUid();
            String touid = sm.getTouid();
            int csidParse = (touid != null && !touid.isEmpty()) ? Integer.parseInt(touid) : 0;
            csid = csidParse;
            rec.setReceive((byte) 1);
        }

        // primary key
        ChatRecordKey key = new ChatRecordKey(customerId, rid);
        rec.setKey(key);

        // payload/fields
        rec.setChattime(Instant.now());                                      // normal column
        rec.setCsid(csid);
        rec.setContent(sm.getContent().getBytes(StandardCharsets.UTF_8));
        rec.setSeen((byte) 0);
        rec.setIpaddress(ip);
        rec.setType(sm.getType());
        // rec.setIdentityId(...); // set if you have it

        // save
        recordsService.save(rec);

        // Write user chat payload to a dedicated JSON file (daily + size split).
        // For images, log metadata only (avoid dumping binary/sentinels into logs).
        try {
            String type = sm.getType();
            String contentStr = null;
            if (type != null && !"image".equals(type) && sm.getContent() != null) {
                contentStr = ChatLogContent.toReadableForLog(type, sm.getContent());
                // Prevent huge log lines; keep logs fast and manageable.
                if (contentStr.length() > 2000) {
                    contentStr = contentStr.substring(0, 2000) + "...";
                }
            }

            JSONObject chatLog = new JSONObject(true);
            if (traceId != null && !traceId.isEmpty()) {
                chatLog.put("traceId", traceId);
            }
            chatLog.put("uid", sm.getUid());
            chatLog.put("touid", sm.getTouid());
            chatLog.put("receive", sm.getReceive());
            chatLog.put("type", type);
            chatLog.put("customerId", customerId);
            chatLog.put("csid", csid);
            chatLog.put("rid", rid.toString());
            chatLog.put("ip", ip);
            if (contentStr != null) {
                chatLog.put("content", contentStr);
            }
            Optional<String> senderLabel = chatLogSenderDisplayService.resolve(sm.getReceive(), customerId, csid);
            senderLabel.ifPresent(s -> chatLog.put("senderName", s));
            chatLogger.info(chatLog.toJSONString());
        } catch (Exception e) {
            // Never fail the chat flow because logging couldn't serialize.
            logger.debug("Failed to write chat.user_message log", e);
        }
//        Records reds = new Records();
//        Byte b = 0;
//       
//        if(sm.getReceive() == 0){
//        	 String joinchannel = sm.getTouid();
//     		String[] s = joinchannel.split(":");
//     		String channel = s[0];
//     		String customerid = s[1];
//     		
//        	receive = 0;
//            reds.setCustomerid(customerid);
//            reds.setCsid(Integer.parseInt(sm.getUid()));
//        }else{
//        	cs = true;
//            reds.setCustomerid(sm.getUid());
//            logger.info(sm.getTouid()!="");
//            int csidparse = sm.getTouid()!=""?Integer.parseInt(sm.getTouid()):0;
//            reds.setCsid(csidparse);
//        }
//        logger.info(2);
//
//        reds.setContent(sm.getContent().getBytes(StandardCharsets.UTF_8));
//        reds.setSeen(b);
//        reds.setIpaddress(ip);
//        reds.setReceive(receive);
//        reds.setType(sm.getType());
//        recordsService.save(reds);
        
        JedisPool pool = null;
		Jedis jedis = null;
		try {
			pool = redisConfig.initiateRedis();
			jedis = pool.getResource();
			String dtostring = jedis.get(key.getCustomerId()+"-records");
//			reds.setChattime(new Date());
			if(dtostring != null) {
				// Avoid dumping cached JSON blobs to the main logs.
				logger.debug("Cached records loaded (len={})", dtostring.length());
				ListRecords dto =  objectMapper.readValue(dtostring, ListRecords.class);
				dto.getRecords().add(rec);
				String value = objectMapper.writeValueAsString(dto);
				jedis.set(key.getCustomerId()+"-records", value, SetParams.setParams().ex(600));
				
			}else {
				ListRecords r = new ListRecords();
				r.getRecords().add(rec);
				String value = objectMapper.writeValueAsString(r);
				jedis.set(key.getCustomerId()+"-records", value, SetParams.setParams().ex(600));
			}
//			----------------------------------save records complete----------------------------------
			
//			----------------------------------save unread for long polling start---------------------
			
			String unseentexts = jedis.get(key.getCustomerId() + "-unseenrecords");
			if(unseentexts != null) {
				UnseenMessages umg = objectMapper.readValue(unseentexts, UnseenMessages.class);
				ChatRecord x = rec;
				MessageRecord m = null;
				if(x.getType().equals("image")) {
        			m = new MessageRecord(x.getReceive(), String.valueOf(x.getKey().getRid()), x.getType(), target.format(x.getChattime()), x.getKey().getCustomerId(), Date.from(x.getChattime()), x.getKey().getRid(), "");
        		}else {
        			m = new MessageRecord(x.getReceive(), new String(x.getContent(), StandardCharsets.UTF_8), x.getType(), target.format(x.getChattime()), x.getKey().getCustomerId(), Date.from(x.getChattime()), x.getKey().getRid(), "");
        		}
//				if(x.getType().equals("image")) {
//        			m = new MessageRecord(x.getReceive(), String.valueOf(x.getRid()), x.getType(), target.format(x.getChattime()), x.getCustomerid(), x.getChattime(), x.getRid());
//        		}else {
//        			m = new MessageRecord(x.getReceive(), new String(x.getContent(), StandardCharsets.UTF_8), x.getType(), target.format(x.getChattime()), x.getCustomerid(), x.getChattime(), x.getRid());
//        		}
				umg.getUnseenList().add(m);
				unseentexts = objectMapper.writeValueAsString(umg);
				jedis.set(key.getCustomerId() + "-unseenrecords", unseentexts);
			}else {
				ChatRecord x = rec;
				UnseenMessages umg = new UnseenMessages();
				MessageRecord m = null;
				if(x.getType().equals("image")) {
        			m = new MessageRecord(x.getReceive(), String.valueOf(x.getKey().getRid()), x.getType(), target.format(x.getChattime()), x.getKey().getCustomerId(), Date.from(x.getChattime()), x.getKey().getRid(), "");
        		}else {
        			m = new MessageRecord(x.getReceive(), new String(x.getContent(), StandardCharsets.UTF_8), x.getType(), target.format(x.getChattime()), x.getKey().getCustomerId(), Date.from(x.getChattime()), x.getKey().getRid(), "");
        		}
				umg.getUnseenList().add(m);
				unseentexts = objectMapper.writeValueAsString(umg);
				jedis.set(key.getCustomerId() + "-unseenrecords", unseentexts);
				
			}
			
			
			
			
			
			
		}catch(Exception e) {
			logger.error("ChatMessageFunction.sendmessage failed", e);
		}finally {
			
			if(pool != null) {
	  			  pool.close();
	  		}
	        if (jedis != null) {
	        	jedis.close();
	        }
		}

        logger.info(3);
//        sm.setChattime(target.format(new Date()));
//        String welcomeMessage = JSON.toJSONString(sm);
//        webSocketServer.sendInfo(sm.getTouid(), welcomeMessage);
      
//        pushService.pushMsgToOne(sm.getTouid(),welcomeMessage, cs);
//        //System.out.println("在线人数：" + webSocketServer.getOnlineNum());
//        jsonParam.put("chattime", target.format(new Date()));
//        return jsonParam.toJSONString();
    	
    	
    }
    public void saveUnseen() {
    	
    }
    

}
