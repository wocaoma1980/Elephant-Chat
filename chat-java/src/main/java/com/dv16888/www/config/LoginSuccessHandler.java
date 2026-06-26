package com.dv16888.www.config;

import com.dv16888.www.dto.ObjectDDT;
import com.dv16888.www.dto.SentListIdsDTO;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.repository.LoginDeviceRepository;
import com.dv16888.www.service.CustomerServiceService;
import com.dv16888.www.service.SocketService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Protocol;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
	private static final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private CustomerServiceService customerService;
    
    @Autowired
    private LoginDeviceRepository deviceRepository;
    
    @Autowired
    private SocketService socketService;
    
    private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy() ;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        CustomUserDetails customerDetails = (CustomUserDetails) authentication.getPrincipal();

        // Update Customer Service to active
        Customerservice customerservice = customerDetails.getCustomerService();
        
        customerservice.setActive((byte)1);
        customerService.save(customerservice);
//        deviceRepository.deactivateAllByCustomerService(customerservice);
        //set logined Device
        LoginDevice device = customerDetails.getDevice();
        
        device.setIp(request.getRemoteAddr());
        
        deviceRepository.save(device);
        
    	
        
        // Redirect to new url
        if(customerDetails.getRoleOfUser().getName().equals("MANAGER")){
            redirectStrategy.sendRedirect(request, response, "/manager/welcomepage");
        } else{
            redirectStrategy.sendRedirect(request, response, "/backend");
        }
//        super.onAuthenticationSuccess(request, response, authentication);
    }

}