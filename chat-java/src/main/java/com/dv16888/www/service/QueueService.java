
 package com.dv16888.www.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.RocketMQSubscriber;
import com.dv16888.www.config.CentrifugeConfig;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.controller.AESController;
import com.dv16888.www.dto.AllCsidRedis;
import com.dv16888.www.dto.ChannelOfCustomer;
import com.dv16888.www.dto.DeviceToAccount;
import com.dv16888.www.dto.NicknameDTO;
import com.dv16888.www.dto.ObjectDDT;
import com.dv16888.www.dto.SentListIdsDTO;
import com.dv16888.www.entity.CsClient;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Visit;
import com.dv16888.www.repository.PushService;
import com.dv16888.www.repository.QueueRepository;
import com.dv16888.www.repository.VisitRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.centrifugal.centrifuge.Client;
import io.github.centrifugal.centrifuge.PublishResult;
import io.github.centrifugal.centrifuge.ResultCallback;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

 @Service
public class QueueService {

     private final AESController AESController;
	
	private static final ObjectMapper objectMapper = new ObjectMapper();
	
	static Logger logger = LogManager.getLogger(QueueService.class);
    @Autowired
    private QueueRepository queueRepository;

    @Autowired
    private CustomerServiceService customerService;

    @Autowired
    private PushService pushService;

    @Autowired
    private VisitService visitService;

    @Autowired
    private CsClientService csClientService;

    @Autowired
    private RecordsService recordsService;
    
    @Autowired
	private SocketService socketService;
    
    @Autowired
    private Client client;
    
    @Autowired
    private CentrifugeConfig centrifugeConfig;
    
//    @Autowired
//    private Jedis jedisbean;
    @Autowired
    private RedisConfig redisConfig;


     QueueService(AESController AESController) {
         this.AESController = AESController;
     }
    
    

    public List<com.dv16888.www.vo.Queue> listAll(){
        List<com.dv16888.www.vo.Queue> queues = new ArrayList<com.dv16888.www.vo.Queue>();
        List<Queue> lists = queueRepository.findAll();

        for (Queue one : lists){
            com.dv16888.www.vo.Queue aqueue = new com.dv16888.www.vo.Queue();
            aqueue.setActive(one.getActive());
            aqueue.setQid(one.getQid());
            aqueue.setCity(one.getCity());
            aqueue.setCountry(one.getCountry());
            aqueue.setCsid(one.getCsid());
            aqueue.setCustomerid(one.getCustomerid());
            aqueue.setCreatedat(one.getCreatedat());
            aqueue.setIp(one.getIp());
            aqueue.setIsp(one.getIsp());
            aqueue.setProvince(one.getProvince());
            queues.add(aqueue);
        }

        return queues;
    }

    public void updateQueue(Queue queue){
        queueRepository.save(queue);
    }

    public void save(com.dv16888.www.vo.Queue queue) {
        Queue one = new Queue();

        one.setActive(queue.getActive());
        one.setQid(queue.getQid());
        one.setCity(queue.getCity());
        one.setCountry(queue.getCountry());
        one.setCsid(queue.getCsid());
        one.setCustomerid(queue.getCustomerid());
//        one.setCreatedat(queue.getCreatedat());
        one.setIp(queue.getIp());
        one.setIsp(queue.getIsp());
        one.setProvince(queue.getProvince());
        one.setStartChat((byte)0);
        one.setIdentity(queue.getIdentity());
        one.setChannelId(queue.getChannelId());
        queueRepository.save(one);
    }

    public com.dv16888.www.vo.Queue get(Integer qid) {
        com.dv16888.www.vo.Queue one = new com.dv16888.www.vo.Queue();
        Queue getOne = queueRepository.findById(qid).get();
        one.setActive(getOne.getActive());
        one.setQid(getOne.getQid());
        one.setCity(getOne.getCity());
        one.setCountry(getOne.getCountry());
        one.setCsid(getOne.getCsid());
        one.setCustomerid(getOne.getCustomerid());
        one.setCreatedat(getOne.getCreatedat());
        one.setIp(getOne.getIp());
        one.setIsp(getOne.getIsp());
        one.setProvince(getOne.getProvince());

        return one;
    }

    public void delete(Integer qid) {
        queueRepository.deleteById(qid);
    }

