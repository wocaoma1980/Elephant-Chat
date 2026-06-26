package com.dv16888.www.receiver;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.DemoApplication;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.dto.AllNeturalClient;
import com.dv16888.www.dto.ChannelOfCustomer;
import com.dv16888.www.dto.JoinDTO;
import com.dv16888.www.dto.ObjectDDT;
import com.dv16888.www.dto.SentListIdsDTO;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Session;
import com.dv16888.www.model.ReturnMessage;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.LoginDeviceRepository;
import com.dv16888.www.repository.ManagerIdentityRepository;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.service.CustomerServiceService;
import com.dv16888.www.service.Ip2LocationsService;
import com.dv16888.www.service.QueueService;
import com.dv16888.www.service.SocketService;
import com.dv16888.www.service.VisitService;
import com.dv16888.www.util.ChangeUtil;
import com.dv16888.www.util.IpUtil;
import com.dv16888.www.vo.Ip2location;
import com.dv16888.www.vo.Visit;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javafaker.Faker;
import com.google.gson.Gson;

import io.github.centrifugal.centrifuge.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;
import redis.clients.jedis.util.Pool;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Service(value = "joinFunction")
@Scope("prototype")
public class JoinFunction {
	private static final ObjectMapper objectMapper = new ObjectMapper();

	static Logger logger = LogManager.getLogger(JoinFunction.class);

	private JoinDTO dto;
    @Autowired
    private VisitService visitService;
    @Autowired
    private QueueService queueService;
    
    @Autowired
    private Ip2LocationsService ip2LocationsService;
    
	@Autowired
	private CustomerServiceRepository userRepo;
    
	@Autowired
	private LoginDeviceRepository deviceRepository;
	
	@Autowired
	private ManagerIdentityRepository identityRepositpry;
	
	@Autowired
	private CustomerServiceService customerServiceService;
	
	@Autowired
	private SessionRepository sessionRepository; 
	
	@Autowired
	private SocketService socketService;
	
	@Autowired
	private RedisConfig redisConfig;
	
	@Autowired
	private ChangeUtil changeUtil;
	
	private JedisPool pool2 = null;
    private Jedis jedisbean = null;
    
    private static final String SEQUENCE_KEY = "auto_increment_sequence";
	
//	@Autowired
//	private Jedis jedisbean;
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

