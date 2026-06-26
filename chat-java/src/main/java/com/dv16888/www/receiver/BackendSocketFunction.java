package com.dv16888.www.receiver;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dv16888.www.DemoApplication;
import com.dv16888.www.config.CentrifugeConfig;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.AllCsidRedis;
import com.dv16888.www.dto.ChannelOfCustomer;
import com.dv16888.www.dto.ObjectDDT;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.service.SocketService;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.centrifugal.centrifuge.Client;
import io.github.centrifugal.centrifuge.PublishResult;
import io.github.centrifugal.centrifuge.ResultCallback;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

@Data
@NoArgsConstructor
@Service(value = "backendSocketFunction")
@Scope("prototype")
public class BackendSocketFunction {
	private static Logger logger = LogManager.getLogger(BackendSocketFunction.class);
	@Autowired
	private Client client;
	
	private byte[] data;
	
	private String touid;
	
	private String uid;
	
	@Autowired
	private SocketService socketService;
	 
//	@Autowired
//	private Jedis jedis;
	
	@Autowired
	private RedisConfig redisConfig;
	
	 @Autowired
	 private CentrifugeConfig centrifugeConfig;
	
	
	
	
	private static final ObjectMapper objectMapper = new ObjectMapper();
	    
	
	public void sendBackend() {
//		CustomUserDetails customUserDetails = new CustomUserDetails();
//		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//		if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
//            customUserDetails = (CustomUserDetails) authentication.getPrincipal();
//            // Use customUserDetails as needed
////            System.out.println("Authenticated user's username: " + customUserDetails.getUsername());
//        }
//		logger.info("before device id");
//		logger.info(customUserDetails.getId());
//		String deviceid = customUserDetails.getDevice().getDeviceuuid();
//		logger.info(deviceid);
		String str = new String(data, StandardCharsets.UTF_8);
		logger.info(str);
		logger.info(touid);
		logger.info(uid);
		
		//get all channelId with touid
		String[] s = touid.split(":");
		String channel = s[0];
		String customerid = s[1];
		JedisPool pool = null;
		Jedis jedis = null;
		try {
			pool = redisConfig.initiateRedis();
			jedis = pool.getResource();
			String dtostring = jedis.get("channelof"+customerid);
			if(dtostring != null) {
				logger.info(dtostring);
				ChannelOfCustomer dto =  objectMapper.readValue(dtostring, ChannelOfCustomer.class);
				dto.getChannelId().stream().forEach(e -> {
					sendToSocket(channel+":"+e);
				});
			}
			String allcr = jedis.get("allcsid");
        	logger.info("allcr" + allcr);
        	if(allcr != null) {
        		try {
        			AllCsidRedis ar = objectMapper.readValue(allcr, AllCsidRedis.class);
        			Set<String> ids =  ar.getAllcsid().getOrDefault(uid, new HashSet<>());
//        			ids.stream().filter(matchids -> !matchids.equalsIgnoreCase(channel + ":" + deviceid))
        				ids.stream().forEach(id -> sendToSocket(id));
        		}catch(Exception e) {
        			
        		}
        	}
			
		}catch(Exception e) {
			logger.info(e);
		}finally {
			
			if(pool != null) {
	  			  pool.close();
	  		}
	        if (jedis != null) {
	        	jedis.close();
	        }
		}
		
		
		
	}
	
	private void sendToSocket(String channel) {
//		Client client = null;
		try {
			
			int retries = 30; // 30 * 100ms = 3s max wait
			while (!centrifugeConfig.getIsReady().get() && retries-- > 0) {
			    Thread.sleep(100);
			}

			if (!centrifugeConfig.getIsReady().get()) {
			    throw new IllegalStateException("Centrifuge client not connected after timeout");
			}
			ResultCallback<PublishResult> callback = new ResultCallback<PublishResult>() {
			@Override
			public void onDone(Throwable e, PublishResult result) {
				if(e != null) {
					logger.error(e);
				}else {
					logger.info("result is " + result);
				}
				
				// TODO Auto-generated method stub
				
			}
			
		};
			client.publish(channel, data, callback);
		}catch(Exception e) {
			logger.error("error in sending from backend " + e);
		}finally {
//			client.disconnect();
		}
		
	}

}