    public Queue findFirstByCustomerid(String customerid) {
//        com.dv16888.www.vo.Queue one = new com.dv16888.www.vo.Queue();
        Queue getOne = queueRepository.findFirstByCustomerid(customerid);
        
        return getOne;
    }

    //查询之前排队的人数
    public Long showCount(Date createdat) {
        Byte b = 0;
        return queueRepository.countByActiveAndCreatedatLessThan(b, createdat);
    }

    /**
     * show list of queue of waiting
     * */
    public List<com.dv16888.www.vo.Queue> showListQueue(int csid, boolean isAll, ManagerIdentity m) {
        List<com.dv16888.www.vo.Queue> lists = new ArrayList<com.dv16888.www.vo.Queue>();
        Byte b = 0;
        List<Queue> getQueues = new ArrayList<>();
//       Customerservice customerservice =  customerService.getById(csid);
//       ManagerIdentity m = customerservice.getIdentity();
        if(isAll) {
            getQueues = queueRepository.findByActiveAndIdentityOrderByCreatedat(b, m);
        }else {
            getQueues = queueRepository.findAllByActiveAndCsidAndIdentityOrCsidAndIdentityOrderByCreatedatDesc(b, csid, m, 0, m);
        }

        for(Queue one : getQueues) {
            com.dv16888.www.vo.Queue another = new com.dv16888.www.vo.Queue();
            // Get Customer name
            Visit vit = visitService.findFirstByCustomerid(one.getCustomerid());
            // Check records have unseen message
            boolean unseen = recordsService.recordHasUnseen(one.getCustomerid());

            JSONObject jsonObject = JSON.parseObject(vit.getContent());
            for(String keySet:jsonObject.keySet()){
                if(keySet.equals("real_name")){
                    another.setName(jsonObject.get("real_name").toString());
                }
            }
            another.setIsp(one.getIsp());
            another.setProvince(one.getProvince());
            another.setCity(one.getCity());
            another.setCountry(one.getCountry());
            another.setCsid(one.getCsid());
            another.setCustomerid(one.getCustomerid());
            another.setIp(one.getIp());
            another.setQid(one.getQid());
            another.setActive(one.getActive());
            another.setCreatedat(one.getCreatedat());
            another.setStartChat(one.getStartChat());
            another.setUnSeen(unseen);
            another.setChannelId(one.getChannelId());
            lists.add(another);
        }

        return lists;
    }

    public void update(Queue q){
        queueRepository.save(q);
    }
    public Integer stayInQueue(String customerid) {
    	Byte stillInChat = 0;
    	Queue qq = queueRepository.findByCustomeridAndActive(customerid, stillInChat);
    	if(qq != null && qq.getCsid() != 0) {
    		return qq.getCsid();
    	}
    	return 0;
    }
    public void reduceQueueListFromAllCs(String customerid, String cusId){
    
        List<Customerservice> cusList = customerService.getAllActiveCustomer((byte)1);
//        List<Customerservice> cusList = customerService.getAllLoginUser();
        if(cusList != null){
            for(Customerservice cs: cusList){
                pushService.pushMsgToOne(cs.getCsid().toString(),"{\"message\": \"reduce\", \"customerid\":\""+customerid+"\"}", true);
            }
        }
        Jedis jedisbean = null;
        JedisPool pool = null;
        try {
        	pool = redisConfig.initiateRedis();
        	jedisbean = pool.getResource();
        	jedisbean.del("cusId "+cusId);
        }catch(Exception e) {
        	
        }finally {
        	if(pool != null) {
        		pool.close();
        	}
        	if(jedisbean != null) {
        		jedisbean.close();
        	}
        }
        
//        jedisbean.set("isstart" + customerid, "no");
        
    }
    private void sendtosocket(Client client, String channel, byte[] data){
		try {
			int retries = 30; // 30 * 100ms = 3s max wait
			while (!centrifugeConfig.getIsReady().get() && retries-- > 0) {
			    Thread.sleep(100);
			}

			if (!centrifugeConfig.getIsReady().get()) {
			    throw new IllegalStateException("Centrifuge client not connected after timeout");
			}
			
//			client.connect();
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
    	}catch(Exception e) {
    		logger.error("error in sending socket " + e);
    	}finally {
//    		if(client != null) {
//    			client.disconnect();
//			
//    		}
    	}
		
		
	}
	
