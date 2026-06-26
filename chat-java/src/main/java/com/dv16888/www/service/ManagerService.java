package com.dv16888.www.service;

import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.WelcomeDTO;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Welcome;
import com.dv16888.www.repository.ManagerIdentityRepository;
import com.dv16888.www.repository.WelcomeMessageRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@Service
public class ManagerService {
	static Logger logger = LogManager.getLogger(ManagerService.class);
    @Autowired
    public ManagerIdentityRepository managerIdentityRepository;

    @Autowired
    public WelcomeMessageRepository welcomeMessageRepository;

//    @Autowired
//    public Jedis jedis;
    
    @Autowired
    private RedisConfig redisConfig;

    public Welcome getWelcomeByChannel(String channel) {
    	JedisPool pool = null;
    	Jedis jedis = null;
    	try {
    		pool = redisConfig.initiateRedis();
    		jedis = pool.getResource();
    	
        String ids = jedis.get("title" + channel);
        String id = jedis.get("faq" + channel);
        Welcome welcome = new Welcome();
//        WelcomeDTO welcomeDTO = new WelcomeDTO();
        if (ids != null && id != null) {

        	welcome.setWelcomemessage(ids);
            welcome.setQuicks(id);
            
        }else {

            ManagerIdentity managerIdentity=managerIdentityRepository.findFirstByChannel(channel).orElse(null);
            logger.info(managerIdentity);
            
            welcome = welcomeMessageRepository.findFirstByManagerIdentity(managerIdentity).orElse(null);
            logger.info(welcome);
            
            if(welcome != null) {
            	  jedis.set("title" + channel, welcome.getWelcomemessage());
                  jedis.set("faq" + channel, welcome.getQuicks());
//                  welcomeDTO.setWelcomemessage(ids);
////                welcome.setQuicks(id);
//                  welcomeDTO.setQuicks( new ArrayList<String>(Arrays.asList(welcome.getQuicks().split("   "))));
//                  welcomeDTO.setChannel(channel);
            }
            //save in redis
          
        }
        return welcome;
    }catch(Exception e) {
    	logger.info(e);
    	return null;
		
	}finally {
		if(pool != null) {
			pool.close();
		}
		if(jedis != null) {
			jedis.close();
		}
	}
        

    }

    public void saveWelcome (WelcomeDTO welcomeDTO) {
    	
        String channel = welcomeDTO.getChannel();
        String welcomemessage = welcomeDTO.getWelcomemessage();
        logger.info(welcomemessage);
        logger.info("channel " + channel + " end of channel");
        List<ManagerIdentity> testlist = managerIdentityRepository.findAll();
        logger.info("test printing manaid start");
        testlist.forEach(e -> {
        	logger.info(channel);
        	logger.info(e.getChannel().equals(channel));
        });
        ManagerIdentity managerIdentity=managerIdentityRepository.findFirstByChannel(channel).orElse(null);
        Welcome welcome = welcomeMessageRepository.findFirstByManagerIdentity(managerIdentity).orElse(null);
        logger.info(managerIdentity);
        logger.info(welcome);
//        int i = 6;
//        int len = welcomeDTO.getQuicks().size();
//        int sizedif = i - len;
        //change list to string
        
        StringBuilder sb = new StringBuilder();
        welcomeDTO.getQuicks().forEach(d -> {
        	
          sb.append(d + "   ");
         
        });
        


        if(welcome != null) {
                welcome.setWelcomemessage(welcomeDTO.getWelcomemessage());
                welcome.setQuicks(sb.toString());
                welcomeMessageRepository.save(welcome);
        }else{
            welcome= new Welcome();
            welcome.setWelcomemessage(welcomeDTO.getWelcomemessage());
            welcome.setQuicks(sb.toString());
            welcome.setManagerIdentity(managerIdentity);
            welcomeMessageRepository.save(welcome);

        }
        JedisPool pool = null;
        Jedis jedis = null;
        try {
        	pool = redisConfig.initiateRedis();
        	jedis = pool.getResource();
        	jedis.set("title" + channel, welcome.getWelcomemessage());
        	jedis.set("faq" + channel, welcome.getQuicks());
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





}