	public void join() {
		
		
		logger.info("join");
		String joinchannel = dto.getUserid();
		String[] s = joinchannel.split(":");
		String channel = s[0];
		String customerid = s[1];
		
		String channelId = s[1];
		
		
		
		Faker faker = new Faker();
		
		
		
		
//		logger.info("type log " + dto.getPhonenumber());
//        String customerName = faker.name().fullName();
//		---------------------------------------------------------
//		String customerName = "";
//		JedisPool p = null;
//		Jedis j = null;
//		try {
//			p = redisConfig.initiateRedis();
//			j = p.getResource();
//			long nextSequence = j.incr(SEQUENCE_KEY);
//			if (nextSequence >= 10000) {
//                j.set(SEQUENCE_KEY, "0");
//                // Resetting the variable for display
//            }
//			 String formattedSequence = String.format("%05d", nextSequence);
//			customerName = dto.getPhonenumber().equals("") || dto.getPhonenumber().length() > 15? "游客 "+formattedSequence: dto.getUsername() + " " + dto.getRealname();
//		}catch(Exception e) {
//			
//		}finally {
//			if(j != null) {
//				j.close();
//			}
//			if(p != null) {
//				p.close();
//			}
//		}
		
//		-------------------------------------------------------------------
		
		
		customerid = dto.getPhonenumber().equals("")? customerid: dto.getPhonenumber();
		channelId = dto.getPhonenumber().equals("")? customerid: channelId;
		 String jointconnection = customerid;
		 logger.info("jointconnection is " + jointconnection);
	     Client client = socketService.getSocketClient(jointconnection);
	        if(client==null) {
	        	socketService.createConnection(jointconnection);
	        }else {
	        	client.connect();
	        }	
		// not phone number
		// channelId = random uuid
		// customerId = random uuid
		// customer name = fake name
		
		// have a number
		// channelId = random uuid
		// customerId = phone number
		// customer name = phone number
		
		
		String aeskey = UUID.randomUUID().toString();
		Session se = new Session();
	    se.setAeskeys(aeskey);
	    se.setCustomerid(customerid);
		se.setChannelId(channelId);
		sessionRepository.save(se);
//		JedisPool pool2 = new JedisPool(new GenericObjectPoolConfig(), "127.0.0.1", 6379, Protocol.DEFAULT_TIMEOUT, "orcBFC9lIvDSFWS", 8);
        
//		JedisPool pool2 = null;
//	    Jedis jedisbean = null;
		try
			{
				pool2 = redisConfig.initiateRedis();
				jedisbean = pool2.getResource();
//		Jedis jedisbean = pool2.getResource()
				ChannelOfCustomer cofc = new ChannelOfCustomer();
				cofc.setChannelId(new HashSet<>());
				cofc.getChannelId().add(channelId);
				try {
					String cdtos = objectMapper.writeValueAsString(cofc);
//		jedis.set(customerid, sentobjdto);
					jedisbean.set("channelof"+customerid, cdtos);
				}catch(Exception e) {
			
					logger.error(e);
				}
		
		
//		logger.info(customerName + " " + customerid);
				String ip = IpUtil.getIpFromSocket(dto.getIp());
				// Long decimal_ip =  iptolong(ip);
//        Long decimal_ip = 1733390593L;
				// logger.info(decimal_ip);
				Ip2LocationsService.GeoData ip2 = ip2LocationsService.getGeoData(ip);
				// Ip2location ip2 = ip2LocationsService.getLocation(decimal_ip);
//        logger.info(ip2.getCity());
//        Ip2location ip2 = new Ip2location();
				ManagerIdentity identity = identityRepositpry.findFirstByChannel(channel).orElse(null);
				Queue existQueue = queueService.findFirstByCustomerid(customerid);
				if(!dto.getPhonenumber().equals("")) {
//        	jedisbean.set("ph"+channelId, dto.getPhonenumber());
        	
					String a = jedisbean.get(dto.getPhonenumber());
					logger.info("a" + a + "b");
					logger.info(a == null);
					logger.info(channelId);
//        	logger.info(a.equals(""));
        	
					if(a != null) {

						String oldchannel = jedisbean.get(a);
						logger.info("old channel " + oldchannel);
        		
        		
        		
						if(oldchannel != null) {
							jedisbean.set(channelId, oldchannel);
						}

					}
					jedisbean.set(dto.getPhonenumber(), channelId);
				}



        int kicked = 0;
        if(existQueue != null){
        	String customerName = "";
        	com.dv16888.www.entity.Visit vit = visitService.findFirstByCustomerid(customerid);
        	JSONObject jsonObject = JSON.parseObject(vit.getContent());
        	
        	for(String keySet:jsonObject.keySet()){
                if(keySet.equals("real_name")){
                	customerName =  dto.getPhonenumber().equals("") || dto.getPhonenumber().length() > 15 ?jsonObject.get("real_name").toString(): dto.getUsername() + " " + dto.getRealname();
                }
        	}
        	if(existQueue.getActive() == (byte)1) {
        		kicked = 1;
        		String joinchannelonly = channelId;
        		existQueue.setCsid(0);
        		Byte b = 1;
        		List<Customerservice> cs = customerServiceService.getAllActiveCustomerByIdentity(b, identity);
//            	List<Customerservice> cs = userRepo.findAll();
            	StringBuilder sb = new StringBuilder();
            	cs.forEach(c -> {
            		List<LoginDevice> devices = deviceRepository.findAllByCustomerserviceAndActivate(c, true);
            		devices.stream().forEach(d -> {
            			
            			try {
            				String startedjson = jedisbean.get("started" + d.getDeviceuuid());
            				if (startedjson != null) {
            				    ObjectDDT odto = objectMapper.readValue(startedjson, ObjectDDT.class);
            				    odto.getClientList().add(joinchannelonly);
            				    String objdto = objectMapper.writeValueAsString(odto); // FIX: write odto
            				    jedisbean.set("started" + d.getDeviceuuid(), objdto);
            				} else {
            				    ObjectDDT odto = new ObjectDDT();
            				    odto.getClientList().add(joinchannelonly);
            				    String objdto = objectMapper.writeValueAsString(odto);
            				    jedisbean.set("started" + d.getDeviceuuid(), objdto);
            				}


            			}catch (JsonProcessingException e) {
            				// TODO Auto-generated catch block
            				logger.error(e);
            			}
                    	
            			
            			String st = channel + ":" + d.getDeviceuuid();
            			logger.info("jedis add previous set id " + st + " " + c.getCsid());
            			jedisbean.set("previous"+c.getCsid(), st);
//            			SentListIdsDTO sdto = new SentListIdsDTO();
//            			sdto.getUuidtosent().add(st);
//            			logger.info(st);
//            			String objdto;
//            			try {
//            				objdto = objectMapper.writeValueAsString(sdto);
//            				jedisbean.set(joinchannelonly, objdto);
//            			} catch (JsonProcessingException e) {
//            				// TODO Auto-generated catch block
//            				e.printStackTrace();
//            			}
//            			sb.append(st + " ");
            		});
            	});
//            	cs.forEach(c -> {
//            		List<LoginDevice> devices = deviceRepository.findAllByCustomerserviceAndActivate(c, true);
//
//					devices.stream().forEach(d -> {
//            			String st = channel + ":" + d.getDeviceuuid();
//            			logger.info(st);
//            			sb.append(st + " ");
//            		});
//            	});
//            	jedisbean.set(channelId, sb.toString());
        	}
            existQueue.setActive((byte)0);
//            existQueue.setStartChat((byte)0);
            
            existQueue.setChannelId(channelId);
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
            qe.setChannelId(channelId);
            qe.setAeskey(aeskey);
           
//            queueService.increaseQueueListToCs(qe, identity, kicked);
            int oldqueue = 0;
            queueService.increaseQueueListByCentrifuge(qe, identity, kicked, oldqueue);
            
            

            ReturnMessage rm = new ReturnMessage();
            rm.setData(customerid);
            rm.setCode("1");
            rm.setMessage("已加入队列");
            String welcomeMessage = JSON.toJSONString(rm);
           return;
        }
       
        String customerName = "";
		JedisPool p = null;
		Jedis j = null;
		try {
			p = redisConfig.initiateRedis();
			j = p.getResource();
			long nextSequence = j.incr(SEQUENCE_KEY);
			if (nextSequence >= 10000) {
                j.set(SEQUENCE_KEY, "0");
                // Resetting the variable for display
            }
			 String formattedSequence = String.format("%05d", nextSequence);
			customerName = dto.getPhonenumber().equals("") || dto.getPhonenumber().length() > 15? "游客 "+formattedSequence: dto.getUsername() + " " + dto.getRealname();
		}catch(Exception e) {
			logger.error(e);
		}finally {
			if(j != null) {
				j.close();
			}
			if(p != null) {
				p.close();
			}
		}
        dto.setReal_name(customerName);
//        jsonParam.put("real_name", customerName);
        String content = new Gson().toJson(dto);  // 获得预先得知的信息
        //获得ip
//        String ip = IpUtil.getIpAddr(request);
//        if(ip.equals("0:0:0:0:0:0:0:1")){
//            ip = "127.0.0.1";
//        }
        //查询国家，省，市，运营商
//        Long decimal_ip =  iptolong(ip);
//        System.out.println(decimal_ip);

//        Ip2location ip2 = ip2LocationsService.getLocation(decimal_ip);
        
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
        qe.setCountry(ip2.country_name_zh);
        qe.setProvince(ip2.province_name_zh);
        qe.setCity(ip2.city_name_zh);
        // qe.setIsp(ip2.getIsp());
        qe.setStartChat((byte)0);
        qe.setIdentity(identity);
        qe.setChannelId(channelId);
        
        queueService.save(qe);

        // Send to backend wait queue list
        JSONObject jsonObject = JSON.parseObject(vt.getContent());
        for(String keySet:jsonObject.keySet()){
            if(keySet.equals("real_name")){
                qe.setName(jsonObject.get("real_name").toString());
            }

        }
        int newqueue = 1;
//        queueService.increaseQueueListToCs(qe, identity, kicked);
        queueService.increaseQueueListByCentrifuge(qe, identity, kicked, newqueue);
        
        // 172.22.0.11
        // 43.156.111.253
       // 192.168.110.220
	   //127.0.0.1
	   
        
        	logger.info(channel);
        	logger.info(channelId);
        	String joinchannelonly = channelId;
//        	String allnetural = jedis.get("allnetural");
//			if(allnetural != null) {
//				AllNeturalClient andto =  objectMapper.readValue(allnetural, AllNeturalClient.class);
//				andto.getAllList().add(joinchannelonly);
//				String objdto = objectMapper.writeValueAsString(andto);
//				jedis.set("allnetural", objdto);
//				
//			}
        	b =  1;
        	List<Customerservice> cs = customerServiceService.getAllActiveCustomerByIdentity(b, identity);
//        	List<Customerservice> cs = userRepo.findAll();
        	
        	//change into object save
        	
        	StringBuilder sb = new StringBuilder();
        	SentListIdsDTO dto = new SentListIdsDTO();
        	
//            dto.getClientList().add("cusId"+cusId);
//			String objdto = objectMapper.writeValueAsString(dto);
//			jedis.set("started" + cusidchannel, objdto);
        	cs.forEach(c -> {
        		List<LoginDevice> devices = deviceRepository.findAllByCustomerserviceAndActivate(c, true);
        		devices.stream().forEach(d -> {
        			
//        			try {
//        			ObjectDDT odto;
//            		String startedjson = jedis.get("started"+d.getDeviceuuid());
//            		
//            		if(startedjson != null) {
//            			odto =  objectMapper.readValue(startedjson, ObjectDDT.class);
//            			odto.getClientList().add(joinchannelonly);
//            			String objdto = objectMapper.writeValueAsString(dto);
//        				jedis.set("started" + d.getDeviceuuid(), objdto);
//            		}else {
//            			odto = new ObjectDDT();
//                        odto.getClientList().add(joinchannelonly);
//        				String objdto = objectMapper.writeValueAsString(odto);
//        				jedis.set("started" + d.getDeviceuuid(), objdto);
//            		}}catch (JsonProcessingException e) {
//        				// TODO Auto-generated catch block
//        				e.printStackTrace();
//        			}
//                	
//        			
        			String st = channel + ":" + d.getDeviceuuid();
        			logger.info("jedis add previous set id " + st + " " + c.getCsid());
        			jedisbean.set("previous"+c.getCsid(), st);
        			dto.getUuidtosent().add(st);
        			logger.info(st);
//        			sb.append(st + " ");
        		});
        	});
        	
//        	jedis.set(channelId, sb.toString());
        	String objdto;
			try {
				objdto = objectMapper.writeValueAsString(dto);
				//this way not
//				jedis.set(channelId, objdto);
			} catch (JsonProcessingException e) {
				logger.error(e);
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//jedis to set this client is not started
        	
        	jedisbean.set("isstart" + joinchannelonly, "no");
        	
        	
        	
            
//            devices.stream().forEach(d -> {
////            	logger.info("send " + d)
//            	sendtoChannel(d.getDeviceuuid(), msg);
//            	 
//            });
            // Store & Retrieve a simple string
//            jedis.set("foo", "bar");
//            System.out.println(jedis.get("foo")); // prints bar
//            
//            // Store & Retrieve a HashMap
//            Map<String, String> hash = new HashMap<>();
//            hash.put("name", "John");
//            hash.put("surname", "Smith");
//            hash.put("company", "Redis");
//            hash.put("age", "29");
//            jedis.hset("user-session:123", hash);
//            System.out.println(jedis.hgetAll("user-session:123"));
            // Prints: {name=John, surname=Smith, company=Redis, age=29}
        }catch(Exception e) {
        	logger.error(e);
        }finally {
        	if(pool2 != null) {
	  			  pool2.close();
	  		}
	        if (jedisbean != null) {
	        	jedisbean.close();
	        }
        }
        
	    
        
//        socketService.createConnection(jointconnection);
        
	}
}
