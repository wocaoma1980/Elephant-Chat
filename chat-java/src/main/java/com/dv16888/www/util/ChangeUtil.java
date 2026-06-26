package com.dv16888.www.util;

import java.net.URI;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.dv16888.www.RocketMQSubscriber;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.model.CheckStatus;
import com.dv16888.www.repository.PushService;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

@Component
public class ChangeUtil {
	
	static Logger logger = LogManager.getLogger(ChangeUtil.class);
	
	@Autowired
	private RedisConfig redisConfig;
	
	@Autowired
	private PushService pushService;
	
	@Autowired
	private RestTemplate restTemplate;
	
	
	public void changeNow(String value) {
		JedisPool pool = null;
    	Jedis jedis = null;
    	try {
    		 pool = redisConfig.initiateRedis();
    		 jedis = pool.getResource();
    		 jedis.set("server3", value);
    		
    	}catch(Exception e) {
    		
    	}finally {
    		if(pool != null) {
    			pool.close();
    		}
    		if(jedis != null) {
    			jedis.close();
    		}
    	}
	}
	
	public Boolean checked() {
		JedisPool pool = null;
    	Jedis jedis = null;
    	try {
    		 pool = redisConfig.initiateRedis();
    		 jedis = pool.getResource();
    		 String value = jedis.get("server3");
    		 if(value.equalsIgnoreCase("running")) {
    			 return true;
    		 }
    		
    	}catch(Exception e) {
    		
    	}finally {
    		if(pool != null) {
    			pool.close();
    		}
    		if(jedis != null) {
    			jedis.close();
    		}
    	}
    	return false;
	}
	public void changeServer(String server) {
		if(checkserver1()) {
			logger.info("checkstatus true " + server);
			pushService.pushMsgToAll("{\"message\": \"changeserver\", \"server\":\"" + server +"\"}");
		}
		
	}
	
	public void callApiForChange(String api) {
		try{
		HttpHeaders headers = new HttpHeaders();
		HttpEntity<Void> entity = new HttpEntity<>(headers);
		
		 //
		ResponseEntity<String> response = restTemplate.postForEntity(URI.create(api), entity, String.class);
//		                 
		}catch(Exception e) {
			logger.error("error is " + e);
		}
	}
	
	public Boolean checkserver1() {
		try {
			Random random = new Random();
	        int randomNumber = 1000 + random.nextInt(9000);
			String serverone = "http://172.22.144.15:8866/checkstatustwo?nocache="+String.valueOf(randomNumber);
			HttpHeaders headers = new HttpHeaders();
			HttpEntity<Void> entity = new HttpEntity<>(headers);
			
			 //
			ResponseEntity<CheckStatus> response = restTemplate.getForEntity(URI.create(serverone), CheckStatus.class);
			if(response.getBody().getStatus() == true) {
				return true;
			}
		}catch(Exception e) {
			logger.error("error is " + e);
		}
		
		return false;
		
	}
	public void testhttps(String api) {
		try{
			HttpHeaders headers = new HttpHeaders();
			HttpEntity<Void> entity = new HttpEntity<>(headers);
			
			 //
			ResponseEntity<String> response = restTemplate.postForEntity(URI.create(api), entity, String.class);
//			                 
			}catch(Exception e) {
				logger.error("error is " + e);
			}
		
		
	}

}