    public void increaseQueueListByCentrifuge(com.dv16888.www.vo.Queue que, ManagerIdentity identity, int kicked, int newqueue) throws JsonProcessingException{
    	logger.info("queue centrifuge");
    	logger.info(kicked);
    	ObjectMapper mapper = new ObjectMapper();
    	JedisPool pool = null;
		Jedis jedis = null;
		 Map<String, Object> payload = new HashMap<>();
	     payload.put("message", "add");
	     payload.put("cusObj", que);
	     SentListIdsDTO dto;
		
	     byte[] jsonBytes = mapper.writeValueAsBytes(payload);
		
//		Client client = socketService.getSocketClient(que.getCustomerid());
//		JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), "127.0.0.1", 6379, Protocol.DEFAULT_TIMEOUT, "orcBFC9lIvDSFWS", 8);
        try{
        	pool = redisConfig.initiateRedis();
        	jedis = pool.getResource();
        	String credis =  jedis.get("cusId" + que.getCustomerid());
        	if(kicked == 1 || newqueue == 1) {
        		logger.info("kicked all");
        		String allcr = jedis.get("allcsid");
            	logger.info("allcr" + allcr);
                logger.info("after that");
                logger.info(allcr == null);
            	if(allcr != null) {
                    logger.info("somehow");
            		try {
            			AllCsidRedis ar = objectMapper.readValue(allcr, AllCsidRedis.class);
            			Set<String> keys = ar.getAllcsid().keySet();
            			keys.stream().forEach(cskey -> {
            				Set<String> cs = ar.getAllcsid().getOrDefault(cskey, new HashSet<>());
            				if(client == null) {
            		        	socketService.createConnection(que.getCustomerid());
            		        	Client client2 = socketService.getSocketClient(que.getCustomerid());
//            		        	client2.connect();
            		        	cs.stream().forEach(c -> sendtosocket(client2, c, jsonBytes));
            		        	
            		        	
            		        }else {
            		        	
            		        	cs.stream().forEach(c -> sendtosocket(client, c, jsonBytes));
            		        }
            			});
            				
//            			
            		} catch (JsonProcessingException e) {
            			// TODO Auto-generated catch block
            			e.printStackTrace();
            		} 
            	}
        	}else {
        		
        		String ids	= jedis.get(que.getChannelId());
                logger.info("ids " + ids);
        		try {
        			dto = objectMapper.readValue(ids, SentListIdsDTO.class);
        			 dto.getUuidtosent().stream().forEach(chat -> {
        				 
        		        	logger.info(chat);
        		        	
//        		        	try {
//        						sendtosocket(chat);
//        					} catch (Exception e) {
//        						// TODO Auto-generated catch block
//        						e.printStackTrace();
//        					}
//        		        	------------------------------------------------------
        		        	if(client == null) {
            		        	socketService.createConnection(que.getCustomerid());
            		        	Client client2 = socketService.getSocketClient(que.getCustomerid());
            		        	sendtosocket(client2, chat, jsonBytes);
            		        	
            		        }else {
            		        	sendtosocket(client, chat, jsonBytes);
            		        }
        		        	
//        		        	------------------------------------------------------
//        		        	sendtosocket(client, chat);
        		       });
        		} catch (JsonProcessingException e) {
                    logger.error(e);
        			// TODO Auto-generated catch block
        			e.printStackTrace();
        		}
        	}
        	
        }catch(Exception e) {
        	logger.error(e);
        }finally{
        	if(pool != null) {
  			  pool.close();
  		  }
            if (jedis != null) {
                jedis.close();
            }
        };	
        
    }

