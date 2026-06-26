package com.dv16888.www.service;

import com.dv16888.www.config.NettyConfig;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.LoginDeviceRepository;
import com.dv16888.www.repository.PushService;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PushServiceImpl implements PushService {
	static Logger logger = LogManager.getLogger(PushServiceImpl.class);
	@Autowired
	private CustomerServiceRepository userRepo;
	@Autowired
	private LoginDeviceRepository deviceRepository;
    @Override
    public void pushMsgToOne(String userId, String msg, Boolean tocustomerserivce){
    	logger.info("send user to" + userId + " " + tocustomerserivce);
    	if(tocustomerserivce) {
    	Customerservice c = userRepo.findById(Integer.valueOf(userId)).orElse(null);
    	List<LoginDevice> devices = deviceRepository.findAllByCustomerserviceAndActivate(c, true);
    	logger.info("devices list");
        logger.info(devices);
        devices.stream().forEach(d -> {
        	logger.info(d.getDeviceuuid());
//        	logger.info("send " + d)
        	sendtoChannel(d.getDeviceuuid(), msg);
        	 
        });
    }else {
    	sendtoChannel(userId, msg);
    }
//        Channel channel = userChannelMap.get(userId);
//        if(channel != null)
//            channel.writeAndFlush(new TextWebSocketFrame(msg));
    }
    private void sendtoChannel(String id, String msg) {
    	ConcurrentHashMap<String, Channel> userChannelMap = NettyConfig.getUserChannelMap();
    	Channel channel = userChannelMap.get(id);
        if(channel != null)
            channel.writeAndFlush(new TextWebSocketFrame(msg));
    }
    @Override
    public void pushMsgToAll(String msg){
        NettyConfig.getChannelGroup().writeAndFlush(new TextWebSocketFrame(msg));
    }
}
