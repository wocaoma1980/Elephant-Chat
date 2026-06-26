package com.dv16888.www.config;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.HttpRequestResponseHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import com.dv16888.www.ChatMessageSubscriber;
import com.dv16888.www.model.CustomUserDetails;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;
//@Configuration
public class FilterBeforeAllFilter extends OncePerRequestFilter{
	
	@Value("${redis.host}")
	private String host;

	@Value("${redis.port}")
	private int port;

	@Value("${redis.password:}")
	private String password;

	@Value("${redis.database}")
	private int database;

	@Value("${redis.timeout:" + Protocol.DEFAULT_TIMEOUT + "}")
	private int timeout;

	public static final String SPRING_SECURITY_CONTEXT_KEY = "SPRING_SECURITY_CONTEXT";

	static Logger logger = LogManager.getLogger(FilterBeforeAllFilter.class);

	private String springSecurityContextKey = SPRING_SECURITY_CONTEXT_KEY;
	
	HttpSessionSecurityContextRepository contextRepository  = new HttpSessionSecurityContextRepository();
	private CustomUserDetails u;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		logger.info("get request url " + request.getRequestURI());
		
//		logger.info("request in filter to remove login");
		HttpRequestResponseHolder holder = new HttpRequestResponseHolder(request, response);
		SecurityContext contextBeforeChainExecution = contextRepository.loadContext(holder);
		
		try{
			
			if(contextBeforeChainExecution.getAuthentication() != null) {
				u = (CustomUserDetails) contextBeforeChainExecution.getAuthentication().getPrincipal();

//				logger.info("getting from principle" + u.getDevice().getDeviceuuid());
			}
			
			//check userdetails has to be log out or not
			Boolean hastobelogout = true;
			String deviceid = u!=null? u.getDevice().getDeviceuuid():"";
			String username = u!=null? u.getUsername():"";
			JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), host, port, timeout, (password == null || password.isEmpty()) ? null : password, database);
			//			if(!deviceid.equals("")) {
//				HttpSession s = request.getSession(false);
//        		if(s!=null) {
////					logger.info("how many times session remove " + request.getRequestURI());
////					s.invalidate();
//					Cookie cookie = new Cookie("JSESSIONID", null);
//					cookie.setMaxAge(0);
//					cookie.setPath("/");
//					response.addCookie(cookie);
//        		}
//			}
			try (Jedis jedis = pool.getResource()) {
	        	String lastlogined = jedis.get("login"+username);
	        	
	        	if(lastlogined != null && !lastlogined.equals(deviceid) && !deviceid.equals("")) {
	        		Cookie cookie = new Cookie("JSESSIONID", null);
					cookie.setMaxAge(0);
					cookie.setPath("/");
					response.addCookie(cookie);
	        		HttpSession s = request.getSession(false);
	        		if(s!=null) {
	        			s.removeAttribute(SPRING_SECURITY_CONTEXT_KEY);
	        		}
	        		
//	        		if(s!=null) {
//						logger.info("how many times session remove " + request.getRequestURI());
//						s.invalidate();
//	        		}
	        		
	        	}
	        }
			
			
//			JedisPool pool = new JedisPool(new GenericObjectPoolConfig<>(), "127.0.0.1", 6379, Protocol.DEFAULT_TIMEOUT, "orcBFC9lIvDSFWS", 8);
//	        try (Jedis jedis = pool.getResource()) {
//	        	String lastlogined = jedis.get("login"+username);
//	        	if(!lastlogined.equals(deviceid)) {
//	        		request.getSession(false).removeAttribute(SPRING_SECURITY_CONTEXT_KEY);
//	        	}
//	        }
//		logger.info("before");
		filterChain.doFilter(request, response);
			
		}catch(Exception e) {
			logger.info(e);
//			throw new UsernameNotFoundException("same login error");
		}
		
		
		// TODO Auto-generated method stub
		
	}
	

}