    public void increaseQueueListToCs(com.dv16888.www.vo.Queue que, ManagerIdentity identity, int kicked){
        String queue = JSON.toJSONString(que);
//        List<Customerservice> cusList = customerService.getAllActiveCustomer((byte)1);
        JedisPool pool = null;
        Jedis jedis = null;
        String credis = "";
        try {
        	pool = redisConfig.initiateRedis();
        	jedis = pool.getResource();
        	credis =  jedis.get("cusId" + que.getCustomerid());
        }catch(Exception e) {
        	
        }finally {
        	if(pool != null) {
        		pool.close();
        	}
        	if(jedis != null) {
        		jedis.close();
        	}
        }
        
        
        if(credis != null && kicked == 0) {
        	pushService.pushMsgToOne(credis, "{\"message\": \"add\", \"cusObj\":" + queue + "}", false);
        	return;
        }
        List<Customerservice> cusList = customerService.getAllActiveCustomerByIdentity((byte)1, identity);
//        List<Customerservice> cusList = customerService.getAllLoginUser();
        CsClient csClient = csClientService.getClientByIdOrName(que.getCustomerid(), que.getName());
        logger.info("Clientasdf "+que.getCustomerid());
        
       
        if(cusList != null){
            for(Customerservice cs: cusList){
            	pushService.pushMsgToOne(cs.getCsid().toString(), "{\"message\": \"add\", \"cusObj\":" + queue + "}", true);
//                if(csClient != null) {	
//                    System.out.println("Customer id "+csClient.getCsId()+"asdjf " +cs.getCsid());
//                    if (csClient.getCsId() == cs.getCsid()) {
//                        pushService.pushMsgToOne(cs.getCsid().toString(), "{\"message\": \"add\", \"cusObj\":" + queue + "}", true);
//                    }
//                }else{
//                    pushService.pushMsgToOne(cs.getCsid().toString(), "{\"message\": \"add\", \"cusObj\":" + queue + "}", true);
//                }
            }
        }
    }
    
