package com.dv16888.www.config;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.CorsProcessor;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.cors.DefaultCorsProcessor;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import lombok.NoArgsConstructor;

@Configuration
@NoArgsConstructor
public class TestCorsFilter extends OncePerRequestFilter{
	
	@Autowired
	@Qualifier("corsconfig")
	private CorsConfigurationSource configSource;
	
	private CorsProcessor processor = new DefaultCorsProcessor();
	
	static Logger logger = LogManager.getLogger(TestCorsFilter.class);
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		logger.info("remote in parameter" + request.getRemoteAddr() + " " + request.getRemoteHost() + " " + request.getProtocol());
		
		



		CorsConfiguration corsConfiguration = this.configSource.getCorsConfiguration(request);
		boolean isValid = this.processor.processRequest(corsConfiguration, request, response);
		logger.info("Is Valid? " + isValid);
		logger.info("Is Preflight? " + CorsUtils.isPreFlightRequest(request));
		
		
		if (!isValid || CorsUtils.isPreFlightRequest(request)) {
			return;
		}
		filterChain.doFilter(request, response);
		// TODO Auto-generated method stub

	}
}
