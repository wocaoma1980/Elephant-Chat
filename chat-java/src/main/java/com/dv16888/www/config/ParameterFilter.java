package com.dv16888.www.config;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class ParameterFilter extends OncePerRequestFilter {
	static Logger logger = LogManager.getLogger(ParameterFilter.class);
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
			String langValue = request.getParameter("lang");
			String sessionlang =  (String) request.getSession().getAttribute("lang");
			if(langValue == null || langValue.equals(sessionlang)) {
			}else {
		        logger.info("lang in parameter" + langValue + request.getRequestURI());
		        request.getSession().setAttribute("lang", langValue);
			}
		    
	        filterChain.doFilter(request, response);
		// TODO Auto-generated method stub

	}

}