    public void removeQueueListFromOtherCs(int csid, String customerid, String deviceid, String cusId){
    	//in this context customerid is channeId; 
    
        List<Customerservice> cusList = customerService.getAllActiveCustomer((byte)1);
//        if(cusList != null){
//            for(Customerservice cs: cusList){
//                if(csid != cs.getCsid()) pushService.pushMsgToOne(cs.getCsid().toString(),"{\"message\": \"reduce\", \"customerid\":\""+customerid+"\"}", true);
//            }
//        }
//        logger.info(customerid + " " + deviceid + " " + cusId);

        JedisPool pool = null;
        Jedis jedis = null;

        try  {
            pool = redisConfig.initiateRedis();
            jedis = pool.getResource();

        	String channelredis = jedis.get("channelof"+cusId);
        	if(channelredis != null) {
				logger.info(channelredis);
				try{
					ChannelOfCustomer cofdto =  objectMapper.readValue(channelredis, ChannelOfCustomer.class);
					customerid = cofdto.getChannelId().stream().findFirst().get();
					logger.info(customerid);
					logger.info(cofdto.getChannelId());
				}catch(Exception e) {
					logger.info(e);
				}
				
//				String channeldto = objectMapper.writeValueAsString(sentdto);
//				jedis.set("channelof"+customerid, channeldto);
			}
        	 if(cusList != null){
                 for(Customerservice cs: cusList){
                     if(csid != cs.getCsid()) pushService.pushMsgToOne(cs.getCsid().toString(),"{\"message\": \"reduce\", \"customerid\":\""+customerid+"\"}", true);
                 }
             }
             logger.info(customerid + " " + deviceid + " " + cusId);
         	SentListIdsDTO sentdto = new SentListIdsDTO();
        	// sentdto.setUuidtosent(new HashSet<>());
        	
            String dtamap = jedis.get("devicetoacc");
            logger.info("datamap");
            logger.info(dtamap);
            logger.info("deviceid is " + deviceid.split(":")[1]);
            DeviceToAccount dta = objectMapper.readValue(dtamap, DeviceToAccount.class);
            String accid = dta.getDtamap().getOrDefault(deviceid.split(":")[1], "");
            if(!accid.equalsIgnoreCase("")) {
            	logger.info("get channel of customerservice by " + accid);
            	String allcr = jedis.get("allcsid");
            	AllCsidRedis ar = objectMapper.readValue(allcr, AllCsidRedis.class);
            	logger.info(allcr);
            	Set<String> ids = ar.getAllcsid().getOrDefault(accid, new HashSet<>());
            	logger.info(ids.size());
            	sentdto.getUuidtosent().addAll(ids);
            	logger.info(sentdto.getUuidtosent().size());
            	
            }
            
            
            
        
        	String sentobjdto;
        	
        	
//			
			try {
//				if(dtostring != null) {
//					logger.info(dtostring);
//					ChannelOfCustomer dto =  objectMapper.readValue(dtostring, ChannelOfCustomer.class);
//					dto.getChannelId().add(customerid);
//					String channeldto = objectMapper.writeValueAsString(sentdto);
//					jedis.set("channelof"+customerid, channeldto);
//				}else {
//					ChannelOfCustomer cdto = new ChannelOfCustomer();
//					cdto.setChannelId(new HashSet<>());
//		        	cdto.getChannelId().add(customerid);
//		        	String sentobjdto;
//				}
//				------------------------------------
				sentobjdto = objectMapper.writeValueAsString(sentdto);
				logger.info(sentobjdto);
				logger.info(customerid);
				jedis.set(customerid, sentobjdto);
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
//        	jedis.set(customerid, deviceid);
        	String[] s = deviceid.split(":");
    		
    		String cusidchannel = s[1];
    		
    		
        	jedis.set("cusId"+cusId, cusidchannel);
        	jedis.set("isstart" + customerid, cusidchannel);
            
//        	dto.getNicknameMap().put(id, nickname);
        	//this was to add new channelId after login
        	try {
        		ObjectDDT dto;
        		String startedjson = jedis.get("started"+cusidchannel);
        		if(startedjson != null) {
        			dto =  objectMapper.readValue(startedjson, ObjectDDT.class);
        			dto.getClientList().add(customerid);
        			String objdto = objectMapper.writeValueAsString(dto);
    				jedis.set("started" + cusidchannel, objdto);
        		}else {
        			dto = new ObjectDDT();
                    dto.getClientList().add(customerid);
    				String objdto = objectMapper.writeValueAsString(dto);
    				jedis.set("started" + cusidchannel, objdto);
        		}
            	
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            
            
        	
        }
        catch(Exception e) {

        }finally{
            if(pool != null) {
                pool.close();
            }
            if (jedis != null) {
                jedis.close();
            }
        };
    }
    

    public List<com.dv16888.www.vo.Queue> showCustomerHistoryList(int start, int end, int csid, boolean isAll, ManagerIdentity m) {
        List<com.dv16888.www.vo.Queue> customerlists = new ArrayList<com.dv16888.www.vo.Queue>();
        Byte b = 1;
        List<Queue> getCustomers;

        if(isAll) {
        	
//            getCustomers = queueRepository.getAllQueueListByActiveAndIdentityOrderByCreatedatDesc(b, m);
        	getCustomers = queueRepository.getAllQueueListByActiveAndIdentityAndManagershowOrderByCreatedatDesc(b, m, true);
        }else {
            getCustomers = queueRepository.getQueueListByActiveAndCsidAndLimit(b, csid, start, end);
        }

        for(Queue one : getCustomers) {
            com.dv16888.www.vo.Queue another = new com.dv16888.www.vo.Queue();
            // Get Cistomer Name
            Visit vit = visitService.findFirstByCustomerid(one.getCustomerid());

            if(vit != null){
                JSONObject jsonObject = JSON.parseObject(vit.getContent());
                for(String keySet:jsonObject.keySet()){
                    if(keySet.equals("real_name")){
                        another.setName(jsonObject.get("real_name").toString());
                    }
                }
            }
            another.setIsp(one.getIsp());
            another.setProvince(one.getProvince());
            another.setCity(one.getCity());
            another.setCountry(one.getCountry());
            another.setCsid(one.getCsid());
            another.setCustomerid(one.getCustomerid());
            another.setIp(one.getIp());
            another.setQid(one.getQid());
            another.setActive(one.getActive());
            another.setCreatedat(one.getCreatedat());
            another.setChannelId(one.getChannelId());
            customerlists.add(another);
        }
        
        return customerlists;
    }

    public List<com.dv16888.www.vo.Queue> getQueueBySearch(int csid, boolean isAll, String s){
        List<CsClient> csClients = new ArrayList<>();
        List<com.dv16888.www.vo.Queue> queues = new ArrayList<>();
        if (isAll) {
            csClients = csClientService.getAllClientByName(s);
        } else {
            csClients = csClientService.getAllClientByNameAndCsid(s, csid);
        }

        for (CsClient csClient : csClients) {
            Queue one = queueRepository.findFirstByCustomerid(csClient.getCustomerId());
            if(one!=null){
                com.dv16888.www.vo.Queue another = new com.dv16888.www.vo.Queue();

                another.setName(csClient.getCustomerName());
                another.setIsp(one.getIsp());
                another.setProvince(one.getProvince());
                another.setCity(one.getCity());
                another.setCountry(one.getCountry());
                another.setCsid(one.getCsid());
                another.setCustomerid(one.getCustomerid());
                another.setIp(one.getIp());
                another.setQid(one.getQid());
                another.setActive(one.getActive());
                another.setCreatedat(one.getCreatedat());
                queues.add(another);
            }
        }
        return queues;
    }

}
