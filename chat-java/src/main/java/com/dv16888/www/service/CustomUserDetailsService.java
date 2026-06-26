package com.dv16888.www.service;

import com.dv16888.www.RocketMQSubscriber;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.LoginDeviceRepository;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

import java.util.UUID;

import javax.transaction.Transactional;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
@Component(value = "UserDetailsService")
public class CustomUserDetailsService implements UserDetailsService {


	@Value("${redis.host}")
	private String host;

	@Value("${redis.port}")
	private int port;

	@Value("${redis.password:}")
	private String password;

	@Value("${redis.database}")
	private int database;

	@Value("${redis.timeout}")
	private int timeout;

	static Logger logger = LogManager.getLogger(CustomUserDetailsService.class);
	@Autowired
	private CustomerServiceRepository userRepo;
	@Autowired
	private LoginDeviceRepository deviceRepository;
	@Override
	@Transactional
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		Customerservice user = userRepo.findByUsername(username);
		logger.info("after");
		if (user == null) {
			throw new UsernameNotFoundException("User not found");
		}
//		 LoginDevice device = deviceRepository.findByCustomerserviceAndActivate(user, false).orElse(new LoginDevice());
//		 if(device.getDeviceuuid() != null) {
//			 throw new UsernameNotFoundException("Already Logined");
//		 }
		LoginDevice loginDevice = deviceRepository.findFirstByCustomerserviceAndActivate(user, true).orElse(null);
		
//		deviceRepository.deactivateAllByCustomerService(user);
		LoginDevice device = new LoginDevice();
	    device.setCustomerservice(user);
	    device.setDeviceuuid(UUID.randomUUID().toString());
	    device.setActivate(true);
	    deviceRepository.save(device);
		JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);

		try (Jedis jedis = pool.getResource()) {
        	jedis.set("login"+user.getUsername(), device.getDeviceuuid());
		}
		return new CustomUserDetails(device);
	}


}
