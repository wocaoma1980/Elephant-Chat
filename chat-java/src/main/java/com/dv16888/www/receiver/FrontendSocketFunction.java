package com.dv16888.www.receiver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import com.dv16888.www.RocketMQSubscriber;
import com.dv16888.www.config.CentrifugeConfig;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.AllCsidRedis;
import com.dv16888.www.dto.LeaveDTO;
import com.dv16888.www.dto.ObjectDDT;
import com.dv16888.www.dto.PollingSeenDTO;
import com.dv16888.www.dto.SendSocketDTO;
import com.dv16888.www.dto.SentListIdsDTO;
import com.dv16888.www.dto.UnseenUntilClick;
import com.dv16888.www.entity.Session;
import com.dv16888.www.proto.ChatProto.ChatDTOProto;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.service.QueueService;
import com.dv16888.www.service.SocketService;
import com.fasterxml.jackson.core.JsonProcessingException;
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
@AllArgsConstructor
@NoArgsConstructor
@Service(value = "frontendSocketFunction")
@Scope("prototype")
public class FrontendSocketFunction {
	private static final ObjectMapper objectMapper = new ObjectMapper();
	static Logger logger = LogManager.getLogger(FrontendSocketFunction.class);
//	@Autowired
//	private Client client;
	
	private byte[] data;
	
	private String customernameid;
	
	//plain random uuid
	private String frontendid;
	
//	private String customerid;
	
	@Autowired
	private SocketService socketService;
	
	@Autowired
	private SessionRepository sessionRepository;
	
	@Autowired
	private RedisConfig redisConfig;
	
	@Autowired
	private Client client;
	
	 @Autowired
	 private CentrifugeConfig centrifugeConfig;
	
	public void sendFromFrontend() {
		//192.168.110.220
    //172.22.144.15
    //127.0.0.1
		JedisPool pool = null;
		Jedis jedis = null;
//		JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), "127.0.0.1", 6379, Protocol.DEFAULT_TIMEOUT, "orcBFC9lIvDSFWS", 8);
        try{
        pool = redisConfig.initiateRedis();
        jedis = pool.getResource();
        logger.info(frontendid);
        logger.info(data);
        
        	
        String ids	= jedis.get(frontendid);
        Session session = sessionRepository.findFirstByChannelId(frontendid).orElse(new Session());
//        Client client = socketService.getSocketClient(session.getCustomerid());
        
        SentListIdsDTO dto;
        String isstart = jedis.get("isstart"+frontendid);
        logger.info("isstart info " + isstart);
        if(isstart == null || isstart.equals("no")) {
        	logger.info("not started yet");
        	String allcr = jedis.get("allcsid");
        	logger.info("allcr" + allcr);
        	if(allcr != null) {
        		try {
        			AllCsidRedis ar = objectMapper.readValue(allcr, AllCsidRedis.class);
        			Set<String> keys = ar.getAllcsid().keySet();
        			keys.stream().forEach(key -> {
        				Set<String> cs = ar.getAllcsid().getOrDefault(key, new HashSet<>());
        				logger.info(cs);
//        				if(c == null) {
//        					c = "";
//        				}
        				
//        				try {
//							sendtosocket(c);
//						} catch (Exception e) {
//							// TODO Auto-generated catch block
//							e.printStackTrace();
//						}
        			
//        				---------------------------------------------
        				
        				
        				cs.stream().forEach(c -> sendtosocket(client, c));
//        				----------------------------------------------
        				
        			});
        			
        		} catch (JsonProcessingException e) {
        			// TODO Auto-generated catch block
        			e.printStackTrace();
        		} 
        	}
        }else {
		try {
			dto = objectMapper.readValue(ids, SentListIdsDTO.class);
			 dto.getUuidtosent().stream().forEach(chat -> {
				 
		        	logger.info(chat);
		        	
//		        	try {
//						sendtosocket(chat);
//					} catch (Exception e) {
//						// TODO Auto-generated catch block
//						e.printStackTrace();
//					}
//		        	------------------------------------------------------
		        	sendtosocket(client, chat);
		        	
//		        	------------------------------------------------------
//		        	sendtosocket(client, chat);
		       });
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
//		String objdto = objectMapper.writeValueAsString(dto);
//		jedis.set("started" + cusidchannel, objdto);
//        Arrays.asList(ids.split(" ")).stream().forEach(chat -> {
       
        }
        // set unseen until click
        
		String unseenname = jedis.get("unseencs");
		if(unseenname != null) {
			UnseenUntilClick unseenUntilClick = objectMapper.readValue(unseenname, UnseenUntilClick.class);
			unseenUntilClick.getUnseencustomerlist().add(customernameid);
			unseenname = objectMapper.writeValueAsString(unseenUntilClick);
			jedis.set("unseencs", unseenname);
		}else {
			UnseenUntilClick click = new UnseenUntilClick();
			click.getUnseencustomerlist().add(customernameid);
			unseenname = objectMapper.writeValueAsString(click);
			jedis.set("unseencs", unseenname);
		}
        }catch(Exception e) {
        	
        }finally{
        	if(pool != null) {
  			  pool.close();
  		  }
            if (jedis != null) {
                jedis.close();
            }
        };	
		
	

	}
	private void sendtosocket(Client client, String channel){
		try {
			int retries = 30; // 30 * 100ms = 3s max wait
			while (!centrifugeConfig.getIsReady().get() && retries-- > 0) {
			    Thread.sleep(100);
			}

			if (!centrifugeConfig.getIsReady().get()) {
			    throw new IllegalStateException("Centrifuge client not connected after timeout");
			}
			logger.info(client);
			logger.info("publishing channel " + channel);
			
			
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
			
			//set unseen in redis
			JedisPool pool = null;
			Jedis jedis = null;
			try {
				pool = redisConfig.initiateRedis();
		        jedis = pool.getResource();
				String unseen = jedis.get(channel+"-unseen");
				if(unseen != null) {
					PollingSeenDTO pdto = objectMapper.readValue(unseen, PollingSeenDTO.class);
//					pdto.
					pdto.getUnseens().add(customernameid);
					unseen = objectMapper.writeValueAsString(pdto);
					jedis.set(channel+"-unseen", unseen);
				}else {
					PollingSeenDTO pdto = new PollingSeenDTO();
					pdto.getUnseens().add(customernameid);
					unseen = objectMapper.writeValueAsString(pdto);
					jedis.set(channel+"-unseen", unseen);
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
			
			
//			------------------------------------------------
//			client.publish(channel, data, (err, res) -> {
//	    		logger.info("just after publish");
//	          if (err != null) {
//	          logger.info("error publish: " + err);
//	          return;
//	      };
//	      logger.info("successfully published");
//	    });
//		----------------------------------------------------------
			
		
			
		}catch(Exception e) {
			logger.error("error in sending socket " + e);
		}finally {
			if(client != null) {
//				client.disconnect();
				
			}
			
			
		}
		
	}
	
}
