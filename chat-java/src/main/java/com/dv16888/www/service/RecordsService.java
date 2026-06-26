package com.dv16888.www.service;

import com.alibaba.fastjson.JSON;
import com.dv16888.www.cassandra.ChatRecord;
import com.dv16888.www.cassandra.ChatRecordKey;
import com.dv16888.www.cassandra.ChatRecordRepository;
import com.dv16888.www.config.RedisConfig;
import com.dv16888.www.controller.RecordsController;
import com.dv16888.www.dto.ChatInputMessageDto;
import com.dv16888.www.dto.ListRecords;
import com.dv16888.www.dto.PollingSeenDTO;
import com.dv16888.www.dto.UnseenMessages;
import com.dv16888.www.dto.UnseenUntilClick;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Records;
import com.dv16888.www.entity.Session;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.RecordsRepository;
import com.dv16888.www.repository.SessionRepository;
import com.dv16888.www.util.Minio;
import com.dv16888.www.vo.MessageRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.SetParams;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecordsService {
	static Logger logger = LogManager.getLogger(RecordsService.class);
//    @Autowired
//    private RecordsRepository recordsRepository;
    
    @Autowired
    private ChatRecordRepository recordsRepository;
    
    @Autowired
    private CustomerServiceRepository customerServiceRepository;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private Minio minioUtil;
    
    @Autowired
   	private RedisConfig redisConfig;
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private Jedis jedistwo = null;
    
    
   
    public List<ChatRecord> listAll(){
        return recordsRepository.findAll();
    }
    public void save(ChatRecord records) {
       try{
           System.out.println("REcord id " + records.getKey().getRid());
           recordsRepository.save(records);
       }catch (Exception e){
           System.out.println("Error "+e.getMessage());
       }
    }
    public ChatRecord get(ChatRecordKey rid) {
        return recordsRepository.findById(rid).get();
    }
    public void delete(ChatRecordKey rid) {
        recordsRepository.deleteById(rid);
    }
public ChatInputMessageDto findAllByChannelIddForBackend(String channelId) {
    	
        SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//        Boolean skip = false;
        ChatInputMessageDto cidto = new ChatInputMessageDto();
//        cidto.g
        List<MessageRecord> msgRecords = cidto.getMsgRecords();
//        List<Session> sessions = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
        
        Set<String> checkduplicate = new HashSet<>();
        
       
        	Boolean skip = false;
        	
        	List<ChatRecord> getAll = recordsRepository.findAllByKeyCustomerIdOrderByKeyRidDesc(channelId);
            for(ChatRecord rec: getAll){
            	
            	Boolean io = rec.getReceive() == 0;
            	logger.info("check " + io);
            	if(!skip && rec.getReceive() == 0) {
            		skip = true;
            		cidto.setStart(1);
            	}
            	logger.info("each records get or not " + rec.getKey().getRid());
                MessageRecord msg = new MessageRecord();
                msg.setReceive(rec.getReceive());
               
                String message = new String(rec.getContent(), StandardCharsets.UTF_8);
                
                if(rec.getType().equals("image")) {
                	msg.setContent(String.valueOf(rec.getKey().getRid()));
                }else {
                	msg.setContent(message);
                }
                msg.setType(rec.getType());
                // msg.setChattime(target.format(rec.getChattime()));
				msg.setChattime(target.format(Date.from(rec.getChattime())));
                msg.setChannelId(channelId);
                msgRecords.add(msg);
                
            }
      
        
        logger.info("start " + cidto.getStart());
        return cidto;
    }

    public ChatInputMessageDto findAllByCustomeridForBackend(String customerid) {
    	
        SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//        Boolean skip = false;
        ChatInputMessageDto cidto = new ChatInputMessageDto();
//        cidto.g
        List<MessageRecord> msgRecords = cidto.getMsgRecords();
//        List<Session> sessions = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
        List<Session> sessions = sessionRepository.findByCustomeridAndKickedFalse(customerid);
        
        Set<String> checkduplicate = new HashSet<>();
        logger.info(sessions.size());
        sessions.stream().filter(x -> !checkduplicate.contains(x.getChannelId())).forEach(s -> {
        	Boolean skip = false;
        	checkduplicate.add(s.getChannelId());
        	List<ChatRecord> getAll = recordsRepository.findAllByKeyCustomerIdOrderByKeyRidDesc(s.getChannelId());
        	logger.info("channelId in session for records " + s.getChannelId());
            for(ChatRecord rec: getAll){
            	Boolean io = rec.getReceive() == 0;
            	logger.info("check " + io);
            	if(!skip && rec.getReceive() == 0) {
            		skip = true;
            		cidto.setStart(1);
            	}
//            	logger.info("each records get or not " + rec.getCustomerid());
                MessageRecord msg = new MessageRecord();
                msg.setReceive(rec.getReceive());
               
                String message = new String(rec.getContent(), StandardCharsets.UTF_8);
                
                if(rec.getType().equals("image")) {
                	msg.setContent(String.valueOf(rec.getKey().getRid()));
                }else {
                	msg.setContent(message);
                }
                msg.setType(rec.getType());
                msg.setChattime(target.format(Date.from(rec.getChattime())));
                msg.setChannelId(s.getChannelId());
                msg.setSorttime(Date.from(rec.getChattime()));
                msg.setRid(rec.getKey().getRid());
                msgRecords.add(msg);
                
            }
        });
        Collections.sort(msgRecords, Comparator.comparing(MessageRecord::getSorttime));
        logger.info("start " + cidto.getStart());
        return cidto;
    }
public ChatInputMessageDto findAllByCustomeridForManager(String customerid) {
    	
        SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//        Boolean skip = false;
        ChatInputMessageDto cidto = new ChatInputMessageDto();
//        cidto.g
        List<MessageRecord> msgRecords = cidto.getMsgRecords();
//        List<Session> sessions = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
        List<Session> sessions = sessionRepository.findAllByCustomeridAndAccess(customerid, true).orElse(null);
        
        Set<String> checkduplicate = new HashSet<>();
        logger.info(sessions.size());
        sessions.stream().filter(x -> !checkduplicate.contains(x.getChannelId())).forEach(s -> {
        	Boolean skip = false;
        	checkduplicate.add(s.getChannelId());
        	List<ChatRecord> getAll = recordsRepository.findAllByKeyCustomerIdOrderByKeyRidDesc(s.getChannelId());
        	logger.info("channelId in session for records " + s.getChannelId());
            for(ChatRecord rec: getAll){
            	String sender = "";
				logger.info(rec.getCsid());
				Optional<Customerservice> cd = customerServiceRepository.findById(rec.getCsid());
				logger.info(cd.isPresent());
				if(!cd.isEmpty()) {
					sender = cd.get().getUsername();
					logger.info("sender is " + sender);
				}
				
            	Boolean io = rec.getReceive() == 0;
            	logger.info("check " + io);
            	if(!skip && rec.getReceive() == 0) {
            		skip = true;
            		cidto.setStart(1);
            	}
//            	logger.info("each records get or not " + rec.getCustomerid());
                MessageRecord msg = new MessageRecord();
                msg.setReceive(rec.getReceive());
               
                String message = new String(rec.getContent(), StandardCharsets.UTF_8);
                
                if(rec.getType().equals("image")) {
                	msg.setContent(String.valueOf(rec.getKey().getRid()));
                }else {
                	msg.setContent(message);
                }
                msg.setType(rec.getType());
                // msg.setChattime(target.format(rec.getChattime()));
				msg.setChattime(target.format(Date.from(rec.getChattime())));
                msg.setSorttime(Date.from(rec.getChattime()));
                msg.setChannelId(s.getChannelId());
                msg.setSender(sender);
                msgRecords.add(msg);
                
                
            }
        });
        Collections.sort(msgRecords, Comparator.comparing(MessageRecord::getSorttime));
        logger.info("start " + cidto.getStart());
        return cidto;
    }

	public String helperredis(Jedis jedis, String key) {
		String dtostring = jedis.get(key);
		return dtostring;
	}
	public String findAllByCustomeridInRedis(String customerid) {
		SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		JedisPool pool = null;
//		Jedis jedistwo = null;
		try {
			pool = redisConfig.initiateRedis();
			jedistwo = pool.getResource();
			List<MessageRecord> msgRecords = new ArrayList<>();
//	        List<Session> sessions = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
	        
//	        ----------------------------------------- no records -------------------------------------------
	        List<Session> sessions = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
	        Set<String> checkduplicate = new HashSet<>();
	        logger.info(sessions.size());
	        sessions.stream().filter(x -> !checkduplicate.contains(x.getChannelId())).forEach(s -> {
	        	
	        	String dtostring = jedistwo.get(s.getChannelId()+"-records");
	        	if(dtostring == null) {
	        		logger.info("dtostring is null" + s.getChannelId());
	        	}else {
	        		logger.info(s.getChannelId());
	        		ListRecords r = null;
					try {
						r = objectMapper.readValue(dtostring, ListRecords.class);
					} catch (JsonMappingException e) {
						// TODO Auto-generated catch block
						
						e.printStackTrace();
						return;
					} catch (JsonProcessingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
						return;
					}
//		        	r.getRecords().stream().filter(x -> x.getType() == "image").forEach(m -> m.setContent(String.valueOf(m.getRid())));
		
		        	msgRecords.addAll(r.getRecords().stream().map(x -> {
		        		if(x.getType().equals("image")) {
		        			return new MessageRecord(x.getReceive(), String.valueOf(x.getKey().getRid()), x.getType(), target.format(x.getChattime()), x.getKey().getCustomerId(), Date.from(x.getChattime()), x.getKey().getRid(), "");
		        		}else {
		        			return new MessageRecord(x.getReceive(), new String(x.getContent(), StandardCharsets.UTF_8), x.getType(), target.format(x.getChattime()), x.getKey().getCustomerId(), Date.from(x.getChattime()), x.getKey().getRid(), "");
		        		}
		        		}).collect(Collectors.toList()));
	        	}
	        	
	        });
	        
//	        sessions.stream().filter(x -> !checkduplicate.contains(x.getChannelId())).forEach(s -> {
//	        	
//	        }));
//			String dtostring = jedis.get(customerid+"-records");
//			return dtostring;
			return JSON.toJSONString(msgRecords);
			
		}catch(Exception e) {
			logger.info(e);
			return "";
		}finally {
			
			if(pool != null) {
	  			  pool.close();
	  		}
	        if (jedistwo != null) {
	        	jedistwo.close();
	        }
		}
	}
    public List<MessageRecord> findAllByCustomerid(String customerid) {
        SimpleDateFormat target = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//        Boolean skip = false;
//        ChatInputMessageDto cidto = new ChatInputMessageDto();
//        cidto.g
        List<MessageRecord> msgRecords = new ArrayList<>();
//        List<Session> sessions = sessionRepository.findAllByCustomerid(customerid).orElse(new ArrayList<>());
        
//        ----------------------------------------- no records -------------------------------------------
//        List<Session> sessions = sessionRepository.findAllByCustomeridAndAccess(customerid, true).orElse(new ArrayList<>());
//        Set<String> checkduplicate = new HashSet<>();
//        logger.info(sessions.size());
//        sessions.stream().filter(x -> !checkduplicate.contains(x.getChannelId())).forEach(s -> {
//        	checkduplicate.add(s.getChannelId());
//        	List<Records> getAll = recordsRepository.findAllByCustomerid(s.getChannelId());
//        	logger.info("channelId in session for records " + s.getChannelId());
//            for(Records rec: getAll){
////            	if(!skip && rec.getReceive() == 0) {
////            		skip = true;
//////            		cidto.setStart(1);
////            	}
//            	logger.info("each records get or not " + rec.getCustomerid());
//                MessageRecord msg = new MessageRecord();
//                msg.setReceive(rec.getReceive());
//               
//                String message = new String(rec.getContent(), StandardCharsets.UTF_8);
//                if(rec.getType().equals("image")) {
//                	msg.setContent(new String(minioUtil.getimage(String.valueOf(rec.getRid())), StandardCharsets.UTF_8));
//                }else {
//                	msg.setContent(message);
//                }
//                
//                msg.setType(rec.getType());
//                msg.setChattime(target.format(rec.getChattime()));
//                msg.setChannelId(s.getChannelId());
//                msgRecords.add(msg);
//                
//            }
//        });
//        -----------------------------------------------------------------------------------------------

        return msgRecords;
    }

    public boolean recordHasUnseen(String customerId){
        return recordsRepository.existsByKeyCustomerIdAndSeen(customerId, (byte) 0);
    }

    public void setAllSeenByCustomerId(String customerId){
        List<ChatRecord> records = recordsRepository.findAllByKeyCustomerIdAndSeenOrderByKeyRidDesc(customerId, (byte) 0);
        List<ChatRecord> uRecords = new ArrayList<>();
        if(records.size()>0){
            for (ChatRecord record: records) {
                record.setSeen((byte)1);
                uRecords.add(record);
            }
            recordsRepository.saveAll(uRecords);
        }
    }
    
    public PollingSeenDTO getAllUnseen(String channelId){
    	JedisPool pool = null;
    	Jedis jedis = null;
    	try {    		
    		pool = redisConfig.initiateRedis();
    	    jedis = pool.getResource();
    	    String unseen = jedis.get(channelId + "-unseen");
    	    PollingSeenDTO pdto = objectMapper.readValue(unseen, PollingSeenDTO.class);
    	    return pdto;
    		
    	}catch(Exception e) {
    		
    	}finally {
    		jedis.del(channelId + "-unseen");
    		if(jedis != null) {
    			jedis.close();
    		}
    		if(pool != null) {
    			pool.close();
    		}
    	}
		return new PollingSeenDTO();
    }
    public UnseenMessages getAllUnseenMessage(String channelId){
    	JedisPool pool = null;
    	Jedis jedis = null;
    	try {    		
    		pool = redisConfig.initiateRedis();
    	    jedis = pool.getResource();
    	    String unseenmessages = jedis.get(channelId + "-unseenrecords");
    	    UnseenMessages pdto = objectMapper.readValue(unseenmessages, UnseenMessages.class);
    	    return pdto;
    		
    	}catch(Exception e) {
    		
    	}finally {
    		jedis.del(channelId + "-unseenrecords");
    		if(jedis != null) {
    			jedis.close();
    		}
    		if(pool != null) {
    			pool.close();
    		}
    	}
		return new UnseenMessages();
    }
    public UnseenUntilClick getAllUnseenMessageUntilClick(){
    	JedisPool pool = null;
    	Jedis jedis = null;
    	try {    		
    		pool = redisConfig.initiateRedis();
    	    jedis = pool.getResource();
    	    String unseenmessages = jedis.get("unseencs");
    	    UnseenUntilClick pdto = objectMapper.readValue(unseenmessages, UnseenUntilClick.class);
    	    logger.info(unseenmessages);
    	    return pdto;
    		
    	}catch(Exception e) {
    		
    	}finally {
//    		jedis.del(channelId + "-unseenrecords");
    		if(jedis != null) {
    			jedis.close();
    		}
    		if(pool != null) {
    			pool.close();
    		}
    	}
		return new UnseenUntilClick();
    }
    public void deleteFromUnseenList(String customerid) {
    	
    	JedisPool pool = null;
    	Jedis jedis = null;
    	try {    		
    		pool = redisConfig.initiateRedis();
    	    jedis = pool.getResource();
    	    String unseenmessages = jedis.get("unseencs");
    	    UnseenUntilClick pdto = objectMapper.readValue(unseenmessages, UnseenUntilClick.class);
    	    pdto.getUnseencustomerlist().remove(customerid);
    	    unseenmessages = objectMapper.writeValueAsString(pdto);
    	    jedis.set("unseencs", unseenmessages);
//    	    return pdto;
    		
    	}catch(Exception e) {
    		
    	}finally {
//    		jedis.del(channelId + "-unseenrecords");
    		if(jedis != null) {
    			jedis.close();
    		}
    		if(pool != null) {
    			pool.close();
    		}
    	}
//		return new UnseenUntilClick();
    }

}
