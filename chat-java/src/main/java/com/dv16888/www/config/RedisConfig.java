package com.dv16888.www.config;

import java.time.Duration;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import com.dv16888.www.receiver.LeaveFunction;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

@Configuration
public class RedisConfig {
	static Logger logger = LogManager.getLogger(RedisConfig.class);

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
	public JedisPool initiateRedis() {
		Jedis jedis = null;
		JedisPool pool = null;
        try {
            // Creating a new connection to Redis running on localhost:6379
        	 pool = new JedisPool(new GenericObjectPoolConfig<>(), host, 6379, Protocol.DEFAULT_TIMEOUT, "orcBFC9lIvDSFWS", 8);
//            pool = new JedisPool(new GenericObjectPoolConfig<>(), "47.242.122.190", 6379, Protocol.DEFAULT_TIMEOUT, "orcBFC9lIvDSFWS", 8);
//       	 	jedis = pool.getResource();
			logger.info(host);
            // Test the connection
//            String pingResponse = jedis.ping();
//            System.out.println("Connection successful, Redis server says: " + pingResponse);

            // Perform Redis operations (example: setting and getting a key)
         

        } catch (Exception e) {
           logger.error("err in redis start " + e);
        } 
        return pool;
//            finally {
//            // Close the Redis connection
//            if (jedis != null) {
//                jedis.close();
//            }
//            System.out.println("Redis connection closed.");
//        }
	}
	
	@Bean
	public RestTemplate restTemplate(RestTemplateBuilder builder) {
		 
		 return builder
	                .setConnectTimeout(Duration.ofMillis(3000)) // 5 seconds
	                .setReadTimeout(Duration.ofMillis(3000)) // 5 seconds
	                .build();
	}
//	        return new RestTemplate();
//	    }

}
